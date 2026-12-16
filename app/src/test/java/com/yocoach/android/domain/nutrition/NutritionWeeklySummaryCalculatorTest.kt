package com.yocoach.android.domain.nutrition

import com.yocoach.android.data.local.entity.FoodLogEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class NutritionWeeklySummaryCalculatorTest {
    private fun entry(date: String, kcal: Double, protein: Double, carbs: Double, fat: Double) =
        FoodLogEntity(
            id = "$date-$kcal", description = "Meal", loggedAtEpochMillis = 1L,
            localDate = date, energyKcal = kcal, proteinGrams = protein,
            carbohydrateGrams = carbs, fatGrams = fat
        )

    @Test
    fun totalsAndSevenDayAveragesAreCalculatedDeterministically() {
        val result = NutritionWeeklySummaryCalculator.calculate(
            listOf(
                entry("2026-12-14", 500.0, 40.0, 50.0, 10.0),
                entry("2026-12-15", 700.0, 60.0, 70.0, 20.0)
            )
        )
        assertEquals(2, result.entryCount)
        assertEquals(2, result.daysWithEntries)
        assertEquals(1_200.0, result.totalEnergyKcal, 0.001)
        assertEquals(100.0, result.totalProteinGrams, 0.001)
        assertEquals(120.0, result.totalCarbohydrateGrams, 0.001)
        assertEquals(30.0, result.totalFatGrams, 0.001)
        assertEquals(1_200.0 / 7.0, result.averageEnergyPerDayKcal, 0.001)
        assertEquals(100.0 / 7.0, result.averageProteinPerDayGrams, 0.001)
    }

    @Test
    fun rejectsInvalidStoredValuesAndAggregateOverflow() {
        assertThrows(IllegalArgumentException::class.java) {
            NutritionWeeklySummaryCalculator.calculate(listOf(entry("2026-12-15", -1.0, 0.0, 0.0, 0.0)))
        }
        assertThrows(IllegalArgumentException::class.java) {
            NutritionWeeklySummaryCalculator.calculate(listOf(entry("2026-12-15", Double.POSITIVE_INFINITY, 0.0, 0.0, 0.0)))
        }
        assertThrows(IllegalArgumentException::class.java) {
            NutritionWeeklySummaryCalculator.calculate(listOf(
                entry("2026-12-15", Double.MAX_VALUE, 0.0, 0.0, 0.0),
                entry("2026-12-16", Double.MAX_VALUE, 0.0, 0.0, 0.0)
            ))
        }
    }

    @Test
    fun emptyWeekHasZeroTotalsAndAverages() {
        val result = NutritionWeeklySummaryCalculator.calculate(emptyList())
        assertEquals(0, result.entryCount)
        assertEquals(0, result.daysWithEntries)
        assertEquals(0.0, result.averageEnergyPerDayKcal, 0.0)
        assertEquals(0.0, result.averageProteinPerDayGrams, 0.0)
        assertTrue(result.totalEnergyKcal == 0.0)
    }

    @Test
    fun multipleEntriesOnOneDateCountAsOneDay() {
        val result = NutritionWeeklySummaryCalculator.calculate(
            listOf(
                entry("2026-12-15", 200.0, 10.0, 20.0, 5.0),
                entry("2026-12-15", 300.0, 20.0, 30.0, 10.0)
            )
        )
        assertEquals(2, result.entryCount)
        assertEquals(1, result.daysWithEntries)
    }
}
