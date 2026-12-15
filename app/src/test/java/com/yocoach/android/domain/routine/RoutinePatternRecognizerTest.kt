package com.yocoach.android.domain.routine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class RoutinePatternRecognizerTest {
    private val today = LocalDate.parse("2026-12-15")
    private val zone = ZoneOffset.UTC

    private fun observation(
        date: String,
        hour: Int,
        type: RoutineActivityType = RoutineActivityType.WORKOUT
    ) = RoutineObservation(
        activityType = type,
        occurredAtEpochMillis = LocalDate.parse(date).atTime(hour, 0).toInstant(zone).toEpochMilli()
    )

    @Test
    fun recognisesRepeatedActivityAcrossThreeSeparateWeeks() {
        val patterns = RoutinePatternRecognizer.recognize(
            listOf(
                observation("2026-11-30", 18),
                observation("2026-12-07", 18),
                observation("2026-12-14", 18)
            ),
            today,
            zone
        )
        assertEquals(1, patterns.size)
        assertEquals("WORKOUT:MONDAY:18", patterns.single().id)
        assertEquals(3, patterns.single().occurrenceCount)
        assertEquals(3, patterns.single().distinctWeeks)
        assertEquals(RoutinePatternFeedback.UNREVIEWED, patterns.single().feedback)
    }

    @Test
    fun oneOffAndShortBurstEventsAreNotReportedAsHabits() {
        val patterns = RoutinePatternRecognizer.recognize(
            listOf(
                observation("2026-12-01", 18),
                observation("2026-12-02", 18),
                observation("2026-12-03", 18)
            ),
            today,
            zone
        )
        assertTrue(patterns.isEmpty())
    }

    @Test
    fun separatesActivityTypesAndTimeWindows() {
        val patterns = RoutinePatternRecognizer.recognize(
            listOf(
                observation("2026-11-30", 8, RoutineActivityType.FOOD_LOG),
                observation("2026-12-07", 8, RoutineActivityType.FOOD_LOG),
                observation("2026-12-14", 8, RoutineActivityType.FOOD_LOG),
                observation("2026-11-30", 18, RoutineActivityType.WORKOUT),
                observation("2026-12-07", 18, RoutineActivityType.WORKOUT),
                observation("2026-12-14", 18, RoutineActivityType.WORKOUT)
            ),
            today,
            zone
        )
        assertEquals(2, patterns.size)
        assertTrue(patterns.any { it.activityType == RoutineActivityType.FOOD_LOG })
        assertTrue(patterns.any { it.activityType == RoutineActivityType.WORKOUT })
    }

    @Test
    fun respectsUserDismissalAndConfirmation() {
        val observations = listOf(
            observation("2026-11-30", 18),
            observation("2026-12-07", 18),
            observation("2026-12-14", 18)
        )
        val dismissed = RoutinePatternRecognizer.recognize(
            observations, today, zone,
            mapOf("WORKOUT:MONDAY:18" to RoutinePatternFeedback.DISMISSED)
        )
        assertEquals(RoutinePatternFeedback.DISMISSED, dismissed.single().feedback)

        val confirmed = RoutinePatternRecognizer.recognize(
            observations, today, zone,
            mapOf("WORKOUT:MONDAY:18" to RoutinePatternFeedback.CONFIRMED)
        )
        assertEquals(RoutinePatternFeedback.CONFIRMED, confirmed.single().feedback)
    }

    @Test
    fun ignoresFutureAndOlderThanFourWeekObservations() {
        val patterns = RoutinePatternRecognizer.recognize(
            listOf(
                observation("2026-11-09", 18),
                observation("2026-11-30", 18),
                observation("2026-12-07", 18),
                observation("2026-12-14", 18),
                observation("2026-12-21", 18)
            ),
            today,
            zone
        )
        assertEquals(1, patterns.size)
        assertEquals(3, patterns.single().occurrenceCount)
        assertFalse(patterns.single().lastOccurredAtEpochMillis >
            LocalDate.parse("2026-12-15").atStartOfDay(zone).toInstant().toEpochMilli())
    }
}
