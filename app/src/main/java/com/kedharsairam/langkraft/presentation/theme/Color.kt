package com.kedharsairam.langkraft.presentation.theme

import androidx.compose.ui.graphics.Color

// Locked Neo-Brutalism dark tokens (data/shared-kb/neo-brutalism-system.md §3-4).
// Measured after the token swap: Ink 17.42:1, Muted 5.55:1, Accent 11.39:1 on Ground.
interface KraftPalette {
    val Ground: Color; val Surface: Color; val SurfaceAlt: Color; val Ink: Color
    val Muted: Color; val Accent: Color; val Border: Color; val Hairline: Color
    val Destructive: Color
}

object LangColors : KraftPalette {
    override val Ground = Color(0xFF0B0B0C)
    override val Surface = Color(0xFF141416)          // raised card — always with a border
    override val SurfaceAlt = Color(0xFF1C1C1E)       // inset well / selected row
    override val Ink = Color(0xFFF2F1EE)
    override val Muted = Color(0xFF888888)            // 5.55:1 on ground — AA at 12sp+
    override val Accent = Color(0xFFE5C07B)           // the one permitted LangKraft accent
    override val Border = Color(0xFFF2F1EE)           // 2dp ink border is the separator
    override val Hairline = Color(0xFF2A2A2C)         // decorative only, never a state boundary

    /** Apple system red — used only for destructive actions, never for state or emphasis. */
    override val Destructive = Color(0xFFFF453A)

    /** Higher-contrast variants for the system "high contrast" / "increase contrast" setting.
     *  Brighter muted text and a lighter border so secondary text and dividers stay legible. */
    object HighContrast : KraftPalette {
        override val Ground = Color(0xFF000000)
        override val Surface = Color(0xFF141416)
        override val SurfaceAlt = Color(0xFF242426)
        override val Ink = Color(0xFFFFFFFF)
        override val Muted = Color(0xFFC5D2E6)
        override val Accent = Color(0xFFFFD08A)
        override val Border = Color(0xFFFFFFFF)
        override val Hairline = Color(0xFF5B7396)
        override val Destructive = Color(0xFFFF6B5E)
    }
}
