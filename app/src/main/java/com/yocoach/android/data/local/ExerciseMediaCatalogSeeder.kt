package com.yocoach.android.data.local

import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.dao.ExerciseMediaAssetDao
import com.yocoach.android.data.local.entity.ExerciseMediaAssetEntity

/**
 * Small, reviewed subset of CC0 exercise illustrations.
 * Exercise IDs remain stable; asset paths and sources can be replaced independently.
 */
object ExerciseMediaCatalogSeeder {
    private const val SOURCE = "Open Exercise Illustrations"
    private const val SOURCE_URL =
        "https://github.com/MarvinNazari/exercise-images/tree/2786aefa4b36a08faeca8114e0d1eb0af3ef6732"
    private const val LICENSE = "CC0 1.0 Universal"
    private const val LICENSE_URL = "https://creativecommons.org/publicdomain/zero/1.0/"
    private const val REVIEWED_AT = 1797292800000L

    private fun asset(id: String, hasEndFrame: Boolean = true) = ExerciseMediaAssetEntity(
        assetId = id,
        startAssetPath = "exercise_media/${id}_start.webp",
        endAssetPath = if (hasEndFrame) "exercise_media/${id}_end.webp" else null,
        mimeType = "image/webp",
        sourceName = SOURCE,
        sourceUrl = SOURCE_URL,
        attributionText = "CC0 illustration. Visually screened for the depicted movement; not professionally validated coaching guidance.",
        licenseName = LICENSE,
        licenseUrl = LICENSE_URL,
        reviewedAtEpochMillis = REVIEWED_AT,
        isApproved = true,
        isActive = true
    )

    private val assets = listOf(
        asset("media_machine_chest_press"),
        asset("media_dumbbell_bench_press"),
        asset("media_lat_pulldown"),
        asset("media_seated_cable_row"),
        asset("media_machine_shoulder_press"),
        asset("media_cable_lateral_raise"),
        asset("media_reverse_pec_deck"),
        asset("media_leg_press"),
        asset("media_hip_thrust"),
        asset("media_pallof_press"),
        asset("media_dead_bug"),
        asset("media_forearm_plank", hasEndFrame = false),
        asset("media_stationary_bike", hasEndFrame = false),
        asset("media_standing_calf_raise")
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
        mediaDao.saveAll(assets)
        exerciseLinks.forEach { (exerciseId, assetId) ->
            exerciseDao.setDemonstrationMediaAsset(exerciseId, assetId)
        }
    }
}
