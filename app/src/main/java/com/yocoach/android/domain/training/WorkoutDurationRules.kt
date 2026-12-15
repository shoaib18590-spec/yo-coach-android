package com.yocoach.android.domain.training

/** Computes elapsed workout time from its saved start timestamp. */
object WorkoutDurationRules {
    fun elapsedSeconds(startedAtEpochMillis: Long, nowEpochMillis: Long): Long {
        if (startedAtEpochMillis <= 0L || nowEpochMillis < 0L) return 0L
        return ((nowEpochMillis - startedAtEpochMillis).coerceAtLeast(0L) / 1_000L)
    }
}
