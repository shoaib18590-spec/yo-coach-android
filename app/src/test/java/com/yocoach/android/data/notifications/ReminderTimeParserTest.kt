package com.yocoach.android.data.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

class ReminderTimeParserTest {
    @Test
    fun acceptsValid24HourTimes() {
        assertEquals(ReminderTime(0, 0), ReminderTimeParser.parse("00:00"))
        assertEquals(ReminderTime(12, 30), ReminderTimeParser.parse("12:30"))
        assertEquals(ReminderTime(23, 59), ReminderTimeParser.parse("23:59"))
    }

    @Test
    fun calculatesNextReminderAndRollsCurrentMinuteToTomorrow() {
        val utc = TimeZone.getTimeZone("UTC")
        val now = Instant.parse("2026-12-15T10:15:30Z").toEpochMilli()
        val laterToday = ReminderTimeParser.nextTriggerAtMillis(now, "11:20", utc)
        assertEquals(Instant.parse("2026-12-15T11:20:00Z").toEpochMilli(), laterToday)

        val currentMinute = Instant.parse("2026-12-15T10:15:00Z").toEpochMilli()
        val tomorrow = ReminderTimeParser.nextTriggerAtMillis(currentMinute, "10:15", utc)
        assertEquals(Instant.parse("2026-12-16T10:15:00Z").toEpochMilli(), tomorrow)
    }

    @Test
    fun reminderPlannerHonoursEnabledStateAndUpdatedTimes() {
        val utc = TimeZone.getTimeZone("UTC")
        val now = Instant.parse("2026-12-15T10:15:30Z").toEpochMilli()

        assertEquals(null, ReminderSchedulePlanner.nextTriggerAtMillis(false, now, "11:20", utc))
        assertEquals(
            Instant.parse("2026-12-15T11:20:00Z").toEpochMilli(),
            ReminderSchedulePlanner.nextTriggerAtMillis(true, now, "11:20", utc)
        )
        assertEquals(
            Instant.parse("2026-12-15T12:45:00Z").toEpochMilli(),
            ReminderSchedulePlanner.nextTriggerAtMillis(true, now, "12:45", utc)
        )
        assertEquals(null, ReminderSchedulePlanner.nextTriggerAtMillis(true, now, "25:00", utc))
    }

    @Test
    fun rejectsInvalidOrIncompleteTimes() {
        listOf("", "9:30", "24:00", "12:60", "-1:00", "12:3", "12:30pm", " 12:30").forEach {
            assertNull("Expected '$it' to be rejected", ReminderTimeParser.parse(it))
        }
    }
}
