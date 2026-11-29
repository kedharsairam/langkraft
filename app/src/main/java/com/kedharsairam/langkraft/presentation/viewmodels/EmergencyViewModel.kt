package com.kedharsairam.langkraft.presentation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kedharsairam.langkraft.LangKraftApp
import com.kedharsairam.langkraft.data.UserStateRepository
import com.kedharsairam.langkraft.domain.DomainResult
import com.kedharsairam.langkraft.domain.EmergencyCard
import com.kedharsairam.langkraft.domain.LanguageInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class EmergencyUiState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    val card: EmergencyCard? = null,
    val languages: List<LanguageInfo> = emptyList(),
    val selected: String = "spa",
)

/** The fixed card comes from one small bundled asset, so it opens without a corpus parse. */
class EmergencyViewModel(app: Application) : AndroidViewModel(app) {
    private val store = (app as LangKraftApp).content
    private val userRepo = UserStateRepository(app)
    private val _state = MutableStateFlow(EmergencyUiState())
    val state: StateFlow<EmergencyUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val card = store.emergency()
            val catalog = store.catalog()
            val last = userRepo.lastLang().first()
            if (card is DomainResult.Success && catalog is DomainResult.Success) {
                val codes = catalog.data.map { it.code }
                _state.value = EmergencyUiState(
                    loading = false,
                    card = card.data,
                    languages = catalog.data,
                    selected = if (last in codes) last!! else "spa",
                )
            } else {
                _state.value = EmergencyUiState(loading = false, failed = true)
            }
        }
    }

    fun select(code: String) { _state.value = _state.value.copy(selected = code) }
}
