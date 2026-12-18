package com.yocoach.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class FeatureDestinationNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun completeSetup() {
        composeRule.completeFirstRunSetupIfNeeded()
    }

    @Test
    fun homeShortcutsOpenStatsRecoveryCalendarHistoryAndLibrary() {
        composeRule.onNodeWithText("Home stats").performClick()
        composeRule.onNodeWithText("Your saved records, not estimates.").assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Recovery").performClick()
        composeRule.onNodeWithText("A quick snapshot of how you feel today.").assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Calendar").performClick()
        composeRule.onNodeWithText("Browse sessions recorded on this device.").assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("History").performClick()
        composeRule.onNodeWithText("Open a saved session to inspect exercises and sets.").assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Exercises").performClick()
        composeRule.onNodeWithText("Search and filter reviewed exercises.").assertIsDisplayed()
    }
    @Test
    fun exerciseLibraryOpensPublishedExerciseDetails() {
        composeRule.onNodeWithText("Exercises").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Machine Chest Press").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Machine Chest Press").performClick()
        composeRule.onNodeWithText("How to perform it").assertIsDisplayed()
        composeRule.onNodeWithText("Press the handles forward while keeping your shoulders comfortable.").assertIsDisplayed()
    }

}