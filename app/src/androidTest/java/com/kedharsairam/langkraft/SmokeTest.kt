package com.kedharsairam.langkraft

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Instrumented smoke: the app launches and the four permanent tabs navigate correctly. */
@RunWith(AndroidJUnit4::class)
class SmokeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun home_showsLanguageList() {
        // Asset loading is async and slower on CI; wait for the ready state before asserting.
        rule.waitUntil(timeoutMillis = 15_000) {
            rule.onAllNodesWithText("Emergency phrases").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Emergency phrases").assertExists()
        // Home content is async and the header may be below the fold. Poll until the catalog is
        // ready AND the header is composed, nudging the list each time.
        rule.waitUntil(timeoutMillis = 25_000) {
            if (rule.onAllNodesWithText("Languages").fetchSemanticsNodes().isNotEmpty()) return@waitUntil true
            try {
                rule.onNodeWithTag("homeList").performScrollToNode(hasText("Languages"))
            } catch (e: Throwable) { /* catalog not ready yet */ }
            false
        }
        rule.onAllNodesWithText("Languages").assertCountEquals(1)
        rule.onNodeWithText("Home").assertExists()
    }

    @Test fun tabs_navigateToTheirSections() {
        rule.onAllNodesWithText("Hard")[0].performClick()
        // Hard is a tab root; the top bar title is always present, empty or not.
        rule.onAllNodesWithText("Hard").assertCountEquals(2)

        rule.onAllNodesWithText("Options")[0].performClick()
        // Tab root title is stable; section content may be scrolled out of view.
        rule.onAllNodesWithText("Options").assertCountEquals(2)

        rule.onAllNodesWithText("Search")[0].performClick()
        // Search field is pinned at the top of its tab.
        rule.onNodeWithContentDescription("Search phrases").assertIsDisplayed()
    }
}
