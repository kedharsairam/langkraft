package com.kedharsairam.langkraft.data

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.kedharsairam.langkraft.userDataStore
import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Serializable
data class UserBackup(
    val schema: Int = 1,
    val appVersion: String = "",
    val exportedAt: String = "",
    val stars: Map<String, List<String>> = emptyMap(),
    val acks: List<String> = emptyList(),
    val positions: Map<String, Int> = emptyMap(),
    val visited: Map<String, List<String>> = emptyMap(),
    val lastLang: String? = null,
    val recentLangs: String = "",
    val reduceMotion: Boolean? = null,
    val haptics: Boolean? = null,
)

sealed interface ImportResult {
    data class Ok(val entries: Int) : ImportResult
    data object BadFile : ImportResult
    data object BadVersion : ImportResult
}

object BackupCodec {
    private val json = Json { ignoreUnknownKeys = true }
    fun decode(value: String): UserBackup? = runCatching { json.decodeFromString<UserBackup>(value) }.getOrNull()
    fun validate(backup: UserBackup): ImportResult? =
        if (backup.schema != 1) ImportResult.BadVersion else null
    fun encode(backup: UserBackup): String = json.encodeToString(backup)
}

class UserStateRepository(private val context: Context) : UpdateCacheStore {
    private val writeMutex = Mutex()

    /** One serialized path for every write, so a resume cannot interleave with an import. */
    private suspend fun editPrefs(block: (MutablePreferences) -> Unit) {
        writeMutex.withLock { context.userDataStore.edit { block(it) } }
    }

    fun position(lang: String, theme: Int): Flow<Int> =
        context.userDataStore.data.map { it[Key.pos(lang, theme)]?.toIntOrNull() ?: 0 }

    /** Highest saved lesson/position for a language, used by Home's Continue row. */
    fun lastPosition(lang: String): Flow<Pair<Int, Int>?> =
        context.userDataStore.data.map { prefs ->
            prefs.asMap().entries.mapNotNull { (key, value) ->
                if (!key.name.startsWith("pos_${lang}_t")) return@mapNotNull null
                val lesson = key.name.removePrefix("pos_${lang}_t").toIntOrNull() ?: return@mapNotNull null
                val index = (value as? String)?.toIntOrNull() ?: return@mapNotNull null
                lesson to index
            }.maxByOrNull { it.first }
        }

    suspend fun savePosition(lang: String, theme: Int, index: Int) {
        editPrefs { it[Key.pos(lang, theme)] = index.toString() }
    }

