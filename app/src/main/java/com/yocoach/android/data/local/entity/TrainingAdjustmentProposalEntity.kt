package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A proposed programme load change. It has no effect until explicitly accepted. */
@Entity(
    tableName = "training_adjustment_proposals",
    foreignKeys = [
        ForeignKey(
            entity = ProgrammeExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["programmeExerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("programmeExerciseId"), Index("status"), Index("createdAtEpochMillis")]
)
data class TrainingAdjustmentProposalEntity(
    @PrimaryKey val id: String,
    val programmeExerciseId: String,
    val exerciseNameSnapshot: String,
    val currentWeightKilograms: Double?,
    val proposedWeightKilograms: Double,
    val reason: String,
    /** PROPOSED, ACCEPTED or REJECTED. */
    val status: String,
    val createdAtEpochMillis: Long,
    val decidedAtEpochMillis: Long? = null
)
