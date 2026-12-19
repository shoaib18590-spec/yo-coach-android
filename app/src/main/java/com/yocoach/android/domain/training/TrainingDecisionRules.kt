package com.yocoach.android.domain.training

enum class RecoveryReadiness { READY, NOT_READY, UNKNOWN }

data class SessionPerformanceEvidence(
    val plannedSets: Int,
    val completedSets: Int,
    val repTargetsMet: Boolean,
    val painReported: Boolean
) {
    val completedSuccessfully: Boolean
        get() = plannedSets > 0 &&
            completedSets == plannedSets &&
            repTargetsMet &&
            !painReported
}

enum class LoadDecision {
    HOLD,
    CONSIDER_INCREASE,
    REVIEW_RECOVERY_OR_TECHNIQUE
}

/**
 * Deterministic safety gate for an AI-generated progression recommendation.
 * It never changes a user's prescribed load; it only determines whether an
 * increase may be considered for explicit user approval.
 */
object TrainingDecisionRules {
    fun evaluateLoadProgression(
        recentSessions: List<SessionPerformanceEvidence>,
        recoveryReadiness: RecoveryReadiness
    ): LoadDecision {
        if (recentSessions.any { it.painReported }) {
            return LoadDecision.REVIEW_RECOVERY_OR_TECHNIQUE
        }
        if (recoveryReadiness == RecoveryReadiness.NOT_READY) {
            return LoadDecision.REVIEW_RECOVERY_OR_TECHNIQUE
        }
        if (recentSessions.size < 2 || recoveryReadiness != RecoveryReadiness.READY) {
            return LoadDecision.HOLD
        }
        val latestTwo = recentSessions.takeLast(2)
        return if (latestTwo.all { it.completedSuccessfully }) {
            LoadDecision.CONSIDER_INCREASE
        } else {
            LoadDecision.HOLD
        }
    }
}

enum class WorkoutSessionStatus { IN_PROGRESS, PAUSED, COMPLETED, CANCELLED }

/** Mirrors the persisted workout lifecycle, including explicit pause/resume. */
object WorkoutSessionTransitions {
    fun canTransition(from: WorkoutSessionStatus, to: WorkoutSessionStatus): Boolean =
        when (from) {
            WorkoutSessionStatus.IN_PROGRESS -> to in setOf(
                WorkoutSessionStatus.PAUSED,
                WorkoutSessionStatus.COMPLETED,
                WorkoutSessionStatus.CANCELLED
            )
            WorkoutSessionStatus.PAUSED -> to in setOf(
                WorkoutSessionStatus.IN_PROGRESS,
                WorkoutSessionStatus.COMPLETED,
                WorkoutSessionStatus.CANCELLED
            )
            WorkoutSessionStatus.COMPLETED,
            WorkoutSessionStatus.CANCELLED -> false
        }
}
