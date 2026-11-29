package com.kedharsairam.langkraft.data

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.Preferences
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

class UserStateRepository(private val context: Context) : UpdateCacheStore {
    fun position(lang: String, theme: Int): Flow<Int> =
        context.userDataStore.data.map { it[Key.pos(lang, theme)]?.toIntOrNull() ?: 0 }

    suspend fun savePosition(lang: String, theme: Int, index: Int) {
        context.userDataStore.edit { it[Key.pos(lang, theme)] = index.toString() }
    }

    /** The set of lessons actually opened — the honest basis for "lessons studied". */
    fun visited(lang: String): Flow<Set<Int>> =
        context.userDataStore.data.map { prefs ->
            (prefs[Key.visited(lang)] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
        }

    suspend fun markVisited(lang: String, theme: Int) {
        context.userDataStore.edit { prefs ->
            val cur = prefs[Key.visited(lang)] ?: emptySet()
            prefs[Key.visited(lang)] = cur + theme.toString()
        }
    }

    fun lastLang(): Flow<String?> =
        context.userDataStore.data.map { it[Key.lastLang] }

    suspend fun saveLastLang(lang: String) {
        context.userDataStore.edit { it[Key.lastLang] = lang }
    }

    fun starred(lang: String): Flow<Set<String>> =
        context.userDataStore.data.map { it[Key.star(lang)] ?: emptySet() }

    suspend fun toggleStar(lang: String, phraseId: String) {
        context.userDataStore.edit { prefs ->
            val cur = prefs[Key.star(lang)] ?: emptySet()
            prefs[Key.star(lang)] = if (phraseId in cur) cur - phraseId else cur + phraseId
        }
    }

    suspend fun clearStarred(lang: String) {
        context.userDataStore.edit { it.remove(Key.star(lang)) }
    }

    fun soundAcked(lang: String): Flow<Boolean> =
        context.userDataStore.data.map { it[Key.soundAck(lang)] == "1" }

    suspend fun setSoundAcked(lang: String) {
        context.userDataStore.edit { it[Key.soundAck(lang)] = "1" }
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
        context.userDataStore.edit { prefs ->
            if (enabled == null) prefs.remove(Key.reduceMotion) else prefs[Key.reduceMotion] = enabled
        }
    }

    suspend fun setHaptics(enabled: Boolean) {
        context.userDataStore.edit { it[Key.haptics] = enabled }
    }

    private val updateJson = Json { ignoreUnknownKeys = true }

    override suspend fun read(): UpdateCache? =
        context.userDataStore.data.map { it[Key.updateCache] }.first()?.let {
            runCatching { updateJson.decodeFromString<UpdateCache>(it) }.getOrNull()
        }

    override suspend fun write(cache: UpdateCache) {
        context.userDataStore.edit { it[Key.updateCache] = updateJson.encodeToString(cache) }
    }

    /** Reset only the sound-check acknowledgements — nothing else in the store is touched. */
    suspend fun resetSoundChecks() {
        context.userDataStore.edit { prefs: MutablePreferences ->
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
    val reduceMotion = androidx.datastore.preferences.core.booleanPreferencesKey("reduce_motion")
    val haptics = androidx.datastore.preferences.core.booleanPreferencesKey("haptics")
    val updateCache = stringPreferencesKey("update_cache")
    fun soundAck(lang: String) = stringPreferencesKey("ack_$lang")
}
