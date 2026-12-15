package com.yocoach.android.domain.training

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecoveryReadinessRulesTest {
    @Test
    fun lowEnergyOrHighSorenessPausesProgression() {
        assertTrue(RecoveryReadinessRules.hasProgressionConcern(1, null))
        assertTrue(RecoveryReadinessRules.hasProgressionConcern(2, 2))
        assertTrue(RecoveryReadinessRules.hasProgressionConcern(null, 4))
        assertTrue(RecoveryReadinessRules.hasProgressionConcern(5, 5))
        assertTrue(RecoveryReadinessRules.hasProgressionConcern(5, 2, 3.5))
    }

    @Test
    fun moderateEnergyAndSorenessDoNotAutomaticallyPauseProgression() {
        assertFalse(RecoveryReadinessRules.hasProgressionConcern(3, 3))
        assertFalse(RecoveryReadinessRules.hasProgressionConcern(4, 2))
        assertFalse(RecoveryReadinessRules.hasProgressionConcern(5, 2, 4.0))
        assertFalse(RecoveryReadinessRules.hasProgressionConcern(null, null))
    }
}
