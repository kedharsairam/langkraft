package com.kedharsairam.langkraft.presentation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kedharsairam.langkraft.data.UserStateRepository
import com.kedharsairam.langkraft.domain.DomainResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class OptionsUiState(
    val starredCount: Int = 0,
    val ackedCount: Int = 0
)

/** Live, on-device data for the Options screen. No network, no invented numbers. */
class OptionsViewModel(app: Application) : AndroidViewModel(app) {
    private val application = app
    private val repo = UserStateRepository(app)
    private val _state = MutableStateFlow(OptionsUiState())
    val state: StateFlow<OptionsUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            val catalog = (application as com.kedharsairam.langkraft.LangKraftApp).content.catalog()
            val codes = when (catalog) {
                is DomainResult.Success -> catalog.data.map { it.code }
                else -> emptyList()
            }
            val starred = repo.starredMap(codes).first().values.sumOf { it.size }
            val acked = repo.acknowledgedCount().first()
            _state.value = OptionsUiState(starred, acked)
        }
    }

    fun resetSoundChecks() {
        viewModelScope.launch {
            repo.resetSoundChecks()
            refresh()
        }
    }
}