    /** The set of lessons actually opened — the honest basis for "lessons studied". */
    fun visited(lang: String): Flow<Set<Int>> =
        context.userDataStore.data.map { prefs ->
            (prefs[Key.visited(lang)] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
        }

    suspend fun markVisited(lang: String, theme: Int) {
        editPrefs { prefs ->
            val cur = prefs[Key.visited(lang)] ?: emptySet()
            prefs[Key.visited(lang)] = cur + theme.toString()
        }
    }

    fun lastLang(): Flow<String?> =
        context.userDataStore.data.map { it[Key.lastLang] }

    suspend fun saveLastLang(lang: String) {
        editPrefs { prefs ->
            prefs[Key.lastLang] = lang
            val recent = (prefs[Key.recentLangs] ?: "")
                .split(",").filter { it.isNotBlank() && it != lang }
            prefs[Key.recentLangs] = (listOf(lang) + recent).take(3).joinToString(",")
        }
    }

    fun recentLangs(): Flow<List<String>> = context.userDataStore.data.map { prefs ->
        (prefs[Key.recentLangs] ?: "").split(",").filter { it.isNotBlank() }
    }

    fun starred(lang: String): Flow<Set<String>> =
        context.userDataStore.data.map { it[Key.star(lang)] ?: emptySet() }

    suspend fun toggleStar(lang: String, phraseId: String) {
        editPrefs { prefs ->
            val cur = prefs[Key.star(lang)] ?: emptySet()
            prefs[Key.star(lang)] = if (phraseId in cur) cur - phraseId else cur + phraseId
        }
    }

    suspend fun clearStarred(lang: String) {
        editPrefs { it.remove(Key.star(lang)) }
    }

    fun soundAcked(lang: String): Flow<Boolean> =
        context.userDataStore.data.map { it[Key.soundAck(lang)] == "1" }

    suspend fun setSoundAcked(lang: String) {
        editPrefs { it[Key.soundAck(lang)] = "1" }
    }

    fun starredMap(codes: List<String>): Flow<Map<String, Set<String>>> =
        context.userDataStore.data.map { prefs ->
            codes.associateWith { prefs[Key.star(it)] ?: emptySet() }
        }

    /** Live count of sound checks acknowledged, across every language. */
    fun acknowledgedCount(): Flow<Int> = context.userDataStore.data.map { prefs ->
        prefs.asMap().keys.count { it.name.startsWith("ack_") && prefs[it] == "1" }
    }

    /** Accessibility preferences, persisted like the rest of the user state. */
    fun reduceMotion(): Flow<Boolean> = context.userDataStore.data.map {
        it[Key.reduceMotion] ?: false   // follow system by default; explicit override when set
    }

    fun hapticsEnabled(): Flow<Boolean> = context.userDataStore.data.map {
        it[Key.haptics] ?: true
    }

    suspend fun userHasMotionOverride(): Boolean = context.userDataStore.data.map {
        it.contains(Key.reduceMotion)
    }.first()

    suspend fun setReduceMotion(enabled: Boolean?) {
        editPrefs { prefs ->
            if (enabled == null) prefs.remove(Key.reduceMotion) else prefs[Key.reduceMotion] = enabled
        }
    }

    suspend fun setHaptics(enabled: Boolean) {
        editPrefs { it[Key.haptics] = enabled }
    }

    private val updateJson = Json { ignoreUnknownKeys = true }

    override suspend fun read(): UpdateCache? =
        context.userDataStore.data.map { it[Key.updateCache] }.first()?.let {
            runCatching { updateJson.decodeFromString<UpdateCache>(it) }.getOrNull()
        }

    override suspend fun write(cache: UpdateCache) {
        editPrefs { it[Key.updateCache] = updateJson.encodeToString(cache) }
    }

    /** Export on-device state only. The transient update cache is deliberately excluded. */
    suspend fun exportBackup(): String {
        val prefs = context.userDataStore.data.first().asMap()
        val stars = mutableMapOf<String, List<String>>()
        val visited = mutableMapOf<String, List<String>>()
        val acks = mutableListOf<String>()
        val positions = mutableMapOf<String, Int>()
        for ((key, value) in prefs) {
            val name = key.name
            when {
                name.startsWith("star_") ->
                    stars[name.removePrefix("star_")] = (value as? Set<*>)?.map { it.toString() }.orEmpty()
                name.startsWith("visited_") ->
                    visited[name.removePrefix("visited_")] = (value as? Set<*>)?.map { it.toString() }.orEmpty()
                name.startsWith("ack_") && value == "1" -> acks += name.removePrefix("ack_")
                name.startsWith("pos_") -> {
                    val body = name.removePrefix("pos_")
                    val cut = body.lastIndexOf("_t")
                    if (cut > 0) {
                        val theme = body.substring(cut + 2).toIntOrNull()
                        if (theme != null) positions["${body.substring(0, cut)}|$theme"] = (value as? String)?.toIntOrNull() ?: 0
                    }
                }
            }
        }
        return BackupCodec.encode(UserBackup(
            schema = 1,
            appVersion = com.kedharsairam.langkraft.BuildConfig.VERSION_NAME,
            exportedAt = java.time.LocalDate.now().toString(),
            stars = stars, acks = acks, positions = positions, visited = visited,
            lastLang = prefs[Key.lastLang] as? String,
            recentLangs = prefs[Key.recentLangs] as? String ?: "",
            reduceMotion = prefs[Key.reduceMotion] as? Boolean,
            haptics = prefs[Key.haptics] as? Boolean,
        ))
    }

    /** Import a backup. Merge unions sets; replace removes existing user keys first. */
    suspend fun importBackup(json: String, merge: Boolean): ImportResult {
        val backup = BackupCodec.decode(json) ?: return ImportResult.BadFile
        BackupCodec.validate(backup)?.let { return it }
        editPrefs { prefs ->
            if (!merge) {
                prefs.asMap().keys.filter {
                    val n = it.name
                    n.startsWith("star_") || n.startsWith("visited_") || n.startsWith("ack_") ||
                        n.startsWith("pos_") || n == "last_lang" || n == "recent_langs" || n == "reduce_motion" || n == "haptics"
                }.forEach { prefs.remove(it) }
            }
            backup.stars.forEach { (lang, ids) ->
                prefs[Key.star(lang)] = (if (merge) prefs[Key.star(lang)] ?: emptySet() else emptySet()) + ids
            }
            backup.visited.forEach { (lang, themes) ->
                prefs[Key.visited(lang)] = (if (merge) prefs[Key.visited(lang)] ?: emptySet() else emptySet()) + themes
            }
            backup.acks.forEach { prefs[Key.soundAck(it)] = "1" }
            backup.positions.forEach { (key, index) ->
                val cut = key.lastIndexOf('|')
                if (cut > 0) {
                    val theme = key.substring(cut + 1).toIntOrNull()
                    if (theme != null) prefs[Key.pos(key.substring(0, cut), theme)] = index.toString()
                }
            }
            backup.lastLang?.let { prefs[Key.lastLang] = it }
            if (backup.recentLangs.isNotBlank()) prefs[Key.recentLangs] = backup.recentLangs
            backup.reduceMotion?.let { prefs[Key.reduceMotion] = it }
            backup.haptics?.let { prefs[Key.haptics] = it }
        }
        return ImportResult.Ok(backup.stars.values.sumOf { it.size } + backup.acks.size + backup.positions.size)
    }

    /** Reset only the sound-check acknowledgements — nothing else in the store is touched. */
    suspend fun resetSoundChecks() {
        editPrefs { prefs: MutablePreferences ->
            val ackKeys = prefs.asMap().keys.filter { it.name.startsWith("ack_") }
            ackKeys.forEach { prefs.remove(it) }
        }
    }
}

private object Key {
    fun pos(lang: String, theme: Int) = stringPreferencesKey("pos_${lang}_t$theme")
    fun visited(lang: String) = stringSetPreferencesKey("visited_$lang")
    fun star(lang: String) = stringSetPreferencesKey("star_$lang")
    val lastLang = stringPreferencesKey("last_lang")
    val recentLangs = stringPreferencesKey("recent_langs")
    val reduceMotion = androidx.datastore.preferences.core.booleanPreferencesKey("reduce_motion")
    val haptics = androidx.datastore.preferences.core.booleanPreferencesKey("haptics")
    val updateCache = stringPreferencesKey("update_cache")
    fun soundAck(lang: String) = stringPreferencesKey("ack_$lang")
}
