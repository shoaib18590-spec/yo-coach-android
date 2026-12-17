package com.yocoach.android.domain.training

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ProgrammeDayRulesTest {
    private data class Prescription(val id: String, val day: String)

    @Test
    fun dayLabelsAreDistinctTrimmedAndKeepProgrammeOrder() {
        assertEquals(
            listOf("Day 1", "Day 2", "Day 3"),
            ProgrammeDayRules.dayLabels(listOf("Day 1", " Day 2 ", "Day 1", "Day 3", " "))
        )
    }

    @Test
    fun selectingADayReturnsOnlyItsPrescriptionsInOriginalOrder() {
        val first = Prescription("1", "Day 1")
        val second = Prescription("2", "Day 2")
        val third = Prescription("3", " Day 1 ")

        assertEquals(
            listOf(first, third),
            ProgrammeDayRules.exercisesForDay(listOf(first, second, third), "Day 1") { it.day }
        )
    }

    @Test
    fun blankDaySelectionIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            ProgrammeDayRules.exercisesForDay(listOf(Prescription("1", "Day 1")), "  ") { it.day }
        }
    }
}
