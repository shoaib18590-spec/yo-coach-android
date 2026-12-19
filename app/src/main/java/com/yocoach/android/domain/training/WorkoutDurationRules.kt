package com.yocoach.android.domain.training

/** Computes active workout time, excluding every completed and currently open pause interval. */
object WorkoutDurationRules {
    fun elapsedSeconds(
        startedAtEpochMillis: Long,
        nowEpochMillis: Long,
        totalPausedDurationMillis: Long = 0L,
        pausedAtEpochMillis: Long? = null
    ): Long {
        if (startedAtEpochMillis <= 0L || nowEpochMillis < 0L || totalPausedDurationMillis < 0L) return 0L
        val effectiveNow = pausedAtEpochMillis?.let { minOf(nowEpochMillis, it) } ?: nowEpochMillis
        if (effectiveNow < startedAtEpochMillis) return 0L
        // When currently paused, effectiveNow is the pause boundary. The open
        // pause must not also be subtracted from that already-clamped interval.
        return ((effectiveNow - startedAtEpochMillis - totalPausedDurationMillis).coerceAtLeast(0L) / 1_000L)
    }
}
