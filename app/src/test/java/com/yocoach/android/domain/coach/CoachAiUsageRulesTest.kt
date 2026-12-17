package com.yocoach.android.domain.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachAiUsageRulesTest {
    @Test
    fun enforcesDailyCapAndMinimumInterval() {
        assertTrue(CoachAiUsageRules.canAcquire("2026-12-17", null, 0, 0L, 10_000L))
        assertFalse(CoachAiUsageRules.canAcquire("2026-12-17", "2026-12-17", 1, 10_000L, 14_999L))
        assertTrue(CoachAiUsageRules.canAcquire("2026-12-17", "2026-12-17", 1, 10_000L, 15_000L))
        assertFalse(CoachAiUsageRules.canAcquire("2026-12-17", "2026-12-17", 10, 10_000L, 20_000L))
    }

    @Test
    fun resetsDailyCountButRejectsClockRollback() {
        assertTrue(CoachAiUsageRules.canAcquire("2026-12-18", "2026-12-17", 10, 10_000L, 20_000L))
        assertFalse(CoachAiUsageRules.canAcquire("2026-12-17", "2026-12-17", 1, 20_000L, 19_999L))
        assertEquals(10, CoachAiUsageRules.remainingRequests("2026-12-18", "2026-12-17", 10))
        assertEquals(0, CoachAiUsageRules.remainingRequests("2026-12-17", "2026-12-17", 10))
    }
}
