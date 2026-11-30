package com.kedharsairam.langkraft.presentation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kedharsairam.langkraft.data.ContentRepository
import com.kedharsairam.langkraft.data.UserStateRepository
import com.kedharsairam.langkraft.domain.DomainResult
import com.kedharsairam.langkraft.domain.ErrorReason
import com.kedharsairam.langkraft.domain.Phrase
import com.kedharsairam.langkraft.domain.SoundCheck
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface LanguageUiState {
    data object Loading : LanguageUiState
    data class Ready(
        val phrases: List<Phrase>,
        val name: String = "",
        val theme: Int = 1,
        val index: Int = 0,
        val starred: Set<String> = emptySet(),
        val sound: SoundCheck? = null,
        val soundAcked: Boolean = false,
        val notice: String? = null
    ) : LanguageUiState
    data class Empty(val reason: ErrorReason) : LanguageUiState
    data class Failed(val reason: ErrorReason) : LanguageUiState
}

class LanguageViewModel(app: Application) : AndroidViewModel(app) {
    private val store: ContentRepository = (app as com.kedharsairam.langkraft.LangKraftApp).content
    private val repo = UserStateRepository(app)
    private val _state = MutableStateFlow<LanguageUiState>(LanguageUiState.Loading)
    val state: StateFlow<LanguageUiState> = _state.asStateFlow()
    private var lang: String = ""

    private var pendingTheme: Int = 1

    fun load(code: String, initialTheme: Int = 1) {
        lang = code
        pendingTheme = initialTheme
        viewModelScope.launch {
            _state.value = LanguageUiState.Loading
            val phrases = when (val r = store.phrases(code)) {
                is DomainResult.Success -> r.data
                is DomainResult.Error -> {
                    _state.value = if (r.reason is ErrorReason.MissingAsset || r.reason is ErrorReason.Empty)
                        LanguageUiState.Empty(r.reason)
                    else LanguageUiState.Failed(r.reason)
                    return@launch
                }
            }
            val sound = (store.soundCheck(code) as? DomainResult.Success)?.data
            val name = (store.catalog() as? DomainResult.Success)?.data?.firstOrNull { it.code == code }?.name ?: code.uppercase()
            repo.saveLastLang(code)
            val savedThemePos = repo.position(code, pendingTheme).first()
            val savedStar = repo.starred(code).first()
            val acked = repo.soundAcked(code).first()
            // Credit only the lesson actually being opened (deep link N or plain open 1).
            repo.markVisited(code, pendingTheme)
            _state.value = LanguageUiState.Ready(
                phrases = phrases, name = name, theme = pendingTheme,
                index = savedThemePos.coerceIn(0, (phrases.filter { it.theme == pendingTheme }.size - 1).coerceAtLeast(0)),
                starred = savedStar, sound = sound, soundAcked = acked
            )
        }
    }

    fun setTheme(t: Int) {
        val s = _state.value as? LanguageUiState.Ready ?: return
        _state.value = s.copy(theme = t, index = 0, notice = null)
        viewModelScope.launch { repo.markVisited(lang, t) }
    }

    /** The current lesson's phrases. No filter: per-lesson search was removed by product rule. */
    fun visible(s: LanguageUiState.Ready): List<Phrase> = s.phrases.filter { it.theme == s.theme }

    /** Step within a lesson, stopping at the ends — a phrasebook stepper should not wrap. */
    fun next() {
        val s = _state.value as? LanguageUiState.Ready ?: return
        val count = visible(s).size
        if (count == 0) return
        val n = (s.index + 1).coerceIn(0, count - 1)
        if (n == s.index) return
        _state.value = s.copy(index = n, notice = null)
        viewModelScope.launch { repo.savePosition(lang, s.theme, n) }
    }

    fun prev() {
        val s = _state.value as? LanguageUiState.Ready ?: return
        val count = visible(s).size
        if (count == 0) return
        val n = (s.index - 1).coerceIn(0, count - 1)
        if (n == s.index) return
        _state.value = s.copy(index = n, notice = null)
        viewModelScope.launch { repo.savePosition(lang, s.theme, n) }
    }

    /** Open a lesson at an exact phrase, used by search and Hard deep links. */
    fun jumpTo(theme: Int, phraseId: String?) {
        val s = _state.value as? LanguageUiState.Ready ?: return
        val list = s.phrases.filter { it.theme == theme }
        if (list.isEmpty()) {
            _state.value = s.copy(notice = "That lesson is not in this language.")
            return
        }
        val found = phraseId?.let { list.indexOfFirst { p -> p.id == it } }
        if (phraseId != null && (found == null || found < 0)) {
            _state.value = s.copy(notice = "That phrase is not in this version.")
            return
        }
        val n = found?.coerceIn(0, list.size - 1) ?: s.index.coerceIn(0, list.size - 1)
        _state.value = s.copy(theme = theme, index = n, notice = null)
        viewModelScope.launch {
            repo.markVisited(lang, theme)
            repo.savePosition(lang, theme, n)
        }
    }

    fun toggleStar(id: String) {
        viewModelScope.launch {
            repo.toggleStar(lang, id)
            val updated = repo.starred(lang).first()
            // Re-read current state after the suspend — never clobber a concurrent change.
            val current = _state.value as? LanguageUiState.Ready ?: return@launch
            _state.value = current.copy(starred = updated)
        }
    }

    fun acknowledgeSound() {
        viewModelScope.launch {
            repo.setSoundAcked(lang)
            val current = _state.value as? LanguageUiState.Ready ?: return@launch
            _state.value = current.copy(soundAcked = true)
        }
    }
}
