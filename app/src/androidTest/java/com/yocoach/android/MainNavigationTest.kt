package com.yocoach.android

import androidx.compose.ui.test.assertExists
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
        composeRule.onNodeWithText("YO! COACH").assertExists()

        composeRule.onNodeWithContentDescription("Train").performClick()
        composeRule.onNodeWithText("Training").assertExists()

        composeRule.onNodeWithContentDescription("Nutrition").performClick()
        composeRule.onNodeWithText("Your food diary").assertExists()

        composeRule.onNodeWithContentDescription("Progress").performClick()
        composeRule.onNodeWithText("Your history, measured over time.").assertExists()

        composeRule.onNodeWithContentDescription("Profile").performClick()
        composeRule.onNodeWithText("Your profile").assertExists()

        composeRule.onNodeWithContentDescription("Home").performClick()
        composeRule.onNodeWithText("YO! COACH").assertExists()
    }
}
