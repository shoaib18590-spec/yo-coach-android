package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "programme_exercises",
    primaryKeys = ["programmeId", "exerciseId"],
    foreignKeys = [
        ForeignKey(entity = ProgrammeEntity::class, parentColumns = ["id"], childColumns = ["programmeId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ExerciseEntity::class, parentColumns = ["id"], childColumns = ["exerciseId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("exerciseId")]
)
data class ProgrammeExerciseEntity(
    val programmeId: String,
    val exerciseId: String,
    val sortOrder: Int,
    val dayLabel: String,
    val targetSets: Int,
    val minReps: Int,
    val maxReps: Int,
    val restSeconds: Int,
    val notes: String? = null
)