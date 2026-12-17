package com.yocoach.android.domain.training

/**
 * Conservative interpretation of the recovery information the user chooses to log.
 * These thresholds only pause load progression; they do not diagnose a condition
 * or automatically cancel a workout.
 */
object RecoveryReadinessRules {
    fun hasProgressionConcern(energyLevel: Int?, sorenessLevel: Int?): Boolean =
        energyLevel?.let { it <= 2 } == true ||
            sorenessLevel?.let { it >= 4 } == true
}
