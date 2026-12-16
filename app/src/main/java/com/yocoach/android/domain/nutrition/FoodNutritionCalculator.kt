package com.yocoach.android.domain.nutrition

import com.yocoach.android.data.local.entity.FoodCatalogEntity

data class ScaledFoodNutrition(
    val energyKcal: Double,
    val proteinGrams: Double,
    val carbohydrateGrams: Double,
    val fatGrams: Double
)

/** Scales a generic reference record to the edible portion entered by the user. */
object FoodNutritionCalculator {
    /** Returns a valid edible portion, rejecting blank, non-finite and out-of-range input. */
    fun parsePortionGrams(input: String): Double? = input.trim().toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0.0 && it <= 5000.0 }

    fun scale(food: FoodCatalogEntity, portionGrams: Double): ScaledFoodNutrition {
        require(portionGrams.isFinite() && portionGrams > 0.0 && portionGrams <= 5000.0) {
            "Portion must be greater than zero and no more than 5,000 g."
        }
        val referenceValues = listOf(
            food.energyKcalPer100g,
            food.proteinGramsPer100g,
            food.carbohydrateGramsPer100g,
            food.fatGramsPer100g
        )
        require(referenceValues.all { it.isFinite() && it >= 0.0 }) {
            "Food reference nutrition must contain finite, non-negative values."
        }
        val factor = portionGrams / 100.0
        val result = ScaledFoodNutrition(
            energyKcal = food.energyKcalPer100g * factor,
            proteinGrams = food.proteinGramsPer100g * factor,
            carbohydrateGrams = food.carbohydrateGramsPer100g * factor,
            fatGrams = food.fatGramsPer100g * factor
        )
        require(listOf(
            result.energyKcal, result.proteinGrams,
            result.carbohydrateGrams, result.fatGrams
        ).all { it.isFinite() }) {
            "Scaled food nutrition exceeded the supported numeric range."
        }
        return result
    }
}
