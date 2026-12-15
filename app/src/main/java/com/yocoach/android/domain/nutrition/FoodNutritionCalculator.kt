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
    fun scale(food: FoodCatalogEntity, portionGrams: Double): ScaledFoodNutrition {
        require(portionGrams.isFinite() && portionGrams > 0.0 && portionGrams <= 5000.0) {
            "Portion must be greater than zero and no more than 5,000 g."
        }
        val factor = portionGrams / 100.0
        return ScaledFoodNutrition(
            energyKcal = food.energyKcalPer100g * factor,
            proteinGrams = food.proteinGramsPer100g * factor,
            carbohydrateGrams = food.carbohydrateGramsPer100g * factor,
            fatGrams = food.fatGramsPer100g * factor
        )
    }
}
