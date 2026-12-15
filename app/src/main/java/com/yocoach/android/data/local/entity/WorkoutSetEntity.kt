package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(entity = WorkoutSessionExerciseEntity::class, parentColumns = ["id"], childColumns = ["sessionExerciseId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("sessionExerciseId")]
)
data class WorkoutSetEntity(
    @PrimaryKey val id: String,
    val sessionExerciseId: String,
    val setNumber: Int,
    val targetReps: Int,
    val completedReps: Int? = null,
    val weightKilograms: Double? = null,
    val isCompleted: Boolean = false,
    val completedAtEpochMillis: Long? = null,
    val perceivedEffort: Int? = null,
    val notes: String? = null
)