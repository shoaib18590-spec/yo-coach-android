package com.yocoach.android.domain.training

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecoveryCheckInPromptRulesTest {
    @Test
    fun showsAfterWorkoutOnlyWhenNoCheckInExistsToday() {
        assertTrue(RecoveryCheckInPromptRules.shouldShow(false, false, null, "session-1"))
        assertFalse(RecoveryCheckInPromptRules.shouldShow(false, true, null, "session-1"))
    }

    @Test
    fun doesNotRepeatDismissedPromptOrShowForYouthProfiles() {
        assertFalse(RecoveryCheckInPromptRules.shouldShow(false, false, "session-1", "session-1"))
        assertTrue(RecoveryCheckInPromptRules.shouldShow(false, false, "session-1", "session-2"))
        assertFalse(RecoveryCheckInPromptRules.shouldShow(true, false, null, "session-1"))
    }
}
