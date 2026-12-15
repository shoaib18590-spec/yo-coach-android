package com.yocoach.android.domain.training

import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Recovery check-ins are short-lived context, not a permanent user attribute.
 * Only a check-in from today or the previous six calendar days is current enough
 * to influence a coaching summary. Future and malformed dates are rejected.
 */
object RecoveryCheckInFreshness {
    const val MAX_AGE_DAYS = 6L

    fun isRecent(checkInDate: String?, today: LocalDate): Boolean {
        if (checkInDate.isNullOrBlank()) return false
        val parsed = try {
            LocalDate.parse(checkInDate)
        } catch (_: DateTimeParseException) {
            return false
        }
        val age = java.time.temporal.ChronoUnit.DAYS.between(parsed, today)
        return age in 0L..MAX_AGE_DAYS
    }
}
