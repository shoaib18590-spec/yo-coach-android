package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.repository.FoodLogRepository
import com.yocoach.android.domain.nutrition.FoodLogDraft
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FoodLogEditingTest {
    @Test
    fun editingFoodEntryUpdatesNutritionAndPortionWithoutCreatingDuplicate() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = FoodLogRepository(database.foodLogDao())
            val initial = FoodLogDraft(
                description = "Chicken shawarma wrap",
                loggedAtEpochMillis = 1_000L,
                localDate = "2026-12-15",
                energyKcal = 520.0,
                proteinGrams = 43.0,
                carbohydrateGrams = 48.0,
                fatGrams = 17.0,
                mealCategory = "LUNCH",
                portionDescription = "1 large wrap",
                source = "MEAL_SUGGESTION_ESTIMATE",
                mealEstimateConfirmed = true
            )
            val id = repository.add(initial).getOrThrow()
            val corrected = initial.copy(
                energyKcal = 465.0,
                proteinGrams = 47.0,
                portionDescription = "Smaller wrap, 280 g",
                notes = "Adjusted to actual serving."
            )
            assertEquals(id, repository.update(id, corrected).getOrThrow())
            val entries = database.foodLogDao().observeForDate("2026-12-15").first()
            assertEquals(1, entries.size)
            assertEquals(id, entries.single().id)
            assertEquals(465.0, entries.single().energyKcal, 0.001)
            assertEquals(47.0, entries.single().proteinGrams, 0.001)
            assertEquals("Smaller wrap, 280 g", entries.single().portionDescription)
            assertEquals("Adjusted to actual serving.", entries.single().notes)
            assertEquals("MEAL_SUGGESTION_ESTIMATE", entries.single().source)
            assertEquals("LUNCH", entries.single().mealCategory)

            val invalid = repository.update(id, corrected.copy(energyKcal = Double.NaN))
            val invalidCategory = repository.update(id, corrected.copy(mealCategory = "BRUNCH"))
            assertTrue(invalidCategory.isFailure)
            assertEquals("LUNCH", database.foodLogDao().observeForDate("2026-12-15").first().single().mealCategory)
            assertTrue(invalid.isFailure)
            assertEquals(465.0, database.foodLogDao().observeForDate("2026-12-15").first().single().energyKcal, 0.001)

            database.foodLogDao().delete(id)
            val missing = repository.update(id, corrected)
            assertTrue(missing.isFailure)
            assertTrue(missing.exceptionOrNull() is NoSuchElementException)
        } finally {
            database.close()
        }
    }
}
