package com.yocoach.android.data.local

import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.dao.ExerciseMediaAssetDao
import com.yocoach.android.data.local.entity.ExerciseMediaAssetEntity

/**
 * Reserves stable IDs for future exercise illustrations.
 *
 * No illustration files are currently bundled in app/src/main/assets/exercise_media.
 * These records therefore remain inactive and unapproved. They must not be presented
 * as licensed or reviewed media until the actual files and their provenance are checked in.
 */
object ExerciseMediaCatalogSeeder {
    private fun pendingAsset(id: String, hasEndFrame: Boolean = true) = ExerciseMediaAssetEntity(
        assetId = id,
        startAssetPath = "exercise_media/${id}_start.webp",
        endAssetPath = if (hasEndFrame) "exercise_media/${id}_end.webp" else null,
        mimeType = "image/webp",
        sourceName = "Pending asset",
        sourceUrl = null,
        attributionText = "Illustration file not yet bundled or reviewed.",
        licenseName = "Not yet verified",
        licenseUrl = null,
        reviewedAtEpochMillis = 0L,
        isApproved = false,
        isActive = false
    )

    private val pendingAssets = listOf(
        pendingAsset("media_machine_chest_press"),
        pendingAsset("media_dumbbell_bench_press"),
        pendingAsset("media_lat_pulldown"),
        pendingAsset("media_seated_cable_row"),
        pendingAsset("media_machine_shoulder_press"),
        pendingAsset("media_cable_lateral_raise"),
        pendingAsset("media_reverse_pec_deck"),
        pendingAsset("media_leg_press"),
        pendingAsset("media_hip_thrust"),
        pendingAsset("media_pallof_press"),
        pendingAsset("media_dead_bug"),
        pendingAsset("media_forearm_plank", hasEndFrame = false),
        pendingAsset("media_stationary_bike", hasEndFrame = false),
        pendingAsset("media_standing_calf_raise")
    )

    private val exerciseLinks = mapOf(
        "chest_machine_press" to "media_machine_chest_press",
        "chest_db_bench" to "media_dumbbell_bench_press",
        "back_lat_pulldown" to "media_lat_pulldown",
        "back_seated_row" to "media_seated_cable_row",
        "shoulder_machine_press" to "media_machine_shoulder_press",
        "shoulder_cable_lateral" to "media_cable_lateral_raise",
        "shoulder_reverse_pecdeck" to "media_reverse_pec_deck",
        "legs_leg_press" to "media_leg_press",
        "legs_hip_thrust" to "media_hip_thrust",
        "core_pallof_press" to "media_pallof_press",
        "core_dead_bug" to "media_dead_bug",
        "core_plank" to "media_forearm_plank",
        "cardio_stationary_bike" to "media_stationary_bike",
        "legs_calf_raise" to "media_standing_calf_raise"
    )

    suspend fun seed(
        exerciseDao: ExerciseCatalogDao,
        mediaDao: ExerciseMediaAssetDao
    ) {
        // Replace any earlier placeholder rows so stale "approved" metadata cannot
        // expose missing files or an unverified licence in an existing installation.
        mediaDao.saveAll(pendingAssets)
        exerciseLinks.forEach { (exerciseId, assetId) ->
            exerciseDao.setDemonstrationMediaAsset(exerciseId, assetId)
        }
    }
}
