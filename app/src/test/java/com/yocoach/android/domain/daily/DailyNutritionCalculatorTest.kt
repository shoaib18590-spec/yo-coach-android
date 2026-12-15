package com.yocoach.android.domain.daily

import com.yocoach.android.data.local.entity.FoodLogEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyNutritionCalculatorTest {
    @Test
    fun sumsAllEntriesWithoutRequiringMealCategories() {
        val entries = listOf(
            FoodLogEntity("1", "Chicken wrap", 1L, "2026-12-14", 520.0, 38.0, 48.0, 18.0),
            FoodLogEntity("2", "Yoghurt", 2L, "2026-12-14", 140.0, 9.0, 16.0, 4.0)
        )

        val totals = DailyNutritionCalculator.calculate(entries)

        assertEquals(660.0, totals.energyKcal, 0.001)
        assertEquals(47.0, totals.proteinGrams, 0.001)
        assertEquals(64.0, totals.carbohydrateGrams, 0.001)
        assertEquals(22.0, totals.fatGrams, 0.001)
    }

    @Test
    fun emptyDayHasZeroTotals() {
        val totals = DailyNutritionCalculator.calculate(emptyList())

        assertEquals(0.0, totals.energyKcal, 0.001)
        assertEquals(0.0, totals.proteinGrams, 0.001)
        assertEquals(0.0, totals.carbohydrateGrams, 0.001)
        assertEquals(0.0, totals.fatGrams, 0.001)
    }
}
