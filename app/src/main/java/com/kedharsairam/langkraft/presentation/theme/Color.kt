package com.kedharsairam.langkraft.presentation.theme

import androidx.compose.ui.graphics.Color

// Locked Neo-Brutalism dark tokens (data/shared-kb/neo-brutalism-system.md §3-4).
// LangKraft's approved navy identity. Measured 2026-11-29: Ink 16.63:1, Muted 7.78:1, Accent 10.22:1 on Ground.
interface KraftPalette {
    val Ground: Color; val Surface: Color; val SurfaceAlt: Color; val Ink: Color
    val Muted: Color; val Accent: Color; val Border: Color; val Hairline: Color
    val Destructive: Color
}

object LangColors : KraftPalette {
    override val Ground = Color(0xFF0A1220)
    override val Surface = Color(0xFF121F33)          // card fill
    override val SurfaceAlt = Color(0xFF17253C)       // inset well / selected row
    override val Ink = Color(0xFFF5F1E8)              // warm off-white
    override val Muted = Color(0xFF9AA8BE)            // slate blue-grey
    override val Accent = Color(0xFFE6B870)           // gold — the only accent
    override val Border = Color(0xFF263954)           // quiet navy hairline
    override val Hairline = Color(0xFF263954)         // inset row dividers

    /** Apple system red — used only for destructive actions, never for state or emphasis. */
    override val Destructive = Color(0xFFFF453A)

    /** Higher-contrast variants for the system "high contrast" / "increase contrast" setting.
     *  Brighter muted text and a lighter border so secondary text and dividers stay legible. */
    object HighContrast : KraftPalette {
        override val Ground = Color(0xFF000000)
        override val Surface = Color(0xFF0A1220)
        override val SurfaceAlt = Color(0xFF1B2C48)
        override val Ink = Color(0xFFFFFFFF)
        override val Muted = Color(0xFFC5D2E6)   // 13.74:1 on black
        override val Accent = Color(0xFFFFD08A)
        override val Border = Color(0xFF5B7396)
        override val Hairline = Color(0xFF5B7396)
        override val Destructive = Color(0xFFFF6B5E)
    }
}
