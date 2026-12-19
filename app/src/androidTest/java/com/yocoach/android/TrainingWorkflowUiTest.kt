package com.yocoach.android

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.repository.WorkoutExerciseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TrainingWorkflowUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun programmeToCompletedHistoryJourneyUnlocksOneSetAtATime() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = DatabaseProvider.get(context)
        val programmeName = "UI Journey ${System.currentTimeMillis()}"
        var createdProgrammeId: String? = null
        var activeSessionId: String? = null

        try {
        val ageGateVisible = composeRule.onAllNodesWithText("Welcome to Yo! Coach")
            .fetchSemanticsNodes().isNotEmpty()
        if (ageGateVisible) {
            composeRule.onNodeWithText("Welcome to Yo! Coach").assertIsDisplayed()
            composeRule.onNode(hasSetTextAction()).performTextInput("25")
            composeRule.onNodeWithText("Continue").performClick()
        }
        val onboardingVisible = composeRule.onAllNodesWithText("Let's set up Yo! Coach")
            .fetchSemanticsNodes().isNotEmpty()
        if (onboardingVisible) {
            composeRule.onNodeWithText("Let's set up Yo! Coach").assertIsDisplayed()
            composeRule.onNodeWithText("Continue").performClick()
            composeRule.onNodeWithText("Where will you train?").assertIsDisplayed()
            composeRule.onNodeWithText("Continue").performClick()
            composeRule.onNodeWithText("A safe start matters").assertIsDisplayed()
            composeRule.onNode(isToggleable()).performClick()
            composeRule.onNodeWithText("Finish setup").performClick()
        }

        composeRule.onNodeWithText("Train").performClick()
        composeRule.onNodeWithText("Training").assertIsDisplayed()
        val exerciseId = "chest_machine_press"
        composeRule.onNodeWithTag("programme-location-GYM").performScrollTo()
        composeRule.onNodeWithTag("programme-location-GYM").performClick()
        composeRule.onNodeWithTag("programme-exercise-search").performScrollTo()
        composeRule.onNodeWithTag("programme-exercise-search").performTextClearance()
        composeRule.onNodeWithTag("programme-exercise-search").performTextInput("Machine Chest Press")
        composeRule.waitUntil(30_000) {
            runCatching {
                composeRule.onNodeWithTag("programme-exercise-add-$exerciseId").assertIsEnabled()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("programme-exercise-add-$exerciseId").performScrollTo()
        composeRule.onNodeWithTag("programme-exercise-add-$exerciseId").performClick()
        composeRule.onNodeWithTag("programme-exercise-sets-$exerciseId").performScrollTo()
        composeRule.onNodeWithTag("programme-exercise-sets-$exerciseId").performTextClearance()
        composeRule.onNodeWithTag("programme-exercise-sets-$exerciseId").performTextInput("2")
        composeRule.onNodeWithTag("programme-exercise-rest-$exerciseId").performScrollTo()
        composeRule.onNodeWithTag("programme-exercise-rest-$exerciseId").performTextClearance()
        composeRule.onNodeWithTag("programme-exercise-rest-$exerciseId").performTextInput("300")
        composeRule.onNodeWithTag("programme-name").performScrollTo()
        composeRule.onNodeWithTag("programme-name").performTextClearance()
        composeRule.onNodeWithTag("programme-name").performTextInput(programmeName)
        composeRule.onNodeWithTag("programme-save").performScrollTo()
        composeRule.onNodeWithTag("programme-save").performClick()

        val programme = withTimeout(30_000) {
            database.programmeDao().observeAllProgrammes().first { programmes ->
                programmes.any { it.name == programmeName }
            }.first { it.name == programmeName }
        }
        createdProgrammeId = programme.id
        val fullDetailsTag = "programme-full-details-${programme.id}"
        composeRule.onNodeWithTag(fullDetailsTag).performScrollTo()
        composeRule.onNodeWithTag(fullDetailsTag).performClick()
        composeRule.onNodeWithText("Programme details").assertIsDisplayed()
        composeRule.onNodeWithText(programmeName).assertIsDisplayed()
        composeRule.onNodeWithText("Machine Chest Press").assertIsDisplayed()
        composeRule.onNodeWithText("2 sets · 8–12 reps · 300s rest").assertIsDisplayed()
        composeRule.onNodeWithText("Return to Train").performClick()
        waitForTag("programme-start-${programme.id}")
        composeRule.onNodeWithTag("programme-start-${programme.id}").performScrollTo()
        composeRule.onNodeWithTag("programme-start-${programme.id}").performClick()
        val session = withTimeout(30_000) {
            database.workoutSessionDao().observeAll().first { sessions ->
                sessions.any { it.programmeId == programme.id && it.status == "IN_PROGRESS" }
            }.first { it.programmeId == programme.id && it.status == "IN_PROGRESS" }
        }
        activeSessionId = session.id
        val exerciseRepository = WorkoutExerciseRepository(
            database.exerciseCatalogDao(),
            database.trainingSessionDao()
        )
        val exercise = withTimeout(30_000) {
            exerciseRepository.observeExercises(session.id).first { it.isNotEmpty() }.single()
        }
        val sets = withTimeout(30_000) {
            exerciseRepository.observeSets(exercise.id).first { it.size == 2 }
        }
        val firstSet = sets.first { it.setNumber == 1 }
        val secondSet = sets.first { it.setNumber == 2 }
        waitForTag("workout-set-complete-${firstSet.id}")

        composeRule.onNodeWithTag("workout-set-reps-${firstSet.id}").performScrollTo()
        composeRule.onNodeWithTag("workout-set-reps-${firstSet.id}").performTextClearance()
        composeRule.onNodeWithTag("workout-set-reps-${firstSet.id}").performTextInput("10")
        composeRule.onNodeWithTag("workout-set-complete-${firstSet.id}").performScrollTo()
        composeRule.onNodeWithTag("workout-set-complete-${firstSet.id}").performClick()
        withTimeout(30_000) {
            exerciseRepository.observeSets(exercise.id).first { current ->
                current.any { it.id == firstSet.id && it.isCompleted }
            }
        }
        waitForText("Rest timer")
        composeRule.onNodeWithText("Rest timer").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("workout-set-complete-${secondSet.id}").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("rest-timer-skip").performClick()
        waitForTag("workout-set-complete-${secondSet.id}")

        composeRule.onNodeWithTag("workout-set-reps-${secondSet.id}").performScrollTo()
        composeRule.onNodeWithTag("workout-set-reps-${secondSet.id}").performTextClearance()
        composeRule.onNodeWithTag("workout-set-reps-${secondSet.id}").performTextInput("10")
        composeRule.onNodeWithTag("workout-set-complete-${secondSet.id}").performScrollTo()
        composeRule.onNodeWithTag("workout-set-complete-${secondSet.id}").performClick()
        withTimeout(30_000) {
            exerciseRepository.observeSets(exercise.id).first { current ->
                current.any { it.id == secondSet.id && it.isCompleted }
            }
        }
        waitForText("All sets complete. Exercise finished.")
        composeRule.onNodeWithText("All sets complete. Exercise finished.").assertIsDisplayed()

        composeRule.onNodeWithTag("workout-finish-${session.id}").performScrollTo()
        composeRule.onNodeWithTag("workout-finish-${session.id}").performClick()
        withTimeout(30_000) {
            database.workoutSessionDao().observeAll().first { sessions ->
                sessions.any { it.id == session.id && it.status == "COMPLETED" }
            }
        }
        waitForAnyText("Achievement unlocked", "Achievements unlocked", "Workout history")
        val achievementDialogVisible =
            composeRule.onAllNodesWithText("Achievement unlocked").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("Achievements unlocked").fetchSemanticsNodes().isNotEmpty()
        if (achievementDialogVisible) composeRule.onNodeWithText("Continue").performClick()
        waitForText("Workout history")
        composeRule.onNodeWithText("Workout history").performScrollTo()
        composeRule.onNodeWithText("Workout history").assertIsDisplayed()
        waitForTag("workout-history-details-${session.id}")
        composeRule.onNodeWithTag("workout-history-details-${session.id}").performScrollTo()
        composeRule.onNodeWithTag("workout-history-details-${session.id}").performClick()
        waitForText("Set 1: 10 reps")
        composeRule.onNodeWithText("Set 1: 10 reps").performScrollTo()
        composeRule.onNodeWithText("Set 1: 10 reps").assertIsDisplayed()
        composeRule.onNodeWithText("Set 2: 10 reps").performScrollTo()
        composeRule.onNodeWithText("Set 2: 10 reps").assertIsDisplayed()
        } finally {
            activeSessionId?.let { database.workoutSessionDao().cancelIfInProgress(it) }
            // The app database is persistent across instrumentation methods. Remove every
            // session created by this uniquely named test programme, including completed
            // history, so reruns cannot inflate dashboards or achievement counts.
            val programmeIds = database.programmeDao().observeAllProgrammes().first()
                .filter { it.name == programmeName || it.id == createdProgrammeId }
                .map { it.id }
            val sql = database.openHelper.writableDatabase
            programmeIds.forEach { programmeId ->
                val sessions = database.workoutSessionDao().observeForProgramme(programmeId).first()
                sessions.forEach { session ->
                    database.workoutSessionDao().cancelIfInProgress(session.id)
                    sql.execSQL(
                        "DELETE FROM workout_sets WHERE sessionExerciseId IN (SELECT id FROM workout_session_exercises WHERE sessionId = ?)",
                        arrayOf(session.id)
                    )
                    sql.execSQL("DELETE FROM workout_session_exercises WHERE sessionId = ?", arrayOf(session.id))
                    sql.execSQL("DELETE FROM workout_sessions WHERE id = ?", arrayOf(session.id))
                }
                database.programmeDao().deleteProgrammeExercises(programmeId)
                database.programmeDao().deleteProgramme(programmeId)
            }
        }
    }

    private fun waitForTag(tag: String) {
        composeRule.waitUntil(30_000) {
            runCatching {
                composeRule.onNodeWithTag(tag).fetchSemanticsNode()
                true
            }.getOrDefault(false)
        }
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(30_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForAnyText(vararg texts: String) {
        composeRule.waitUntil(30_000) {
            texts.any { composeRule.onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        }
    }
}
