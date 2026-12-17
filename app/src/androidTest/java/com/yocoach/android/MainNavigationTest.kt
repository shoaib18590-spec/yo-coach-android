package com.yocoach.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class MainNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigationOpensEveryPrimaryScreen() {
        composeRule.onNodeWithText("YO! COACH").assertIsDisplayed()
        composeRule.onNodeWithText("Weekly workout checklist").assertIsDisplayed()
        composeRule.onNodeWithText("0 of 4 workouts completed").assertIsDisplayed()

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
    @Test
    fun tappingTodayPlansAWorkoutAndMarksItIncomplete() {
        val today = LocalDate.now()
        val before = "${today.dayOfWeek.name.lowercase()}, ${today.dayOfMonth}, rest. Tap to toggle planned workout."
        val after = "${today.dayOfWeek.name.lowercase()}, ${today.dayOfMonth}, incomplete. Tap to toggle planned workout."

        composeRule.onNode(hasContentDescription(before)).performClick()
        composeRule.onNode(hasContentDescription(after)).assertIsDisplayed()
    }

}
