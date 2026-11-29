package com.kedharsairam.langkraft.presentation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kedharsairam.langkraft.data.ContentRepository
import com.kedharsairam.langkraft.data.UserStateRepository
import com.kedharsairam.langkraft.domain.DomainResult
import com.kedharsairam.langkraft.domain.ErrorReason
import com.kedharsairam.langkraft.domain.LanguageInfo
import com.kedharsairam.langkraft.domain.Phrase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Ready(
        val languages: List<LanguageInfo>,
        val phraseCounts: Map<String, Int> = emptyMap()
    ) : HomeUiState
    data class Failed(val reason: ErrorReason) : HomeUiState
}

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val store: ContentRepository = (app as com.kedharsairam.langkraft.LangKraftApp).content
    private val repo = UserStateRepository(app)
    private val _state = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init { load() }

    /** Resume hook: skip if the snapshot was just loaded by init; refresh on a real return. */
    private var loadJob: kotlinx.coroutines.Job? = null
    fun refresh() = load()

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            // A resume refresh must not blank the screen: if we already have data, keep it
            // on screen while the new snapshot is computed, then swap atomically.
            if (_state.value !is HomeUiState.Ready) _state.value = HomeUiState.Loading
            val langs = when (val r = store.catalog()) {
                is DomainResult.Success -> r.data
                is DomainResult.Error -> { _state.value = HomeUiState.Failed(r.reason); return@launch }
            }
            // Only the verified catalogue count is needed on Home; reading all 19 JSONLs
            // just for counts cost ~1.5s on cold start, so content is parsed on demand.
            val phraseCounts = langs.associate { it.code to it.kitTotal }
            _state.value = HomeUiState.Ready(langs, phraseCounts)
        }
    }
}

sealed interface HardUiState {
    data object Loading : HardUiState
    data class Ready(val phrases: List<HardEntry>, val reviewQueue: List<String> = emptyList()) : HardUiState
    data class Failed(val reason: ErrorReason) : HardUiState
}

/** A hard phrase plus where it lives, so a tap can open the exact lesson. */
data class HardEntry(val phrase: Phrase, val lang: String, val langName: String = lang.uppercase())

class HardViewModel(app: Application) : AndroidViewModel(app) {
    private val store: ContentRepository = (app as com.kedharsairam.langkraft.LangKraftApp).content
    private val repo = UserStateRepository(app)
    private val _state = MutableStateFlow<HardUiState>(HardUiState.Loading)
    val state: StateFlow<HardUiState> = _state.asStateFlow()

    init { load() }

    private var loadJob: kotlinx.coroutines.Job? = null
    fun refresh() = load()

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val catalog = when (val r = store.catalog()) {
                is DomainResult.Success -> r.data
                is DomainResult.Error -> { _state.value = HardUiState.Failed(r.reason); return@launch }
            }
            val starred = repo.starredMap(catalog.map { it.code }).first()
            val names = catalog.associate { it.code to it.name }
            val all = mutableListOf<HardEntry>()
            for ((code, ids) in starred) {
                if (ids.isEmpty()) continue
                val phrases = when (val r = store.phrases(code)) {
                    is DomainResult.Success -> r.data
                    is DomainResult.Error -> { _state.value = HardUiState.Failed(r.reason); return@launch }
                }
                all += phrases.filter { it.id in ids }.map { HardEntry(it, code, names[code] ?: code.uppercase()) }
            }
            val ordered = reviewOrder(all).map { "${it.lang}|${it.phrase.id}" }
            _state.value = HardUiState.Ready(all, ordered)
        }
    }

    /** Unstar one phrase, removing it from the pile. */
    fun remove(lang: String, phraseId: String) {
        viewModelScope.launch {
            repo.toggleStar(lang, phraseId)   // it is currently starred, so this unstars it
            load()
        }
    }

    /** Remove every starred phrase across all languages, then reload the pile. */
    fun clearAll() {
        viewModelScope.launch {
            val catalog = (store.catalog() as? DomainResult.Success)?.data ?: emptyList()
            for (info in catalog) repo.clearStarred(info.code)
            load()
        }
    }

    /** Order the pile so phrases tagged "again" come first, then steady, then easy. */
    suspend fun reviewOrder(entries: List<HardEntry>): List<HardEntry> {
        val rank = mapOf("again" to 0, "steady" to 1, "easy" to 2)
        val levels = entries.associate { it to repo.confidence(it.lang, it.phrase.id).first() }
        return entries.sortedWith(compareBy<HardEntry> { rank[levels[it]] ?: 1 }.thenBy { it.phrase.id })
    }

    fun tagConfidence(lang: String, phraseId: String, level: String) {
        viewModelScope.launch { repo.setConfidence(lang, phraseId, level) }
    }
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Ready(val results: List<Phrase>, val truncated: Boolean = false, val starred: Set<String> = emptySet()) : SearchUiState
    data class Failed(val reason: String) : SearchUiState
}

class SearchViewModel(app: Application) : AndroidViewModel(app) {
    private var _query: String = ""
    private val store: ContentRepository = (app as com.kedharsairam.langkraft.LangKraftApp).content
    private val userRepo = UserStateRepository(app)
    private val _state = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val state: StateFlow<SearchUiState> = _state.asStateFlow()
    private var searchJob: kotlinx.coroutines.Job? = null

    fun search(q: String) {
        _query = q
        searchJob?.cancel()                       // newest query wins
        searchJob = viewModelScope.launch {
            if (q.isBlank()) { _state.value = SearchUiState.Idle; return@launch }
            delay(200)                            // debounce typing
            if (!isActive) return@launch
            _state.value = SearchUiState.Loading
            val catalog = when (val r = store.catalog()) {
                is DomainResult.Success -> r.data
                is DomainResult.Error -> { _state.value = SearchUiState.Failed("Could not load catalogue"); return@launch }
            }
            val hits = mutableListOf<Phrase>()
            var more = false
            for (info in catalog) {
                val phrases = when (val r = store.phrases(info.code)) {
                    is DomainResult.Success -> r.data
                    is DomainResult.Error -> { _state.value = SearchUiState.Failed("Could not load ${info.name}"); return@launch }
                }
                for (p in phrases) {
                    if (p.english.contains(q, true) || p.romanization.contains(q, true) || p.youSay.contains(q, true)) {
                        if (hits.size < 60) hits += p else { more = true; break }
                    }
                }
            }
            val starredMap = userRepo.starredMap(catalog.map { it.code }).first()
            val starred = starredMap.values.flatten().toSet()
            _state.value = SearchUiState.Ready(hits, more, starred)
        }
    }

    fun toggleStar(lang: String, phraseId: String) {
        // Capture the query identity up front; if a newer search completed while the
        // DataStore write was in flight, do not apply the star set to the newer results.
        val queryAtTap = _query
        viewModelScope.launch {
            userRepo.toggleStar(lang, phraseId)
            val s = _state.value as? SearchUiState.Ready ?: return@launch
            if (queryAtTap != _query) return@launch
            val starred = if (phraseId in s.starred) s.starred - phraseId else s.starred + phraseId
            _state.value = s.copy(starred = starred)
        }
    }

    fun clear() { searchJob?.cancel(); _state.value = SearchUiState.Idle }
}
