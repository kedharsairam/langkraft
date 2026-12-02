package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kedharsairam.langkraft.presentation.components.*
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import com.kedharsairam.langkraft.domain.NumberEntry
import com.kedharsairam.langkraft.presentation.viewmodels.NumbersUiState
import com.kedharsairam.langkraft.presentation.viewmodels.NumbersViewModel

// One consistent rhythm for every language. Rows self-size: word/you-say/note keep these gaps,
// but a long Thai note wraps to three lines and a Turkish row (no note) stays short.
private val LaneGutter = 16.dp           // fixed distance from the end of the number to the word
private val RowInsetY = 12.dp            // breathing room above/below the row's content
private val WordToSound = 4.dp           // tight: the sound belongs to the word
private val SoundToNote = 8.dp           // looser: the note is a separate, tertiary line
private val MinRowHeight = 72.dp         // a comfortable floor; content can grow past it

/** Numbers reference for one language: a self-sizing ledger grouped by magnitude. */
@Composable
fun NumbersScreen(code: String, onBack: () -> Unit, vm: NumbersViewModel = viewModel()) {
    val C = LocalPalette.current
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(code) { vm.load(code) }

    Column(Modifier.fillMaxSize().background(C.Ground).padding(horizontal = Spacing.Screen)) {
        KTopBar("Numbers · ${languageName(code)}", onBack = onBack)
        Spacer(Modifier.height(Spacing.S))
        when (val s = state) {
            NumbersUiState.Loading -> Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = C.Accent)
                    Spacer(Modifier.height(Spacing.M))
                    Text("Loading numbers", style = LgBody, color = C.Muted)
                }
            }
            is NumbersUiState.Failed -> Text("Numbers could not be loaded.", style = LgBody, color = C.Muted)
            is NumbersUiState.Ready -> {
                val groups = listOf(
                    "0–9" to s.entries.filter { it.value.toIntOrNull() in 0..9 },
                    "10–99" to s.entries.filter { it.value.toIntOrNull() in 10..99 },
                    "100 and up" to s.entries.filter { (it.value.toIntOrNull() ?: -1) >= 100 }
                )
                if (s.entries.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                        Text("No numbers available.", style = LgBody, color = C.Muted)
                    }
                } else {
                LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = LocalBottomBarReserve.current)) {
                    groups.forEachIndexed { index, (title, entries) ->
                        if (entries.isNotEmpty()) {
                            item(key = "gap-$title") {
                                Spacer(Modifier.height(if (index == 0) Spacing.Xs else Spacing.L))
                            }
                            item(key = "h-$title") { PlainSectionHeader(title, entries.size) }
                            itemsIndexed(entries, key = { _, e -> "n-${e.value}" }) { i, entry ->
                        NumberRow(entry, showDivider = i < entries.lastIndex)
                    }
                        }
                    }
                    item { Spacer(Modifier.height(Spacing.Xl)) }
                }
                }
            }
        }
    }
}

/** Numeral on the left; word / you-say / note stacked. Height grows only when content needs it. */
@Composable
private fun NumberRow(entry: NumberEntry, showDivider: Boolean = true) {
    val C = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = MinRowHeight).padding(vertical = RowInsetY)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.Top
    ) {
        // Natural-width numeral + a fixed gutter: every number ends where its width dictates
        // and the word always starts the same distance later — no clipping of 7-digit values.
        Text(entry.value, style = LgTitle2, color = C.Accent, maxLines = 1)
        Spacer(Modifier.width(LaneGutter))
        Column(Modifier.weight(1f)) {
            Text(entry.word, style = LgBody, color = C.Ink)
            Spacer(Modifier.height(WordToSound))
            Text(entry.youSay.replace("-", "-\u200B"), style = LgFootnote, color = C.Accent)
            if (entry.note.isNotBlank()) {
                Spacer(Modifier.height(SoundToNote))
                Text(entry.note, style = LgFootnote, color = C.Muted)
            }
        }
    }
    if (showDivider) RowDivider()
}
