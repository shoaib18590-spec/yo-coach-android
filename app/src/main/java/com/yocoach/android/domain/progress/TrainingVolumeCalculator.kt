package com.yocoach.android.domain.progress

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class DailyTrainingVolume(
    val localDate: String,
    val weightedVolumeKilograms: Double,
    val completedSets: Int,
    val completedSessions: Int
)

data class WeeklyTrainingVolume(
    val weekStarting: String,
    val weightedVolumeKilograms: Double,
    val completedSets: Int,
    val completedSessions: Int
)

/** Aggregates logged training results into Monday-starting calendar weeks. */
object TrainingVolumeCalculator {
    fun weeklySummaries(days: List<DailyTrainingVolume>): List<WeeklyTrainingVolume> {
        val validDays = days.mapNotNull { day ->
            val date = runCatching { LocalDate.parse(day.localDate) }.getOrNull()
                ?: return@mapNotNull null
            val volume = day.weightedVolumeKilograms
                .takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
            Triple(
                date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),
                volume,
                day.completedSets.coerceAtLeast(0) to day.completedSessions.coerceAtLeast(0)
            )
        }

        return validDays.groupBy { it.first }
            .map { (weekStart, entries) ->
                WeeklyTrainingVolume(
                    weekStarting = weekStart.toString(),
                    weightedVolumeKilograms = entries.sumOf { it.second },
                    completedSets = entries.sumOf { it.third.first },
                    completedSessions = entries.sumOf { it.third.second }
                )
            }
            .sortedBy { it.weekStarting }
    }
}
