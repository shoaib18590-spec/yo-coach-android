package com.yocoach.android.domain.training

/**
 * Calculates rest from the persisted completion timestamp rather than a UI
 * countdown. The result therefore remains correct after backgrounding,
 * process recreation, or locking the device.
 */
object RestTimerRules {
    fun remainingSeconds(
        completedAtEpochMillis: Long,
        restSeconds: Int,
        nowEpochMillis: Long
    ): Int {
        if (completedAtEpochMillis <= 0L || restSeconds <= 0 || nowEpochMillis < 0L) return 0
        val restMillis = restSeconds.toLong() * 1_000L
        val elapsedMillis = (nowEpochMillis - completedAtEpochMillis).coerceAtLeast(0L)
        val remainingMillis = (restMillis - elapsedMillis).coerceAtLeast(0L)
        return ((remainingMillis + 999L) / 1_000L).toInt()
    }
}
