package com.yocoach.android.domain.training

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RecoveryCheckInFreshnessTest {
    private val today = LocalDate.parse("2026-12-15")

    @Test fun acceptsTodayAndPreviousSixDays() {
        assertTrue(RecoveryCheckInFreshness.isRecent("2026-12-15", today))
        assertTrue(RecoveryCheckInFreshness.isRecent("2026-12-09", today))
    }

    @Test fun rejectsOlderFutureAndMalformedDates() {
        assertFalse(RecoveryCheckInFreshness.isRecent("2026-12-08", today))
        assertFalse(RecoveryCheckInFreshness.isRecent("2026-12-16", today))
        assertFalse(RecoveryCheckInFreshness.isRecent("2026-02-30", today))
        assertFalse(RecoveryCheckInFreshness.isRecent(null, today))
        assertFalse(RecoveryCheckInFreshness.isRecent("", today))
    }
}
