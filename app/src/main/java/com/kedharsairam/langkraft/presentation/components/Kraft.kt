package com.kedharsairam.langkraft.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import compose.icons.TablerIcons
import compose.icons.tablericons.ArrowLeft
import compose.icons.tablericons.ChevronLeft
import compose.icons.tablericons.ChevronRight
import compose.icons.tablericons.Star as TablerStarIcon
import compose.icons.tablericons.Bulb
import compose.icons.tablericons.InfoCircle
import compose.icons.tablericons.Settings
import compose.icons.tablericons.Logout
import compose.icons.tablericons.Calculator
import compose.icons.tablericons.World as TablerWorld
import compose.icons.tablericons.Search as TablerSearch


/**
 * HIG: supplement visual feedback with haptics. One place to tune the app's tactile language —
 * a light tick for state changes, a firm one for deliberate/destructive actions.
 */
/** In-app haptics preference (from PreferencesViewModel), defaulting to on. */
val LocalHapticsEnabled = androidx.compose.runtime.compositionLocalOf { true }

@Composable
fun rememberKraftHaptics(): KraftHaptics {
    val C = LocalPalette.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val enabled = LocalHapticsEnabled.current
    return remember(haptic, enabled) { KraftHaptics(haptic, enabled) }
}

class KraftHaptics(private val haptic: androidx.compose.ui.hapticfeedback.HapticFeedback,
                   private val enabled: Boolean = true) {
    fun tick() { if (enabled) haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove) }
    fun firm() { if (enabled) haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress) }
}

/** One press language for every tappable row: a brief, non-blocking highlight. */
@Composable
fun Modifier.kraftClick(onClick: () -> Unit): Modifier {
    val C = LocalPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val alpha by animateFloatAsState(if (pressed) 0.6f else 1f,
        animationSpec = lgTween(LgMotion.PRESS), label = "pressAlpha")
    return this.alpha(alpha).clickable(
        interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick
    )
}

/** Rounded navy card with a quiet 1px border — the discrete object on screen. */
@Composable
fun Modifier.kraftPanel(fill: Color? = null, border: Dp = Spacing.Border): Modifier {
    val C = LocalPalette.current
    return this.background(fill ?: C.Surface, RoundedCornerShape(Spacing.CardRadius))
        .border(BorderStroke(border, C.Border), RoundedCornerShape(Spacing.CardRadius))
}

/** Hairline separator between rows inside one group. */
@Composable
fun RowDivider() {
    val C = LocalPalette.current
    Box(Modifier.fillMaxWidth().height(Spacing.Hairline).background(C.Border.copy(alpha = 0.7f)))
}

/** Footnote label in Inter; scales with the system font scale. */
@Composable
fun KLabel(text: String, modifier: Modifier = Modifier, color: Color? = null, align: TextAlign? = null) {
    val C = LocalPalette.current
    Text(text, style = LgFootnote, color = color ?: C.Muted, modifier = modifier, textAlign = align, maxLines = 1)
}

/** Serif section heading. */
@Composable
fun KSection(title: String, modifier: Modifier = Modifier) {
    val C = LocalPalette.current
    Text(title, style = LangTypography.titleMedium, color = C.Ink,
        modifier = modifier.semantics { heading() })
}

/** Numbered ledger row — used in lists of lessons/languages. */
@Composable
fun LedgerRow(
    index: String,
    title: String,
    meta: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    showDivider: Boolean = true
) {
    val C = LocalPalette.current
    Row(
        modifier.fillMaxWidth().kraftClick(onClick).padding(vertical = Spacing.S),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) { leading(); Spacer(Modifier.width(Spacing.S)) }
        Text(index, style = LgBody.copy(fontWeight = FontWeight.SemiBold), color = C.Accent, modifier = Modifier.width(44.dp), maxLines = 1)
        Text(title, style = LangTypography.bodyLarge, color = C.Ink, modifier = Modifier.weight(1f), maxLines = 2)
        Spacer(Modifier.width(Spacing.S))
        KLabel(meta, align = TextAlign.End)
    }
    if (showDivider) RowDivider()
}

