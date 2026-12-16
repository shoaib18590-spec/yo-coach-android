package com.yocoach.android.domain.nutrition

/** Scales an editable one-serving recipe estimate by the servings actually eaten. */
object MealEstimateNutritionCalculator {
    fun scale(meal: MealSuggestion, servings: Double): ScaledFoodNutrition {
        require(servings.isFinite() && servings in 0.1..10.0) {
            "Servings must be between 0.1 and 10."
        }
        val referenceValues = listOf(
            meal.energyKcal, meal.proteinGrams, meal.carbohydrateGrams, meal.fatGrams
        )
        require(referenceValues.all { it.isFinite() && it >= 0.0 }) {
            "Meal estimate nutrition must contain finite, non-negative values."
        }
        val result = ScaledFoodNutrition(
            energyKcal = meal.energyKcal * servings,
            proteinGrams = meal.proteinGrams * servings,
            carbohydrateGrams = meal.carbohydrateGrams * servings,
            fatGrams = meal.fatGrams * servings
        )
        require(listOf(
            result.energyKcal, result.proteinGrams,
            result.carbohydrateGrams, result.fatGrams
        ).all { it.isFinite() }) {
            "Scaled meal nutrition exceeded the supported numeric range."
        }
        return result
    }
}
