package com.kedharsairam.langkraft.data

import com.kedharsairam.langkraft.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/** Info about a newer GitHub release. */
data class AppUpdateInfo(
    val tag: String,
    val version: String,
    val apkUrl: String,
    val notes: String,
)

/** Compares dotted versions numerically ("1.10.0" > "1.9.2"). */
fun compareVersions(a: String, b: String): Int {
    fun parse(v: String): List<Int> = v.trim().removePrefix("v").removePrefix("V")
        .split("+").first().split(".")
        .map { it.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 0 }
    val pa = parse(a); val pb = parse(b)
    for (i in 0 until maxOf(pa.size, pb.size)) {
        val va = if (i < pa.size) pa[i] else 0
        val vb = if (i < pb.size) pb[i] else 0
        if (va != vb) return va - vb
    }
    return 0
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
class UpdateRepository {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun latestRelease(): Result<AppUpdateInfo?> = withContext(Dispatchers.IO) {
        try {
            val conn = URL("https://api.github.com/repos/kedharsairam/langkraft/releases/latest")
                .openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "LangKraft")
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext Result.failure(Exception("GitHub $code"))
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val release = json.decodeFromString<GithubRelease>(body)
            val tag = release.tagName.trim()
            if (tag.isEmpty()) return@withContext Result.success(null)
            if (compareVersions(tag, BuildConfig.VERSION_NAME) <= 0) return@withContext Result.success(null)
            val apk = release.assets.firstOrNull {
                it.name.lowercase().endsWith(".apk") &&
                    it.browserDownloadUrl.startsWith("https://github.com/")
            } ?: return@withContext Result.success(null)
            Result.success(AppUpdateInfo(tag, tag.removePrefix("v").removePrefix("V"),
                apk.browserDownloadUrl, release.body))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