/** Shared button base: one radius, one press language, sentence-case headline labels. */
@Composable
private fun KButtonBase(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    fill: Color,
    content: Color,
    border: Boolean
) {
    val C = LocalPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f,
        animationSpec = lgSpring(), label = "buttonScale")
    val bg by animateColorAsState(if (pressed) fill.copy(alpha = 0.78f) else fill,
        animationSpec = lgTween(LgMotion.PRESS), label = "buttonBg")
    var m = modifier.fillMaxWidth().heightIn(min = Spacing.MinTarget)
        .graphicsLayer { scaleX = scale; scaleY = scale }.background(bg, RoundedCornerShape(Spacing.Radius))
    if (border) m = m.border(BorderStroke(Spacing.Border, C.Border), RoundedCornerShape(Spacing.Radius))
    Box(m.clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center) {
        Text(text, style = LgHeadline, color = content)
    }
}

/** Secondary action — outlined, gold label. */
@Composable
fun KSecondary(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, selected: Boolean = false) {
    val C = LocalPalette.current
    KButtonBase(text, onClick, modifier,
        fill = if (selected) C.Accent else C.Surface,
        content = if (selected) C.Ground else C.Accent,
        border = !selected)
}

/** The one prominent gold action on a screen. */
@Composable
fun KPrimary(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val C = LocalPalette.current
    KButtonBase(text, onClick, modifier, C.Accent, C.Ground, border = false)
}

/** Back arrow with a circular press halo and a scale-down press, matching the star. */
@Composable
fun KBackButton(onBack: () -> Unit) {
    val C = LocalPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val halo by animateColorAsState(
        targetValue = if (pressed) C.Accent.copy(alpha = 0.16f) else Color.Transparent,
        animationSpec = lgTween(LgMotion.PRESS), label = "backHalo"
    )
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f,
        animationSpec = lgSpring(), label = "backScale")
    Box(Modifier.size(Spacing.MinTarget)
        .clickable(interactionSource = interaction, indication = null,
            role = Role.Button, onClickLabel = "Back", onClick = onBack),
        contentAlignment = Alignment.Center) {
        Box(Modifier.size(44.dp).background(halo, CircleShape))
        Icon(TablerIcons.ArrowLeft, contentDescription = "Back", tint = C.Accent,
            modifier = Modifier.size(26.dp).graphicsLayer { scaleX = scale; scaleY = scale })
    }
}

/** Top bar — serif title, gold back arrow, optional actions. */
@Composable
fun KTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    val C = LocalPalette.current
    Row(Modifier.fillMaxWidth().heightIn(min = Spacing.MinTarget), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) KBackButton(onBack)
        val scale = LocalDensity.current.fontScale
        Text(title,
            style = if (scale >= 1.5f) LgTitle3 else LangTypography.titleMedium,
            color = C.Ink,
            modifier = Modifier.weight(1f).padding(horizontal = Spacing.Xs)
                .semantics { heading() },
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (actions != null) Row(content = actions)
    }
}

/** Faint dotted world-map texture drawn behind brand screens — no image asset. */
@Composable
fun Modifier.worldMapDots(): Modifier {
    val C = LocalPalette.current
    return this.drawBehind {
    val step = 22.dp.toPx()
    val r = 1.3.dp.toPx()
    var x = step / 2
    var row = 0
    while (x < size.width) {
        var y = step / 2
        var col = 0
        while (y < size.height) {
            // uneven density reads as continents rather than a flat grid
            if ((row * 7 + col * 3) % 5 != 0) {
                drawCircle(C.Accent.copy(alpha = 0.07f), radius = r, center = Offset(x, y))
            }
            y += step; col++
        }
        x += step; row++
    }
    }
}

