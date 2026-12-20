package com.yocoach.android.domain.training

import java.time.LocalDate

enum class WeeklyWorkoutDayStatus {
    COMPLETED,
    INCOMPLETE,
    MISSED,
    PLANNED,
    REST
}

data class WorkoutDayActivity(
    val localDate: String,
    val status: String
)

object WeeklyWorkoutTracker {
    fun status(
        date: LocalDate,
        activities: List<WorkoutDayActivity>,
        plannedDates: Set<LocalDate>,
        today: LocalDate
    ): WeeklyWorkoutDayStatus {
        val dayActivities = activities.filter { it.localDate == date.toString() }
        if (dayActivities.any { it.status == "COMPLETED" }) return WeeklyWorkoutDayStatus.COMPLETED
        if (dayActivities.any { it.status == "IN_PROGRESS" || it.status == "PAUSED" || it.status == "CANCELLED" }) {
            return WeeklyWorkoutDayStatus.INCOMPLETE
        }
        if (date in plannedDates && date.isBefore(today)) return WeeklyWorkoutDayStatus.MISSED
        if (date in plannedDates && !date.isAfter(today)) return WeeklyWorkoutDayStatus.INCOMPLETE
        if (date in plannedDates) return WeeklyWorkoutDayStatus.PLANNED
        return WeeklyWorkoutDayStatus.REST
    }

    /**
     * Uses the user's weekly session target when configured. Otherwise, a manually
     * planned week provides the denominator. Returns null until either exists.
     */
    fun completionPercent(
        completedSessions: Int,
        targetSessions: Int?,
        plannedDayCount: Int,
        completedPlannedDays: Int
    ): Int? {
        val target = targetSessions?.takeIf { it in 1..14 }
        val denominator = target ?: plannedDayCount.takeIf { it > 0 } ?: return null
        val completed = if (target != null) completedSessions else completedPlannedDays
        return ((completed.coerceAtLeast(0) * 100) / denominator).coerceIn(0, 100)
    }
}
