package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A prescription row. The same exercise may appear more than once in a programme. */
@Entity(
    tableName = "programme_exercises",
    foreignKeys = [
        ForeignKey(entity = ProgrammeEntity::class, parentColumns = ["id"], childColumns = ["programmeId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ExerciseEntity::class, parentColumns = ["id"], childColumns = ["exerciseId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("programmeId"), Index("exerciseId")]
)
data class ProgrammeExerciseEntity(
    @PrimaryKey val id: String,
    val programmeId: String,
    val exerciseId: String,
    val sortOrder: Int,
    val dayLabel: String,
    val targetSets: Int,
    val minReps: Int,
    val maxReps: Int,
    val restSeconds: Int,
    val notes: String? = null,
    /** Optional coach-approved working load for future sessions. */
    val targetWeightKilograms: Double? = null
)
