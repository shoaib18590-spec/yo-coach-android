package com.yocoach.android.domain.training

/**
 * Conservative interpretation of self-reported recovery check-in values.
 * These thresholds only pause load progression; they do not diagnose a condition
 * or automatically cancel a workout.
 */
object RecoveryReadinessRules {
    fun hasProgressionConcern(energyLevel: Int?, sorenessLevel: Int?): Boolean {
        require(energyLevel == null || energyLevel in 1..5) {
            "Energy level must be between 1 and 5."
        }
        require(sorenessLevel == null || sorenessLevel in 1..5) {
            "Soreness level must be between 1 and 5."
        }
        return energyLevel?.let { it <= 2 } == true || sorenessLevel?.let { it >= 4 } == true
    }
}
