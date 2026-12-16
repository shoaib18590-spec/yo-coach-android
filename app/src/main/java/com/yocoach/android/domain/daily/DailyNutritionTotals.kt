package com.yocoach.android.domain.daily

import com.yocoach.android.data.local.entity.FoodLogEntity

data class DailyNutritionTotals(
    val energyKcal: Double,
    val proteinGrams: Double,
    val carbohydrateGrams: Double,
    val fatGrams: Double
)

object DailyNutritionCalculator {
    fun calculate(entries: List<FoodLogEntity>): DailyNutritionTotals {
        require(entries.all { entry ->
            listOf(
                entry.energyKcal, entry.proteinGrams,
                entry.carbohydrateGrams, entry.fatGrams
            ).all { it.isFinite() && it >= 0.0 }
        }) { "Food diary entries must contain finite, non-negative nutrition values." }
        val totals = DailyNutritionTotals(
            energyKcal = entries.sumOf { it.energyKcal },
            proteinGrams = entries.sumOf { it.proteinGrams },
            carbohydrateGrams = entries.sumOf { it.carbohydrateGrams },
            fatGrams = entries.sumOf { it.fatGrams }
        )
        require(listOf(
            totals.energyKcal, totals.proteinGrams,
            totals.carbohydrateGrams, totals.fatGrams
        ).all { it.isFinite() }) { "Daily nutrition totals exceeded the supported numeric range." }
        return totals
    }
}
