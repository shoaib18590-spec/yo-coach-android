package com.yocoach.android.domain.onboarding

enum class AgeEligibility {
    REQUIRED,
    INVALID,
    UNDER_14,
    ELIGIBLE
}

object OnboardingRules {
    fun ageEligibility(value: String): AgeEligibility {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return AgeEligibility.REQUIRED
        val age = trimmed.toIntOrNull() ?: return AgeEligibility.INVALID
        if (age !in 0..com.yocoach.android.domain.eligibility.AgeEligibility.MAXIMUM_AGE) return AgeEligibility.INVALID
        return if (age < com.yocoach.android.domain.eligibility.AgeEligibility.MINIMUM_AGE) AgeEligibility.UNDER_14 else AgeEligibility.ELIGIBLE
    }

    fun heightCentimetres(value: String, units: String): Double? {
        if (value.isBlank()) return null
        val entered = value.trim().toDoubleOrNull()?.takeIf { it.isFinite() } ?: return null
        val centimetres = if (units == "Imperial (lb / in)") entered * 2.54 else entered
        return centimetres.takeIf { it in 50.0..260.0 }
    }

    fun isHeightValid(value: String, units: String): Boolean =
        value.isBlank() || heightCentimetres(value, units) != null
}
