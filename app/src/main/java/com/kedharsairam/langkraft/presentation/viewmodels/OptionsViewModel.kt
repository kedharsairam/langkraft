package com.kedharsairam.langkraft.presentation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kedharsairam.langkraft.data.UserStateRepository
import com.kedharsairam.langkraft.data.UpdateRepository
import com.kedharsairam.langkraft.data.AppUpdateInfo
import com.kedharsairam.langkraft.domain.DomainResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class OptionsUiState(
    val starredCount: Int = 0,
    val ackedCount: Int = 0,
    val checking: Boolean = false,
    val update: AppUpdateInfo? = null,
    val upToDate: Boolean = false,
    val updateFailed: Boolean = false
)

/** Live on-device data plus an opt-in GitHub update check. No invented numbers. */
class OptionsViewModel(app: Application) : AndroidViewModel(app) {
    private val application = app
    private val repo = UserStateRepository(app)
    private val updateRepo = UpdateRepository()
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
            _state.value = _state.value.copy(starredCount = starred, ackedCount = acked)
        }
    }

    /** Clear the update dialog without touching the on-device counts. */
    fun dismissUpdate() {
        _state.value = _state.value.copy(update = null)
    }

    fun checkForUpdates() {
        _state.value = _state.value.copy(checking = true, updateFailed = false, upToDate = false)
        viewModelScope.launch {
            val result = updateRepo.latestRelease()
            result.onSuccess { info ->
                _state.value = _state.value.copy(checking = false,
                    update = info, upToDate = info == null)
            }.onFailure {
                _state.value = _state.value.copy(checking = false, updateFailed = true)
            }
        }
    }

    fun resetSoundChecks() {
        viewModelScope.launch {
            repo.resetSoundChecks()
            refresh()
        }
    }
}
