package com.yocoach.android.domain.nutrition

import com.yocoach.android.data.local.entity.FoodCatalogEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FoodNutritionCalculatorTest {
    private val banana = FoodCatalogEntity(
        id = "banana",
        name = "Banana",
        category = "fruit",
        sourceDescription = "Bananas, raw",
        fdcId = 173944,
        energyKcalPer100g = 89.0,
        proteinGramsPer100g = 1.09,
        carbohydrateGramsPer100g = 22.84,
        fatGramsPer100g = 0.33,
        defaultPortionLabel = "1 medium",
        defaultPortionGrams = 118.0
    )

    @Test
    fun scalesAllMacrosFromPerHundredGramReference() {
        val result = FoodNutritionCalculator.scale(banana, 150.0)
        assertEquals(133.5, result.energyKcal, 0.001)
        assertEquals(1.635, result.proteinGrams, 0.001)
        assertEquals(34.26, result.carbohydrateGrams, 0.001)
        assertEquals(0.495, result.fatGrams, 0.001)
    }

    @Test
    fun scalesFractionalPortionsWithoutRoundingNutrition() {
        val result = FoodNutritionCalculator.scale(banana, 118.5)
        assertEquals(105.465, result.energyKcal, 0.001)
        assertEquals(1.29165, result.proteinGrams, 0.00001)
        assertEquals(27.0654, result.carbohydrateGrams, 0.0001)
        assertEquals(0.39105, result.fatGrams, 0.00001)
    }

    @Test
    fun parsesOnlyValidPortionInputs() {
        assertEquals(150.5, FoodNutritionCalculator.parsePortionGrams(" 150.5 ")!!, 0.0)
        listOf("", " ", "0", "-1", "5000.1", "NaN", "Infinity", "1.2.3").forEach { input ->
            assertEquals(null, FoodNutritionCalculator.parsePortionGrams(input))
        }
        assertEquals(5000.0, FoodNutritionCalculator.parsePortionGrams("5000")!!, 0.0)
    }

    @Test
    fun rejectsInvalidReferenceNutritionValues() {
        listOf(
            banana.copy(energyKcalPer100g = Double.NaN),
            banana.copy(proteinGramsPer100g = -0.1),
            banana.copy(carbohydrateGramsPer100g = Double.POSITIVE_INFINITY),
            banana.copy(fatGramsPer100g = Double.NEGATIVE_INFINITY)
        ).forEach { invalidFood ->
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                FoodNutritionCalculator.scale(invalidFood, 100.0)
            }
        }
    }

    @Test
    fun rejectsScaledNutritionThatOverflows() {
        val extreme = banana.copy(energyKcalPer100g = Double.MAX_VALUE)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            FoodNutritionCalculator.scale(extreme, 5000.0)
        }
    }

    @Test
    fun rejectsInvalidPortions() {
        assertThrows(IllegalArgumentException::class.java) {
            FoodNutritionCalculator.scale(banana, 0.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            FoodNutritionCalculator.scale(banana, Double.NaN)
        }
        assertThrows(IllegalArgumentException::class.java) {
            FoodNutritionCalculator.scale(banana, 5001.0)
        }
    }
}
