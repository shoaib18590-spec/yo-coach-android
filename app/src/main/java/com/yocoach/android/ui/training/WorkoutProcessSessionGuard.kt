package com.yocoach.android.ui.training

/**
 * Wall-clock marker for the current Android process. An in-progress workout that
 * predates this marker may have been interrupted by process death. The UI asks
 * the user to resolve it instead of silently assuming elapsed time is accurate.
 */
internal object WorkoutProcessSessionGuard {
    val startedAtEpochMillis: Long = System.currentTimeMillis()
}
