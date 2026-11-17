package com.excuselab.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** End-to-end navigation through the real app: home → category → generator → back. */
@RunWith(AndroidJUnit4::class)
class ExcuseLabNavigationTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun categoryArgumentReachesGeneratorAndBackReturns() {
        compose.onNodeWithTag("situations").performScrollToNode(hasText("Missed a meeting"))
        compose.onAllNodesWithText("Missed a meeting").onFirst().performClick()
        compose.onNodeWithText("Pick a tone").assertIsDisplayed()
        compose.onNodeWithText("Missed a meeting").assertIsDisplayed()

        compose.onNodeWithText("Dramatic").performClick()
        compose.onNodeWithText("Generate Excuse").performScrollTo().performClick()

        // The generator screen shows the category passed through the route and the chosen tone.
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Make it worse").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Missed a meeting").assertIsDisplayed()
        compose.onNodeWithText("Dramatic").assertIsDisplayed()

        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Pick a tone").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Dramatic").assertIsSelected()

        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithTag("situations").assertIsDisplayed()
        compose.onNodeWithTag("situations").performScrollToNode(hasText("Pick your situation"))
        compose.onNodeWithText("Pick your situation").assertIsDisplayed()
    }

    @Test
    fun settingsAndHistoryOpenFromHome() {
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Appearance").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()

        compose.onNodeWithContentDescription("History").performClick()
        compose.onAllNodesWithText("History").onFirst().assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithTag("situations").assertIsDisplayed()
        compose.onNodeWithTag("situations").performScrollToNode(hasText("Pick your situation"))
        compose.onNodeWithText("Pick your situation").assertIsDisplayed()
    }
}
