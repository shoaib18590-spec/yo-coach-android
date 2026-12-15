package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Replaceable, reviewed exercise demonstration media with source and licence provenance.
 * Asset paths point to bundled files, so the exercise library works offline.
 */
@Entity(
    tableName = "exercise_media_assets",
    indices = [Index("isApproved"), Index("isActive")]
)
data class ExerciseMediaAssetEntity(
    @PrimaryKey val assetId: String,
    /** App-private asset paths for the two movement positions. */
    val startAssetPath: String,
    val endAssetPath: String?,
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
