package com.yocoach.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class MainNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigationOpensEveryPrimaryScreen() {
        if (composeRule.onAllNodesWithText("Save and continue").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithText("Save and continue").performScrollTo().performClick()
        }
        composeRule.onNodeWithText("YO! COACH").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Train").performClick()
        composeRule.onNodeWithText("Training").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Nutrition").performClick()
        composeRule.onNodeWithText("Your food diary").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Progress").performClick()
        composeRule.onNodeWithText("Your history, measured over time.").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Profile").performClick()
        composeRule.onNodeWithText("Your profile").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Coach").performClick()
        composeRule.onNodeWithText("Your coach").assertIsDisplayed()
        composeRule.onNodeWithText("Your AI connections").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Home").performClick()
        composeRule.onNodeWithText("YO! COACH").assertIsDisplayed()
    }
}
