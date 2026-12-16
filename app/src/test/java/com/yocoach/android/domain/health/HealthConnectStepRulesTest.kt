package com.yocoach.android.domain.health

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthConnectStepRulesTest {
    @Test fun usesSamsungHealthAsTheOnlyAcceptedSource() {
        assertEquals("com.sec.android.app.shealth", HealthConnectStepRules.SAMSUNG_HEALTH_PACKAGE)
    }

    @Test fun localDayRangeRespectsTimezoneAndDaylightSaving() {
        val zone = ZoneId.of("Europe/London")
        val (start, end) = HealthConnectStepRules.localDayRange(LocalDate.of(2026, 3, 29), zone)
        assertEquals(23L * 60L * 60L, end.epochSecond - start.epochSecond)
        assertTrue(end.isAfter(start))
    }

    @Test fun ordinaryLocalDayHasTwentyFourHours() {
        val zone = ZoneId.of("Europe/London")
        val (start, end) = HealthConnectStepRules.localDayRange(LocalDate.of(2026, 2, 10), zone)
        assertEquals(24L * 60L * 60L, end.epochSecond - start.epochSecond)
    }
}
