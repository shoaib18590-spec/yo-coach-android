package com.yocoach.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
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

    private fun waitForText(text: String) {
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(text).assertIsDisplayed()
    }

    @Test
    fun homeShortcutsOpenStatsRecoveryCalendarHistoryAndLibrary() {
        composeRule.onNodeWithText("Home stats").performClick()
        waitForText("Your saved records, not estimates.")

        composeRule.onNodeWithText("Home").performClick()
        waitForText("Home stats")
        composeRule.onNodeWithText("Recovery").performClick()
        waitForText("A quick snapshot of how you feel today.")

        composeRule.onNodeWithText("Home").performClick()
        waitForText("Calendar")
        composeRule.onNodeWithText("Calendar").performClick()
        waitForText("Browse sessions recorded on this device.")

        composeRule.onNodeWithText("Home").performClick()
        waitForText("History")
        composeRule.onNodeWithText("History").performClick()
        waitForText("Open a saved session to inspect exercises and sets.")

        composeRule.onNodeWithText("Home").performClick()
        waitForText("Exercises")
        composeRule.onNodeWithText("Exercises").performClick()
        waitForText("Search and filter reviewed exercises.")
    }


    @Test
    fun coachSuggestedTopicsPrefillEditableMessage() {
        composeRule.onNodeWithText("Coach").performClick()
        waitForText("Your coach")
        composeRule.onNodeWithText("Suggested topics").performClick()
        waitForText("Choose a starting point. You can edit the message before sending it.")
        composeRule.onNodeWithText("Training").performClick()
        waitForText("Message your coach")
        composeRule.onNodeWithText("I would like help with training.").assertIsDisplayed()
    }

    @Test
    fun exerciseLibraryOpensPublishedExerciseDetails() {
        composeRule.onNodeWithText("Exercises").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Machine Chest Press").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Machine Chest Press").performClick()
        waitForText("Exercise details")
        composeRule.onNodeWithText("How to perform it").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Press the handles forward while keeping your shoulders comfortable.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun newUtilityDestinationsAreReachableFromHome() {
        composeRule.onNodeWithText("Home widgets").performScrollTo().performClick()
        waitForText("Configure supported in-app dashboard cards.")
        composeRule.onNodeWithText("Home").performClick()

        composeRule.onNodeWithText("What's new").performScrollTo().performClick()
        waitForText("A short guide to features available in this build.")
        composeRule.onNodeWithText("Home").performClick()

        composeRule.onNodeWithText("Body composition").performScrollTo().performClick()
        waitForText("Only measured values from you or a supported connected source belong here.")
        composeRule.onNodeWithText("Home").performClick()

        composeRule.onNodeWithText("Tips & guidance").performScrollTo().performClick()
        waitForText("Practical general education, not a diagnosis or personalised medical plan.")
    }

    @Test
    fun mealPlannerCanCreateAndDisplayAPlannedMeal() {
        composeRule.onNodeWithText("Meal planner").performScrollTo().performClick()
        waitForText("Plan meals by day and meal slot.")
        composeRule.onNodeWithText("Meal name").performTextInput("Chicken Karahi")
        composeRule.onNodeWithText("Add planned meal").performClick()
        waitForText("Chicken Karahi")
    }

    @Test
    fun rateAppDestinationIsOptionalAndDoesNotAutoLaunchStore() {
        composeRule.onNodeWithText("Rate the app").performScrollTo().performClick()
        waitForText("Feedback is optional. You can keep using the app without rating it.")
        composeRule.onNodeWithText("Open Google Play").assertIsDisplayed()
    }

}
