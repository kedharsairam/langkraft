package com.kedharsairam.langkraft.presentation.screens

import compose.icons.TablerIcons
import compose.icons.tablericons.Star as TablerStar

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kedharsairam.langkraft.presentation.components.*
import com.kedharsairam.langkraft.presentation.components.ReloadOnResume
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import com.kedharsairam.langkraft.presentation.viewmodels.HardUiState
import com.kedharsairam.langkraft.presentation.viewmodels.HardViewModel

/**
 * Hard tab root. Self-contained: tapping a card opens a detail that steps only through the
 * starred pile — it never navigates into the language or loads its content.
 */
@Composable
fun HardScreen(onBack: () -> Unit, vm: HardViewModel = viewModel()) {
    val C = LocalPalette.current
    val state by vm.state.collectAsStateWithLifecycle()
    val hardReduceMotion = rememberReduceMotionAsState()
    val hardHaptics = rememberKraftHaptics()
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    ReloadOnResume { vm.refresh() }

    BackHandler { if (selected != null) selected = null else onBack() }

    val ready = state as? HardUiState.Ready
    val size = ready?.phrases?.size ?: 0
    val pos = if (size > 0) selected?.coerceIn(0, size - 1) else null
    val entry = if (pos != null) ready?.phrases?.getOrNull(pos) else null
    val title = if (entry != null) "Hard (${entry.langName})" else "Hard"

    Column(Modifier.fillMaxSize().background(C.Ground).padding(horizontal = Spacing.Screen)) {
        KTopBar(
            title,
            onBack = { if (selected != null) selected = null else onBack() },
            actions = if (entry != null) {
                {
                    StarToggle(isStarred = true, onClick = {
                        vm.remove(entry.lang, entry.phrase.id)
                        selected = null
                    })
                }
            } else null
        )
        Spacer(Modifier.height(Spacing.S))

        when (val s = state) {
            HardUiState.Loading -> Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = C.Accent)
                    Spacer(Modifier.height(Spacing.M))
                    Text("Loading hard phrases", style = LgBody, color = C.Muted)
                }
            }
            is HardUiState.Failed -> Text("Could not load hard pile.", style = LgBody, color = C.Muted)
            is HardUiState.Ready -> {
                if (entry != null) {
                    // Detail — cycles only the starred pile, clamped at both ends.
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).bottomBarReserve()) {
                        Spacer(Modifier.height(Spacing.S))
                        AnimatedContent(
                            targetState = (pos ?: 0),
                            transitionSpec = {
                                val forward = targetState >= initialState
                                enterStep(hardReduceMotion, forward) togetherWith exitStep(hardReduceMotion, forward)
                            },
                            label = "hardPhrase"
                        ) { p ->
                            val e = s.phrases[p]
                            SignalRow(
                                english = e.phrase.english,
                                romanization = e.phrase.romanization,
                                youSay = e.phrase.youSay,
                                tip = e.phrase.soundTip,
                                note = if (e.phrase.note.isNotBlank() &&
                                    !e.phrase.note.equals(e.phrase.anchor?.substringAfter(": "), true)) e.phrase.note else "",
                                meta = ""
                            )
                        }
                    }
                    KStepper(
                        position = (pos ?: 0) + 1,
                        total = s.phrases.size,
                        onPrev = { selected = com.kedharsairam.langkraft.domain.prevIndex((pos ?: 0), s.phrases.size) },
                        onNext = { selected = com.kedharsairam.langkraft.domain.nextIndex((pos ?: 0), s.phrases.size) }
                    )
                    Spacer(Modifier.height(LocalBottomBarReserve.current + Spacing.S))
                } else if (s.phrases.isEmpty()) {
                    // Calm, centered empty state — one headline and one clear next step.
                    Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(TablerIcons.TablerStar, contentDescription = null,
                            tint = C.Muted, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(Spacing.M))
                        Text("No hard phrases yet", style = LgTitle2, color = C.Ink)
                        Spacer(Modifier.height(Spacing.S))
                        Text("Star a phrase in any lesson to save it here for review.",
                            style = LgBody, color = C.Muted, textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = Spacing.Xl))
                    }
                } else {
                    Spacer(Modifier.height(Spacing.Xs))
                    Text("Your starred pile. Review when you want.", style = LgSubhead, color = C.Muted)
                    Spacer(Modifier.height(Spacing.M))
                    LazyColumn(Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(Spacing.S),
                        contentPadding = PaddingValues(bottom = LocalBottomBarReserve.current)) {
                        s.phrases.mapIndexed { idx, e -> idx to e }
                            .groupBy { it.second.lang }.forEach { (_, entries) ->
                                item(key = "hdr-$entries") {
                                    Text(entries.first().second.langName, style = LgTitle2, color = C.Ink)
                                    Spacer(Modifier.height(Spacing.Xs))
                                }
                                entries.forEach { (flatIndex, e) ->
                                    item(key = "h-${e.lang}-${e.phrase.id}") {
                                        HardPhraseCard(
                                            english = e.phrase.english,
                                            romanization = e.phrase.romanization,
                                            youSay = e.phrase.youSay,
                                            onOpen = { selected = flatIndex },
                                            onUnstar = { vm.remove(e.lang, e.phrase.id) }
                                        )
                                    }
                                }
                            }
                    }
                    Spacer(Modifier.height(Spacing.S))
                    KActionButton("Clear all hard phrases", { confirmClear = true })
                    Spacer(Modifier.height(LocalBottomBarReserve.current + Spacing.S))
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear all hard phrases?", style = LgTitle2, color = C.Ink) },
            text = { Text("This removes every starred phrase. This cannot be undone.",
                style = LgBody, color = C.Muted) },
            confirmButton = {
                TextButton(onClick = { hardHaptics.firm(); vm.clearAll(); confirmClear = false; selected = null }) {
                    Text("Clear all", color = C.Destructive)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HardPhraseCard(
    english: String, romanization: String, youSay: String,
    onOpen: () -> Unit, onUnstar: () -> Unit
) {
    val C = LocalPalette.current
    Column(Modifier.fillMaxWidth().kraftPanel().padding(Spacing.S)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).kraftClick(onOpen)) {
                Text(english, style = LgCallout, color = C.Ink)
                Spacer(Modifier.height(Spacing.Xs))
                Text(romanization, style = LgTitle3, color = C.Ink)
                Text(youSay.replace("-", "-\u200B"), style = LgYouSayCompact, color = C.Accent)
            }
            Spacer(Modifier.width(Spacing.Xs))
            StarToggle(isStarred = true, onClick = onUnstar)
        }
    }
}
