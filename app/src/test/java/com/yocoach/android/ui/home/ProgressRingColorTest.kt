package com.yocoach.android.ui.home

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressRingColorTest {
    @Test
    fun zeroPercentIsRed() {
        assertEquals(Color.hsv(0f, 0.88f, 0.96f), ProgressRingColor.colorFor(0))
    }

    @Test
    fun halfwayIsYellow() {
        assertEquals(Color.hsv(60f, 0.88f, 0.96f), ProgressRingColor.colorFor(50))
    }

    @Test
    fun fullCompletionIsGreen() {
        assertEquals(Color.hsv(120f, 0.88f, 0.96f), ProgressRingColor.colorFor(100))
    }

    @Test
    fun valuesOutsideRangeAreClamped() {
        assertEquals(ProgressRingColor.colorFor(0), ProgressRingColor.colorFor(-20))
        assertEquals(ProgressRingColor.colorFor(100), ProgressRingColor.colorFor(120))
    }
}
