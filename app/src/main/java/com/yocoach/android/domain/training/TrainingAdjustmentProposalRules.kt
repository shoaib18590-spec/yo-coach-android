package com.yocoach.android.domain.training

/** Safety and input rules for a proposed programme load change. */
object TrainingAdjustmentProposalRules {
    fun validate(
        currentWeightKilograms: Double?,
        proposedWeightKilograms: Double,
        reason: String,
        recentSessions: List<SessionPerformanceEvidence>,
        recoveryReadiness: RecoveryReadiness,
        currentPainReported: Boolean
    ): String? {
        if (currentWeightKilograms != null && currentWeightKilograms <= 0.0) {
            return "The current load must be greater than zero."
        }
        if (proposedWeightKilograms <= 0.0 ||
            (currentWeightKilograms != null && proposedWeightKilograms <= currentWeightKilograms)
        ) {
            return "The proposed load must be greater than the current load."
        }
        if (reason.isBlank()) return "Explain why this change is being proposed."
        if (currentPainReported || recentSessions.any { it.painReported }) {
            return "A load increase cannot be proposed while pain is reported."
        }
        if (TrainingDecisionRules.evaluateLoadProgression(recentSessions, recoveryReadiness) !=
            LoadDecision.CONSIDER_INCREASE
        ) {
            return "Two successful recent sessions and confirmed readiness are required before proposing an increase."
        }
        return null
    }
}
