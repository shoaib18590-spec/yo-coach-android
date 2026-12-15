package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Replaceable, reviewed exercise demonstration media.
 * Provenance stays beside the local asset so imagery can be swapped without changing exercise IDs.
 */
@Entity(
    tableName = "exercise_media_assets",
    indices = [Index("isApproved"), Index("isActive")]
)
data class ExerciseMediaAssetEntity(
    @PrimaryKey val assetId: String,
    /** App-private relative path, for example exercise_media/chest_press.webp. */
    val localAssetPath: String,
    val mimeType: String,
    val sourceName: String,
    val sourceUrl: String?,
    val attributionText: String?,
    val licenseName: String,
    val licenseUrl: String?,
    val reviewedAtEpochMillis: Long,
    val isApproved: Boolean = false,
    val isActive: Boolean = true
)
