package com.yocoach.android.domain.training

object WorkoutInputRules {
    fun validateYouthResistanceLoad(
        weightKilograms: Double?,
        under18: Boolean,
        qualifiedSupervisionConfirmed: Boolean
    ): String? = when {
        under18 && weightKilograms != null && !qualifiedSupervisionConfirmed ->
            "A qualified adult must approve the resistance load before it is recorded."
        else -> null
    }

    fun validatePrescription(
        targetSets: Int,
        minReps: Int,
        maxReps: Int,
        restSeconds: Int
    ): String? = when {
        targetSets !in 1..20 -> "Sets must be between 1 and 20."
        minReps !in 1..100 || maxReps !in minReps..100 -> "Check the target rep range."
        restSeconds !in 0..3600 -> "Rest time must be between 0 and 60 minutes."
        else -> null
    }

    fun validateCompletedSet(
        completedReps: Int,
        weightKilograms: Double?,
        perceivedEffort: Int?,
        completedAtEpochMillis: Long
    ): String? = when {
        completedReps !in 0..100 -> "Completed reps must be between 0 and 100."
        weightKilograms != null && (!weightKilograms.isFinite() || weightKilograms < 0.0) ->
            "Weight must be a valid non-negative number."
        perceivedEffort != null && perceivedEffort !in 1..10 ->
            "Effort rating must be between 1 and 10."
        completedAtEpochMillis < 0L -> "The completion time is invalid."
        else -> null
    }
}
