package com.yocoach.android.data.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderTimeParserTest {
    @Test
    fun acceptsValid24HourTimes() {
        assertEquals(ReminderTime(0, 0), ReminderTimeParser.parse("00:00"))
        assertEquals(ReminderTime(12, 30), ReminderTimeParser.parse("12:30"))
        assertEquals(ReminderTime(23, 59), ReminderTimeParser.parse("23:59"))
    }

    @Test
    fun rejectsInvalidOrIncompleteTimes() {
        listOf("", "9:30", "24:00", "12:60", "-1:00", "12:3", "12:30pm", " 12:30").forEach {
            assertNull("Expected '$it' to be rejected", ReminderTimeParser.parse(it))
        }
    }
}
