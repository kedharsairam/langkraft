package com.kedharsairam.langkraft.presentation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kedharsairam.langkraft.domain.DomainResult
import com.kedharsairam.langkraft.domain.LanguageInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface NumbersPickerUiState {
    data object Loading : NumbersPickerUiState
    data class Ready(val languages: List<LanguageInfo>) : NumbersPickerUiState
    data object Failed : NumbersPickerUiState
}

/** Catalogue-backed language list for choosing which language's numbers to open. */
class NumbersPickerViewModel(app: Application) : AndroidViewModel(app) {
    private val application = app
    private val _state = MutableStateFlow<NumbersPickerUiState>(NumbersPickerUiState.Loading)
    val state: StateFlow<NumbersPickerUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val store = (application as com.kedharsairam.langkraft.LangKraftApp).content
            _state.value = when (val r = store.catalog()) {
                is DomainResult.Success -> NumbersPickerUiState.Ready(r.data.sortedBy { it.name })
                else -> NumbersPickerUiState.Failed
            }
        }
    }
}
