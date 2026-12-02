package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kedharsairam.langkraft.presentation.components.KTopBar
import com.kedharsairam.langkraft.presentation.components.SignalRow
import com.kedharsairam.langkraft.presentation.components.kraftPanel
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.viewmodels.EmergencyViewModel

/** Eleven fixed crisis lines for one language, chosen on the picker screen. */
@Composable
fun EmergencyScreen(
    code: String,
    onBack: () -> Unit,
    vm: EmergencyViewModel = viewModel()
) {
    val C = LocalPalette.current
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(code) { vm.load(code) }

    Column(Modifier.fillMaxSize().background(C.Ground)) {
        KTopBar("Emergency", onBack)
        when {
            state.loading -> Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                CircularProgressIndicator(color = C.Accent)
            }
            state.failed -> Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                Text("Could not load the emergency card.", style = LgBody, color = C.Muted)
            }
            else -> {
                Text("${state.languageName} · 11 lines for a crisis",
                    style = LgFootnote, color = C.Muted,
                    modifier = Modifier.padding(horizontal = Spacing.Screen, vertical = Spacing.S))
                LazyColumn(Modifier.weight(1f).fillMaxWidth()
                    .padding(horizontal = Spacing.Screen),
                        contentPadding = PaddingValues(bottom = LocalBottomBarReserve.current)) {
                    itemsIndexed(state.lines) { i, line ->
                        Box(Modifier.fillMaxWidth().kraftPanel().padding(Spacing.S)) {
                            SignalRow(
                                english = line.english,
                                romanization = line.romanization,
                                youSay = line.youSay,
                                tip = line.soundTip,
                                note = line.note,
                                meta = "",
                            )
                        }
                        if (i < state.lines.lastIndex) Spacer(Modifier.height(Spacing.S))
                    }
                    item { Spacer(Modifier.height(Spacing.Xl)) }
                }
            }
        }
    }
}
