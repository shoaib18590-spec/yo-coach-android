package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.TrainingAdjustmentProposalDao
import com.yocoach.android.data.local.entity.TrainingAdjustmentProposalEntity
import com.yocoach.android.domain.training.RecoveryReadiness
import com.yocoach.android.domain.training.SessionPerformanceEvidence
import com.yocoach.android.domain.training.LoadDecision
import com.yocoach.android.domain.training.TrainingDecisionRules
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class TrainingAdjustmentProposalRepository(
    private val dao: TrainingAdjustmentProposalDao
) {
    fun observePending(): Flow<List<TrainingAdjustmentProposalEntity>> = dao.observePending()
    fun observeAll(): Flow<List<TrainingAdjustmentProposalEntity>> = dao.observeAll()

    suspend fun proposeLoadIncrease(
        programmeExerciseId: String,
        exerciseName: String,
        currentWeightKilograms: Double?,
        proposedWeightKilograms: Double,
        reason: String,
        recentSessions: List<SessionPerformanceEvidence>,
        recoveryReadiness: RecoveryReadiness,
        currentPainReported: Boolean,
        nowEpochMillis: Long
    ): String {
        require(programmeExerciseId.isNotBlank()) { "A programme exercise is required." }
        require(exerciseName.isNotBlank()) { "An exercise name is required." }
        require(currentWeightKilograms == null || currentWeightKilograms > 0.0) {
            "The current load must be greater than zero."
        }
        require(proposedWeightKilograms > 0.0 &&
            (currentWeightKilograms == null || proposedWeightKilograms > currentWeightKilograms)) {
            "The proposed load must be greater than the current load."
        }
        require(reason.isNotBlank()) { "Explain why this change is being proposed." }
        require(!currentPainReported && recentSessions.none { it.painReported }) {
            "A load increase cannot be proposed while pain is reported."
        }
        require(TrainingDecisionRules.evaluateLoadProgression(recentSessions, recoveryReadiness) == LoadDecision.CONSIDER_INCREASE) {
            "Two successful recent sessions and confirmed readiness are required before proposing an increase."
        }
        require(nowEpochMillis >= 0L) { "The proposal time is invalid." }
        require(dao.getPendingForExercise(programmeExerciseId) == null) {
            "There is already a load proposal waiting for this exercise."
        }

        val id = UUID.randomUUID().toString()
        dao.insert(
            TrainingAdjustmentProposalEntity(
                id = id,
                programmeExerciseId = programmeExerciseId,
                exerciseNameSnapshot = exerciseName.trim(),
                currentWeightKilograms = currentWeightKilograms,
                proposedWeightKilograms = proposedWeightKilograms,
                reason = reason.trim(),
                status = "PROPOSED",
                createdAtEpochMillis = nowEpochMillis
            )
        )
        return id
    }

    suspend fun accept(proposalId: String, nowEpochMillis: Long) {
        require(nowEpochMillis >= 0L) { "The decision time is invalid." }
        dao.accept(proposalId, nowEpochMillis)
    }

    suspend fun reject(proposalId: String, nowEpochMillis: Long) {
        require(nowEpochMillis >= 0L) { "The decision time is invalid." }
        dao.reject(proposalId, nowEpochMillis)
    }
}
