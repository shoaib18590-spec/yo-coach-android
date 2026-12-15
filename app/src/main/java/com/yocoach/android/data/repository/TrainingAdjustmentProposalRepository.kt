package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.TrainingAdjustmentProposalDao
import com.yocoach.android.data.local.entity.TrainingAdjustmentProposalEntity
import com.yocoach.android.domain.training.RecoveryReadiness
import com.yocoach.android.domain.training.SessionPerformanceEvidence
import com.yocoach.android.domain.training.TrainingAdjustmentProposalRules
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
        nowEpochMillis: Long,
        recoveryConcernReported: Boolean = false
    ): String {
        require(programmeExerciseId.isNotBlank()) { "A programme exercise is required." }
        require(exerciseName.isNotBlank()) { "An exercise name is required." }
        TrainingAdjustmentProposalRules.validate(
            currentWeightKilograms = currentWeightKilograms,
            proposedWeightKilograms = proposedWeightKilograms,
            reason = reason,
            recentSessions = recentSessions,
            recoveryReadiness = recoveryReadiness,
            currentPainReported = currentPainReported,
            recoveryConcernReported = recoveryConcernReported
        )?.let { throw IllegalArgumentException(it) }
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
