package com.kedharsairam.langkraft.presentation.theme

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Null = follow the system; true/false = explicit in-app override from PreferencesViewModel. */
val LocalReduceMotionOverride = compositionLocalOf<Boolean?> { null }

/**
 * Reduce Motion = explicit in-app override when present, otherwise the system animator scale.
 * 0 means the user asked for reduced motion; HIG requires dropping slides/scales, not shortening.
 */
private fun systemReduceMotion(context: android.content.Context): Boolean = try {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
} catch (e: Exception) {
    false
}

/** Reduce Motion = explicit in-app override when present, otherwise the observed system setting. */
@Composable
fun rememberReduceMotion(): Boolean =
    LocalReduceMotionOverride.current ?: rememberReduceMotionAsState()

/**
 * Observe the system animator scale as state. A ContentObserver is required: reading the setting
 * once at composition misses a change made while the app is open.
 */
@Composable
fun rememberReduceMotionAsState(): Boolean {
    val context = LocalContext.current
    val state = remember(context) { mutableStateOf(systemReduceMotion(context)) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                state.value = systemReduceMotion(context)
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        context.contentResolver.registerContentObserver(uri, false, observer)
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    return state.value
}

/** The app's single motion vocabulary, derived from Apple's documented API defaults. */
object LgMotion {
    const val PRESS = 100
    const val FEEDBACK = 150
    const val CONTENT = 150
    const val DISCLOSURE = 150
    const val ROUTE = 150
}

/** Tween that collapses to an instant change under Reduce Motion. */
@Composable
fun <T> lgTween(ms: Int): AnimationSpec<T> =
    if (rememberReduceMotion()) snap() else tween(ms)

/** Flat, short press tween — no spring, no bounce. */
@Composable
fun <T> lgSpring(): AnimationSpec<T> =
    if (rememberReduceMotion()) snap() else tween(LgMotion.PRESS)

// --- Pure helpers for transition lambdas (which are not composable scopes) ---
// Capture rememberReduceMotion() in the enclosing composable and pass the boolean in.

/** Fade-only enter when motion is reduced; otherwise fade + directional slide. */
fun enterHorizontal(ms: Int, fromRight: Boolean, reduce: Boolean): EnterTransition =
    if (reduce) fadeIn(snap()) else fadeIn(tween(ms))

/** Fade-only exit when motion is reduced; otherwise fade + directional slide. */
fun exitHorizontal(ms: Int, toRight: Boolean, reduce: Boolean): ExitTransition =
    if (reduce) fadeOut(snap()) else fadeOut(tween(ms))

/** Small directional slide for stepper content; fade-only under Reduce Motion. */
fun enterStep(reduce: Boolean, forward: Boolean): EnterTransition =
    if (reduce) fadeIn(snap()) else fadeIn(tween(LgMotion.CONTENT))

fun exitStep(reduce: Boolean, forward: Boolean): ExitTransition =
    if (reduce) fadeOut(snap()) else fadeOut(tween(LgMotion.FEEDBACK))

/** Vertical list-item enter; fade-only under Reduce Motion. */
fun enterVertical(ms: Int, reduce: Boolean): EnterTransition =
    if (reduce) fadeIn(snap()) else fadeIn(tween(ms))

fun exitVertical(ms: Int, reduce: Boolean): ExitTransition =
    if (reduce) fadeOut(snap()) else fadeOut(tween(ms))
