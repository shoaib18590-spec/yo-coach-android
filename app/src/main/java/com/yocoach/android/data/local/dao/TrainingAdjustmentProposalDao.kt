package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.yocoach.android.data.local.entity.TrainingAdjustmentProposalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingAdjustmentProposalDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(proposal: TrainingAdjustmentProposalEntity)

    /** Enforces one outstanding proposal per programme exercise in a single transaction. */
    @Transaction
    suspend fun insertIfNoPending(proposal: TrainingAdjustmentProposalEntity) {
        check(getPendingForExercise(proposal.programmeExerciseId) == null) {
            "There is already a load proposal waiting for this exercise."
        }
        insert(proposal)
    }

    @Query("SELECT * FROM training_adjustment_proposals WHERE status = 'PROPOSED' ORDER BY createdAtEpochMillis DESC, id DESC")
    fun observePending(): Flow<List<TrainingAdjustmentProposalEntity>>

    @Query("SELECT * FROM training_adjustment_proposals ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<TrainingAdjustmentProposalEntity>>

    @Query("SELECT * FROM training_adjustment_proposals WHERE id = :id ORDER BY createdAtEpochMillis DESC, id DESC LIMIT 1")
    suspend fun getById(id: String): TrainingAdjustmentProposalEntity?

    @Query("SELECT * FROM training_adjustment_proposals WHERE programmeExerciseId = :programmeExerciseId AND status = 'PROPOSED' LIMIT 1")
    suspend fun getPendingForExercise(programmeExerciseId: String): TrainingAdjustmentProposalEntity?

    @Query("""
        UPDATE programme_exercises
        SET targetWeightKilograms = :proposedWeight
        WHERE id = :programmeExerciseId
          AND targetWeightKilograms IS :expectedCurrentWeight
    """)
    suspend fun applyProgrammeWeight(
        programmeExerciseId: String,
        expectedCurrentWeight: Double?,
        proposedWeight: Double
    ): Int

    @Query("""
        UPDATE training_adjustment_proposals
        SET status = 'ACCEPTED', decidedAtEpochMillis = :decidedAt
        WHERE id = :proposalId AND status = 'PROPOSED'
    """)
    suspend fun markAccepted(proposalId: String, decidedAt: Long): Int

    @Query("""
        UPDATE training_adjustment_proposals
        SET status = 'REJECTED', decidedAtEpochMillis = :decidedAt
        WHERE id = :proposalId AND status = 'PROPOSED'
    """)
    suspend fun markRejected(proposalId: String, decidedAt: Long): Int

    /** Applies the prescription and records acceptance atomically, only if it is still unchanged. */
    @Transaction
    suspend fun accept(proposalId: String, decidedAt: Long) {
        val proposal = getById(proposalId) ?: error("This proposal could not be found.")
        check(proposal.status == "PROPOSED") { "This proposal has already been decided." }
        val updated = applyProgrammeWeight(
            proposal.programmeExerciseId,
            proposal.currentWeightKilograms,
            proposal.proposedWeightKilograms
        )
        check(updated == 1) { "The programme changed since this proposal was made. Review it again before applying." }
        check(markAccepted(proposalId, decidedAt) == 1) { "This proposal has already been decided." }
    }

    @Transaction
    suspend fun reject(proposalId: String, decidedAt: Long) {
        check(markRejected(proposalId, decidedAt) == 1) { "This proposal has already been decided." }
    }
}
