package com.yocoach.android.domain.progress

import com.yocoach.android.data.local.entity.WorkoutSessionEntity

enum class WeeklyWorkoutDayStatus { COMPLETED, IN_PROGRESS, INCOMPLETE, MISSED, NONE }

object WeeklyWorkoutStatusRules {
    fun resolve(
        sessions: List<WorkoutSessionEntity>,
        manualStatus: String?
    ): WeeklyWorkoutDayStatus {
        if (sessions.any { it.status == "COMPLETED" }) return WeeklyWorkoutDayStatus.COMPLETED
        if (sessions.any { it.status == "IN_PROGRESS" }) return WeeklyWorkoutDayStatus.IN_PROGRESS
        return when (manualStatus?.uppercase()) {
            "COMPLETED" -> WeeklyWorkoutDayStatus.COMPLETED
            "INCOMPLETE", "PLANNED" -> WeeklyWorkoutDayStatus.INCOMPLETE
            "MISSED" -> WeeklyWorkoutDayStatus.MISSED
            else -> WeeklyWorkoutDayStatus.NONE
        }
    }

    fun completionPercent(completedDays: Int, targetDays: Int): Int {
        if (targetDays <= 0) return 0
        return (completedDays.coerceAtLeast(0) * 100 / targetDays).coerceIn(0, 100)
    }
}
