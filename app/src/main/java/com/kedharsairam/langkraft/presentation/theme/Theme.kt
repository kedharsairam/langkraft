package com.kedharsairam.langkraft.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalContext
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Overrides the palette with higher-contrast variants when the system asks for it. */
val LocalHighContrast = compositionLocalOf { false }
/** The active palette — high-contrast variant when the system asks for it. */
val LocalPalette = compositionLocalOf<KraftPalette> { LangColors }

@Composable
fun LangKraftTheme(content: @Composable () -> Unit) {
    // Read the platform high-contrast flag through the standard accessibility manager.
    val context = LocalContext.current
    val highContrast = LocalHighContrast.current ||
        android.provider.Settings.Secure.getString(
            context.contentResolver, "high_text_contrast_enabled") == "1"
    val C: KraftPalette = if (highContrast) LangColors.HighContrast else LangColors
    val colors = darkColorScheme(
        primary = C.Accent,
        onPrimary = C.Ground,
        secondary = C.Ink,
        onSecondary = C.Ground,
        surface = C.Surface,
        onSurface = C.Ink,
        surfaceVariant = C.SurfaceAlt,
        onSurfaceVariant = C.Muted,
        surfaceContainer = C.Surface,
        outline = C.Border,
        outlineVariant = C.Border,
        error = C.Destructive,
        onError = C.Ink,
        background = C.Ground,
        onBackground = C.Ink,
        inverseSurface = C.Ink,
        inverseOnSurface = C.Ground,
        scrim = Color.Black.copy(alpha = 0.45f)
    )
    // One radius for the whole app — no 6/8/10/16 zoo.
    val radius = RoundedCornerShape(Spacing.Radius)
    val shapes = Shapes(
        extraSmall = radius,
        small = radius,
        medium = radius,
        large = radius,
        extraLarge = radius
    )
    MaterialTheme(colorScheme = colors, typography = LangTypography, shapes = shapes, content = content)
}
