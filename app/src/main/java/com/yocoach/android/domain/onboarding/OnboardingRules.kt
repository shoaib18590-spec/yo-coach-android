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
        if (age !in 0..120) return AgeEligibility.INVALID
        return if (age < 14) AgeEligibility.UNDER_14 else AgeEligibility.ELIGIBLE
    }

    /**
     * Users aged 14–17 can use the age-appropriate local app experience, but
     * cloud accounts, external AI sharing and other online processing require
     * separate safeguarding and consent checks before those features are enabled.
     */
    fun requiresMinorSafeguards(value: String): Boolean {
        val age = value.trim().toIntOrNull() ?: return false
        return age in 14..17
    }

    fun canUseCloudFeatures(value: String): Boolean =
        ageEligibility(value) == AgeEligibility.ELIGIBLE && !requiresMinorSafeguards(value)

    fun canUseExternalAi(value: String): Boolean = canUseCloudFeatures(value)

    fun canUseOnDeviceAi(value: String): Boolean =
        ageEligibility(value) == AgeEligibility.ELIGIBLE

    fun heightCentimetres(value: String, units: String): Double? {
        if (value.isBlank()) return null
        val entered = value.trim().toDoubleOrNull()?.takeIf { it.isFinite() } ?: return null
        val centimetres = if (units == "Imperial (lb / in)") entered * 2.54 else entered
        return centimetres.takeIf { it in 50.0..260.0 }
    }

    fun isHeightValid(value: String, units: String): Boolean =
        value.isBlank() || heightCentimetres(value, units) != null
}
