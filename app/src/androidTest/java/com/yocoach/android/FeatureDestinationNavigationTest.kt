package com.yocoach.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import com.yocoach.android.data.local.DatabaseProvider
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import com.yocoach.android.data.settings.WeeklyWorkoutPlanPreferences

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
        composeRule.onNodeWithTag("home-open-stats").performClick()
        waitForText("Your saved records, not estimates.")

        composeRule.onNodeWithTag("nav-home").performClick()
        waitForText("Home stats")
        composeRule.onNodeWithTag("home-open-recovery").performClick()
        waitForText("A quick snapshot of how you feel today.")

        composeRule.onNodeWithText("Home").performClick()
        waitForText("Calendar")
        composeRule.onNodeWithTag("home-open-calendar").performClick()
        waitForText("Browse sessions recorded on this device.")

        composeRule.onNodeWithText("Home").performClick()
        waitForText("History")
        composeRule.onNodeWithTag("home-open-history").performClick()
        waitForText("Open a saved session to inspect exercises and sets.")

        composeRule.onNodeWithText("Home").performClick()
        waitForText("Exercises")
        composeRule.onNodeWithTag("home-open-exercises").performClick()
        waitForText("Search and filter reviewed exercises.")
    }


    @Test
    fun workoutCalendarCanPlanAndUnplanAnEmptyDate() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val database = DatabaseProvider.get(context)
        val today = LocalDate.now()
        val month = java.time.YearMonth.from(today)
        val candidate = (1..month.lengthOfMonth()).map { month.atDay(it) }.firstOrNull { date ->
            database.workoutSessionDao().observeBetweenDates(date.toString(), date.toString()).first()
                .none { it.status == "COMPLETED" || it.status == "IN_PROGRESS" || it.status == "PAUSED" }
        }
        assertTrue("The test month needs one date without a protected workout", candidate != null)
        val selectedDate = candidate!!
        val wasPlanned = selectedDate in WeeklyWorkoutPlanPreferences.plannedDates(context)
        if (wasPlanned) WeeklyWorkoutPlanPreferences.toggle(context, selectedDate)
        try {
            composeRule.onNodeWithText("Calendar").performClick()
            waitForText("Browse completed sessions, active workouts and your planned training days.")
            composeRule.onNodeWithTag("workout-calendar-day-$selectedDate").performClick()
            composeRule.onNodeWithText("Plan a workout").performClick()
            waitForText("Workout planned")
            composeRule.onNodeWithText("Remove planned workout").performClick()
            waitForText("Rest day")
        } finally {
            if (wasPlanned) WeeklyWorkoutPlanPreferences.toggle(context, selectedDate)
        }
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
        waitForText("Machine Chest Press")
        composeRule.onNodeWithText("How to perform it").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Sit in the machine with your back flat against the pad.")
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
    fun mealPlannerCanCreateAndDisplayAPlannedMeal() = runBlocking {
        val database = DatabaseProvider.get(ApplicationProvider.getApplicationContext())
        database.plannedMealDao().deleteAll()
        composeRule.activity.getSharedPreferences("yo_coach_meal_planner", 0).edit().clear().putBoolean("room_migration_complete", true).commit()
        composeRule.onNodeWithText("Meal planner").performScrollTo().performClick()
        waitForText("Plan meals by day and meal slot.")
        composeRule.onNodeWithText("Add planned meal").performClick()
        composeRule.onNodeWithText("Meal name").performTextInput("Chicken Karahi")
        composeRule.onNodeWithText("Save meal").performClick()
        waitForText("Chicken Karahi")
        composeRule.onNodeWithText("Remove").performClick()
        waitForText("Delete Chicken Karahi?")
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.onNodeWithText("Chicken Karahi").assertIsDisplayed()
        composeRule.onNodeWithText("Remove").performClick()
        composeRule.onNodeWithText("Delete").performClick()
        waitForText("Nothing planned for this day")
    }

    @Test
    fun homeWidgetPreferencesControlDashboardCards() {
        composeRule.activity.getSharedPreferences("yo_coach_dashboard", 0).edit().putBoolean("show_training", true).commit()
        composeRule.onNodeWithText("Home widgets").performScrollTo().performClick()
        waitForText("Configure supported in-app dashboard cards.")
        composeRule.onNodeWithTag("home-widget-training").performClick()
        composeRule.onNodeWithTag("nav-home").performClick()
        composeRule.onNodeWithText("Training today").assertDoesNotExist()
        composeRule.onNodeWithText("Home widgets").performScrollTo().performClick()
        composeRule.onNodeWithTag("home-widget-training").performClick()
    }

    @Test
    fun rateAppDestinationIsOptionalAndDoesNotAutoLaunchStore() {
        composeRule.onNodeWithText("Rate the app").performScrollTo().performClick()
        waitForText("Feedback is optional. You can keep using the app without rating it.")
        composeRule.onNodeWithText("Open Google Play").assertIsDisplayed()
    }

}
