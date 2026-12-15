package com.yocoach.android.data.local.dao

/** Aggregated completed performance for one exact programme prescription. */
data class ProgrammeExercisePerformanceRow(
    val programmeExerciseId: String,
    val exerciseId: String,
    val sessionId: String,
    val plannedSets: Int,
    val completedSets: Int,
    val repTargetsMet: Boolean,
    val loggedLoadSetCount: Int,
    val minLoggedLoadKilograms: Double?,
    val maxLoggedLoadKilograms: Double?
)
