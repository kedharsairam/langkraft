package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kedharsairam.langkraft.presentation.components.KTopBar
import com.kedharsairam.langkraft.presentation.components.SignalRow
import com.kedharsairam.langkraft.presentation.components.kraftClick
import com.kedharsairam.langkraft.presentation.components.kraftPanel
import com.kedharsairam.langkraft.presentation.components.rememberKraftHaptics
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.viewmodels.EmergencyViewModel

/** Eleven fixed lines for a crisis. No typing, no scoring, no network. */
@Composable
fun EmergencyScreen(onBack: () -> Unit, vm: EmergencyViewModel = viewModel()) {
    val C = LocalPalette.current
    val state by vm.state.collectAsStateWithLifecycle()
    val haptics = rememberKraftHaptics()

    Column(Modifier.fillMaxSize().background(C.Ground)) {
        KTopBar("Emergency", onBack)
        val s = state
        when {
            s.loading -> Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                CircularProgressIndicator(color = C.Accent)
            }
            s.failed -> Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                Text("Could not load the emergency card.", style = LgBody, color = C.Muted)
            }
            else -> {
                Text("Eleven lines for a crisis. Choose a language.",
                    style = LgFootnote, color = C.Muted,
                    modifier = Modifier.padding(horizontal = Spacing.Screen, vertical = Spacing.S))
                val lines = s.card?.languages?.get(s.selected).orEmpty()
                LazyRow(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.Xs)) {
                    itemsIndexed(s.languages) { _, info ->
                        val chosen = info.code == s.selected
                        Box(Modifier.heightIn(min = Spacing.MinTarget)
                            .background(if (chosen) C.Accent else C.SurfaceAlt,
                                androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                            .kraftClick { haptics.tick(); vm.select(info.code) }
                            .padding(horizontal = Spacing.S, vertical = Spacing.Xs),
                            Alignment.Center) {
                            Text(info.code.uppercase(), style = LgFootnote,
                                color = if (chosen) C.Ground else C.Ink)
                        }
                    }
                }
                Spacer(Modifier.height(Spacing.S))
                LazyColumn(Modifier.weight(1f).fillMaxWidth()
                    .padding(horizontal = Spacing.Screen)) {
                    itemsIndexed(lines) { i, line ->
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
                        if (i < lines.lastIndex) Spacer(Modifier.height(Spacing.S))
                    }
                    item { Spacer(Modifier.height(Spacing.Xl)) }
                }
            }
        }
    }
}
