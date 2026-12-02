package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kedharsairam.langkraft.presentation.components.KTopBar
import com.kedharsairam.langkraft.presentation.components.PlainSectionHeader
import com.kedharsairam.langkraft.presentation.components.SignalLanguageRow
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.viewmodels.NumbersPickerUiState
import com.kedharsairam.langkraft.presentation.viewmodels.NumbersPickerViewModel

/** Step 1 of Emergency: choose the language, the same way Numbers does it. */
@Composable
fun EmergencyLanguagesScreen(
    onBack: () -> Unit,
    onLanguage: (String) -> Unit,
    vm: NumbersPickerViewModel = viewModel()
) {
    val C = LocalPalette.current
    val state by vm.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(C.Ground).padding(horizontal = Spacing.Screen)) {
        KTopBar("Emergency", onBack = onBack)
        Spacer(Modifier.height(Spacing.S))

        when (val s = state) {
            NumbersPickerUiState.Loading -> Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                CircularProgressIndicator(color = C.Accent)
            }
            NumbersPickerUiState.Failed -> Text("Languages could not be loaded.",
                style = LgBody, color = C.Muted)
            is NumbersPickerUiState.Ready -> {
                val committed = s.languages.filter { it.status == "committed" }
                val bench = s.languages.filter { it.status != "committed" }
                if (s.languages.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                        Text("No languages available.", style = LgBody, color = C.Muted)
                    }
                } else {
                    Text("Choose a language for the emergency card.", style = LgSubhead, color = C.Muted)
                    Spacer(Modifier.height(Spacing.M))
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = LocalBottomBarReserve.current)) {
                        item { PlainSectionHeader("Ready", committed.size) }
                        itemsIndexed(committed, key = { _, info -> info.code }) { i, info ->
                            SignalLanguageRow(info.name, showDivider = i < committed.lastIndex) {
                                onLanguage(info.code)
                            }
                        }
                        item {
                            Spacer(Modifier.height(Spacing.M))
                            PlainSectionHeader("More languages", bench.size)
                        }
                        itemsIndexed(bench, key = { _, info -> info.code }) { i, info ->
                            SignalLanguageRow(info.name, showDivider = i < bench.lastIndex) {
                                onLanguage(info.code)
                            }
                        }
                    }
                }
            }
        }
    }
}