/** The LangKraft brand mark — the BookCompass, shared with the launcher icon. */
@Composable
fun BrandMark(size: Dp = 64.dp, alpha: Float = 1f) {
    val C = LocalPalette.current
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(com.kedharsairam.langkraft.R.drawable.ic_launcher_art),
        contentDescription = null,
        modifier = Modifier.size(size).alpha(alpha)
    )
}

/** Editorial section head: gold rule, caps label, optional count. */
@Composable
fun SignalSection(title: String, count: Int? = null) {
    val C = LocalPalette.current
    Box(Modifier.fillMaxWidth().height(2.dp).background(C.Accent))
    Spacer(Modifier.height(Spacing.S))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title.uppercase(), style = LgFootnote.copy(color = C.Accent),
            modifier = Modifier.weight(1f), maxLines = 1)
        if (count != null) KLabel("$count", color = C.Accent)
    }
    Spacer(Modifier.height(Spacing.Xs))
}

/** The lesson phrase: hero text straight on the ground, tip and note with icons. */
@Composable
fun SignalRow(
    english: String,
    romanization: String,
    youSay: String,
    tip: String,
    note: String,
    meta: String
) {
    val C = LocalPalette.current
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Spacer(Modifier.height(Spacing.Xs))
        Text(english, style = LangTypography.titleMedium, color = C.Ink)
        Text(romanization, style = RomanizationStyle, color = C.Ink,
            modifier = Modifier.semantics { heading() })
        Text(youSay.replace("-", "-\u200B"), style = YouSayStyle, color = C.Accent)
        if (tip.isNotBlank()) {
            Spacer(Modifier.height(Spacing.M))
            Box(Modifier.fillMaxWidth().height(1.dp).background(C.Accent))
            Spacer(Modifier.height(Spacing.M))
            Row(verticalAlignment = Alignment.Top) {
                androidx.compose.material3.Icon(TablerIcons.Bulb, contentDescription = null,
                    tint = C.Accent, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(Spacing.S))
                Column(Modifier.weight(1f)) {
                    Text("Pronunciation Tip:", style = LangTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = C.Ink)
                    Spacer(Modifier.height(Spacing.Xs))
                    Text(tip, style = LangTypography.bodyMedium, color = C.Ink)
                }
            }
        }
        if (note.isNotBlank()) {
            Spacer(Modifier.height(Spacing.M))
            Box(Modifier.fillMaxWidth().height(1.dp).background(C.Accent))
            Spacer(Modifier.height(Spacing.M))
            Row(verticalAlignment = Alignment.Top) {
                androidx.compose.material3.Icon(TablerIcons.InfoCircle, contentDescription = null,
                    tint = C.Muted, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(Spacing.S))
                Text(note, style = LangTypography.bodyMedium, color = C.Ink, modifier = Modifier.weight(1f))
            }
        }
        if (meta.isNotBlank()) {
            Spacer(Modifier.height(Spacing.M))
            Text(meta, style = LgFootnote, color = C.Muted, modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center)
        }
    }
}

/** Language row with a chevron — one line per language. */
@Composable
fun SignalLanguageRow(name: String, count: String? = null, showDivider: Boolean = true, onClick: () -> Unit) {
    val C = LocalPalette.current
    Row(Modifier.fillMaxWidth().heightIn(min = Spacing.MinTap).kraftClick(onClick)
        .padding(vertical = Spacing.S), verticalAlignment = Alignment.CenterVertically) {
        Text(name, style = LgBody, color = C.Ink,
            modifier = Modifier.weight(1f), maxLines = 1)
        if (count != null) {
            KLabel(count, align = TextAlign.End)
            Spacer(Modifier.width(Spacing.S))
        }
        Icon(TablerIcons.ChevronRight, contentDescription = null, tint = C.Muted, modifier = Modifier.size(20.dp))
    }
    if (showDivider) RowDivider()
}

