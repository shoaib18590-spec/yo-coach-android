package com.yocoach.android.domain.training

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class WeeklyWorkoutTrackerTest {
    private val today = LocalDate.parse("2026-12-17")

    @Test fun completedSessionIsGreenEvenIfDayWasNotPlanned() {
        assertEquals(
            WeeklyWorkoutDayStatus.COMPLETED,
            WeeklyWorkoutTracker.status(
                today,
                listOf(WorkoutDayActivity(today.toString(), "COMPLETED")),
                emptySet(),
                today
            )
        )
    }

    @Test fun activeOrCancelledSessionIsIncomplete() {
        listOf("IN_PROGRESS", "PAUSED", "CANCELLED").forEach { state ->
            assertEquals(
                WeeklyWorkoutDayStatus.INCOMPLETE,
                WeeklyWorkoutTracker.status(
                    today,
                    listOf(WorkoutDayActivity(today.toString(), state)),
                    emptySet(),
                    today
                )
            )
        }
    }

    @Test fun plannedPastDayWithoutWorkoutIsMissed() {
        val date = today.minusDays(1)
        assertEquals(
            WeeklyWorkoutDayStatus.MISSED,
            WeeklyWorkoutTracker.status(date, emptyList(), setOf(date), today)
        )
    }

    @Test fun plannedTodayIsIncompleteAndFuturePlanIsPlanned() {
        val future = today.plusDays(2)
        assertEquals(
            WeeklyWorkoutDayStatus.INCOMPLETE,
            WeeklyWorkoutTracker.status(today, emptyList(), setOf(today), today)
        )
        assertEquals(
            WeeklyWorkoutDayStatus.PLANNED,
            WeeklyWorkoutTracker.status(future, emptyList(), setOf(future), today)
        )
    }

    @Test fun unplannedDayIsRestNotMissed() {
        assertEquals(
            WeeklyWorkoutDayStatus.REST,
            WeeklyWorkoutTracker.status(today.minusDays(1), emptyList(), emptySet(), today)
        )
    }

    @Test fun progressUsesWeeklyTargetOrPlannedDays() {
        assertEquals(50, WeeklyWorkoutTracker.completionPercent(2, 4, 3, 1))
        assertEquals(66, WeeklyWorkoutTracker.completionPercent(2, null, 3, 2))
        assertEquals(100, WeeklyWorkoutTracker.completionPercent(5, 4, 3, 3))
        assertNull(WeeklyWorkoutTracker.completionPercent(0, null, 0, 0))
    }
}
