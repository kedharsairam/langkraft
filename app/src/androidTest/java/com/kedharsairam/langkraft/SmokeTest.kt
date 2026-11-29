package com.kedharsairam.langkraft

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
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
        rule.onAllNodesWithText("Languages").assertCountEquals(2)
        rule.onNodeWithText("Ready").assertIsDisplayed()
    }

    @Test fun tabs_navigateToTheirSections() {
        rule.onAllNodesWithText("Hard")[0].performClick()
        rule.onNodeWithText("No hard phrases yet").assertIsDisplayed()

        rule.onAllNodesWithText("Options")[0].performClick()
        rule.onNodeWithText("Reference").assertIsDisplayed()
        rule.onNodeWithText("Accessibility").assertIsDisplayed()

        rule.onAllNodesWithText("Search")[0].performClick()
        rule.onNodeWithContentDescription("Search phrases").assertIsDisplayed()
    }
}
