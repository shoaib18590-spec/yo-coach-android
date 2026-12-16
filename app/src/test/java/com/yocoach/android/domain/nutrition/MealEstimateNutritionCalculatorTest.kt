package com.yocoach.android.domain.nutrition

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MealEstimateNutritionCalculatorTest {
    private val meal = MealSuggestion(
        id = "shawarma",
        name = "Chicken shawarma wrap",
        description = "Chicken wrap",
        portionDescription = "1 wrap",
        energyKcal = 520.0,
        proteinGrams = 43.0,
        carbohydrateGrams = 48.0,
        fatGrams = 17.0,
        preparationMinutes = 25,
        ingredients = listOf("Chicken", "Wrap"),
        tags = listOf("High protein")
    )

    @Test
    fun scalesEveryMacroForHalfAndTwoServings() {
        val half = MealEstimateNutritionCalculator.scale(meal, 0.5)
        assertEquals(260.0, half.energyKcal, 0.001)
        assertEquals(21.5, half.proteinGrams, 0.001)
        assertEquals(24.0, half.carbohydrateGrams, 0.001)
        assertEquals(8.5, half.fatGrams, 0.001)

        val double = MealEstimateNutritionCalculator.scale(meal, 2.0)
        assertEquals(1040.0, double.energyKcal, 0.001)
        assertEquals(86.0, double.proteinGrams, 0.001)
        assertEquals(96.0, double.carbohydrateGrams, 0.001)
        assertEquals(34.0, double.fatGrams, 0.001)
    }

    @Test
    fun rejectsInvalidMealReferenceNutritionAndOverflow() {
        listOf(
            meal.copy(energyKcal = Double.NaN),
            meal.copy(proteinGrams = -1.0),
            meal.copy(carbohydrateGrams = Double.POSITIVE_INFINITY),
            meal.copy(fatGrams = Double.NEGATIVE_INFINITY),
            meal.copy(energyKcal = Double.MAX_VALUE)
        ).forEach { invalidMeal ->
            assertThrows(IllegalArgumentException::class.java) {
                MealEstimateNutritionCalculator.scale(invalidMeal, 10.0)
            }
        }
    }

    @Test
    fun rejectsNonFiniteAndOutOfRangeServingAmounts() {
        listOf(0.0, -1.0, 10.1, Double.NaN, Double.POSITIVE_INFINITY).forEach { servings ->
            assertThrows(IllegalArgumentException::class.java) {
                MealEstimateNutritionCalculator.scale(meal, servings)
            }
        }
    }
}
