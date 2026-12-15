package com.yocoach.android.domain.nutrition

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MealSuggestionCatalogTest {
    @Test
    fun mealEnergyEstimatesAreBroadlyConsistentWithTheirMacros() {
        MealSuggestionCatalog.meals.forEach { meal ->
            val macroEnergy = 4.0 * meal.proteinGrams +
                4.0 * meal.carbohydrateGrams +
                9.0 * meal.fatGrams
            assertTrue(
                "${meal.name} energy differs substantially from its macro estimate",
                kotlin.math.abs(meal.energyKcal - macroEnergy) <= 100.0
            )
        }
    }

    @Test
    fun mealIdeasAvoidTheConfiguredDislikedIngredients() {
        val catalogueText = MealSuggestionCatalog.meals.joinToString(" ") { meal ->
            listOf(meal.name, meal.description).plus(meal.ingredients).joinToString(" ")
        }.lowercase()
        listOf(
            "rice", "chickpea", "fish", "avocado", "tuna", "egg",
            "cottage cheese", "turkey", "blueberr", "broccoli", "grape", "quinoa"
        ).forEach { disliked ->
            assertTrue("Meal ideas should not include $disliked", !catalogueText.contains(disliked))
        }
    }

    @Test
    fun providesThirtyUsableMealIdeasWithPlausibleNutritionAndPreparationTimes() {
        val meals = MealSuggestionCatalog.meals
        assertEquals(30, meals.size)
        assertEquals(30, meals.map { it.id }.distinct().size)
        meals.forEach { meal ->
            assertTrue(meal.name.isNotBlank())
            assertTrue(meal.description.isNotBlank())
            assertTrue(meal.portionDescription.isNotBlank())
            assertTrue(meal.energyKcal in 100.0..1500.0)
            assertTrue(meal.proteinGrams in 0.0..150.0)
            assertTrue(meal.carbohydrateGrams in 0.0..200.0)
            assertTrue(meal.fatGrams in 0.0..100.0)
            assertTrue(meal.preparationMinutes in 5..120)
            assertTrue(meal.ingredients.isNotEmpty())
        }
    }
}
