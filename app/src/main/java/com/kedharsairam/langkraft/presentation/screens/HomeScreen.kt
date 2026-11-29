package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kedharsairam.langkraft.presentation.components.*
import com.kedharsairam.langkraft.presentation.components.ReloadOnResume
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import com.kedharsairam.langkraft.presentation.viewmodels.HomeUiState
import com.kedharsairam.langkraft.presentation.viewmodels.HomeViewModel

/** Home is the Languages tab root: standard nav bar, large title, grouped phrase counts. */
@Composable
fun HomeScreen(
    onLang: (String) -> Unit,
    onAbout: () -> Unit,
    onEmergency: () -> Unit,
    showBrand: Boolean = true,
    vm: HomeViewModel = viewModel()
) {
    val C = LocalPalette.current
    val state by vm.state.collectAsStateWithLifecycle()
    ReloadOnResume { vm.refresh() }

    Column(Modifier.fillMaxSize().background(C.Ground).padding(horizontal = Spacing.Screen)) {
        // Navigation bar — brand mark leads to About; large title names this section.
        Row(Modifier.fillMaxWidth().heightIn(min = Spacing.MinTarget),
            verticalAlignment = Alignment.CenterVertically) {
            if (showBrand) {
                Box(Modifier.size(Spacing.MinTap).kraftClick(onAbout)
                    .semantics { contentDescription = "Options" }, Alignment.Center) {
                    BrandMark(36.dp)
                }
                Spacer(Modifier.width(Spacing.S))
            }
            Text("Languages",
                style = if (androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f) LgTitle1 else LgLargeTitle,
                color = C.Ink,
                modifier = Modifier.weight(1f).semantics { heading() }, maxLines = 1)
        }
        Spacer(Modifier.height(Spacing.Xs))
        Text("Works offline · No tracking",
            style = LgFootnote, color = C.Muted,
            modifier = Modifier.semantics { contentDescription = "Works fully offline with no tracking" })
        Spacer(Modifier.height(Spacing.S))

        when (val s = state) {
            HomeUiState.Loading -> Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = C.Accent)
                    Spacer(Modifier.height(Spacing.M))
                    Text("Loading languages", style = LgBody, color = C.Muted)
                }
            }
            is HomeUiState.Failed -> Column(Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center) {
                Text("Could not load languages.", style = LgBody, color = C.Ink)
                Spacer(Modifier.height(Spacing.S))
                KSecondary("Retry", { vm.load() })
            }
            is HomeUiState.Ready -> {
                val committed = s.languages.filter { it.status == "committed" }.sortedBy { it.name }
                val bench = s.languages.filter { it.status != "committed" }.sortedBy { it.name }
                if (s.languages.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                        Text("No languages available.", style = LgBody, color = C.Muted)
                    }
                } else LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                    item {
                        SignalLanguageRow("Emergency phrases", "11 quick lines",
                            showDivider = false, onClick = onEmergency)
                        Spacer(Modifier.height(Spacing.M))
                    }
                    if (s.lastLang != null) {
                        val last = s.lastLang!!
                        item { PlainSectionHeader("Continue where you left off", 1) }
                        item {
                            SignalLanguageRow(last.name,
                                "${s.visitedCounts[last.code] ?: 0}/35 lessons opened",
                                showDivider = false) { onLang(last.code) }
                            Spacer(Modifier.height(Spacing.M))
                        }
                    }
                    item { PlainSectionHeader("Ready", committed.size) }
                    itemsIndexed(committed, key = { _, info -> info.code }) { i, info ->
                        SignalLanguageRow(info.name, "${s.phraseCounts[info.code] ?: 0}",
                            showDivider = i < committed.lastIndex) { onLang(info.code) }
                    }
                    item { Spacer(Modifier.height(Spacing.M)); PlainSectionHeader("More languages", bench.size) }
                    itemsIndexed(bench, key = { _, info -> info.code }) { i, info ->
                        SignalLanguageRow(info.name, "${s.phraseCounts[info.code] ?: 0}",
                            showDivider = i < bench.lastIndex) { onLang(info.code) }
                    }
                }
            }
        }
    }
}
