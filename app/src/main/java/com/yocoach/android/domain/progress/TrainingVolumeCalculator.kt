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

/** Aggregates logged training results into consecutive Monday-starting calendar weeks. */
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
        if (validDays.isEmpty()) return emptyList()

        val grouped = validDays.groupBy { it.first }
        val firstWeek = grouped.keys.minOrNull() ?: return emptyList()
        val lastWeek = grouped.keys.maxOrNull() ?: return emptyList()
        val result = mutableListOf<WeeklyTrainingVolume>()
        var week = firstWeek
        while (!week.isAfter(lastWeek)) {
            val entries = grouped[week].orEmpty()
            result += WeeklyTrainingVolume(
                weekStarting = week.toString(),
                weightedVolumeKilograms = entries.sumOf { it.second },
                completedSets = entries.sumOf { it.third.first },
                completedSessions = entries.sumOf { it.third.second }
            )
            week = week.plusWeeks(1)
        }
        return result
    }
}
