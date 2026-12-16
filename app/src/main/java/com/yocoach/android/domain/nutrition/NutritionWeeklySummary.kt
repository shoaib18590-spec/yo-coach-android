package com.yocoach.android.domain.nutrition

import com.yocoach.android.data.local.entity.FoodLogEntity

data class NutritionWeeklySummary(
    val entryCount: Int,
    val daysWithEntries: Int,
    val totalEnergyKcal: Double,
    val totalProteinGrams: Double,
    val totalCarbohydrateGrams: Double,
    val totalFatGrams: Double,
    val averageEnergyPerDayKcal: Double,
    val averageProteinPerDayGrams: Double
)

/**
 * Seven-calendar-day summary. Averages use all seven days, including days
 * with no entries, so a partial food diary is not presented as a full intake.
 */
object NutritionWeeklySummaryCalculator {
    fun calculate(entries: List<FoodLogEntity>): NutritionWeeklySummary {
        require(entries.all { entry ->
            listOf(
                entry.energyKcal, entry.proteinGrams,
                entry.carbohydrateGrams, entry.fatGrams
            ).all { it.isFinite() && it >= 0.0 }
        }) { "Food diary entries must contain finite, non-negative nutrition values." }
        val energy = entries.sumOf { it.energyKcal }
        val protein = entries.sumOf { it.proteinGrams }
        val carbs = entries.sumOf { it.carbohydrateGrams }
        val fat = entries.sumOf { it.fatGrams }
        require(listOf(energy, protein, carbs, fat).all { it.isFinite() }) {
            "Weekly nutrition totals exceeded the supported numeric range."
        }
        return NutritionWeeklySummary(
            entryCount = entries.size,
            daysWithEntries = entries.map { it.localDate }.distinct().size,
            totalEnergyKcal = energy,
            totalProteinGrams = protein,
            totalCarbohydrateGrams = carbs,
            totalFatGrams = fat,
            averageEnergyPerDayKcal = energy / 7.0,
            averageProteinPerDayGrams = protein / 7.0
        )
    }
}
