package com.yocoach.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class MainNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigationOpensEveryPrimaryScreen() {
        composeRule.onNodeWithText("YO! COACH").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Train", useUnmergedTree = true).performClick()
        composeRule.onNodeWithText("Training").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Nutrition", useUnmergedTree = true).performClick()
        composeRule.onNodeWithText("Your food diary").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Progress", useUnmergedTree = true).performClick()
        composeRule.onNodeWithText("Your history, measured over time.").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Profile", useUnmergedTree = true).performClick()
        composeRule.onNodeWithText("Your profile").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Coach", useUnmergedTree = true).performClick()
        composeRule.onNodeWithText("Your coach").assertIsDisplayed()
        composeRule.onNodeWithText("AI connection not active yet").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Home", useUnmergedTree = true).performClick()
        composeRule.onNodeWithText("YO! COACH").assertIsDisplayed()
    }
}
