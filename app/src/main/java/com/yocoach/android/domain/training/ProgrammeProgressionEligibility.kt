package com.yocoach.android.domain.training

/** Minimal evidence required to consider changing one saved programme exercise load. */
data class ProgrammeLoadEvidence(
    val plannedSets: Int,
    val completedSets: Int,
    val repTargetsMet: Boolean,
    val loggedLoadSetCount: Int,
    val minLoggedLoadKilograms: Double?,
    val maxLoggedLoadKilograms: Double?
)

object ProgrammeProgressionEligibility {
    fun canPrepareProposal(
        currentWeightKilograms: Double?,
        recentSessions: List<ProgrammeLoadEvidence>,
        recoveryReadiness: RecoveryReadiness,
        currentPainReported: Boolean,
        recoveryConcernReported: Boolean = false
    ): Boolean {
        if (currentWeightKilograms == null || !currentWeightKilograms.isFinite() || currentWeightKilograms <= 0.0) {
            return false
        }
        if (recoveryReadiness != RecoveryReadiness.READY || currentPainReported || recoveryConcernReported || recentSessions.size < 2) {
            return false
        }
        return recentSessions.take(2).all { session ->
            session.plannedSets > 0 &&
                session.completedSets == session.plannedSets &&
                session.repTargetsMet &&
                session.loggedLoadSetCount == session.plannedSets &&
                session.minLoggedLoadKilograms != null && session.minLoggedLoadKilograms.isFinite() &&
                session.maxLoggedLoadKilograms != null && session.maxLoggedLoadKilograms.isFinite() &&
                kotlin.math.abs(session.minLoggedLoadKilograms - currentWeightKilograms) < 0.001 &&
                kotlin.math.abs(session.maxLoggedLoadKilograms - currentWeightKilograms) < 0.001
        }
    }
}
