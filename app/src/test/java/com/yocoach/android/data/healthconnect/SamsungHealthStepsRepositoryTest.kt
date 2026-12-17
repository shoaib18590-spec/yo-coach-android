package com.yocoach.android.data.healthconnect

import androidx.health.connect.client.records.metadata.DataOrigin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class SamsungHealthStepsRepositoryTest {
    @Test
    fun stepQueryIsRestrictedToSamsungHealthOrigin() {
        val origins = SamsungHealthStepsRepository.samsungHealthOriginFilter()
        assertEquals(setOf(DataOrigin(SamsungHealthStepsRepository.SAMSUNG_HEALTH_PACKAGE)), origins)
        assertEquals("com.sec.android.app.shealth", origins.single().packageName)
    }

    @Test
    fun localDayRangeUsesCalendarBoundariesAndHandlesDaylightSavingChanges() {
        val date = LocalDate.of(2026, 3, 29)
        val zone = ZoneId.of("Europe/London")
        val (start, end) = SamsungHealthStepsRepository.localDayBounds(date, zone)
        assertEquals(date.atStartOfDay(zone).toInstant(), start)
        assertEquals(date.plusDays(1).atStartOfDay(zone).toInstant(), end)
        assertTrue("DST transition day should be 23 hours", java.time.Duration.between(start, end).toHours() == 23L)
    }
}
