package com.kedharsairam.langkraft

import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import com.kedharsairam.langkraft.presentation.theme.enterHorizontal
import com.kedharsairam.langkraft.presentation.theme.enterStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Reduce Motion must degrade a slide to a fade, not merely shorten it. */
class MotionTest {
    @Test fun reducedRouteTransitionIsFadeOnly() {
        assertEquals(fadeIn(snap()), enterHorizontal(350, fromRight = true, reduce = true))
    }

    @Test fun normalRouteTransitionIsDirectional() {
        assertNotEquals(fadeIn(snap()), enterHorizontal(350, fromRight = true, reduce = false))
        assertEquals(fadeIn(snap()), enterHorizontal(350, fromRight = true, reduce = true))
    }

    @Test fun reducedStepTransitionIsFadeOnly() {
        assertEquals(fadeIn(snap()), enterStep(reduce = true, forward = true))
    }
}
