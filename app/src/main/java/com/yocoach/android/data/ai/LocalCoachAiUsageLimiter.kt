package com.yocoach.android.data.ai

import android.content.Context
import com.yocoach.android.domain.coach.CoachAiUsageLimiter
import com.yocoach.android.domain.coach.CoachAiUsageRules
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class LocalCoachAiUsageLimiter(
    context: Context,
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : CoachAiUsageLimiter {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME, Context.MODE_PRIVATE
    )

    @Synchronized
    override fun tryAcquire(nowEpochMillis: Long): Boolean {
        val currentDay = localDay(nowEpochMillis)
        val storedDay = preferences.getString(KEY_DAY, null)
        val count = preferences.getInt(KEY_COUNT, 0)
        val lastRequestAt = preferences.getLong(KEY_LAST_REQUEST, 0L)
        if (!CoachAiUsageRules.canAcquire(currentDay, storedDay, count, lastRequestAt, nowEpochMillis)) {
            return false
        }
        val nextCount = if (storedDay == currentDay) count + 1 else 1
        return preferences.edit()
            .putString(KEY_DAY, currentDay)
            .putInt(KEY_COUNT, nextCount)
            .putLong(KEY_LAST_REQUEST, nowEpochMillis)
            .commit()
    }

    fun remainingRequestsToday(nowEpochMillis: Long = System.currentTimeMillis()): Int {
        val currentDay = localDay(nowEpochMillis)
        return CoachAiUsageRules.remainingRequests(
            currentDay,
            preferences.getString(KEY_DAY, null),
            preferences.getInt(KEY_COUNT, 0)
        )
    }

    private fun localDay(nowEpochMillis: Long): String =
        LocalDate.ofInstant(Instant.ofEpochMilli(nowEpochMillis), zoneId).toString()

    companion object {
        const val PREFERENCES_NAME = "yo_coach_ai_usage"
        private const val KEY_DAY = "day"
        private const val KEY_COUNT = "count"
        private const val KEY_LAST_REQUEST = "last_request_at"
    }
}
