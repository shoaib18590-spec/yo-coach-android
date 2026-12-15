package com.yocoach.android.data.notifications

import java.util.Calendar
import java.util.TimeZone

data class ReminderTime(val hour: Int, val minute: Int)

object ReminderTimeParser {
    private val pattern = Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")

    fun parse(value: String): ReminderTime? {
        if (!pattern.matches(value)) return null
        val parts = value.split(":")
        return ReminderTime(parts[0].toInt(), parts[1].toInt())
    }

    /** Returns the next local occurrence. An alarm set for the current minute rolls to tomorrow. */
    fun nextTriggerAtMillis(
        nowMillis: Long,
        value: String,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long? {
        val reminder = parse(value) ?: return null
        val calendar = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, reminder.hour)
            set(Calendar.MINUTE, reminder.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }
}


/** Pure scheduling decision shared by the alarm scheduler and its unit tests. */
object ReminderSchedulePlanner {
    fun nextTriggerAtMillis(
        enabled: Boolean,
        nowMillis: Long,
        value: String,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long? = if (enabled) {
        ReminderTimeParser.nextTriggerAtMillis(nowMillis, value, timeZone)
    } else {
        null
    }
}
