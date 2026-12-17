package com.yocoach.android.data.local

/**
 * Versioned archive contract shared by export and restore.
 * Never add authentication tokens, AI API keys or signing material here.
 */
internal object BackupArchiveContract {
    const val FORMAT = "yo-coach-backup"
    const val VERSION = 1
    const val DATABASE_ENTRY = "database/yo-coach.db"
    const val PROFILE_ENTRY = "settings/profile.json"
    const val COACH_SHARING_ENTRY = "settings/coach-sharing.json"
    const val PHOTO_DIRECTORY = "food_photos"

    const val MAX_ARCHIVE_BYTES = 500L * 1024L * 1024L
    const val MAX_TOTAL_UNCOMPRESSED_BYTES = MAX_ARCHIVE_BYTES + 2L * 1024L * 1024L
    const val MAX_MANIFEST_BYTES = 1024L * 1024L
    const val MAX_SETTINGS_BYTES = 1024L * 1024L
    const val MAX_ENTRIES = 2_000

    val PROFILE_KEYS = setOf(
        "height", "age", "sex", "units", "goal", "body_goal", "target_weight",
        "target_sessions_per_week", "planned_workout_dates", "target_calories_kcal", "target_protein_grams",
        "target_carbs_grams", "target_fat_grams", "work_situation", "shift",
        "next_shift", "shift_start", "shift_end", "availability", "workout_time",
        "nutrition_time", "recovery_time", "workout_notifications",
        "nutrition_notifications", "recovery_notifications"
    )

    val COACH_SHARING_KEYS = setOf(
        "GOAL", "PROGRESS", "TRAINING", "NUTRITION", "HYDRATION",
        "RECOVERY", "WORK_SCHEDULE", "ROUTINES", "COACH_MESSAGES"
    )
}
