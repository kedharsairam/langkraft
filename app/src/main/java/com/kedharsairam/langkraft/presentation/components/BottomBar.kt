package com.kedharsairam.langkraft.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import com.kedharsairam.langkraft.presentation.theme.LgCaption
import com.kedharsairam.langkraft.presentation.theme.rememberReduceMotion
import compose.icons.TablerIcons
import compose.icons.tablericons.Search as TablerSearch
import compose.icons.tablericons.Settings
import compose.icons.tablericons.Star as TablerStarIcon
import compose.icons.tablericons.World as TablerWorld

/** The four bottom-bar destinations. All four are typed routes in the navigation graph. */
enum class LangTab { LANGUAGES, SEARCH, HARD, OPTIONS }

/** Solid star for the starred state; Tabler's outline star is used when not starred. */
@Composable
internal fun FilledStar(tint: Color, modifier: Modifier) {
    Canvas(modifier) {
        val path = Path()
        val radius = size.minDimension / 2f
        val centre = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        for (i in 0 until 10) {
            val angle = (-Math.PI / 2 + i * Math.PI / 5).toFloat()
            val r = if (i % 2 == 0) radius else radius * 0.45f
            val point = androidx.compose.ui.geometry.Offset(
                centre.x + kotlin.math.cos(angle) * r, centre.y + kotlin.math.sin(angle) * r)
            if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        path.close()
        drawPath(path, tint)
    }
}

/** Floating glass pill with four weighted slots and a compact selected slot. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun LangBottomBar(
    current: LangTab,
    onTab: (LangTab) -> Unit,
    onLanguagesLongPress: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val C = LocalPalette.current
    val haptics = rememberKraftHaptics()
    val tabs = listOf(
        LangTab.LANGUAGES to "Home",
        LangTab.SEARCH to "Search",
        LangTab.HARD to "Hard",
        LangTab.OPTIONS to "Options"
    )
    // Direct port of WallKraft's GlassTabBar structure.
    Row(
        modifier.fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.22f), CircleShape)
            .background(Color.White.copy(alpha = 0.22f), CircleShape)
            .background(Color(0xFF3A3A3C).copy(alpha = 0.45f), CircleShape)
            .background(Color(0xFF2C2C2E).copy(alpha = 0.15f), CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { (tab, label) ->
            val active = tab == current
            val reduceMotion = rememberReduceMotion()
            val tint = if (active) C.Accent else Color.White
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.9f else 1f,
                animationSpec = if (reduceMotion)
                    spring(dampingRatio = 1f, stiffness = 5000f)
                else spring(dampingRatio = 0.6f, stiffness = 500f),
                label = "tabPress",
            )
            Column(
                modifier = Modifier.weight(1f)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .clip(CircleShape)
                    .background(if (active) C.Surface else Color.Transparent, CircleShape)
                    .combinedClickable(
                        interactionSource = interaction, indication = null,
                        role = Role.Tab,
                        onClick = { haptics.tick(); onTab(tab) },
                        onLongClick = if (tab == LangTab.LANGUAGES)
                            ({ haptics.firm(); onLanguagesLongPress() }) else null,
                    )
                    .semantics { selected = active }
                    .padding(top = 12.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                when (tab) {
                    LangTab.LANGUAGES -> Icon(TablerIcons.TablerWorld, contentDescription = label,
                        tint = tint, modifier = Modifier.size(25.dp))
                    LangTab.SEARCH -> Icon(TablerIcons.TablerSearch, contentDescription = label,
                        tint = tint, modifier = Modifier.size(25.dp))
                    LangTab.HARD -> if (active) FilledStar(tint, Modifier.size(25.dp))
                        else Icon(TablerIcons.TablerStarIcon, contentDescription = label,
                            tint = tint, modifier = Modifier.size(25.dp))
                    LangTab.OPTIONS -> Icon(TablerIcons.Settings, contentDescription = label,
                        tint = tint, modifier = Modifier.size(25.dp))
                }
                Spacer(Modifier.height(2.dp))
                Text(label,
                    style = LgCaption.copy(fontSize = 11.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                    color = tint, maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
        }
    }
}
