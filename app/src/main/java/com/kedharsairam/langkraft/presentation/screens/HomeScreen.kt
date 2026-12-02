package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kedharsairam.langkraft.R
import com.kedharsairam.langkraft.domain.LanguageInfo
import com.kedharsairam.langkraft.domain.SITUATIONS
import com.kedharsairam.langkraft.domain.chunkRows
import com.kedharsairam.langkraft.presentation.components.BrandMark
import com.kedharsairam.langkraft.presentation.components.KSecondary
import com.kedharsairam.langkraft.presentation.components.PlainSectionHeader
import com.kedharsairam.langkraft.presentation.components.ReloadOnResume
import com.kedharsairam.langkraft.presentation.components.RowDivider
import com.kedharsairam.langkraft.presentation.components.kraftClick
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.viewmodels.HomeUiState
import com.kedharsairam.langkraft.presentation.viewmodels.HomeViewModel
import compose.icons.TablerIcons
import compose.icons.tablericons.Briefcase
import compose.icons.tablericons.ChevronRight

/** Home: a compact hero, one emergency action, then a scannable list of languages. */
@Composable
fun HomeScreen(
    onLang: (String, Int?, String?) -> Unit,
    onSituation: (String, Int, String) -> Unit,
    onEmergency: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val C = LocalPalette.current
    val fontScale = LocalDensity.current.fontScale
    val columns = when {
        LocalConfiguration.current.screenWidthDp >= 600 -> 3
        fontScale >= 1.5f -> 1
        else -> 2
    }
    val state by vm.state.collectAsStateWithLifecycle()
    ReloadOnResume { vm.refresh() }

    Column(Modifier.fillMaxSize().background(C.Ground)) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("homeList"),
            contentPadding = PaddingValues(bottom = LocalBottomBarReserve.current)) {
            item(key = "hero") {
                Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen,
                    vertical = Spacing.S), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(56.dp), Alignment.Center) { BrandMark(48.dp) }
                    Spacer(Modifier.width(Spacing.S))
                    Text(buildAnnotatedString {
                        withStyle(SpanStyle(color = C.Ink)) { append("Lang") }
                        withStyle(SpanStyle(color = C.Accent)) { append("Kraft") }
                    }, style = LgLargeTitle, maxLines = 1)
                }
            }
            item(key = "emergency") {
                Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen)
                    .heightIn(min = 72.dp).kraftClick(onEmergency)
                    .background(C.Surface, RoundedCornerShape(Spacing.Radius))
                    .padding(Spacing.S), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(C.Accent, RoundedCornerShape(Spacing.Radius)),
                        Alignment.Center) {
                        Icon(TablerIcons.Briefcase, contentDescription = null,
                            tint = C.Ground, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(Spacing.S))
                    Column(Modifier.weight(1f)) {
                        Text("Emergency phrases", style = LgHeadline, color = C.Ink)
                        Text("11 lines for a crisis", style = LgFootnote, color = C.Muted)
                    }
                    Icon(TablerIcons.ChevronRight, contentDescription = null,
                        tint = C.Muted, modifier = Modifier.size(20.dp))
                }
            }
            when (val s = state) {

                HomeUiState.Loading -> item(key = "loading") {
                    Box(Modifier.fillMaxWidth().padding(Spacing.Xl), Alignment.Center) {
                        CircularProgressIndicator(color = C.Accent)
                    }
                }
                is HomeUiState.Failed -> item(key = "failed") {
                    Column(Modifier.fillMaxWidth().padding(Spacing.Screen)) {
                        Text("Could not load languages.", style = LgBody, color = C.Ink)
                        Spacer(Modifier.height(Spacing.S))
                        KSecondary("Retry", { vm.load() })
                    }
                }
                is HomeUiState.Ready -> {
                    val target = s.lastLang?.code ?: s.languages.firstOrNull()?.code
                    if (target != null) item(key = "situations") {
                        Spacer(Modifier.height(Spacing.M))
                        LazyRow(Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = Spacing.Screen),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                            items(SITUATIONS.size) { i ->
                                val situation = SITUATIONS[i]
                                Box(Modifier.heightIn(min = Spacing.MinTap)
                                    .background(C.Surface, RoundedCornerShape(Spacing.Radius))
                                    .kraftClick { onSituation(target, situation.lessonIds.first(), situation.name) }
                                    .padding(horizontal = Spacing.M), Alignment.Center) {
                                    Text(situation.name, style = LgFootnote, color = C.Accent, maxLines = 1)
                                }
                            }
                        }
                        Spacer(Modifier.height(Spacing.S))
                    }
                    val last = s.lastLang
                    if (last != null) {
                        item(key = "continue-head") {
                            Spacer(Modifier.height(Spacing.M))
                            Box(Modifier.padding(horizontal = Spacing.Screen)) { PlainSectionHeader("Continue", 1) }
                        }
                        item(key = "continue-row") {
                            val pos = s.lastPosition
                            val meta = if (pos != null)
                                "Phrase ${pos.second + 1} · ${s.visitedCounts[last.code] ?: 0}/35 lessons opened"
                            else "${s.visitedCounts[last.code] ?: 0}/35 lessons opened"
                            LanguageListRow(last, meta,
                                last.code in s.languages.map { it.code }) { onLang(last.code, pos?.first, null) }
                        }
                    }
                    if (s.recent.isNotEmpty()) {
                        item(key = "recent-head") {
                            Spacer(Modifier.height(Spacing.M))
                            Box(Modifier.padding(horizontal = Spacing.Screen)) { PlainSectionHeader("Recently used", s.recent.size) }
                        }
                        itemsIndexed(s.recent, key = { _, info -> "recent-${info.code}" }) { i, info ->
                            LanguageListRow(info, "", true,
                                i < s.recent.lastIndex) { onLang(info.code, null, null) }
                        }
                    }
                    item(key = "all-head") {
                        Spacer(Modifier.height(Spacing.M))
                        Box(Modifier.padding(horizontal = Spacing.Screen)) { PlainSectionHeader("Languages", s.languages.size) }
                    }
                    val committed = s.languages.filter { it.status == "committed" }.sortedBy { it.name }
                    val bench = s.languages.filter { it.status != "committed" }.sortedBy { it.name }
                    itemsIndexed(chunkRows(committed, columns), key = { i, _ -> "ready-row-$i" }) { i, row ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                            row.forEach { info ->
                                LanguageTile(info, true) { onLang(info.code, null, null) }
                            }
                        }
                        if (i < chunkRows(committed, columns).lastIndex) Spacer(Modifier.height(Spacing.S))
                    }
                    if (bench.isNotEmpty()) {
                        item(key = "bench-head") {
                            Spacer(Modifier.height(Spacing.M))
                            Box(Modifier.padding(horizontal = Spacing.Screen)) { PlainSectionHeader("More languages", bench.size) }
                        }
                        itemsIndexed(chunkRows(bench, columns), key = { i, _ -> "bench-row-$i" }) { i, row ->
                            Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                                row.forEach { info ->
                                    LanguageTile(info, false) { onLang(info.code, null, null) }
                                }
                            }
                            if (i < chunkRows(bench, columns).lastIndex) Spacer(Modifier.height(Spacing.S))
                        }
                    }
                    item { Spacer(Modifier.height(Spacing.S)) }
                }
            }
        }
    }
}

