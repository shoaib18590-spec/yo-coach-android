package com.yocoach.android.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test
import com.yocoach.android.ui.theme.YoCoachStatusColors

class ProgressRingColorTest {
    @Test
    fun zeroPercentIsRed() {
        assertEquals(YoCoachStatusColors.danger, ProgressRingColor.colorFor(0))
    }

    @Test
    fun halfwayIsYellow() {
        assertEquals(YoCoachStatusColors.warning, ProgressRingColor.colorFor(50))
    }

    @Test
    fun fullCompletionIsGreen() {
        assertEquals(YoCoachStatusColors.success, ProgressRingColor.colorFor(100))
    }

    @Test
    fun valuesOutsideRangeAreClamped() {
        assertEquals(ProgressRingColor.colorFor(0), ProgressRingColor.colorFor(-20))
        assertEquals(ProgressRingColor.colorFor(100), ProgressRingColor.colorFor(120))
    }
}
