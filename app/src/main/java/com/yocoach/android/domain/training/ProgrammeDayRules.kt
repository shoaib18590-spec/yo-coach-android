package com.yocoach.android.domain.training

import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity

/** Keeps a multi-day programme's exercise prescriptions grouped without mixing workout days. */
object ProgrammeDayRules {
    fun dayLabels(prescriptions: List<ProgrammeExerciseEntity>): List<String> =
        prescriptions.map { it.dayLabel.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

    fun exercisesForDay(
        prescriptions: List<ProgrammeExerciseEntity>,
        dayLabel: String
    ): List<ProgrammeExerciseEntity> {
        val selectedDay = dayLabel.trim()
        require(selectedDay.isNotEmpty()) { "Choose a programme day." }
        return prescriptions.filter { it.dayLabel.trim() == selectedDay }
    }
}
