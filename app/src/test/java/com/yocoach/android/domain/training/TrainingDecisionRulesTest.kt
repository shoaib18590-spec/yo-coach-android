package com.yocoach.android.domain.training

import org.junit.Assert.assertEquals
import org.junit.Test

class TrainingDecisionRulesTest {
    private val successful = SessionPerformanceEvidence(
        plannedSets = 3,
        completedSets = 3,
        repTargetsMet = true,
        painReported = false
    )

    @Test
    fun requiresTwoSuccessfulSessionsAndReadyRecoveryBeforeConsideringIncrease() {
        assertEquals(
            LoadDecision.HOLD,
            TrainingDecisionRules.evaluateLoadProgression(
                listOf(successful),
                RecoveryReadiness.READY
            )
        )
        assertEquals(
            LoadDecision.CONSIDER_INCREASE,
            TrainingDecisionRules.evaluateLoadProgression(
                listOf(successful, successful),
                RecoveryReadiness.READY
            )
        )
    }

    @Test
    fun moreCompletedSetsThanPlannedCannotQualifyAsSuccessfulEvidence() {
        val inconsistent = successful.copy(completedSets = 4)
        assertEquals(
            LoadDecision.HOLD,
            TrainingDecisionRules.evaluateLoadProgression(
                listOf(successful, inconsistent),
                RecoveryReadiness.READY
            )
        )
    }

    @Test
    fun painOrPoorRecoveryBlocksProgression() {
        val pain = successful.copy(painReported = true)
        assertEquals(
            LoadDecision.REVIEW_RECOVERY_OR_TECHNIQUE,
            TrainingDecisionRules.evaluateLoadProgression(
                listOf(successful, pain),
                RecoveryReadiness.READY
            )
        )
        assertEquals(
            LoadDecision.REVIEW_RECOVERY_OR_TECHNIQUE,
            TrainingDecisionRules.evaluateLoadProgression(
                listOf(successful, successful),
                RecoveryReadiness.NOT_READY
            )
        )
    }

    @Test
    fun unknownRecoveryNeverTriggersIncrease() {
        assertEquals(
            LoadDecision.HOLD,
            TrainingDecisionRules.evaluateLoadProgression(
                listOf(successful, successful),
                RecoveryReadiness.UNKNOWN
            )
        )
    }

    @Test
    fun completedWorkoutCannotBeResumedOrRewritten() {
        assertEquals(
            false,
            WorkoutSessionTransitions.canTransition(
                WorkoutSessionStatus.COMPLETED,
                WorkoutSessionStatus.IN_PROGRESS
            )
        )
        assertEquals(
            true,
            WorkoutSessionTransitions.canTransition(
                WorkoutSessionStatus.IN_PROGRESS,
                WorkoutSessionStatus.PAUSED
            )
        )
        assertEquals(
            true,
            WorkoutSessionTransitions.canTransition(
                WorkoutSessionStatus.PAUSED,
                WorkoutSessionStatus.IN_PROGRESS
            )
        )
        assertEquals(
            true,
            WorkoutSessionTransitions.canTransition(
                WorkoutSessionStatus.PAUSED,
                WorkoutSessionStatus.COMPLETED
            )
        )
        assertEquals(
            true,
            WorkoutSessionTransitions.canTransition(
                WorkoutSessionStatus.PAUSED,
                WorkoutSessionStatus.CANCELLED
            )
        )
        assertEquals(
            true,
            WorkoutSessionTransitions.canTransition(
                WorkoutSessionStatus.IN_PROGRESS,
                WorkoutSessionStatus.COMPLETED
            )
        )
    }
}
