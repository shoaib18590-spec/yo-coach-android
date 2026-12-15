package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.Index
import androidx.room.PrimaryKey

/** Canonical exercise catalogue entry. Media is referenced by licensed asset IDs, never guessed URLs. */
@Entity(
    tableName = "exercises",
    indices = [Index("name"), Index("primaryMuscleGroup"), Index("equipment")]
)
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val primaryMuscleGroup: String,
    /** JSON-encoded list of secondary muscle groups. */
    val secondaryMuscleGroupsJson: String = "[]",
    val equipment: String,
    val movementPattern: String,
    val difficulty: String,
    /** Optional licensed media asset identifier. */
    val maleMediaAssetId: String? = null,
    val femaleMediaAssetId: String? = null,
    /** Shared, non-gendered demonstration asset used by the exercise detail view. */
    val demonstrationMediaAssetId: String? = null,
    val safetyNotes: String? = null,
    /** Ordered, user-facing exercise setup and execution steps. */
    @ColumnInfo(defaultValue = "''") val instructions: String = "",
    /** Optional technique reminders and common form corrections. */
    val formTips: String? = null,
    val isPublished: Boolean = false
)