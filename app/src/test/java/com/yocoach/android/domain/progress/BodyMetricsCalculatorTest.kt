package com.yocoach.android.domain.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BodyMetricsCalculatorTest {
    @Test
    fun calculatesBmiFromKilogramsAndCentimetres() {
        assertEquals(27.1, BodyMetricsCalculator.bmi(86.1, 178.0)!!, 0.1)
    }

    @Test
    fun rejectsInvalidHeight() {
        assertNull(BodyMetricsCalculator.bmi(80.0, 0.0))
        assertNull(BodyMetricsCalculator.bmi(80.0, 300.0))
    }

    @Test
    fun rejectsInvalidWeight() {
        assertNull(BodyMetricsCalculator.bmi(-1.0, 180.0))
        assertNull(BodyMetricsCalculator.bmi(Double.NaN, 180.0))
    }
}
