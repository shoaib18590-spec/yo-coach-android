package com.yocoach.android.domain.training

/**
 * Conservative interpretation of self-reported recovery check-in values.
 * These thresholds only pause load progression; they do not diagnose a condition
 * or automatically cancel a workout.
 */
object RecoveryReadinessRules {
    fun hasProgressionConcern(energyLevel: Int?, sorenessLevel: Int?, sleepHours: Double? = null): Boolean =
        energyLevel?.let { it <= 2 } == true ||
            sorenessLevel?.let { it >= 4 } == true ||
            sleepHours?.let { it.isFinite() && it < 4.0 } == true
}
