package com.kedharsairam.langkraft.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kedharsairam.langkraft.domain.Phrase
import com.kedharsairam.langkraft.domain.SITUATIONS
import com.kedharsairam.langkraft.domain.sourceLabel
import com.kedharsairam.langkraft.domain.SoundCheck
import com.kedharsairam.langkraft.presentation.components.*
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import com.kedharsairam.langkraft.presentation.viewmodels.LanguageUiState
import com.kedharsairam.langkraft.presentation.viewmodels.LanguageViewModel
import compose.icons.TablerIcons
import compose.icons.tablericons.Search
import compose.icons.tablericons.Star as TablerStar
import compose.icons.tablericons.WaveSine
import compose.icons.tablericons.AlertTriangle
import compose.icons.tablericons.World
import compose.icons.tablericons.Calculator
import compose.icons.tablericons.ToolsKitchen2
import compose.icons.tablericons.ShoppingCart
import compose.icons.tablericons.Plane
import compose.icons.tablericons.MedicalCross
import compose.icons.tablericons.Briefcase
import compose.icons.tablericons.ChevronRight

private fun title(phrases: List<Phrase>, theme: Int) =
    phrases.firstOrNull { it.theme == theme }?.anchor?.substringAfter(": ")?.takeIf { it.isNotBlank() } ?: "Lesson $theme"

private fun situationIcon(name: String): ImageVector = when (name) {
    "Basics" -> TablerIcons.World
    "Numbers & time" -> TablerIcons.Calculator
    "Food & drink" -> TablerIcons.ToolsKitchen2
    "Shopping & money" -> TablerIcons.ShoppingCart
    "Getting around" -> TablerIcons.Plane
    "Health" -> TablerIcons.MedicalCross
    else -> TablerIcons.Briefcase
}

