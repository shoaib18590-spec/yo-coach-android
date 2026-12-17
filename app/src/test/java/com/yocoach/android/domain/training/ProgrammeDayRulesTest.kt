package com.yocoach.android.domain.training

import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ProgrammeDayRulesTest {
    private fun prescription(id: String, day: String) = ProgrammeExerciseEntity(
        id = id,
        programmeId = "programme",
        exerciseId = "exercise-$id",
        sortOrder = id.toInt(),
        dayLabel = day,
        targetSets = 3,
        minReps = 8,
        maxReps = 12,
        restSeconds = 90
    )

    @Test
    fun dayLabelsAreDistinctTrimmedAndKeepProgrammeOrder() {
        val prescriptions = listOf(
            prescription("1", "Day 1"),
            prescription("2", " Day 2 "),
            prescription("3", "Day 1"),
            prescription("4", "Day 3")
        )

        assertEquals(listOf("Day 1", "Day 2", "Day 3"), ProgrammeDayRules.dayLabels(prescriptions))
    }

    @Test
    fun selectingADayReturnsOnlyItsPrescriptionsInOriginalOrder() {
        val first = prescription("1", "Day 1")
        val second = prescription("2", "Day 2")
        val third = prescription("3", " Day 1 ")

        assertEquals(
            listOf(first, third),
            ProgrammeDayRules.exercisesForDay(listOf(first, second, third), "Day 1")
        )
    }

    @Test
    fun blankDaySelectionIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            ProgrammeDayRules.exercisesForDay(listOf(prescription("1", "Day 1")), "  ")
        }
    }
}
