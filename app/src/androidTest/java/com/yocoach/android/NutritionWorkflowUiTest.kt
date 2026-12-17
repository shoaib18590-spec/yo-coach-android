package com.yocoach.android

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.DatabaseProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class NutritionWorkflowUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun ensureFirstRunComplete() {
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
    }

    private fun openNutrition() {
        ensureFirstRunComplete()
        composeRule.onNodeWithText("Nutrition").performClick()
        composeRule.onNodeWithText("Your food diary").assertIsDisplayed()
    }

    @Test
    fun manualFoodEntryCanBeCreatedEditedAndDeletedWithoutDuplicates() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dao = DatabaseProvider.get(context).foodLogDao()
        val description = "UI test meal " + UUID.randomUUID()
        try {
            openNutrition()
            composeRule.onNodeWithTag("nutrition-food-description").performScrollTo()
            composeRule.onNodeWithTag("nutrition-food-description").performTextInput(description)
            composeRule.onNodeWithTag("nutrition-calories").performScrollTo()
            composeRule.onNodeWithTag("nutrition-calories").performTextInput("420")
            composeRule.onNodeWithTag("nutrition-protein").performScrollTo()
            composeRule.onNodeWithTag("nutrition-protein").performTextInput("35")
            composeRule.onNodeWithTag("nutrition-carbs").performScrollTo()
            composeRule.onNodeWithTag("nutrition-carbs").performTextInput("40")
            composeRule.onNodeWithTag("nutrition-fat").performScrollTo()
            composeRule.onNodeWithTag("nutrition-fat").performTextInput("12")
            composeRule.onNodeWithTag("nutrition-save-entry").performScrollTo().performClick()

            composeRule.waitUntil(10_000) {
                runBlocking { dao.observeAll().first().any { it.description == description } }
            }
            val created = dao.observeAll().first().single { it.description == description }
            assertEquals(420.0, created.energyKcal, 0.001)

            composeRule.onNodeWithTag("nutrition-edit-" + created.id).performScrollTo().performClick()
            composeRule.onNodeWithTag("nutrition-calories").performScrollTo()
            composeRule.onNodeWithTag("nutrition-calories").performTextClearance()
            composeRule.onNodeWithTag("nutrition-calories").performTextInput("455.5")
            composeRule.onNodeWithTag("nutrition-save-entry").performScrollTo().performClick()

            composeRule.waitUntil(10_000) {
                runBlocking {
                    dao.observeAll().first().any {
                        it.id == created.id && it.energyKcal == 455.5
                    }
                }
            }
            val updated = dao.observeAll().first().filter { it.description == description }
            assertEquals(1, updated.size)
            assertEquals(455.5, updated.single().energyKcal, 0.001)
            assertEquals(created.loggedAtEpochMillis, updated.single().loggedAtEpochMillis)
            assertEquals(created.localDate, updated.single().localDate)

            composeRule.onNodeWithTag("nutrition-delete-" + created.id).performScrollTo().performClick()
            composeRule.waitUntil(10_000) {
                runBlocking { dao.observeAll().first().none { it.id == created.id } }
            }
            assertFalse(dao.observeAll().first().any { it.id == created.id })
        } finally {
            dao.observeAll().first().filter { it.description == description }.forEach { dao.delete(it.id) }
        }
    }

    @Test
    fun recipeEstimateCannotBeSavedUntilUserConfirmsTheServing() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dao = DatabaseProvider.get(context).foodLogDao()
        val marker = "UI estimate confirmation " + UUID.randomUUID()
        try {
            openNutrition()
            composeRule.onNodeWithTag("nutrition-use-meal-chicken-karahi").performScrollTo().performClick()
            composeRule.onNodeWithTag("nutrition-save-entry").performScrollTo().performClick()

            composeRule.onNodeWithText(
                "Confirm that the recipe and serving match what you ate before saving this estimate."
            ).performScrollTo().assertIsDisplayed()
            assertFalse(dao.observeAll().first().any { it.notes?.contains(marker) == true })

            composeRule.onNodeWithTag("nutrition-meal-estimate-confirm").performScrollTo().performClick()
            composeRule.onNodeWithTag("nutrition-meal-estimate-confirm").assertIsOn()
            composeRule.onNodeWithTag("nutrition-notes").performScrollTo()
            composeRule.onNodeWithTag("nutrition-notes").performTextClearance()
            composeRule.onNodeWithTag("nutrition-notes").performTextInput(marker)
            composeRule.onNodeWithTag("nutrition-save-entry").performScrollTo().performClick()

            composeRule.waitUntil(30_000) {
                runBlocking { dao.observeAll().first().any { it.notes?.contains(marker) == true } }
            }
            val saved = dao.observeAll().first().single { it.notes?.contains(marker) == true }
            assertEquals("MEAL_SUGGESTION_ESTIMATE", saved.source)
            assertEquals("Chicken karahi", saved.description)
        } finally {
            dao.observeAll().first().filter { it.notes?.contains(marker) == true }.forEach { dao.delete(it.id) }
        }
    }

    @Test
    fun hydrationLogsWaterSeparatelyAndCanBeRemoved() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dao = DatabaseProvider.get(context).hydrationEntryDao()
        val today = LocalDate.now().toString()
        val beforeEntries = dao.observeAll().first()
        val beforeIds = beforeEntries.map { it.id }.toSet()
        val beforeWater = beforeEntries.filter { it.localDate == today && it.drinkType == "WATER" }.sumOf { it.volumeMillilitres }
        try {
            openNutrition()
            composeRule.onNodeWithTag("nutrition-hydration-volume").performScrollTo()
            composeRule.onNodeWithTag("nutrition-hydration-volume").performTextClearance()
            composeRule.onNodeWithTag("nutrition-hydration-volume").performTextInput("500")
            composeRule.onNodeWithTag("nutrition-log-drink").performScrollTo().performClick()

            val addedEntries = withTimeout(30_000) {
                dao.observeAll().first { entries ->
                    entries.any {
                        it.id !in beforeIds && it.volumeMillilitres == 500 &&
                            it.drinkType == "WATER" && it.localDate == today
                    }
                }
            }
            val added = addedEntries.single {
                it.id !in beforeIds && it.volumeMillilitres == 500 &&
                    it.drinkType == "WATER" && it.localDate == today
            }
            assertEquals(beforeWater.toLong() + 500L, dao.observeWaterMillilitres(today).first())
            composeRule.onNodeWithText("500 ml · Water").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("nutrition-delete-drink-" + added.id).performScrollTo().performClick()
            withTimeout(30_000) {
                dao.observeAll().first { entries -> entries.none { it.id == added.id } }
            }
            assertEquals(beforeWater.toLong(), dao.observeWaterMillilitres(today).first())
        } finally {
            dao.observeAll().first().filter { it.id !in beforeIds }.forEach { dao.delete(it.id) }
        }
    }
}
