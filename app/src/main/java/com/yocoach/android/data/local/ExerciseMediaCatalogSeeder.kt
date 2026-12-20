package com.yocoach.android.data.local

import com.yocoach.android.data.local.dao.ExerciseMediaAssetDao
import com.yocoach.android.data.local.entity.ExerciseMediaAssetEntity

/**
 * Curated, visually screened subset of CC0 exercise illustrations.
 * Exercise IDs remain stable; asset paths and sources can be replaced independently.
 */
object ExerciseMediaCatalogSeeder {
    private const val SOURCE = "Open Exercise Illustrations"
    private const val SOURCE_URL =
        "https://github.com/MarvinNazari/exercise-images/tree/2786aefa4b36a08faeca8114e0d1eb0af3ef6732"
    private const val LICENSE = "CC0 1.0 Universal"
    private const val LICENSE_URL = "https://creativecommons.org/publicdomain/zero/1.0/"
    private const val REVIEWED_AT_INITIAL = 1797292800000L
    private const val REVIEWED_AT_EXPANSION = 1797465600000L
    private const val REVIEWED_AT_PHASE11_AUDIT = 1797724800000L

    private fun asset(
        id: String,
        hasEndFrame: Boolean = true,
        reviewedAtEpochMillis: Long = REVIEWED_AT_INITIAL
    ) = ExerciseMediaAssetEntity(
        assetId = id,
        startAssetPath = "exercise_media/${id}_start.webp",
        endAssetPath = if (hasEndFrame) "exercise_media/${id}_end.webp" else null,
        mimeType = "image/webp",
        sourceName = SOURCE,
        sourceUrl = SOURCE_URL,
        attributionText = "CC0 illustration. Visually screened for the depicted movement; not professionally validated coaching guidance.",
        licenseName = LICENSE,
        licenseUrl = LICENSE_URL,
        reviewedAtEpochMillis = reviewedAtEpochMillis,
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
        asset("media_standing_calf_raise"),
        asset("media_chest_incline_db", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_chest_push_up", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_back_assisted_pullup", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_back_face_pull", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_shoulder_db_press", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_shoulder_lateral_raise", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_shoulder_front_raise", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_arms_biceps_curl", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_arms_hammer_curl", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_arms_preacher_curl", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_box_squat", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_leg_extension", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_seated_calf", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_romanian_deadlift", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_core_side_plank", hasEndFrame = false, reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_core_cable_crunch", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_core_bird_dog", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_cardio_treadmill_walk", hasEndFrame = false, reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_back_back_extension", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_arms_incline_curl", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_hip_abduction", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_hip_adduction", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_glute_kickback", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_step_up", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_reverse_lunge", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_trap_bar_deadlift", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_core_hanging_knee_raise", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_tibialis_raise", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_glute_bridge", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_goblet_squat", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_chest_cable_low_high", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_back_straight_arm_pulldown", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_chest_cable_fly", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_arms_triceps_dip", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_chest_pec_deck", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_back_one_arm_row", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_back_chest_supported_row", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_hamstring_curl", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_legs_lying_curl", reviewedAtEpochMillis = REVIEWED_AT_PHASE11_AUDIT),
        asset("media_back_neutral_pulldown", reviewedAtEpochMillis = REVIEWED_AT_PHASE11_AUDIT),
        asset("media_core_cable_woodchop", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_arms_cable_curl", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_arms_overhead_extension", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_arms_triceps_pushdown", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_chest_incline_machine", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION),
        asset("media_cardio_elliptical", reviewedAtEpochMillis = REVIEWED_AT_EXPANSION)
    )

    private val exerciseLinks = mapOf(
        "chest_machine_press" to "media_machine_chest_press",
        "chest_db_bench" to "media_dumbbell_bench_press",
        "back_lat_pulldown" to "media_lat_pulldown",
        "back_neutral_pulldown" to "media_back_neutral_pulldown",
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
        "legs_calf_raise" to "media_standing_calf_raise",
        "chest_incline_db" to "media_chest_incline_db",
        "chest_push_up" to "media_chest_push_up",
        "back_assisted_pullup" to "media_back_assisted_pullup",
        "back_face_pull" to "media_back_face_pull",
        "shoulder_db_press" to "media_shoulder_db_press",
        "shoulder_lateral_raise" to "media_shoulder_lateral_raise",
        "shoulder_front_raise" to "media_shoulder_front_raise",
        "arms_biceps_curl" to "media_arms_biceps_curl",
        "arms_hammer_curl" to "media_arms_hammer_curl",
        "arms_preacher_curl" to "media_arms_preacher_curl",
        "legs_box_squat" to "media_legs_box_squat",
        "legs_leg_extension" to "media_legs_leg_extension",
        "legs_seated_calf" to "media_legs_seated_calf",
        "legs_romanian_deadlift" to "media_legs_romanian_deadlift",
        "core_side_plank" to "media_core_side_plank",
        "core_cable_crunch" to "media_core_cable_crunch",
        "core_bird_dog" to "media_core_bird_dog",
        "cardio_treadmill_walk" to "media_cardio_treadmill_walk",
        "back_back_extension" to "media_back_back_extension",
        "arms_incline_curl" to "media_arms_incline_curl",
        "legs_hip_abduction" to "media_legs_hip_abduction",
        "legs_hip_adduction" to "media_legs_hip_adduction",
        "legs_glute_kickback" to "media_legs_glute_kickback",
        "legs_step_up" to "media_legs_step_up",
        "legs_reverse_lunge" to "media_legs_reverse_lunge",
        "legs_trap_bar_deadlift" to "media_legs_trap_bar_deadlift",
        "core_hanging_knee_raise" to "media_core_hanging_knee_raise",
        "legs_tibialis_raise" to "media_legs_tibialis_raise",
        "legs_glute_bridge" to "media_legs_glute_bridge",
        "legs_goblet_squat" to "media_legs_goblet_squat",
        "chest_cable_low_high" to "media_chest_cable_low_high",
        "back_straight_arm_pulldown" to "media_back_straight_arm_pulldown",
        "chest_cable_fly" to "media_chest_cable_fly",
        "arms_triceps_dip" to "media_arms_triceps_dip",
        "chest_pec_deck" to "media_chest_pec_deck",
        "back_one_arm_row" to "media_back_one_arm_row",
        "back_chest_supported_row" to "media_back_chest_supported_row",
        "legs_hamstring_curl" to "media_legs_hamstring_curl",
        "legs_lying_curl" to "media_legs_lying_curl",
        "core_cable_woodchop" to "media_core_cable_woodchop",
        "arms_cable_curl" to "media_arms_cable_curl",
        "arms_overhead_extension" to "media_arms_overhead_extension",
        "arms_triceps_pushdown" to "media_arms_triceps_pushdown",
        "chest_incline_machine" to "media_chest_incline_machine",
        "cardio_elliptical" to "media_cardio_elliptical",
        "arms_rope_overhead_extension" to "media_arms_overhead_extension",
        "cardio_incline_walk" to "media_cardio_treadmill_walk"
    )

    suspend fun seed(mediaDao: ExerciseMediaAssetDao) {
        mediaDao.saveAllAndLink(assets, exerciseLinks)
    }
}
