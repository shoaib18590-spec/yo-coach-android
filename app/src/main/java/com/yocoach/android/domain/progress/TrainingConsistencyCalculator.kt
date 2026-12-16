package com.yocoach.android.domain.progress

import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

enum class ProgressPeriod { WEEK, MONTH, YEAR }

data class TrainingConsistencySummary(
    val completedWorkouts: Int,
    val activeTrainingDays: Int,
    val activeWeeks: Int,
    val periodStart: LocalDate,
    val periodEnd: LocalDate
)

object TrainingConsistencyCalculator {
    fun calculate(
        sessions: List<WorkoutSessionEntity>,
        period: ProgressPeriod,
        today: LocalDate
    ): TrainingConsistencySummary {
        val start = when (period) {
            ProgressPeriod.WEEK -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            ProgressPeriod.MONTH -> today.withDayOfMonth(1)
            ProgressPeriod.YEAR -> today.withDayOfYear(1)
        }
        val completed = sessions.filter { session ->
            session.status == "COMPLETED" &&
                runCatching { LocalDate.parse(session.localDate) }.getOrNull()
                    ?.let { it >= start && it <= today } == true
        }
        val activeDates = completed.mapNotNull {
            runCatching { LocalDate.parse(it.localDate) }.getOrNull()
        }.toSet()
        val activeWeeks = activeDates.map {
            it.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        }.toSet()
        return TrainingConsistencySummary(
            completedWorkouts = completed.size,
            activeTrainingDays = activeDates.size,
            activeWeeks = activeWeeks.size,
            periodStart = start,
            periodEnd = today
        )
    }
}
