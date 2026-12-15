package com.yocoach.android.domain.training

/** Safety and input rules for a proposed programme load change. */
object TrainingAdjustmentProposalRules {
    fun validate(
        currentWeightKilograms: Double?,
        proposedWeightKilograms: Double,
        reason: String,
        recentSessions: List<SessionPerformanceEvidence>,
        recoveryReadiness: RecoveryReadiness,
        currentPainReported: Boolean,
        recoveryConcernReported: Boolean = false
    ): String? {
        if (currentWeightKilograms == null || !currentWeightKilograms.isFinite() || currentWeightKilograms <= 0.0) {
            return "A valid current programme load is required before proposing an increase."
        }
        if (!proposedWeightKilograms.isFinite() || proposedWeightKilograms <= currentWeightKilograms) {
            return "The proposed load must be a valid value greater than the current load."
        }
        if (reason.isBlank()) return "Explain why this change is being proposed."
        if (currentPainReported || recentSessions.any { it.painReported }) {
            return "A load increase cannot be proposed while pain is reported."
        }
        if (recoveryConcernReported) return "A load increase should wait while low energy, high soreness or very short sleep is reported."
        if (TrainingDecisionRules.evaluateLoadProgression(recentSessions, recoveryReadiness) !=
            LoadDecision.CONSIDER_INCREASE
        ) {
            return "Two successful recent sessions and confirmed readiness are required before proposing an increase."
        }
        return null
    }
}
