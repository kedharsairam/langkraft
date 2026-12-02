package com.kedharsairam.langkraft.presentation.theme

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Measured space the floating bottom bar occupies, including system insets and a breathing gap.
 * Screens read this instead of hard-coded dp values, so layout adapts to gesture navigation,
 * different nav-bar heights, densities and aspect ratios.
 */
val LocalBottomBarReserve = compositionLocalOf { 112.dp }

/** Bottom padding for a scroll container or a fixed action row. */
@Composable
fun Modifier.bottomBarReserve(extra: Dp = 0.dp): Modifier =
    this.padding(bottom = LocalBottomBarReserve.current + extra)
