package com.yocoach.android.domain.nutrition

import com.yocoach.android.domain.daily.DailyNutritionTotals

/** Targets are user-controlled values. The coach may suggest edits but never mutates them. */
data class NutritionTargets(
    val energyKcal: Double?,
    val proteinGrams: Double?,
    val carbohydrateGrams: Double?,
    val fatGrams: Double?
) {
    init {
        listOf(energyKcal, proteinGrams, carbohydrateGrams, fatGrams)
            .filterNotNull()
            .forEach { require(it.isFinite() && it > 0.0) { "Nutrition targets must be positive finite values." } }
    }
}

data class NutrientProgress(
    val consumed: Double,
    val target: Double?,
    val remaining: Double?,
    val percentage: Double?
)

data class DailyNutritionProgress(
    val energy: NutrientProgress,
    val protein: NutrientProgress,
    val carbohydrate: NutrientProgress,
    val fat: NutrientProgress
)

object NutritionProgressCalculator {
    fun calculate(totals: DailyNutritionTotals, targets: NutritionTargets) =
        DailyNutritionProgress(
            energy = progress(totals.energyKcal, targets.energyKcal),
            protein = progress(totals.proteinGrams, targets.proteinGrams),
            carbohydrate = progress(totals.carbohydrateGrams, targets.carbohydrateGrams),
            fat = progress(totals.fatGrams, targets.fatGrams)
        )

    private fun progress(consumed: Double, target: Double?): NutrientProgress {
        require(consumed.isFinite() && consumed >= 0.0)
        val remaining = target?.let { it - consumed }
        val percentage = target?.let { consumed / it * 100.0 }
        require(remaining == null || remaining.isFinite()) {
            "Remaining nutrition exceeded the supported numeric range."
        }
        require(percentage == null || percentage.isFinite()) {
            "Nutrition progress exceeded the supported numeric range."
        }
        return NutrientProgress(
            consumed = consumed,
            target = target,
            remaining = remaining,
            percentage = percentage
        )
    }
}
