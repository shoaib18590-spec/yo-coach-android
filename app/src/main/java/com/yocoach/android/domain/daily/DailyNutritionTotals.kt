package com.yocoach.android.domain.daily

import com.yocoach.android.data.local.entity.FoodLogEntity

data class DailyNutritionTotals(
    val energyKcal: Double,
    val proteinGrams: Double,
    val carbohydrateGrams: Double,
    val fatGrams: Double
)

object DailyNutritionCalculator {
    fun calculate(entries: List<FoodLogEntity>): DailyNutritionTotals =
        DailyNutritionTotals(
            energyKcal = entries.sumOf { it.energyKcal },
            proteinGrams = entries.sumOf { it.proteinGrams },
            carbohydrateGrams = entries.sumOf { it.carbohydrateGrams },
            fatGrams = entries.sumOf { it.fatGrams }
        )
}
