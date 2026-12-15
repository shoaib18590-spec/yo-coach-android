package com.yocoach.android.domain.nutrition

/** Scales an editable one-serving recipe estimate by the servings actually eaten. */
object MealEstimateNutritionCalculator {
    fun scale(meal: MealSuggestion, servings: Double): ScaledFoodNutrition {
        require(servings.isFinite() && servings in 0.1..10.0) {
            "Servings must be between 0.1 and 10."
        }
        return ScaledFoodNutrition(
            energyKcal = meal.energyKcal * servings,
            proteinGrams = meal.proteinGrams * servings,
            carbohydrateGrams = meal.carbohydrateGrams * servings,
            fatGrams = meal.fatGrams * servings
        )
    }
}
