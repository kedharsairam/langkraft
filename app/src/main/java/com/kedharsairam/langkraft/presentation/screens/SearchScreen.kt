package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kedharsairam.langkraft.domain.Phrase
import com.kedharsairam.langkraft.domain.SITUATIONS
import com.kedharsairam.langkraft.presentation.components.*
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import com.kedharsairam.langkraft.presentation.viewmodels.SearchUiState
import com.kedharsairam.langkraft.presentation.viewmodels.SearchViewModel
import compose.icons.TablerIcons
import compose.icons.tablericons.Search as SearchGlyph
import compose.icons.tablericons.X as CloseIcon

/** Search tab root: one standard field, grouped results, one canonical phrase recipe. */
@Composable
fun SearchScreen(
    onOpenPhrase: (String, Int, String) -> Unit,
    onBack: (() -> Unit)? = null,
    vm: SearchViewModel = viewModel()
) {
    val C = LocalPalette.current
    val state by vm.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var langFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var situationFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var compare by rememberSaveable { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val languages by vm.languages.collectAsStateWithLifecycle()
    fun runSearch(q: String) = vm.search(q, langFilter, situationFilter, compare)
    // rememberSaveable keeps the text through process death but not the results. Restore them.
    LaunchedEffect(Unit) {
        if (query.isNotBlank() && vm.state.value is com.kedharsairam.langkraft.presentation.viewmodels.SearchUiState.Idle) {
            runSearch(query)
        }
    }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    val borderColor by animateColorAsState(
        targetValue = if (focused) C.Accent else C.Border,
        animationSpec = lgTween(LgMotion.FEEDBACK), label = "searchBorder"
    )
    val fieldFill by animateColorAsState(
        targetValue = if (focused) C.SurfaceAlt else C.Surface,
        animationSpec = lgTween(LgMotion.FEEDBACK), label = "searchFill"
    )

    Column(Modifier.fillMaxSize().background(C.Ground)) {
        Box(Modifier.padding(horizontal = Spacing.Screen)) { KTopBar("Search", onBack) }
        Spacer(Modifier.height(Spacing.S))

        // 56dp tall, a real 44pt target, with focus state and a keyboard "Search" action.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen)
                .heightIn(min = Spacing.MinTarget)
                .background(fieldFill, RoundedCornerShape(Spacing.Radius))
                .border(BorderStroke(Spacing.Border, borderColor), RoundedCornerShape(Spacing.Radius))
                .padding(horizontal = Spacing.S),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val C = LocalPalette.current
            Icon(TablerIcons.SearchGlyph, contentDescription = null,
                tint = if (focused) C.Accent else C.Muted,
                modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(Spacing.S))
            Box(Modifier.weight(1f)) {
                androidx.compose.foundation.text.BasicTextField(
                    value = query,
                    onValueChange = { query = it; runSearch(it) },
                    singleLine = true,
                    textStyle = LgBody.copy(color = C.Ink),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier.fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { focused = it.isFocused }
                        .semantics { contentDescription = "Search phrases" },
                    decorationBox = { inner ->
                        if (query.isEmpty()) Text("English, romanization, or you say",
                            style = LgBody, color = C.Muted, maxLines = 1)
                        inner()
                    })
            }
            if (query.isNotEmpty()) {
                Box(Modifier.size(Spacing.MinTap).kraftClick({
                    query = ""
                    langFilter = null
                    situationFilter = null
                    compare = false
                    vm.clear()
                    focusRequester.requestFocus()
                }), Alignment.Center) {
                    Icon(TablerIcons.CloseIcon, contentDescription = "Clear search",
                        tint = C.Muted, modifier = Modifier.size(20.dp))
                }
            }
        }
        Spacer(Modifier.height(Spacing.S))
        LazyRow(Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = Spacing.Screen),
            horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
            item {
                FilterChip("All languages", langFilter == null) {
                    langFilter = null; runSearch(query)
                }
            }
            items(languages.size) { i ->
                val (code, name) = languages[i]
                FilterChip(name, langFilter == code) {
                    langFilter = code; runSearch(query)
                }
            }
        }
        Spacer(Modifier.height(Spacing.S))
        LazyRow(Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = Spacing.Screen),
            horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
            item {
                FilterChip("All situations", situationFilter == null) {
                    situationFilter = null; runSearch(query)
                }
            }
            item { FilterChip("Compare languages", compare) {
                compare = !compare; runSearch(query)
            } }
            items(SITUATIONS.size) { i ->
                val name = SITUATIONS[i].name
                FilterChip(name, situationFilter == name) {
                    situationFilter = name; runSearch(query)
                }
            }
        }
        Spacer(Modifier.height(Spacing.M))

        // One results region — every state fills the same area, so loading centres correctly.
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (val s = state) {
                SearchUiState.Idle -> Text("Search across 19 languages.",
                    style = LgBody, color = C.Muted,
                    modifier = Modifier.padding(horizontal = Spacing.Screen))
                SearchUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator(color = C.Accent)
                }
                is SearchUiState.Failed -> Text("Search unavailable — local data could not be read.",
                    style = LgBody, color = C.Muted,
                    modifier = Modifier.padding(horizontal = Spacing.Screen))
                is SearchUiState.Ready -> {
                    if (s.results.isEmpty()) {
                        // NN/g: keep the query, explain clearly, offer a next step.
                        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No matches for “$query”.", style = LgTitle3, color = C.Ink,
                                textAlign = TextAlign.Center)
                            Spacer(Modifier.height(Spacing.S))
                            Text("Check the spelling, try fewer words, or browse by situation instead.",
                                style = LgBody, color = C.Muted)
                            Spacer(Modifier.height(Spacing.M))
                            KSecondary("Clear search", {
                                query = ""
                                langFilter = null
                                situationFilter = null
                                compare = false
                                vm.clear()
                            })
                        }
                    }
                    else LazyColumn(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(Spacing.S),
                        contentPadding = PaddingValues(bottom = LocalBottomBarReserve.current)
                    ) {
                        s.results.groupBy { it.lang }.forEach { (lang, list) ->
                            item(key = "h-$lang") {
                                Row(Modifier.fillMaxWidth().background(C.SurfaceAlt)
                                    .padding(horizontal = Spacing.Screen, vertical = Spacing.S),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text(languageName(lang), style = LgCallout, color = C.Ink)
                                }
                            }
                            itemsIndexed(list, key = { _, p -> p.id }) { _, p ->
                                ResultRow(p, p.id in s.starred,
                                    { onOpenPhrase(lang, p.theme, p.id) },
                                    { vm.toggleStar(lang, p.id) })
                            }
                        }
                        item {
                            Spacer(Modifier.height(Spacing.S))
                            Text("${s.total} result${if (s.total == 1) "" else "s"}", style = LgFootnote, color = C.Muted)
                        }
                        if (s.truncated) item {
                            Spacer(Modifier.height(Spacing.Xs))
                            Text("Showing first 60 of ${s.total} results — narrow your search.",
                                style = LgFootnote, color = C.Muted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(
    p: Phrase, starred: Boolean,
    onClick: () -> Unit, onStar: () -> Unit
) {
    val C = LocalPalette.current
    Box(Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen)) {
        Row(Modifier.fillMaxWidth().kraftPanel().padding(Spacing.S), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).kraftClick(onClick)) {
                Text(p.english, style = LgCallout, color = C.Ink)
                Spacer(Modifier.height(Spacing.Xs))
                Text(p.romanization, style = LgTitle3, color = C.Ink)
                Text(p.youSay.replace("-", "-\u200B"), style = LgYouSayCompact, color = C.Accent)
            }
            Spacer(Modifier.width(Spacing.Xs))
            StarToggle(isStarred = starred, onClick = onStar)
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val C = LocalPalette.current
    Box(Modifier.heightIn(min = Spacing.MinTap)
        .background(if (selected) C.Accent else C.Surface, RoundedCornerShape(Spacing.Radius))
        .kraftClick(onClick)
        .padding(horizontal = Spacing.M), Alignment.Center) {
        Text(label, style = LgFootnote,
            color = if (selected) C.Ground else C.Ink, maxLines = 1)
    }
}
