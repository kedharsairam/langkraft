package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kedharsairam.langkraft.R
import com.kedharsairam.langkraft.presentation.components.BrandMark
import com.kedharsairam.langkraft.presentation.components.KSecondary
import com.kedharsairam.langkraft.presentation.components.ReloadOnResume
import com.kedharsairam.langkraft.presentation.components.SignalLanguageRow
import com.kedharsairam.langkraft.presentation.components.kraftClick
import com.kedharsairam.langkraft.presentation.components.kraftPanel
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.viewmodels.HomeUiState
import com.kedharsairam.langkraft.presentation.viewmodels.HomeViewModel
import compose.icons.TablerIcons
import compose.icons.tablericons.Briefcase
import compose.icons.tablericons.ChevronRight

/** Home is the face of the app: hero, emergency access, continue, then a language grid. */
@Composable
fun HomeScreen(
    onLang: (String) -> Unit,
    onEmergency: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val C = LocalPalette.current
    val state by vm.state.collectAsStateWithLifecycle()
    ReloadOnResume { vm.refresh() }

    Column(Modifier.fillMaxSize().background(C.Ground)) {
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
                Text("Could not load languages.", style = LgBody, color = C.Ink,
                    modifier = Modifier.padding(horizontal = Spacing.Screen))
                Spacer(Modifier.height(Spacing.S))
                Box(Modifier.padding(horizontal = Spacing.Screen)) { KSecondary("Retry", { vm.load() }) }
            }
            is HomeUiState.Ready -> {
                val committed = s.languages.filter { it.status == "committed" }.sortedBy { it.name }
                val bench = s.languages.filter { it.status != "committed" }.sortedBy { it.name }
                LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                    item(key = "hero") {
                        Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen),
                            verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(64.dp), Alignment.Center) { BrandMark(56.dp) }
                            Spacer(Modifier.width(Spacing.S))
                            Text(buildAnnotatedString {
                                withStyle(SpanStyle(color = C.Ink)) { append("Lang") }
                                withStyle(SpanStyle(color = C.Accent)) { append("Kraft") }
                            }, style = LgLargeTitle, maxLines = 1)
                        }
                        Spacer(Modifier.height(Spacing.M))
                    }
                    item(key = "emergency") {
                        Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen)
                            .heightIn(min = 88.dp).kraftPanel().kraftClick(onEmergency)
                            .padding(Spacing.S), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(48.dp).background(C.Accent, RoundedCornerShape(Spacing.Radius)),
                                Alignment.Center) {
                                Icon(TablerIcons.Briefcase, contentDescription = null,
                                    tint = C.Ground, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(Spacing.S))
                            Column(Modifier.weight(1f)) {
                                Text("Emergency phrases", style = LgHeadline, color = C.Ink)
                                Text("11 lines for a crisis", style = LgFootnote, color = C.Muted)
                            }
                            Icon(TablerIcons.ChevronRight, contentDescription = null,
                                tint = C.Muted, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.height(Spacing.M))
                    }
                    if (s.lastLang != null) {
                        val last = s.lastLang!!
                        item(key = "continue") {
                            Text("Continue where you left off", style = LgFootnote,
                                color = C.Accent, modifier = Modifier.padding(horizontal = Spacing.Screen))
                            Spacer(Modifier.height(Spacing.Xs))
                            Box(Modifier.padding(horizontal = Spacing.Screen)) {
                                SignalLanguageRow(last.name,
                                    "${s.visitedCounts[last.code] ?: 0}/35 lessons opened",
                                    showDivider = false) { onLang(last.code) }
                            }
                            Spacer(Modifier.height(Spacing.M))
                        }
                    }
                    item(key = "ready-head") {
                        Text("Languages", style = LgTitle2, color = C.Accent,
                            modifier = Modifier.padding(horizontal = Spacing.Screen)
                                .semantics { heading() })
                        Spacer(Modifier.height(Spacing.Xs))
                    }
                    committed.chunked(2).forEachIndexed { row, pair ->
                        item(key = "ready-row-$row") {
                            Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                                pair.forEach { info ->
                                    Box(Modifier.weight(1f)) {
                                        LanguageTile(info.name, info.code) { onLang(info.code) }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(Spacing.S))
                        }
                    }
                    item(key = "bench-head") {
                        Spacer(Modifier.height(Spacing.M))
                        Text("More languages", style = LgTitle2, color = C.Accent,
                            modifier = Modifier.padding(horizontal = Spacing.Screen)
                                .semantics { heading() })
                        Spacer(Modifier.height(Spacing.Xs))
                    }
                    bench.chunked(2).forEachIndexed { row, pair ->
                        item(key = "bench-row-$row") {
                            Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                                pair.forEach { info ->
                                    Box(Modifier.weight(1f)) {
                                        LanguageTile(info.name, info.code) { onLang(info.code) }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(Spacing.S))
                        }
                    }
                    item { Spacer(Modifier.height(Spacing.Xl)) }
                }
            }
        }
    }
}

@Composable
private fun LanguageTile(name: String, code: String, onClick: () -> Unit) {
    val flag = when (code) {
        "ara" -> R.drawable.flag_ara; "cmn" -> R.drawable.flag_cmn
        "deu" -> R.drawable.flag_deu; "fas" -> R.drawable.flag_fas
        "fra" -> R.drawable.flag_fra; "hin" -> R.drawable.flag_hin
        "ind" -> R.drawable.flag_ind; "ita" -> R.drawable.flag_ita
        "jpn" -> R.drawable.flag_jpn; "kor" -> R.drawable.flag_kor
        "por" -> R.drawable.flag_por; "rus" -> R.drawable.flag_rus
        "spa" -> R.drawable.flag_spa; "srp" -> R.drawable.flag_srp
        "swh" -> R.drawable.flag_swh; "tam" -> R.drawable.flag_tam
        "tha" -> R.drawable.flag_tha; "tur" -> R.drawable.flag_tur
        "vie" -> R.drawable.flag_vie; else -> R.drawable.flag_hin
    }
    Box(Modifier.fillMaxWidth().aspectRatio(3f / 2f).clip(androidx.compose.foundation.shape.RoundedCornerShape(Spacing.Radius))
        .kraftClick(onClick)) {
        Image(painterResource(flag), contentDescription = null,
            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color.Transparent, Color(0xE60A1220)))))
        Text(name, style = LgCallout, color = Color.White,
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(horizontal = Spacing.Xs, vertical = Spacing.S),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1)
    }
}
