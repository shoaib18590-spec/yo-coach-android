package com.yocoach.android.domain.health

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object HealthConnectStepRules {
    const val SAMSUNG_HEALTH_PACKAGE = "com.sec.android.app.shealth"

    fun localDayRange(date: LocalDate, zoneId: ZoneId): Pair<Instant, Instant> {
        val start = date.atStartOfDay(zoneId).toInstant()
        val end = date.plusDays(1).atStartOfDay(zoneId).toInstant()
        return start to end
    }
}
