package com.kedharsairam.langkraft.data

import com.kedharsairam.langkraft.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

/** Info about a newer GitHub release. */
data class AppUpdateInfo(
    val tag: String,
    val version: String,
    val apkUrl: String,
    val notes: String,
    val checksum: String = "",
)

/**
 * Compares dotted versions numerically. Build metadata is ignored; a prerelease ranks
 * below the plain release with the same numbers ("2.3.0-rc1" < "2.3.0").
 * Returns >0 when [a] is newer than [b].
 */
fun compareVersions(a: String, b: String): Int {
    fun parse(v: String): Pair<List<Int>, String?> {
        val s = v.trim().removePrefix("v").removePrefix("V").substringBefore("+")
        val parts = s.split("-", limit = 2)
        val nums = parts[0].split(".").map { it.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 0 }
        return nums to parts.getOrNull(1)?.takeIf { it.isNotBlank() }
    }
    val (pa, preA) = parse(a)
    val (pb, preB) = parse(b)
    for (i in 0 until maxOf(pa.size, pb.size)) {
        val va = if (i < pa.size) pa[i] else 0
        val vb = if (i < pb.size) pb[i] else 0
        if (va != vb) return va - vb
    }
    return when {
        preA == null && preB == null -> 0
        preA == null -> 1
        preB == null -> -1
        else -> preA.compareTo(preB)
    }
}

/** Read the hash for [apkName] from a SHA256SUMS.txt file. */
fun parseChecksum(sums: String, apkName: String): String = sums.lineSequence()
    .firstOrNull { it.contains(apkName, ignoreCase = true) }
    ?.substringBefore(" ")
    ?.trim()
    .orEmpty()

/** Distinct outcomes so the UI never calls "no newer release" and "broken release" the same thing. */
sealed interface UpdateCheckResult {
    data object NoUpdate : UpdateCheckResult
    data object NoAsset : UpdateCheckResult
    data class Available(val info: AppUpdateInfo) : UpdateCheckResult
    data class Failure(val kind: Kind) : UpdateCheckResult {
        enum class Kind { OFFLINE, RATE_LIMITED, SERVER, MALFORMED }
    }
}

/** Persisted result of the last successful check, used with If-None-Match. */
@Serializable
data class UpdateCache(
    val tag: String = "",
    val apkUrl: String = "",
    val notes: String = "",
    val etag: String = "",
    val checkedAt: String = "",
    val checksum: String = "",
)

interface UpdateCacheStore {
    suspend fun read(): UpdateCache?
    suspend fun write(cache: UpdateCache)
}

@Serializable
private data class GithubAsset(
    @SerialName("name") val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = "",
)

@Serializable
private data class GithubRelease(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("body") val body: String = "",
    @SerialName("assets") val assets: List<GithubAsset> = emptyList(),
)

/** Manual update check via the public GitHub Releases API. No token, no auto-check. */
class UpdateRepository(private val cacheStore: UpdateCacheStore? = null) {
    private val json = Json { ignoreUnknownKeys = true }
    private val endpoint = "https://api.github.com/repos/kedharsairam/langkraft/releases/latest"

    suspend fun latestRelease(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cached = cacheStore?.read()
        try {
            val conn = URL(endpoint).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "LangKraft")
            if (!cached?.etag.isNullOrBlank()) conn.setRequestProperty("If-None-Match", cached.etag)
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            val code = conn.responseCode
            if (code == 304 && cached != null) {
                conn.disconnect()
                return@withContext evaluate(cached.tag, cached.apkUrl, cached.notes, cached.checksum)
            }
            if (code == 403 || code == 429) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.RATE_LIMITED)
            }
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.SERVER)
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val etag = conn.getHeaderField("ETag").orEmpty()
            conn.disconnect()
            val release = try {
                json.decodeFromString<GithubRelease>(body)
            } catch (e: Exception) {
                return@withContext UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.MALFORMED)
            }
            val tag = release.tagName.trim()
            if (tag.isEmpty()) {
                return@withContext UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.MALFORMED)
            }
            // Only a release APK is acceptable. Prefer the versioned name; accept the
            // established `app-release.apk` until releases adopt it. Never pick a debug APK.
            val expected = "langkraft-${tag.removePrefix("v").removePrefix("V")}.apk"
            val candidates = release.assets.filter {
                (it.name.equals(expected, ignoreCase = true) ||
                    it.name.equals("app-release.apk", ignoreCase = true)) &&
                    it.browserDownloadUrl.startsWith("https://github.com/")
            }
            val apk = candidates.firstOrNull { it.name.equals(expected, ignoreCase = true) }
                ?: candidates.firstOrNull()
                ?: return@withContext UpdateCheckResult.NoAsset
            val checksum = release.assets.firstOrNull {
                it.name.equals("SHA256SUMS.txt", ignoreCase = true)
            }?.let { sums ->
                runCatching {
                    parseChecksum(
                        URL(sums.browserDownloadUrl).openStream().bufferedReader().use { it.readText() },
                        apk.name)
                }.getOrDefault("")
            }.orEmpty()
            val info = AppUpdateInfo(tag, tag.removePrefix("v").removePrefix("V"),
                apk.browserDownloadUrl, release.body, checksum)
            cacheStore?.write(UpdateCache(tag, info.apkUrl, info.notes, etag,
                java.time.LocalDate.now().toString(), checksum))
            evaluate(tag, info.apkUrl, info.notes, checksum)
        } catch (e: UnknownHostException) {
            UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.OFFLINE)
        } catch (e: SocketTimeoutException) {
            UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.OFFLINE)
        } catch (e: IOException) {
            UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.OFFLINE)
        } catch (e: Exception) {
            UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.MALFORMED)
        }
    }

    private fun evaluate(tag: String, apkUrl: String, notes: String,
                         checksum: String): UpdateCheckResult =
        if (compareVersions(tag, BuildConfig.VERSION_NAME) > 0) {
            UpdateCheckResult.Available(AppUpdateInfo(tag, tag.removePrefix("v").removePrefix("V"),
                apkUrl, notes, checksum))
        } else UpdateCheckResult.NoUpdate
}
