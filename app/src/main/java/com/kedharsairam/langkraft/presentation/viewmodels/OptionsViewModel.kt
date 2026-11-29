package com.kedharsairam.langkraft.presentation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kedharsairam.langkraft.data.UserStateRepository
import com.kedharsairam.langkraft.data.ImportResult
import com.kedharsairam.langkraft.data.UpdateRepository
import com.kedharsairam.langkraft.data.AppUpdateInfo
import com.kedharsairam.langkraft.data.UpdateCheckResult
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
    val noUpdate: Boolean = false,
    val noAsset: Boolean = false,
    val failure: UpdateCheckResult.Failure.Kind? = null
)

/** Live on-device data plus an opt-in GitHub update check. No invented numbers. */
class OptionsViewModel(app: Application) : AndroidViewModel(app) {
    private val application = app
    private val repo = UserStateRepository(app)
    private val updateRepo = UpdateRepository(repo)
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

    suspend fun exportJson(): String = repo.exportBackup()

    suspend fun importJson(json: String, merge: Boolean): ImportResult =
        repo.importBackup(json, merge)

    /** Clear the update dialog without touching the on-device counts. */
    fun dismissUpdate() {
        _state.value = _state.value.copy(update = null)
    }

    fun checkForUpdates() {
        _state.value = _state.value.copy(checking = true, update = null,
            noUpdate = false, noAsset = false, failure = null)
        viewModelScope.launch {
            _state.value = when (val result = updateRepo.latestRelease()) {
                is UpdateCheckResult.Available -> _state.value.copy(checking = false, update = result.info)
                UpdateCheckResult.NoUpdate -> _state.value.copy(checking = false, noUpdate = true)
                UpdateCheckResult.NoAsset -> _state.value.copy(checking = false, noAsset = true)
                is UpdateCheckResult.Failure -> _state.value.copy(checking = false, failure = result.kind)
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
