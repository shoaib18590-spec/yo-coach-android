package com.yocoach.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MainNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun completeSetup() {
        composeRule.completeFirstRunSetupIfNeeded()
    }

    @Test
    fun bottomNavigationOpensEveryPrimaryScreen() {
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
        composeRule.onNodeWithText("Your AI connections").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("YO! COACH").assertIsDisplayed()
    }
}
