package com.yocoach.android.domain.progress

/**
 * General adult BMI reference weights derived from height.
 * This is informational only and must not be treated as an individual target.
 */
data class BodyWeightReferenceRange(
    val minimumKg: Double,
    val maximumKg: Double
)

object BodyWeightReferenceRangeCalculator {
    private const val MIN_ADULT_BMI = 18.5
    private const val MAX_ADULT_BMI = 24.9

    fun calculate(heightCentimetres: Double?): BodyWeightReferenceRange? {
        if (heightCentimetres == null || !heightCentimetres.isFinite() ||
            heightCentimetres !in 100.0..250.0
        ) return null

        val heightMetres = heightCentimetres / 100.0
        val heightSquared = heightMetres * heightMetres
        return BodyWeightReferenceRange(
            minimumKg = MIN_ADULT_BMI * heightSquared,
            maximumKg = MAX_ADULT_BMI * heightSquared
        )
    }
}