@Composable
private fun RowScope.LanguageTile(info: LanguageInfo, ready: Boolean, onClick: () -> Unit) {
    val C = LocalPalette.current
    Row(Modifier.weight(1f).heightIn(min = 64.dp)
        .background(if (ready) C.Surface else Color.Transparent, RoundedCornerShape(Spacing.Radius))
        .border(BorderStroke(Spacing.Border, if (ready) C.Border else C.Muted.copy(alpha = 0.55f)),
            RoundedCornerShape(Spacing.Radius))
        .kraftClick(onClick)
        .padding(Spacing.S), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(flagFor(info.code)), contentDescription = null,
            modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop)
        Spacer(Modifier.width(Spacing.S))
        Text(info.name, style = LgFootnote,
            color = if (ready) C.Ink else C.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun LanguageListRow(
    info: LanguageInfo,
    meta: String,
    ready: Boolean,
    showDivider: Boolean = true,
    onClick: () -> Unit,
) {
    val C = LocalPalette.current
    Column {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.Screen, vertical = Spacing.S), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(flagFor(info.code)), contentDescription = null,
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop)
            Spacer(Modifier.width(Spacing.S))
            Column(Modifier.weight(1f)) {
                Text(info.name, style = LgCallout, color = C.Ink, maxLines = 1)
                if (meta.isNotBlank()) {
                    Text(meta, style = LgFootnote, color = if (ready) C.Muted else C.Accent, maxLines = 1)
                }
            }
            Icon(TablerIcons.ChevronRight, contentDescription = null,
                tint = C.Muted, modifier = Modifier.size(20.dp))
        }
        if (showDivider) RowDivider()
    }
}

private fun flagFor(code: String): Int = when (code) {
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
