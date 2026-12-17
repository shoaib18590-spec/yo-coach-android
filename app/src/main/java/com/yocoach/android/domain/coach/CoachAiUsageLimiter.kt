package com.yocoach.android.domain.coach

fun interface CoachAiUsageLimiter {
    fun tryAcquire(nowEpochMillis: Long): Boolean
}

object CoachAiUsageRules {
    const val MAX_REQUESTS_PER_DAY = 10
    const val MIN_INTERVAL_MILLIS = 5_000L

    fun canAcquire(
        currentDay: String,
        storedDay: String?,
        requestsToday: Int,
        lastRequestAtEpochMillis: Long,
        nowEpochMillis: Long
    ): Boolean {
        if (nowEpochMillis <= 0L || lastRequestAtEpochMillis > nowEpochMillis) return false
        val count = if (storedDay == currentDay) requestsToday else 0
        if (count >= MAX_REQUESTS_PER_DAY) return false
        return lastRequestAtEpochMillis <= 0L ||
            nowEpochMillis - lastRequestAtEpochMillis >= MIN_INTERVAL_MILLIS
    }

    fun remainingRequests(currentDay: String, storedDay: String?, requestsToday: Int): Int {
        val count = if (storedDay == currentDay) requestsToday.coerceAtLeast(0) else 0
        return (MAX_REQUESTS_PER_DAY - count).coerceAtLeast(0)
    }
}
