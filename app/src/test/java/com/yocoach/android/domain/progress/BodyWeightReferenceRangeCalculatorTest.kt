package com.yocoach.android.domain.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BodyWeightReferenceRangeCalculatorTest {
    @Test
    fun calculatesAdultReferenceWeightsFromHeight() {
        val range = BodyWeightReferenceRangeCalculator.calculate(170.0)!!

        assertEquals(53.465, range.minimumKg, 0.001)
        assertEquals(72.009, range.maximumKg, 0.001)
    }

    @Test
    fun rejectsMissingNonFiniteAndImplausibleHeights() {
        assertNull(BodyWeightReferenceRangeCalculator.calculate(null))
        assertNull(BodyWeightReferenceRangeCalculator.calculate(Double.NaN))
        assertNull(BodyWeightReferenceRangeCalculator.calculate(Double.POSITIVE_INFINITY))
        assertNull(BodyWeightReferenceRangeCalculator.calculate(99.9))
        assertNull(BodyWeightReferenceRangeCalculator.calculate(250.1))
    }

    @Test
    fun acceptsSupportedHeightBoundaries() {
        assertEquals(18.5, BodyWeightReferenceRangeCalculator.calculate(100.0)!!.minimumKg, 0.0001)
        assertEquals(24.9 * 6.25, BodyWeightReferenceRangeCalculator.calculate(250.0)!!.maximumKg, 0.0001)
    }
}
