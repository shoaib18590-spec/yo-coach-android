package com.yocoach.android.data.settings

import android.content.Context
import java.time.LocalDate

/**
 * Stores the user's flexible planned workout dates in the existing local profile store.
 * Planning is optional; unplanned days are treated as rest days rather than missed sessions.
 */
object WeeklyWorkoutPlanPreferences {
    private const val KEY = "planned_workout_dates"

    fun plannedDates(context: Context): Set<LocalDate> =
        ProfilePreferences.read(context.applicationContext, KEY)
            .split(',')
            .mapNotNull { value -> runCatching { LocalDate.parse(value) }.getOrNull() }
            .toSet()

    fun toggle(context: Context, date: LocalDate): Set<LocalDate> {
        val updated = plannedDates(context).toMutableSet()
        if (!updated.add(date)) updated.remove(date)
        val oldestRetainedDate = LocalDate.now().minusDays(90)
        updated.removeAll { it.isBefore(oldestRetainedDate) }
        val normalized = updated.sorted()
        ProfilePreferences.save(
            context.applicationContext,
            mapOf(KEY to normalized.joinToString(",") { it.toString() }),
            emptyMap()
        )
        return normalized.toSet()
    }
}