/** Grouped-list section header shared by Home and the Numbers language picker. */
@Composable
fun PlainSectionHeader(title: String, count: Int) {
    val C = LocalPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = LgHeadline, color = C.Accent,
            modifier = Modifier.weight(1f).semantics { heading() })
        Text("$count", style = LgFootnote, color = C.Accent)
    }
    Spacer(Modifier.height(Spacing.Xs))
}

/** Bottom stepper with ‹ › arrows and a page counter. */
@Composable
fun KStepper(position: Int, total: Int, onPrev: () -> Unit, onNext: () -> Unit, modifier: Modifier = Modifier) {
    val C = LocalPalette.current
    val canPrev = position > 1
    val canNext = position < total
    Row(modifier.fillMaxWidth().heightIn(min = Spacing.MinTarget),
        horizontalArrangement = Arrangement.spacedBy(Spacing.S), verticalAlignment = Alignment.CenterVertically) {
        KStepArrow(forward = false, enabled = canPrev, onClick = onPrev, modifier = Modifier.weight(1f))
        KStepArrow(forward = true, enabled = canNext, onClick = onNext, modifier = Modifier.weight(1f))
    }
}

/** One icon family, one shape: state changes by tint + scale, never by swapping glyphs. */
@Composable
fun StarToggle(isStarred: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val C = LocalPalette.current
    val haptics = rememberKraftHaptics()
    val scale by animateFloatAsState(
        targetValue = if (isStarred) 1.12f else 1f,
        animationSpec = lgSpring(), label = "starScale"
    )
    val tint by animateColorAsState(
        targetValue = if (isStarred) C.Accent else C.Muted,
        animationSpec = lgTween(LgMotion.FEEDBACK), label = "starTint"
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val halo by animateColorAsState(
        targetValue = if (pressed) C.Accent.copy(alpha = 0.18f) else Color.Transparent,
        animationSpec = lgTween(LgMotion.PRESS), label = "starHalo"
    )
    Box(modifier.size(Spacing.MinTap).clip(CircleShape)
        .clickable(interactionSource = interaction, indication = null,
            role = Role.Button, onClick = { haptics.tick(); onClick() })
        .semantics { stateDescription = if (isStarred) "Added to hard" else "Not in hard" },
        contentAlignment = Alignment.Center) {
        Box(Modifier.size(Spacing.MinTap).background(halo, CircleShape))
        Icon(TablerIcons.TablerStarIcon,
            contentDescription = if (isStarred) "Remove from hard" else "Mark as hard",
            tint = tint, modifier = Modifier.size(24.dp).graphicsLayer { scaleX = scale; scaleY = scale })
    }
}

/** Outlined action button — same press language as every other button. */
@Composable
fun KActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val C = LocalPalette.current
    KButtonBase(text, onClick, modifier, C.SurfaceAlt, C.Accent, border = true)
}

/** Destructive action — the only place system red appears. */
@Composable
fun KDestructiveButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val C = LocalPalette.current
    KButtonBase(text, onClick, modifier, C.Destructive, C.Ink, border = false)
}

/** A filled, rounded navigation button with press feedback; dims when disabled. */
@Composable
fun KStepArrow(forward: Boolean, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val C = LocalPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) 0.97f else 1f,
        animationSpec = lgSpring(), label = "stepScale")
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> C.Surface
            pressed -> C.SurfaceAlt.copy(alpha = 0.78f)
            else -> C.SurfaceAlt
        },
        animationSpec = lgTween(LgMotion.PRESS), label = "stepBg"
    )
    val fg by animateColorAsState(
        targetValue = if (enabled) C.Accent else C.Border,
        animationSpec = lgTween(LgMotion.FEEDBACK), label = "stepFg"
    )
    Box(modifier.height(Spacing.MinTarget).graphicsLayer { scaleX = scale; scaleY = scale }
        .background(bg, RoundedCornerShape(Spacing.Radius))
        .border(BorderStroke(Spacing.Border, C.Border), RoundedCornerShape(Spacing.Radius))
        .clickable(enabled = enabled, interactionSource = interaction, indication = null,
            role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center) {
        Icon(if (forward) TablerIcons.ChevronRight else TablerIcons.ChevronLeft,
            contentDescription = if (forward) "Next phrase" else "Previous phrase",
            tint = fg, modifier = Modifier.size(26.dp))
    }
}

