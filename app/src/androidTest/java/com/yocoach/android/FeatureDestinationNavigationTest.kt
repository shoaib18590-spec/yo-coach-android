package com.yocoach.android

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.UUID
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
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("home-open-recovery").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home-open-recovery").assertIsDisplayed().performClick()
        waitForText("A quick snapshot of how you feel today.")

        composeRule.onNodeWithText("Home").performClick()
        waitForText("Calendar")
        composeRule.onNodeWithTag("home-open-calendar").performClick()
        waitForText("Browse completed sessions, active workouts and your planned training days.")

        composeRule.onNodeWithText("Home").performClick()
        waitForText("History")
        composeRule.onNodeWithTag("home-open-history").performClick()
        waitForText("Open a saved session to inspect its exercises and sets.")

        composeRule.onNodeWithText("Home").performClick()
        waitForText("Exercises")
        composeRule.onNodeWithTag("home-open-exercises").performClick()
        waitForText("Choose where you train, then search and filter reviewed exercises.")
    }


    @Test
    fun workoutCalendarTodayShortcutRestoresCurrentDateFollowing() {
        val today = LocalDate.now()
        composeRule.onNodeWithTag("home-open-calendar").performClick()
        waitForText("Browse completed sessions, active workouts and your planned training days.")
        composeRule.onNodeWithText("Previous").performClick()
        composeRule.onNodeWithText("Today").performClick()
        composeRule.onNodeWithText(today.toString()).assertIsDisplayed()
    }

    @Test
    fun workoutCalendarCanPlanAndUnplanAnEmptyDate() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val database = DatabaseProvider.get(context)
        val today = LocalDate.now()
        val month = java.time.YearMonth.from(today)
        val candidate = (1..month.lengthOfMonth()).map { month.atDay(it) }.firstOrNull { date ->
            database.workoutSessionDao().observeBetweenDates(date.toString(), date.toString()).first().isEmpty()
        }
        assertTrue("The test month needs one date without a protected workout", candidate != null)
        val selectedDate = candidate!!
        val wasPlanned = selectedDate in WeeklyWorkoutPlanPreferences.plannedDates(context)
        if (wasPlanned) WeeklyWorkoutPlanPreferences.toggle(context, selectedDate)
        try {
            composeRule.onNodeWithTag("home-open-calendar").performClick()
            waitForText("Workout calendar")
            waitForText("Browse completed sessions, active workouts and your planned training days.")
            composeRule.onNodeWithTag("workout-calendar-day-$selectedDate").performClick()
            composeRule.onNodeWithTag("workout-calendar-plan-toggle").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Plan a workout").performClick()
            // Assert the visible state transition. The button label is driven by
            // the same persisted planned-date state used by the calendar summary.
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithText("Remove planned workout").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("workout-calendar-plan-toggle").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Remove planned workout").assertIsDisplayed()
            assertTrue(
                "The selected date should be saved as a planned workout",
                selectedDate in WeeklyWorkoutPlanPreferences.plannedDates(context)
            )
            composeRule.onNodeWithText("Remove planned workout").performClick()
            waitForText("Rest day")
        } finally {
            if (wasPlanned) WeeklyWorkoutPlanPreferences.toggle(context, selectedDate)
        }
    }

    @Test
    fun workoutSchedulingShowsPausedSessionsAsInProgress() = runBlocking {
        val database = DatabaseProvider.get(ApplicationProvider.getApplicationContext())
        val now = System.currentTimeMillis()
        val today = LocalDate.now().toString()
        val sessionId = UUID.randomUUID().toString()
        database.workoutSessionDao().insert(
            WorkoutSessionEntity(
                id = sessionId,
                programmeId = null,
                programmeName = null,
                sessionName = "Paused schedule acceptance",
                startedAtEpochMillis = now - 60_000L,
                completedAtEpochMillis = null,
                localDate = today,
                status = "PAUSED",
                pausedAtEpochMillis = now
            )
        )
        try {
            composeRule.onNodeWithText("Train").performClick()
            composeRule.onNodeWithText("Schedule workouts").performClick()
            waitForText("Workout scheduling")
            waitForText("Workout in progress")
        } finally {
            database.openHelper.writableDatabase.execSQL(
                "DELETE FROM workout_sessions WHERE id = ?",
                arrayOf(sessionId)
            )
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
    fun exerciseLibraryAppliesSavedHomeAndGymEquipmentRules() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val originalLocation = ProfilePreferences.read(context, "training_location", "GYM")
        try {
            ProfilePreferences.save(context, mapOf("training_location" to "HOME"), emptyMap())
            composeRule.onNodeWithTag("home-open-exercises").performClick()
            waitForText("Home mode: only no-equipment bodyweight exercises are shown.")
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithTag("exercise-library-item-chest_push_up").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("exercise-library-item-chest_push_up").performScrollTo().assertIsDisplayed()
            composeRule.onAllNodesWithTag("exercise-library-item-chest_machine_press").assertCountEquals(0)

            composeRule.onNodeWithTag("exercise-library-location-gym").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("exercise-library-location-gym").performClick()
            composeRule.onNodeWithTag("exercise-library-location-gym").assertIsSelected()
            assertTrue("Selecting Gym should persist the training location", ProfilePreferences.read(context, "training_location") == "GYM")
            composeRule.onNodeWithTag("exercise-library-search").performTextInput("Machine Chest Press")
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithTag("exercise-library-item-chest_machine_press").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("exercise-library-item-chest_machine_press").performScrollTo().assertIsDisplayed()
            assertTrue(ProfilePreferences.read(context, "training_location") == "GYM")

            composeRule.onNodeWithText("At home").performClick()
            composeRule.onNodeWithText("Train").performClick()
            composeRule.onNodeWithTag("programme-location-HOME").performScrollTo().assertIsSelected()
        } finally {
            ProfilePreferences.save(context, mapOf("training_location" to originalLocation), emptyMap())
        }
    }

    @Test
    fun exerciseLibraryOpensPublishedExerciseDetails() {
        composeRule.onNodeWithTag("home-open-exercises").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Machine Chest Press").fetchSemanticsNodes().isNotEmpty()
        }
        // The card may be below the fold; bring it into view before tapping.
        composeRule.onNodeWithTag("exercise-library-item-chest_machine_press").performScrollTo().performClick()
        // The exercise title is also present in the library, so it cannot
        // prove navigation completed. Wait for the details-only subtitle and
        // then for the asynchronously observed catalogue content.
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("exercise-details-screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("exercise-details-screen").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Technique and safety information from the reviewed catalogue."
        ).assertIsDisplayed()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("How to perform it").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("How to perform it").performScrollTo().assertIsDisplayed()
        waitForText("Machine Chest Press")
        composeRule.onNodeWithText("Sit in the machine with your back flat against the pad.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun newUtilityDestinationsAreReachableFromHome() {
        composeRule.onNodeWithText("Home widgets").performScrollTo().performClick()
        waitForText("Configure supported in-app dashboard cards. These are not Android launcher widgets.")
        composeRule.onNodeWithText("Home").performClick()

        composeRule.onNodeWithText("What's new").performScrollTo().performClick()
        waitForText("A short guide to features available in this build.")
        composeRule.onNodeWithText("Home").performClick()

        composeRule.onNodeWithText("Body composition").performScrollTo().performClick()
        waitForText("Enter values from a measurement device or qualified assessment. Yo! Coach never estimates these metrics.")
        composeRule.onNodeWithText("Home").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Your day. Your progress.").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Your day. Your progress.").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Tips & guidance").performScrollTo().performClick()
        waitForText("Practical general education, not a diagnosis or personalised medical plan.")
    }

    @Test
    fun mealPlannerCanCreateAndDisplayAPlannedMeal() = runBlocking {
        val database = DatabaseProvider.get(ApplicationProvider.getApplicationContext())
        database.plannedMealDao().deleteAll()
        composeRule.activity.getSharedPreferences("yo_coach_meal_planner", 0).edit().clear().putBoolean("room_migration_complete", true).commit()
        composeRule.onNodeWithText("Meal planner").performScrollTo().performClick()
        waitForText("Plan meals by day and meal slot. Plans are stored locally; no grocery list is created.")
        composeRule.onNodeWithText("Add planned meal").performClick()
        composeRule.onNodeWithText("Meal name").performTextInput("Chicken Karahi")
        composeRule.onNodeWithText("Save meal").performClick()
        waitForText("Chicken Karahi")
        composeRule.onNodeWithText("Remove").performClick()
        waitForText("Delete Chicken Karahi?")
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.onNodeWithText("Chicken Karahi").assertIsDisplayed()
        composeRule.onNodeWithText("Remove").performClick()
        composeRule.onNodeWithTag("confirm-delete").performClick()
        waitForText("Nothing planned for this day")
    }

    @Test
    fun homeWidgetPreferencesControlDashboardCards() {
        composeRule.activity.getSharedPreferences("yo_coach_dashboard", 0).edit().putBoolean("show_training", true).commit()
        composeRule.onNodeWithText("Home widgets").performScrollTo().performClick()
        waitForText("Configure supported in-app dashboard cards. These are not Android launcher widgets.")
        composeRule.onNodeWithTag("home-widget-training").performClick()
        composeRule.onNodeWithTag("nav-home").performClick()
        assertTrue("Training today should be hidden when its dashboard preference is disabled", composeRule.onAllNodesWithText("Training today").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithText("Home widgets").performScrollTo().performClick()
        composeRule.onNodeWithTag("home-widget-training").performClick()
    }


    @Test
    fun under18ExerciseCatalogueAndWorkoutCreationFailClosed() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val originalAge = ProfilePreferences.read(context, "age", "30")
        try {
            ProfilePreferences.save(context, mapOf("age" to "16"), emptyMap())
            composeRule.onNodeWithTag("home-open-exercises").performClick()
            waitForText("No youth-approved exercises")
            composeRule.onAllNodesWithTag("exercise-library-item-chest_push_up").assertCountEquals(0)

            composeRule.onNodeWithText("Train").performClick()
            waitForText("Training")
            composeRule.onNodeWithText(
                "No exercise has been professionally approved for under-18 use yet.",
                substring = true
            ).performScrollTo().assertIsDisplayed()
            composeRule.onAllNodesWithTag("programme-exercise-add-chest_push_up").assertCountEquals(0)
            composeRule.onAllNodesWithText("Start standalone workout").assertCountEquals(0)
        } finally {
            ProfilePreferences.save(context, mapOf("age" to originalAge), emptyMap())
        }
    }

    @Test
    fun rateAppDestinationIsOptionalAndDoesNotAutoLaunchStore() {
        composeRule.onNodeWithText("Rate the app").performScrollTo().performClick()
        waitForText("Rate Yo! Coach")
        waitForText("Feedback is optional. Google Play decides whether to display its in-app review prompt.")
        composeRule.onNodeWithText("Open Play Store listing").assertIsDisplayed()
    }

}
