package com.yocoach.android.domain.training

import org.junit.Assert.assertEquals
import org.junit.Test

class RestTimerRulesTest {
    @Test
    fun startsAtFullRestDuration() {
        assertEquals(90, RestTimerRules.remainingSeconds(10_000L, 90, 10_000L))
    }

    @Test
    fun countsDownUsingElapsedWallClockTime() {
        assertEquals(60, RestTimerRules.remainingSeconds(10_000L, 90, 40_000L))
        assertEquals(1, RestTimerRules.remainingSeconds(10_000L, 90, 99_001L))
    }

    @Test
    fun expiresAtOrAfterTheRestDeadline() {
        assertEquals(0, RestTimerRules.remainingSeconds(10_000L, 90, 100_000L))
        assertEquals(0, RestTimerRules.remainingSeconds(10_000L, 90, 120_000L))
    }

    @Test
    fun handlesClockMovingBackwardsAndInvalidInputsSafely() {
        assertEquals(90, RestTimerRules.remainingSeconds(10_000L, 90, 5_000L))
        assertEquals(0, RestTimerRules.remainingSeconds(0L, 90, 10_000L))
        assertEquals(0, RestTimerRules.remainingSeconds(10_000L, 0, 10_000L))
        assertEquals(0, RestTimerRules.remainingSeconds(10_000L, 90, -1L))
    }
}
