package com.yocoach.android.domain.training

/** Keeps multi-day programme prescriptions grouped without mixing workout days. */
object ProgrammeDayRules {
    fun dayLabels(labels: Iterable<String>): List<String> =
        labels.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

    fun <T> exercisesForDay(
        prescriptions: List<T>,
        dayLabel: String,
        labelOf: (T) -> String
    ): List<T> {
        val selectedDay = dayLabel.trim()
        require(selectedDay.isNotEmpty()) { "Choose a programme day." }
        return prescriptions.filter { labelOf(it).trim() == selectedDay }
    }
}