/** The four bottom-bar destinations. Options opens the slide sheet, not a route. */
enum class LangTab { LANGUAGES, SEARCH, HARD, OPTIONS }

/** Standard bottom bar: four fixed destinations, navy surface, top hairline, sliding gold rule. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun LangBottomBar(
    current: LangTab,
    onTab: (LangTab) -> Unit,
    onLanguagesLongPress: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val C = LocalPalette.current
    // Fixed slots — identical on every screen, nothing appears or disappears.
    val tabs = listOf(
        LangTab.LANGUAGES to "Languages",
        LangTab.SEARCH to "Search",
        LangTab.HARD to "Hard",
        LangTab.OPTIONS to "Options"
    )
    // Outer column already applies systemBars inset — do not apply navigationBars again.
    Column(modifier.fillMaxWidth().background(C.Surface)) {
        Box(Modifier.fillMaxWidth().height(Spacing.Border).background(C.Border))
        BoxWithConstraints(Modifier.fillMaxWidth().height(64.dp)) {
            val haptics = rememberKraftHaptics()
            // One rule slides between fixed quarter-slots with a spring — no pop, no layout shift.
            val density = LocalDensity.current
            val slotPx = with(density) { (maxWidth / 4).toPx() }
            val indentPx = with(density) { ((maxWidth / 4) - 36.dp).toPx() / 2f }
            val activeIndex = tabs.indexOfFirst { it.first == current }.coerceAtLeast(0)
            val progress by animateFloatAsState(
                targetValue = activeIndex.toFloat(),
                animationSpec = lgSpring(),
                label = "indicatorX"
            )
            Box(Modifier.offset(y = 3.dp)
                .graphicsLayer { translationX = progress * slotPx + indentPx }
                .size(36.dp, 2.dp).background(C.Accent))
            Row(Modifier.fillMaxWidth().height(64.dp)) {
                tabs.forEach { (tab, label) ->
                    val active = tab == current
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val halo by animateColorAsState(
                        targetValue = if (pressed) C.Accent.copy(alpha = 0.16f) else Color.Transparent,
                        animationSpec = lgTween(LgMotion.PRESS), label = "tabHalo"
                    )
                    val scale by animateFloatAsState(if (pressed) 0.97f else 1f,
                        animationSpec = lgSpring(), label = "tabScale")
                    val fg by animateColorAsState(
                        targetValue = if (active) C.Accent else C.Muted,
                        animationSpec = lgTween(LgMotion.FEEDBACK), label = "tabFg"
                    )
                    Box(Modifier.weight(1f).fillMaxHeight()
                        .combinedClickable(
                            interactionSource = interaction, indication = null,
                            role = Role.Button,
                            onClick = { haptics.tick(); onTab(tab) },
                            onLongClick = if (tab == LangTab.LANGUAGES) ({ haptics.firm(); onLanguagesLongPress() }) else null
                        ).semantics { selected = active },
                        contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center) {
                            Box(Modifier.size(40.dp).clip(CircleShape).background(halo), Alignment.Center) {
                                when (tab) {
                                    LangTab.LANGUAGES -> Icon(TablerIcons.TablerWorld, contentDescription = null,
                                        tint = fg, modifier = Modifier.size(22.dp).graphicsLayer { scaleX = scale; scaleY = scale })
                                    LangTab.SEARCH -> Icon(TablerIcons.TablerSearch, contentDescription = null,
                                        tint = fg, modifier = Modifier.size(22.dp).graphicsLayer { scaleX = scale; scaleY = scale })
                                    LangTab.HARD -> Icon(TablerIcons.TablerStarIcon, contentDescription = null,
                                        tint = fg, modifier = Modifier.size(22.dp).graphicsLayer { scaleX = scale; scaleY = scale })
                                    LangTab.OPTIONS -> Icon(TablerIcons.Settings, contentDescription = null,
                                        tint = fg, modifier = Modifier.size(22.dp).graphicsLayer { scaleX = scale; scaleY = scale })
                                }
                            }
                            // One accessible name per tab — no duplicate icon + label announcement.
                            Text(label,
                                style = if (LocalDensity.current.fontScale >= 1.5f) LgFootnote.copy(fontSize = 9.sp) else LgCaption,
                                color = fg, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

/** A settings-style section: uppercase label over one grouped card, rows split by dividers. */
@Composable
fun OptionCard(title: String, rows: List<@Composable () -> Unit>) {
    val C = LocalPalette.current
    Text(title, style = LgHeadline, color = C.Accent,
        modifier = Modifier.semantics { heading() })
    Spacer(Modifier.height(Spacing.Xs))
    Column(Modifier.fillMaxWidth().kraftPanel().padding(horizontal = Spacing.S, vertical = Spacing.Xs)) {
        // Dividers only BETWEEN rows — no trailing line after the last one.
        rows.forEachIndexed { i, row ->
            if (i > 0) RowDivider()
            row()
        }
    }
}

