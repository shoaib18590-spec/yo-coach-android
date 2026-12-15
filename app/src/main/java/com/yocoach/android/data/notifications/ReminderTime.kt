package com.yocoach.android.data.notifications

data class ReminderTime(val hour: Int, val minute: Int)

object ReminderTimeParser {
    private val pattern = Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")

    fun parse(value: String): ReminderTime? {
        if (!pattern.matches(value)) return null
        val parts = value.split(":")
        return ReminderTime(parts[0].toInt(), parts[1].toInt())
    }
}
