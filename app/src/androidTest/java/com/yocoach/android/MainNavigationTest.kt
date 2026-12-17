package com.yocoach.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodes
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
        // Exercise first-run setup on a clean install. If the same emulator is
        // reused for a later run, preserve the completed profile and continue with
        // the navigation checks rather than failing because onboarding was persisted.
        val ageGateVisible = composeRule.onAllNodesWithText("Welcome to Yo! Coach")
            .fetchSemanticsNodes().isNotEmpty()
        if (ageGateVisible) {
            composeRule.onNodeWithText("Welcome to Yo! Coach").assertIsDisplayed()
            composeRule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("25")
            composeRule.onNodeWithText("Continue").performClick()

            composeRule.onNodeWithText("Let's set up Yo! Coach").assertIsDisplayed()
            composeRule.onNodeWithText("Continue").performClick()
            composeRule.onNodeWithText("Where will you train?").assertIsDisplayed()
            composeRule.onNodeWithText("Continue").performClick()
            composeRule.onNodeWithText("A safe start matters").assertIsDisplayed()
            composeRule.onAllNodes(isToggleable()).onFirst().performClick()
            composeRule.onNodeWithText("Finish setup").performClick()
        }

        composeRule.onNodeWithText("YO! COACH").assertIsDisplayed()

        composeRule.onNodeWithText("Train").performClick()
        composeRule.onNodeWithText("Training").assertIsDisplayed()

        composeRule.onNodeWithText("Nutrition").performClick()
        composeRule.onNodeWithText("Your food diary").assertIsDisplayed()

        composeRule.onNodeWithText("Progress").performClick()
        composeRule.onNodeWithText("Your history, measured over time.").assertIsDisplayed()

        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Your profile").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Reminders are optional. On Android 13 and newer, Android will ask for notification permission when you save an enabled reminder. You can deny or later revoke that permission in system settings; your training and food diary will continue to work."
        ).assertIsDisplayed()

        composeRule.onNodeWithText("Coach").performClick()
        composeRule.onNodeWithText("Your coach").assertIsDisplayed()
        composeRule.onNodeWithText("AI connection not active yet").assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("YO! COACH").assertIsDisplayed()
    }
}