/** A tappable option row with an optional trailing state slot (spinner, dot, count). */
@Composable
fun OptionRow(
    icon: ImageVector? = null,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    destructive: Boolean = false,
    navigational: Boolean = true,
    onClick: () -> Unit
) {
    val C = LocalPalette.current
    val rowModifier = if (navigational) Modifier.fillMaxWidth().heightIn(min = Spacing.MinTap).kraftClick(onClick)
        else Modifier.fillMaxWidth().heightIn(min = Spacing.MinTap)
    Row(rowModifier.padding(vertical = Spacing.Xs), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Box(Modifier.size(Spacing.MinTap).background(C.SurfaceAlt,
                RoundedCornerShape(Spacing.Radius)), Alignment.Center) {
                Icon(icon, contentDescription = null,
                    tint = if (destructive) C.Destructive else C.Accent,
                    modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(Spacing.S))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = LgBody,
                color = if (destructive) C.Destructive else C.Ink, maxLines = 1)
            if (subtitle != null) Text(subtitle, style = LgFootnote, color = C.Muted, maxLines = 1)
        }
        if (trailing != null) { Spacer(Modifier.width(Spacing.Xs)); trailing() }
        if (navigational) {
            Spacer(Modifier.width(Spacing.Xs))
            Icon(TablerIcons.ChevronRight, contentDescription = null, tint = C.Muted,
                modifier = Modifier.size(20.dp))
        }
    }
}

/** A non-tappable information row: bold term + explanatory body. */
@Composable
fun OptionItem(title: AnnotatedString, body: String) {
    val C = LocalPalette.current
    Column(Modifier.fillMaxWidth().padding(vertical = Spacing.Xs)) {
        Text(title, style = LgCallout.copy(fontWeight = FontWeight.SemiBold), color = C.Ink)
        Spacer(Modifier.height(Spacing.Xs))
        Text(body, style = LgFootnote, color = C.Muted)
    }
}

/** One name mapping for language codes — used by Search, Numbers and anywhere else. */
fun languageName(code: String): String = when (code) {
    "spa" -> "Spanish"; "ind" -> "Indonesian"; "por" -> "Portuguese"; "hin" -> "Hindi"
    "fra" -> "French"; "ara" -> "Arabic"; "cmn" -> "Mandarin"; "swh" -> "Swahili"
    "rus" -> "Russian"; "vie" -> "Vietnamese"; "tha" -> "Thai"; "tur" -> "Turkish"
    "jpn" -> "Japanese"; "kor" -> "Korean"; "deu" -> "German"; "ita" -> "Italian"
    "fas" -> "Farsi"; "srp" -> "Serbian"; "tam" -> "Tamil"; else -> code.uppercase()
}

