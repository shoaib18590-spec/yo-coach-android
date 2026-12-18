package com.yocoach.android.domain.training

/** Prevents a post-workout recovery prompt after a same-day check-in or prior dismissal. */
object RecoveryCheckInPromptRules {
    fun shouldShow(
        under18: Boolean,
        hasCompletedCheckInToday: Boolean,
        dismissedSessionId: String?,
        completedSessionId: String
    ): Boolean = !under18 &&
        !hasCompletedCheckInToday &&
        dismissedSessionId != completedSessionId
}
