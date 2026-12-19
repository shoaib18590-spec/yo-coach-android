package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Each completed workout is stored independently and remains linked to its
 * originating programme. Multiple sessions on one date are never overwritten.
 */
@Entity(
    tableName = "workout_sessions",
    indices = [Index("localDate"), Index("programmeId"), Index("startedAtEpochMillis")]
)
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val programmeId: String?,
    val programmeName: String?,
    val sessionName: String,
    val startedAtEpochMillis: Long,
    val completedAtEpochMillis: Long?,
    /** ISO-8601 local date (yyyy-MM-dd) for daily history grouping. */
    val localDate: String,
    val status: String = "IN_PROGRESS",
    val notes: String? = null,
    /** Wall-clock instant when the current pause began; null while active. */
    val pausedAtEpochMillis: Long? = null,
    /** Sum of completed pause intervals, retained across multiple pause/resume cycles. */
    val totalPausedDurationMillis: Long = 0L
)
