package com.kedharsairam.langkraft

import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Layout smoke at whatever font scale the caller sets (1x or 2x). */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun homeRendersNonBlankContent() {
        rule.waitUntil(timeoutMillis = 20_000) {
            rule.onAllNodesWithText("Emergency phrases").fetchSemanticsNodes().isNotEmpty()
        }
        val image = rule.onRoot().captureToImage()
        val bitmap = image.asAndroidBitmap()
        assertTrue("captured width", bitmap.width > 100)
        assertTrue("captured height", bitmap.height > 100)
        val centre = bitmap.getPixel(bitmap.width / 2, bitmap.height / 3)
        assertTrue("centre pixel should not be transparent", (centre shr 24) != 0)
    }
}