/** Language root: grouped lessons, an animated disclosure, and a dismissible briefing sheet. */
@Composable
fun LanguageScreen(
    code: String, onBack: () -> Unit,
    onSearch: () -> Unit = {}, onHard: () -> Unit = {},
    initialLesson: Int? = null, initialPhraseId: String? = null,
    onOpenLesson: (Int) -> Unit = {},
    onGuide: () -> Unit = {},
    onConversation: (String, String) -> Unit = { _, _ -> },
    initialSection: String? = null,
    briefingDismissed: Boolean = false,
    onBriefingDismiss: () -> Unit = {},
    vm: LanguageViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val C = LocalPalette.current
    LaunchedEffect(code, initialLesson) { vm.load(code, initialLesson ?: 1) }

    when (val s = state) {
        LanguageUiState.Loading -> Box(Modifier.fillMaxSize().background(C.Ground), Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = C.Accent)
                Spacer(Modifier.height(Spacing.M))
                Text("Loading language", style = LgBody, color = C.Muted)
            }
        }
        is LanguageUiState.Empty -> Box(Modifier.fillMaxSize().background(C.Ground), Alignment.Center) {
            Text("No phrases yet for this language.", style = LgBody, color = C.Ink)
        }
        is LanguageUiState.Failed -> Column(Modifier.fillMaxSize().background(C.Ground),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Could not load this language.", style = LgBody, color = C.Ink)
            Spacer(Modifier.height(Spacing.S))
            KSecondary("Retry", { vm.load(code, 1) })
        }
        is LanguageUiState.Ready -> {
            val reduceMotion = rememberReduceMotionAsState()
            var replay by rememberSaveable(code) { mutableStateOf(false) }
            // An explicit replay (sound-check icon) always wins over a prior dismissal.
            val briefingSound = s.sound?.takeIf { replay || (!briefingDismissed && !s.soundAcked) }
            val briefing = briefingSound != null
            val openLesson = initialLesson
            var expandedSection by rememberSaveable(code) { mutableStateOf(initialSection) }
            LaunchedEffect(initialSection) { if (initialSection != null) expandedSection = initialSection }
            var jumped by rememberSaveable(code) { mutableStateOf(false) }
            var showToLocal by rememberSaveable(code) { mutableStateOf(false) }

            BackHandler {
                if (briefing) onBriefingDismiss() else onBack()
            }
            fun dismissBriefing() { replay = false; onBriefingDismiss() }
            LaunchedEffect(s, initialLesson, initialPhraseId) {
                if (!jumped && initialLesson != null && initialPhraseId != null && s.phrases.isNotEmpty()) {
                    vm.jumpTo(initialLesson, initialPhraseId)
                    jumped = true
                }
            }

            Box(Modifier.fillMaxSize().background(C.Ground)) {
                s.notice?.let { note ->
                    Text(note, style = LgFootnote, color = C.Destructive,
                        modifier = Modifier.padding(horizontal = Spacing.Screen, vertical = Spacing.Xs))
                }
                Crossfade(targetState = briefing,
                    animationSpec = if (reduceMotion) snap() else tween(LgMotion.CONTENT),
                    label = "briefing") { showingBriefing ->
                if (showingBriefing && briefingSound != null) {
                    BriefingScreen(
                        sound = briefingSound,
                        languageName = s.name.ifBlank { code.uppercase() },
                        onDismiss = { dismissBriefing() },
                        onAck = { vm.acknowledgeSound(); dismissBriefing() }
                    )
                } else Column(Modifier.padding(horizontal = Spacing.Screen).fillMaxSize()) {
                    KTopBar(
                        if (openLesson == null) s.name.ifBlank { code.uppercase() } else title(s.phrases, openLesson ?: 1),
                        onBack = onBack,
                        actions = if (openLesson == null) {
                            {
                                Box(Modifier.size(Spacing.MinTap).kraftClick({ replay = true }), Alignment.Center) {
                                    Icon(TablerIcons.WaveSine, "Sound check", Modifier.size(22.dp), C.Ink)
                                }
                                Box(Modifier.size(Spacing.MinTap).kraftClick(onSearch), Alignment.Center) {
                                    Icon(TablerIcons.Search, "Search", Modifier.size(22.dp), C.Ink)
                                }
                                Box(Modifier.size(Spacing.MinTap).kraftClick(onHard), Alignment.Center) {
                                    Icon(TablerIcons.TablerStar, "Hard", Modifier.size(22.dp), C.Ink)
                                }
                            }
                        } else {
                            {
                                val lessonPhrases = s.phrases.filter { it.theme == openLesson }
                                val p = lessonPhrases.getOrNull(s.index.coerceIn(0, (lessonPhrases.size - 1).coerceAtLeast(0)))
                                StarToggle(isStarred = p != null && p.id in s.starred,
                                    onClick = { if (p != null) vm.toggleStar(p.id) })
                            }
                        }
                    )

                    val themes = s.phrases.map { it.theme }.distinct().sorted()
                    val lessonVisible = if (openLesson != null) s.phrases.filter { it.theme == openLesson } else emptyList()
                    val lessonPos = if (lessonVisible.isNotEmpty()) s.index.coerceIn(0, lessonVisible.size - 1) else 0

                    if (openLesson == null) {
                        s.sound?.let { sound ->
                            Column(Modifier.fillMaxWidth().kraftPanel().padding(Spacing.S)) {
                                KLabel("RHYTHM", color = C.Accent)
                                Spacer(Modifier.height(Spacing.Xs))
                                Text(sound.rhythm, style = LgFootnote, color = C.Ink)
                                Spacer(Modifier.height(Spacing.S))
                                KLabel("POLITE REGISTER", color = C.Accent)
                                Spacer(Modifier.height(Spacing.Xs))
                                Text(sound.registerFirst, style = LgFootnote, color = C.Ink)
                            }
                            Spacer(Modifier.height(Spacing.S))
                            KActionButton("Review sound check", { replay = true },
                                Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen))
                            Spacer(Modifier.height(Spacing.S))
                            LazyRow(Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = Spacing.Screen),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                                items(SITUATIONS.size) { i ->
                                    val name = SITUATIONS[i].name
                                    Box(Modifier.heightIn(min = Spacing.MinTap)
                                        .background(C.Surface, RoundedCornerShape(Spacing.Radius))
                                        .kraftClick { onConversation(code, name) }
                                        .padding(horizontal = Spacing.M), Alignment.Center) {
                                        Text(name, style = LgFootnote, color = C.Accent, maxLines = 1)
                                    }
                                }
                            }
                            Spacer(Modifier.height(Spacing.S))
                        }
                    }

                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.S),
                        contentPadding = PaddingValues(bottom = LocalBottomBarReserve.current)) {
                        if (openLesson == null) {
                            SITUATIONS.forEach { section ->
                                val lessons = themes.filter { it in section.lessonIds }
                                if (lessons.isNotEmpty()) {
                                    val expanded = expandedSection == section.name
                                    item(key = "s-${section.name}") {
                                        SectionCard(section.name, section.subtitle, situationIcon(section.name),
                                            lessons.size, expanded) {
                                            expandedSection = if (expanded) null else section.name
                                        }
                                    }
                                    if (expanded) {
                                        item(key = "lessons-${section.name}") {
                                            AnimatedVisibility(visible = true,
                                                enter = expandVertically(
                                                    animationSpec = if (reduceMotion) snap<androidx.compose.ui.unit.IntSize>() else tween<androidx.compose.ui.unit.IntSize>(LgMotion.DISCLOSURE)),
                                                exit = shrinkVertically(
                                                    animationSpec = if (reduceMotion) snap<androidx.compose.ui.unit.IntSize>() else tween<androidx.compose.ui.unit.IntSize>(LgMotion.PRESS))) {
                                                Column(Modifier.fillMaxWidth()
                                                    .padding(horizontal = Spacing.Screen)) {
                                                    lessons.forEachIndexed { i, t ->
                                                        if (i > 0) RowDivider()
                                                        LedgerRow(
                                                            index = "%02d".format(i + 1),
                                                            title = title(s.phrases, t),
                                                            meta = "${s.phrases.count { it.theme == t }}",
                                                            showDivider = false,
                                                            onClick = { vm.setTheme(t); onOpenLesson(t) }
                                                        )
                                                    }
                                                    Spacer(Modifier.height(Spacing.S))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                Text("%02d / %02d".format(lessonPos + 1, lessonVisible.size),
                                    style = LgFootnote, color = C.Accent)
                                Spacer(Modifier.height(Spacing.M))
                            }
                            if (lessonVisible.isEmpty()) item {
                                Text("No phrases here.", style = LgBody, color = C.Muted)
                            } else {
                                item {
                                    AnimatedContent(
                                        targetState = lessonPos,
                                        transitionSpec = {
                                            val forward = targetState >= initialState
                                            enterStep(reduceMotion, forward) togetherWith exitStep(reduceMotion, forward)
                                        },
                                        label = "phrase"
                                    ) { pos ->
                                        val p = lessonVisible[pos]
                                        if (showToLocal) {
                                            Column(Modifier.fillMaxWidth().heightIn(min = 320.dp)
                                                .kraftClick { showToLocal = false },
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(s.name.ifBlank { code.uppercase() },
                                                    style = LgTitle2, color = C.Ink, textAlign = TextAlign.Center)
                                                Spacer(Modifier.height(Spacing.M))
                                                Text(p.youSay.replace("-", "-\u200B"),
                                                    style = LgRomanization.copy(fontSize = 60.sp),
                                                    color = C.Accent, textAlign = TextAlign.Center)
                                                Spacer(Modifier.height(Spacing.M))
                                                Text("Tap to return", style = LgFootnote, color = C.Muted)
                                            }
                                        } else {
                                            Column(Modifier.fillMaxWidth()) {
                                                SignalRow(
                                                    english = p.english,
                                                    romanization = p.romanization,
                                                    youSay = p.youSay,
                                                    tip = p.soundTip,
                                                    note = if (p.note.isNotBlank() && !p.note.equals(p.anchor?.substringAfter(": "), true)) p.note else "",
                                                    meta = "${sourceLabel(p.source)} · ${p.checked}"
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (openLesson != null && lessonVisible.isNotEmpty()) {
                        Spacer(Modifier.height(Spacing.S))
                        KActionButton(
                            if (showToLocal) "Return to phrase" else "Show to a local",
                            { showToLocal = !showToLocal },
                            Modifier.fillMaxWidth().padding(horizontal = Spacing.Screen))
                        Spacer(Modifier.height(Spacing.S))
                        KStepper(lessonPos + 1, lessonVisible.size, { vm.prev() }, { vm.next() })
                        // Fixed action row outside the LazyColumn — measured 20dp clearance at 104dp.
                        Spacer(Modifier.height(LocalBottomBarReserve.current + Spacing.S))
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun BriefingScreen(
    sound: SoundCheck, languageName: String,
    onDismiss: () -> Unit, onAck: () -> Unit
) {
    val C = LocalPalette.current
    Column(Modifier.fillMaxSize()) {
        KTopBar("Sound check", onBack = onDismiss,
            actions = {
                Text("Not now", style = LgFootnote, color = C.Accent,
                    modifier = Modifier.padding(start = Spacing.S, end = Spacing.Screen)
                        .heightIn(min = Spacing.MinTap)
                        .wrapContentSize(Alignment.Center)
                        .kraftClick(onDismiss))
            })
        Column(Modifier.fillMaxWidth().weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Screen)
            .bottomBarReserve(Spacing.S),
            verticalArrangement = Arrangement.spacedBy(Spacing.S)) {
            Text("Ready for $languageName", style = LgTitle1, color = C.Ink)
            Text("A few key tips before you start.", style = LgSubhead, color = C.Muted)
            Spacer(Modifier.height(Spacing.Xs))
            BriefBlock("New sounds", sound.newSounds, TablerIcons.WaveSine)
            BriefBlock("Rhythm & politeness", "${sound.rhythm} — ${sound.registerFirst}", null)
            BriefBlock("Trap", sound.trap, TablerIcons.AlertTriangle)
            Spacer(Modifier.height(Spacing.S))
        }
        Column(Modifier.fillMaxWidth()
            .padding(horizontal = Spacing.Screen, vertical = Spacing.S)
            .bottomBarReserve()) {
            KPrimary("Acknowledge", onAck)
        }
    }
}

@Composable
private fun BriefBlock(label: String, body: String, icon: ImageVector?) {
    val C = LocalPalette.current
    Row(Modifier.fillMaxWidth().kraftPanel().padding(Spacing.S)) {
        Box(Modifier.size(Spacing.MinTap).background(C.SurfaceAlt,
            androidx.compose.foundation.shape.RoundedCornerShape(Spacing.Radius)), Alignment.Center) {
            if (icon != null) Icon(icon, contentDescription = null, tint = C.Accent,
                modifier = Modifier.size(22.dp))
            else Icon(TablerIcons.World, contentDescription = null, tint = C.Muted,
                modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(Spacing.S))
        Column(Modifier.weight(1f)) {
            Text(label, style = LgHeadline, color = C.Ink)
            Spacer(Modifier.height(Spacing.Xs))
            Text(body, style = LgSubhead, color = C.Muted)
        }
    }
}

@Composable
private fun SectionCard(name: String, subtitle: String, icon: ImageVector,
                        count: Int, expanded: Boolean, onClick: () -> Unit) {
    val C = LocalPalette.current
    val rotation by animateFloatAsState(if (expanded) 90f else 0f,
        animationSpec = lgTween(LgMotion.DISCLOSURE), label = "disclosure")
    Row(Modifier.fillMaxWidth().heightIn(min = Spacing.MinTap).kraftPanel().kraftClick(onClick)
        .padding(Spacing.S), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(Spacing.MinTap).background(C.SurfaceAlt,
            androidx.compose.foundation.shape.RoundedCornerShape(Spacing.Radius)), Alignment.Center) {
            Icon(icon, contentDescription = null, tint = C.Accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(Spacing.S))
        Column(Modifier.weight(1f)) {
                Text(name.replaceFirstChar { it.uppercase() },
                style = LgCallout.copy(fontWeight = FontWeight.SemiBold),
                color = C.Ink, maxLines = 1)
            Text(subtitle, style = LgFootnote, color = C.Muted, maxLines = 2)
        }
        Text("$count", style = LgFootnote, color = C.Accent)
        Spacer(Modifier.width(Spacing.S))
        Icon(TablerIcons.ChevronRight, contentDescription = if (expanded) "Collapse" else "Expand",
            tint = C.Muted,
            modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = rotation })
    }
}
