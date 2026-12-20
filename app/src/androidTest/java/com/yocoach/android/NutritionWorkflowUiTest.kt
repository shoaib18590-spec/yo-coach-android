package com.yocoach.android

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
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
import org.junit.Before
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

    @Before
    fun completeSetup() { composeRule.completeFirstRunSetupIfNeeded() }

    private fun openNutrition() {
        composeRule.onNodeWithText("Nutrition").performClick()
        composeRule.onNodeWithText("Your food diary").assertIsDisplayed()
    }

    @Test
    fun nutritionOverviewSwitchesBetweenTodayAndWeekSummaries() {
        openNutrition()
        composeRule.onNodeWithText("Week").performClick()
        composeRule.onNodeWithText("Last 7 days").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Today").performClick()
        composeRule.onNodeWithText("Daily targets").performScrollTo().assertIsDisplayed()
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
            composeRule.onNodeWithText("Delete " + description + "?").assertIsDisplayed()
            composeRule.onNodeWithTag("confirm-delete").performClick()
            composeRule.waitUntil(10_000) {
                runBlocking { dao.observeAll().first().none { it.id == created.id } }
            }
            assertFalse(dao.observeAll().first().any { it.id == created.id })
        } finally {
            dao.observeAll().first().filter { it.description == description }.forEach { dao.delete(it.id) }
        }
    }

    @Test
    fun plannedMealPrefillsNutritionDiaryWithoutCreatingAnEntry() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val plannedDao = DatabaseProvider.get(context).plannedMealDao()
        val foodDao = DatabaseProvider.get(context).foodLogDao()
        val mealName = "Planned diary handoff " + UUID.randomUUID()
        val plannedDate = LocalDate.now().plusDays(90).toString()
        try {
            composeRule.onNodeWithText("Meal planner").performScrollTo().performClick()
            composeRule.onNodeWithText("Add planned meal").performClick()
            composeRule.onNodeWithText("Date (YYYY-MM-DD)").performTextClearance()
            composeRule.onNodeWithText("Date (YYYY-MM-DD)").performTextInput(plannedDate)
            composeRule.onNodeWithText("Meal name").performTextInput(mealName)
            composeRule.onNodeWithText("Save meal").performClick()

            composeRule.waitUntil(10_000) {
                runBlocking { plannedDao.observeAll().first().any { it.name == mealName && it.localDate == plannedDate } }
            }
            composeRule.onNodeWithText("Load to today’s diary").performScrollTo().performClick()
            val descriptionField = composeRule.onNodeWithTag("nutrition-food-description").fetchSemanticsNode()
            assertEquals(mealName, descriptionField.config[SemanticsProperties.EditableText].text)
            assertFalse(foodDao.observeAll().first().any { it.description == mealName })
        } finally {
            plannedDao.observeAll().first().filter { it.name == mealName }.forEach { plannedDao.delete(it.id) }
            foodDao.observeAll().first().filter { it.description == mealName }.forEach { foodDao.delete(it.id) }
        }
    }

    @Test
    fun quickAddMealPopupCreatesDiaryEntry() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dao = DatabaseProvider.get(context).foodLogDao()
        val description = "Quick popup meal " + UUID.randomUUID()
        try {
            openNutrition()
            composeRule.onNodeWithText("Quick add meal").performScrollTo().performClick()
            composeRule.onNodeWithText("Meal or food name").performTextInput(description)
            composeRule.onNodeWithText("Estimated calories (kcal)").performTextInput("320")
            composeRule.onNodeWithText("Save meal").performClick()
            composeRule.waitUntil(10_000) {
                runBlocking { dao.observeAll().first().any { it.description == description } }
            }
            assertEquals(320.0, dao.observeAll().first().single { it.description == description }.energyKcal, 0.001)
        } finally {
            dao.observeAll().first().filter { it.description == description }.forEach { dao.delete(it.id) }
        }
    }

    @Test
    fun tappingMealPhotoRevealsIngredientsAndDishName() {
        openNutrition()
        val photoTag = "nutrition-meal-photo-chicken-karahi"

        // NutritionScreen is a vertically scrollable Column, so its meal-photo
        // card is present in the semantics tree even when below the viewport.
        // Scroll the actual tagged card into view before checking visibility.
        composeRule.onNodeWithTag(photoTag)
            .performScrollTo()
            .assertIsDisplayed()

        // Use the photo's user-facing accessibility label as the click target.
        // This exercises the same action available to assistive-technology users.
        composeRule.onNodeWithContentDescription(
            "Tap to show ingredients and details for Chicken karahi"
        ).assertIsDisplayed().performClick()

        val ingredientsTag = "nutrition-meal-ingredients-chicken-karahi"
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag(ingredientsTag).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag(ingredientsTag).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Chicken karahi").assertIsDisplayed()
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
        val beforeEntries = dao.observeAll().first()
        val beforeIds = beforeEntries.map { it.id }.toSet()
        val beforeWater = beforeEntries.filter { it.localDate == LocalDate.now().toString() && it.drinkType == "WATER" }.sumOf { it.volumeMillilitres }
        try {
            openNutrition()
            composeRule.onNodeWithText("Log a drink").performScrollTo().performClick()
            composeRule.onNodeWithTag("nutrition-hydration-volume").performTextClearance()
            composeRule.onNodeWithTag("nutrition-hydration-volume").performTextInput("500")
            composeRule.onNodeWithText("Save drink").performClick()

            composeRule.waitUntil(10_000) {
                runBlocking {
                    dao.observeAll().first().any {
                        it.id !in beforeIds && it.volumeMillilitres == 500 &&
                            it.drinkType == "WATER" && it.localDate == LocalDate.now().toString()
                    }
                }
            }
            val added = dao.observeAll().first().single {
                it.id !in beforeIds && it.volumeMillilitres == 500 &&
                    it.drinkType == "WATER" && it.localDate == LocalDate.now().toString()
            }
            assertEquals(beforeWater.toLong() + 500L, dao.observeWaterMillilitres(LocalDate.now().toString()).first())
            composeRule.onNodeWithText("500 ml · Water").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("nutrition-delete-drink-" + added.id).performScrollTo().performClick()
            composeRule.onNodeWithText("Delete hydration entry?").assertIsDisplayed()
            composeRule.onNodeWithTag("confirm-delete").performClick()
            composeRule.waitUntil(10_000) {
                runBlocking { dao.observeAll().first().none { it.id == added.id } }
            }
            assertEquals(beforeWater.toLong(), dao.observeWaterMillilitres(LocalDate.now().toString()).first())
        } finally {
            dao.observeAll().first().filter { it.id !in beforeIds }.forEach { dao.delete(it.id) }
        }
    }
}
