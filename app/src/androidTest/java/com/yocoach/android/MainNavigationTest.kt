package com.yocoach.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class MainNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigationOpensEveryPrimaryScreenAfterFirstRunSetup() {
        // CI installs the app into a clean emulator. Exercise the real first-run
        // path instead of assuming an adult profile and completed onboarding exist.
        composeRule.onNodeWithText("Welcome to Yo! Coach").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextInput("25")
        composeRule.onNodeWithText("Continue").performClick()

        composeRule.onNodeWithText("Let's set up Yo! Coach").assertIsDisplayed()
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("Where will you train?").assertIsDisplayed()
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("A safe start matters").assertIsDisplayed()
        composeRule.onNode(isToggleable()).performClick()
        composeRule.onNodeWithText("Finish setup").performClick()

        composeRule.onNodeWithText("YO! COACH").assertIsDisplayed()

        composeRule.onNodeWithText("Train").performClick()
        composeRule.onNodeWithText("Training").assertIsDisplayed()

        composeRule.onNodeWithText("Nutrition").performClick()
        composeRule.onNodeWithText("Your food diary").assertIsDisplayed()

        composeRule.onNodeWithText("Progress").performClick()
        composeRule.onNodeWithText("Your history, measured over time.").assertIsDisplayed()

        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Your profile").assertIsDisplayed()

        composeRule.onNodeWithText("Coach").performClick()
        composeRule.onNodeWithText("Your coach").assertIsDisplayed()
        composeRule.onNodeWithText("AI connection not active yet").assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("YO! COACH").assertIsDisplayed()
    }
}
