package com.yocoach.android.domain.nutrition

import com.yocoach.android.domain.daily.DailyNutritionTotals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class NutritionProgressCalculatorTest {
    @Test fun calculatesProgressAgainstUserTargets() {
        val result = NutritionProgressCalculator.calculate(
            DailyNutritionTotals(energyKcal = 1000.0, proteinGrams = 80.0, carbohydrateGrams = 100.0, fatGrams = 30.0),
            NutritionTargets(energyKcal = 2000.0, proteinGrams = 160.0, carbohydrateGrams = 200.0, fatGrams = 60.0)
        )
        assertEquals(50.0, result.energy.percentage!!, 0.001)
        assertEquals(80.0, result.protein.remaining!!, 0.001)
    }

    @Test fun missingTargetDoesNotInventAValue() {
        val result = NutritionProgressCalculator.calculate(
            DailyNutritionTotals(1000.0, 80.0, 100.0, 30.0),
            NutritionTargets(null, null, null, null)
        )
        assertNull(result.energy.target)
        assertNull(result.energy.percentage)
        assertNull(result.energy.remaining)
    }

    @Test fun rejectsNonFiniteTotalsAndOverflowingPercentages() {
        assertThrows(IllegalArgumentException::class.java) {
            NutritionProgressCalculator.calculate(
                DailyNutritionTotals(Double.NaN, 0.0, 0.0, 0.0),
                NutritionTargets(null, null, null, null)
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            NutritionProgressCalculator.calculate(
                DailyNutritionTotals(Double.MAX_VALUE, 0.0, 0.0, 0.0),
                NutritionTargets(Double.MIN_VALUE, null, null, null)
            )
        }
    }

    @Test fun progressCanShowTargetExceededWithoutClamping() {
        val result = NutritionProgressCalculator.calculate(
            DailyNutritionTotals(2500.0, 80.0, 100.0, 30.0),
            NutritionTargets(2000.0, null, null, null)
        )
        assertEquals(125.0, result.energy.percentage!!, 0.001)
        assertEquals(-500.0, result.energy.remaining!!, 0.001)
    }
}
