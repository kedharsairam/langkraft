package com.kedharsairam.langkraft.presentation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kedharsairam.langkraft.LangKraftApp
import com.kedharsairam.langkraft.domain.DomainResult
import com.kedharsairam.langkraft.domain.EmergencyLine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EmergencyUiState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    val languageName: String = "",
    val lines: List<EmergencyLine> = emptyList(),
)

/** Eleven precomputed crisis lines for one language. No picker lives here. */
class EmergencyViewModel(app: Application) : AndroidViewModel(app) {
    private val store = (app as LangKraftApp).content
    private val _state = MutableStateFlow(EmergencyUiState())
    val state: StateFlow<EmergencyUiState> = _state.asStateFlow()

    fun load(code: String) {
        viewModelScope.launch {
            _state.value = EmergencyUiState(loading = true)
            val card = store.emergency()
            val catalog = store.catalog()
            if (card is DomainResult.Success && catalog is DomainResult.Success) {
                val known = catalog.data.any { it.code == code }
                val lines = card.data.languages[code].orEmpty()
                _state.value = if (known && lines.isNotEmpty()) {
                    EmergencyUiState(
                        loading = false,
                        languageName = catalog.data.first { it.code == code }.name,
                        lines = lines,
                    )
                } else {
                    EmergencyUiState(loading = false, failed = true)
                }
            } else {
                _state.value = EmergencyUiState(loading = false, failed = true)
            }
        }
    }
}
