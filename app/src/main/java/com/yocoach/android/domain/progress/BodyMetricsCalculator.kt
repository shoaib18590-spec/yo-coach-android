package com.yocoach.android.domain.progress

object BodyMetricsCalculator {
    /** Returns BMI only for valid positive weight and a plausible recorded height. */
    fun bmi(weightKilograms: Double, heightCentimetres: Double): Double? {
        if (!weightKilograms.isFinite() || weightKilograms <= 0.0) return null
        if (!heightCentimetres.isFinite() || heightCentimetres !in 50.0..260.0) return null
        val heightMetres = heightCentimetres / 100.0
        return weightKilograms / (heightMetres * heightMetres)
    }
}
