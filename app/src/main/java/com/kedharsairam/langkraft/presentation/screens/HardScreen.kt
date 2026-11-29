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
    val hardReduceMotion = rememberReduceMotion()
    val hardHaptics = rememberKraftHaptics()
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    var reviewing by rememberSaveable { mutableStateOf(false) }
    var reviewQueue by rememberSaveable { mutableStateOf<List<String>>(emptyList()) } // phrase IDs
    var reviewPos by rememberSaveable { mutableStateOf(0) }
    ReloadOnResume { vm.refresh() }

    BackHandler {
        if (reviewing) { reviewing = false; selected = null }
        else if (selected != null) selected = null else onBack()
    }

    val ready = state as? HardUiState.Ready
    val size = ready?.phrases?.size ?: 0
    val pos = if (size > 0) selected?.coerceIn(0, size - 1) else null
    val entry = if (pos != null) ready?.phrases?.getOrNull(pos) else null
    val title = if (entry != null) "Hard (${entry.langName})" else "Hard"

    Column(Modifier.fillMaxSize().background(C.Ground).padding(horizontal = Spacing.Screen)) {
        KTopBar(
            title,
            onBack = {
                if (reviewing) { reviewing = false; selected = null }
                else if (selected != null) selected = null else onBack()
            },
            actions = if (entry != null) {
                {
                    StarToggle(isStarred = true, onClick = {
                        vm.remove(entry.lang, entry.phrase.id)
                        selected = null
                    })
                }
            } else if (!reviewing && (ready?.phrases?.isNotEmpty() == true)) {
                { Text("Review", style = LgFootnote, color = C.Accent,
                    modifier = Modifier.heightIn(min = Spacing.MinTap).kraftClick {
                        hardHaptics.tick()
                        reviewQueue = ready?.reviewQueue ?: emptyList()
                        reviewPos = 0
                        reviewing = reviewQueue.isNotEmpty()
                    }) }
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
                if (reviewing && reviewQueue.isNotEmpty()) {
                    // Read-and-repeat queue: no scores, no streaks. Tag how well you know it.
                    val key = reviewQueue[reviewPos.coerceIn(0, reviewQueue.lastIndex)]
                    val parts = key.split("|", limit = 2)
                    val phrase = s.phrases.firstOrNull { it.lang == parts[0] && it.phrase.id == parts[1] }
                    if (phrase != null) {
                        Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(com.kedharsairam.langkraft.domain.progressLabel(reviewPos + 1, reviewQueue.size),
                                style = LgFootnote, color = C.Accent)
                            Spacer(Modifier.height(Spacing.M))
                            Text(phrase.phrase.romanization, style = LgRomanization, color = C.Ink,
                                modifier = Modifier.padding(horizontal = Spacing.Screen))
                            Spacer(Modifier.height(Spacing.Xs))
                            Text(phrase.phrase.youSay.replace("-", "-\u200B"), style = LgYouSay, color = C.Accent,
                                modifier = Modifier.padding(horizontal = Spacing.Screen))
                            Spacer(Modifier.height(Spacing.Xl))
                            Text("How well do you know this?", style = LgSubhead, color = C.Muted)
                            Spacer(Modifier.height(Spacing.S))
                            Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                                listOf("Again", "Steady", "Easy").forEach { level ->
                                    Box(Modifier.weight(1f).heightIn(min = Spacing.MinTarget)
                                        .kraftPanel().kraftClick {
                                            hardHaptics.tick()
                                            vm.tagConfidence(phrase.lang, phrase.phrase.id, level)
                                            reviewPos = (reviewPos + 1) % reviewQueue.size
                                        }, Alignment.Center) {
                                        Text(level, style = LgHeadline, color = C.Accent)
                                    }
                                }
                            }
                            Spacer(Modifier.height(Spacing.M))
                            Text("Done", style = LgFootnote, color = C.Muted,
                                modifier = Modifier.heightIn(min = Spacing.MinTap)
                                    .kraftClick { reviewing = false })
                        }
                    }
                } else if (entry != null) {
                    // Detail — cycles only the starred pile, clamped at both ends.
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                        Spacer(Modifier.height(Spacing.S))
                        AnimatedContent(
                            targetState = pos!!,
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
                                meta = "${e.phrase.source} · ${e.phrase.checked}"
                            )
                        }
                    }
                    KStepper(
                        position = pos!! + 1,
                        total = s.phrases.size,
                        onPrev = { selected = com.kedharsairam.langkraft.domain.prevIndex(pos!!, s.phrases.size) },
                        onNext = { selected = com.kedharsairam.langkraft.domain.nextIndex(pos!!, s.phrases.size) }
                    )
                    Spacer(Modifier.height(Spacing.S))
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
                        verticalArrangement = Arrangement.spacedBy(Spacing.S)) {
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
                    Spacer(Modifier.height(Spacing.S))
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
    Column(Modifier.fillMaxWidth().kraftPanel().kraftClick(onOpen).padding(Spacing.S)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(english, style = LgCallout, color = C.Ink, modifier = Modifier.weight(1f))
            StarToggle(isStarred = true, onClick = onUnstar)
        }
        Spacer(Modifier.height(Spacing.Xs))
        Text(romanization, style = LgTitle3, color = C.Ink)
        Text(youSay.replace("-", "-\u200B"), style = LgYouSayCompact, color = C.Accent)
    }
}
