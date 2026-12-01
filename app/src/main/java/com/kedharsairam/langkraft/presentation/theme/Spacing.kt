package com.kedharsairam.langkraft.presentation.theme

import androidx.compose.ui.unit.dp

/** LangKraft geometry: 8pt rhythm, one 14dp radius, quiet borders, 48dp minimum tap targets. */
object Spacing {
    val Xs = 4.dp
    val S = 8.dp
    val M = 16.dp
    val L = 24.dp
    val Xl = 32.dp
    val Screen = 16.dp
    val MinTap = 48.dp
    val MinTarget = 56.dp
    val Border = 1.dp
    val Hairline = 1.dp
    val Radius = 14.dp
    val CardRadius = 14.dp
    /** Measured 2026-12-02 on the Pixel 8a (420 dpi). Pill outline starts at y=2140 of 2400.
     *  Reserve is chosen per screen: dense lists need 132dp, ordinary lists clear at 104dp,
     *  and fixed action rows get their own values. */
    val BarReserve = 104.dp
    val BarReserveDense = 132.dp
    val BarReserveLesson = 128.dp
    val BarReserveBriefing = 120.dp
}
