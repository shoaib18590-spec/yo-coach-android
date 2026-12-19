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
        val currentPause = pausedAtEpochMillis?.let { (nowEpochMillis - it).coerceAtLeast(0L) } ?: 0L
        val totalPaused = totalPausedDurationMillis + currentPause
        return ((effectiveNow - startedAtEpochMillis - totalPaused).coerceAtLeast(0L) / 1_000L)
    }
}
