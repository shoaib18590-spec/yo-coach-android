package com.yocoach.android.domain.training

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrainingAdjustmentProposalRulesTest {
    private val successful = SessionPerformanceEvidence(3, 3, true, false)

    @Test
    fun allowsProposalOnlyAfterTwoSuccessfulSessionsAndReadyCheckIn() {
        assertNull(
            TrainingAdjustmentProposalRules.validate(
                currentWeightKilograms = 20.0,
                proposedWeightKilograms = 22.0,
                reason = "All prescribed reps completed with good technique.",
                recentSessions = listOf(successful, successful),
                recoveryReadiness = RecoveryReadiness.READY,
                currentPainReported = false
            )
        )
    }

    @Test
    fun rejectsProposalWhenEvidenceOrReadinessIsInsufficient() {
        val result = TrainingAdjustmentProposalRules.validate(
            currentWeightKilograms = 20.0,
            proposedWeightKilograms = 22.0,
            reason = "Progression",
            recentSessions = listOf(successful),
            recoveryReadiness = RecoveryReadiness.READY,
            currentPainReported = false
        )
        assertEquals(true, result?.contains("Two successful") == true)
    }

    @Test
    fun painAlwaysBlocksProposal() {
        val result = TrainingAdjustmentProposalRules.validate(
            currentWeightKilograms = 20.0,
            proposedWeightKilograms = 22.0,
            reason = "Progression",
            recentSessions = listOf(successful, successful),
            recoveryReadiness = RecoveryReadiness.READY,
            currentPainReported = true
        )
        assertEquals(true, result?.contains("pain") == true)
    }

    @Test
    fun lowEnergyOrHighSorenessBlocksProposalEvenWhenReadyWasSelected() {
        val result = TrainingAdjustmentProposalRules.validate(
            currentWeightKilograms = 20.0,
            proposedWeightKilograms = 22.0,
            reason = "Progression",
            recentSessions = listOf(successful, successful),
            recoveryReadiness = RecoveryReadiness.READY,
            currentPainReported = false,
            recoveryConcernReported = true
        )
        assertEquals(true, result?.contains("low energy or high soreness") == true)
    }

    @Test
    fun rejectsNonIncreasingOrInvalidLoadsAndMissingReason() {
        val evidence = listOf(successful, successful)
        assertEquals(true, TrainingAdjustmentProposalRules.validate(20.0, 20.0, "Reason", evidence, RecoveryReadiness.READY, false) != null)
        assertEquals(true, TrainingAdjustmentProposalRules.validate(20.0, 0.0, "Reason", evidence, RecoveryReadiness.READY, false) != null)
        assertEquals(true, TrainingAdjustmentProposalRules.validate(20.0, 22.0, " ", evidence, RecoveryReadiness.READY, false) != null)
        assertEquals(true, TrainingAdjustmentProposalRules.validate(null, 22.0, "Reason", evidence, RecoveryReadiness.READY, false) != null)
        assertEquals(true, TrainingAdjustmentProposalRules.validate(Double.NaN, 22.0, "Reason", evidence, RecoveryReadiness.READY, false) != null)
        assertEquals(true, TrainingAdjustmentProposalRules.validate(20.0, Double.POSITIVE_INFINITY, "Reason", evidence, RecoveryReadiness.READY, false) != null)
    }
}
