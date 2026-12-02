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
        // PixelCopy works on hardware devices but is unreliable on emulators; keep the pixel
        // assertion where it works and fall back to a layout assertion in CI.
        val image = try {
            rule.onRoot().captureToImage()
        } catch (e: Throwable) {
            println("PixelCopy unavailable (${e.message}); using layout assertion")
            null
        }
        if (image != null) {
            val bitmap = image.asAndroidBitmap()
            assertTrue("captured width", bitmap.width > 100)
            assertTrue("captured height", bitmap.height > 100)
            val centre = bitmap.getPixel(bitmap.width / 2, bitmap.height / 3)
            assertTrue("centre pixel should not be transparent", (centre shr 24) != 0)
        } else {
            val root = rule.onRoot().fetchSemanticsNode()
            assertTrue("root width", root.size.width > 100)
            assertTrue("root height", root.size.height > 100)
            assertTrue("content still composed",
                rule.onAllNodesWithText("Emergency phrases").fetchSemanticsNodes().isNotEmpty())
        }
    }
}
