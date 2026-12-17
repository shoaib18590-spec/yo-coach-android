package com.yocoach.android.domain.training

/** Equipment policy shared by home programme validation and exercise-library filtering. */
object TrainingLocationRules {
    const val HOME = "HOME"
    const val BODYWEIGHT = "BODYWEIGHT"

    fun allowsExercise(trainingLocation: String, equipment: String): Boolean =
        trainingLocation != HOME || equipment == BODYWEIGHT
}
