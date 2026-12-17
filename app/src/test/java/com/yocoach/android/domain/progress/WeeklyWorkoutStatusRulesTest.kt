package com.yocoach.android.domain.progress

import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class WeeklyWorkoutStatusRulesTest {
    private fun session(id: String, status: String) = WorkoutSessionEntity(
        id = id,
        programmeId = null,
        programmeName = null,
        sessionName = "Workout",
        startedAtEpochMillis = 0L,
        completedAtEpochMillis = if (status == "COMPLETED") 1L else null,
        localDate = "2026-12-16",
        status = status
    )

    @Test fun completedSessionOverridesManualMissedStatus() {
        assertEquals(
            WeeklyWorkoutDayStatus.COMPLETED,
            WeeklyWorkoutStatusRules.resolve(listOf(session("a", "COMPLETED")), "MISSED")
        )
    }

    @Test fun inProgressSessionIsOrangeIncompleteStatus() {
        assertEquals(
            WeeklyWorkoutDayStatus.IN_PROGRESS,
            WeeklyWorkoutStatusRules.resolve(listOf(session("a", "IN_PROGRESS")), "MISSED")
        )
    }

    @Test fun manualStatusesAndEmptyDaysAreResolved() {
        assertEquals(WeeklyWorkoutDayStatus.INCOMPLETE, WeeklyWorkoutStatusRules.resolve(emptyList(), "INCOMPLETE"))
        assertEquals(WeeklyWorkoutDayStatus.MISSED, WeeklyWorkoutStatusRules.resolve(emptyList(), "MISSED"))
        assertEquals(WeeklyWorkoutDayStatus.NONE, WeeklyWorkoutStatusRules.resolve(emptyList(), null))
    }

    @Test fun completionPercentageIsCappedAndHandlesInvalidTargets() {
        assertEquals(75, WeeklyWorkoutStatusRules.completionPercent(3, 4))
        assertEquals(100, WeeklyWorkoutStatusRules.completionPercent(6, 4))
        assertEquals(0, WeeklyWorkoutStatusRules.completionPercent(3, 0))
    }
}
