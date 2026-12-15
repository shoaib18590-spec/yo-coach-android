package com.yocoach.android.data.local.dao

/** Aggregated performance for one exercise in one completed workout. */
data class ExerciseSessionPerformanceRow(
    val exerciseId: String,
    val sessionId: String,
    val plannedSets: Int,
    val completedSets: Int,
    val repTargetsMet: Boolean
)
