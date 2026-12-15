package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_session_exercises",
    foreignKeys = [
        ForeignKey(entity = WorkoutSessionEntity::class, parentColumns = ["id"], childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ExerciseEntity::class, parentColumns = ["id"], childColumns = ["exerciseId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("sessionId"), Index("exerciseId"), Index("programmeExerciseId")]
)
data class WorkoutSessionExerciseEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exerciseId: String,
    val sortOrder: Int,
    val exerciseNameSnapshot: String,
    val targetSets: Int,
    val targetMinReps: Int,
    val targetMaxReps: Int,
    val restSeconds: Int,
    val notes: String? = null,
    /** Stable link to the exact programme prescription, retained as a snapshot reference. */
    val programmeExerciseId: String? = null,
    /** Working-load target copied from the programme when this session starts. */
    val targetWeightKilograms: Double? = null
)
