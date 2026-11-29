package com.kedharsairam.langkraft.presentation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kedharsairam.langkraft.data.UserStateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class PreferencesUiState(
    val reduceMotion: Boolean = false,
    val followSystemMotion: Boolean = true,
    val haptics: Boolean = true
)

/** Accessibility preferences backed by DataStore, not read ad-hoc from Settings.Global. */
class PreferencesViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = UserStateRepository(app)
    private val _state = MutableStateFlow(PreferencesUiState())
    val state: StateFlow<PreferencesUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.value = PreferencesUiState(
                reduceMotion = repo.reduceMotion().first(),
                followSystemMotion = !repo.userHasMotionOverride(),
                haptics = repo.hapticsEnabled().first()
            )
        }
    }

    fun setReduceMotion(enabled: Boolean) {
        viewModelScope.launch { repo.setReduceMotion(enabled); refresh() }
    }

    fun followSystemMotion() {
        viewModelScope.launch { repo.setReduceMotion(null); refresh() }
    }

    fun setHaptics(enabled: Boolean) {
        viewModelScope.launch { repo.setHaptics(enabled); refresh() }
    }
}
