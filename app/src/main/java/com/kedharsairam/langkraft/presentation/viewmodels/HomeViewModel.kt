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
import com.kedharsairam.langkraft.domain.matchingSituationThemes
import com.kedharsairam.langkraft.domain.phraseScore
import com.kedharsairam.langkraft.domain.orderRecent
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
        val phraseCounts: Map<String, Int> = emptyMap(),
        val lastLang: LanguageInfo? = null,
        val visitedCounts: Map<String, Int> = emptyMap(),
        val recent: List<LanguageInfo> = emptyList(),
        val lastPosition: Pair<Int, Int>? = null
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
            val lastCode = repo.lastLang().first()
            val lastLang = langs.firstOrNull { it.code == lastCode }
            val lastPosition = if (lastCode != null) repo.lastPosition(lastCode).first() else null
            val visitedCounts = langs.associate { it.code to repo.visited(it.code).first().size }
            val recentCodes = orderRecent(repo.recentLangs().first(), lastCode, langs.map { it.code })
            val byCode = langs.associateBy { it.code }
            val recent = recentCodes.mapNotNull { byCode[it] }
            _state.value = HomeUiState.Ready(langs, phraseCounts, lastLang, visitedCounts, recent, lastPosition)
        }
    }
}

sealed interface HardUiState {
    data object Loading : HardUiState
    data class Ready(val phrases: List<HardEntry>) : HardUiState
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
            _state.value = HardUiState.Ready(all)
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

}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Ready(
        val results: List<Phrase>,
        val truncated: Boolean = false,
        val starred: Set<String> = emptySet(),
        val total: Int = results.size
    ) : SearchUiState
    data class Failed(val reason: String) : SearchUiState
}

class SearchViewModel(app: Application) : AndroidViewModel(app) {
    private var _query: String = ""
    private var languageFilter: String? = null
    private var situationFilter: String? = null
    private var compareMode: Boolean = false
    private val _languages = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val languages: StateFlow<List<Pair<String, String>>> = _languages.asStateFlow()
    private val store: ContentRepository = (app as com.kedharsairam.langkraft.LangKraftApp).content
    private val userRepo = UserStateRepository(app)
    private val _state = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val state: StateFlow<SearchUiState> = _state.asStateFlow()
    private var searchJob: kotlinx.coroutines.Job? = null

    init {
        viewModelScope.launch {
            val catalog = when (val r = store.catalog()) {
                is DomainResult.Success -> r.data
                is DomainResult.Error -> emptyList()
            }
            _languages.value = catalog.map { it.code to it.name }
        }
    }

    fun search(q: String, language: String? = null, situation: String? = null, compare: Boolean = false) {
        _query = q
        languageFilter = language
        situationFilter = situation
        compareMode = compare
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
            val situationThemes = matchingSituationThemes(situationFilter?.let { "$it " }?.plus(q) ?: q)
            val scored = mutableListOf<Pair<Int, Phrase>>()
            var total = 0
            for (info in catalog) {
                if (languageFilter != null && info.code != languageFilter) continue
                val phrases = when (val r = store.phrases(info.code)) {
                    is DomainResult.Success -> r.data
                    is DomainResult.Error -> { _state.value = SearchUiState.Failed("Could not load ${info.name}"); return@launch }
                }
                for (p in phrases) {
                    val score = phraseScore(p.english, p.romanization, p.youSay, p.anchor ?: "",
                        p.theme, q, situationThemes)
                    if (score > 0) {
                        total++
                        if (scored.size < 60) scored += score to p
                    }
                }
            }
            val hits = if (compareMode) {
                scored.map { it.second }.filter { it.english.equals(q, ignoreCase = true) }
                    .groupBy { it.lang }.values.mapNotNull { it.first() }
                    .sortedWith(compareBy<Phrase> { catalog.indexOfFirst { info -> info.code == it.lang } }
                        .thenBy { it.id })
            } else {
                scored.sortedWith(compareByDescending<Pair<Int, Phrase>> { it.first }
                    .thenBy { it.second.lang }.thenBy { it.second.id }).map { it.second }
            }
            val starredMap = userRepo.starredMap(catalog.map { it.code }).first()
            val starred = starredMap.values.flatten().toSet()
            _state.value = SearchUiState.Ready(hits, total > 60, starred, total)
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

    fun clear() {
        searchJob?.cancel()
        languageFilter = null
        situationFilter = null
        compareMode = false
        _state.value = SearchUiState.Idle
    }
}
