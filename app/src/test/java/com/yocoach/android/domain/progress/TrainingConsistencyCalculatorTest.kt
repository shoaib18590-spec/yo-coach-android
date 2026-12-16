package com.yocoach.android.domain.progress

import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class TrainingConsistencyCalculatorTest {
    private fun session(id: String, date: String, status: String = "COMPLETED") =
        WorkoutSessionEntity(
            id = id,
            programmeId = null,
            programmeName = null,
            sessionName = "Workout",
            startedAtEpochMillis = 0L,
            completedAtEpochMillis = 1L,
            localDate = date,
            status = status
        )

    @Test fun countsWorkoutsSeparatelyFromTrainingDays() {
        val result = TrainingConsistencyCalculator.calculate(
            listOf(
                session("a", "2026-12-14"),
                session("b", "2026-12-14"),
                session("c", "2026-12-15")
            ),
            ProgressPeriod.WEEK,
            LocalDate.of(2026, 12, 16)
        )
        assertEquals(3, result.completedWorkouts)
        assertEquals(2, result.activeTrainingDays)
        assertEquals(1, result.activeWeeks)
    }

    @Test fun ignoresInProgressSessionsAndDatesOutsideSelectedPeriod() {
        val result = TrainingConsistencyCalculator.calculate(
            listOf(
                session("a", "2026-12-01"),
                session("b", "2026-12-15", "IN_PROGRESS"),
                session("c", "2026-11-30")
            ),
            ProgressPeriod.MONTH,
            LocalDate.of(2026, 12, 16)
        )
        assertEquals(1, result.completedWorkouts)
        assertEquals(1, result.activeTrainingDays)
    }

    @Test fun yearPeriodStartsOnJanuaryFirst() {
        val result = TrainingConsistencyCalculator.calculate(
            emptyList(),
            ProgressPeriod.YEAR,
            LocalDate.of(2026, 12, 16)
        )
        assertEquals(LocalDate.of(2026, 1, 1), result.periodStart)
        assertEquals(LocalDate.of(2026, 12, 16), result.periodEnd)
    }
}
