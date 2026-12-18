package com.yocoach.android.domain.training

import java.util.Locale

/** Equipment policy shared by home programme validation and exercise-library filtering. */
object TrainingLocationRules {
    const val HOME = "HOME"
    const val BODYWEIGHT = "BODYWEIGHT"
    const val GYM = "GYM"
    const val OTHER = "OTHER"

    /** Migrates older title-case onboarding values into the canonical storage vocabulary. */
    fun normalise(trainingLocation: String): String = when (trainingLocation.trim().uppercase(Locale.ROOT)) {
        HOME -> HOME
        GYM -> GYM
        OTHER, "BOTH", "BOTH / NOT SURE", "NOT SURE" -> OTHER
        else -> GYM
    }

    fun allowsExercise(trainingLocation: String, equipment: String): Boolean =
        normalise(trainingLocation) != HOME || equipment.trim().uppercase(Locale.ROOT) == BODYWEIGHT
}
