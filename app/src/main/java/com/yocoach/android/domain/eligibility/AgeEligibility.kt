package com.yocoach.android.domain.eligibility

/** Shared age boundaries for app access and age-specific feature safeguards. */
object AgeEligibility {
    const val MINIMUM_AGE = 14
    const val ADULT_AGE = 18
    const val MAXIMUM_AGE = 120

    fun parse(rawAge: String?): Int? =
        rawAge?.toIntOrNull()?.takeIf { it in MINIMUM_AGE..MAXIMUM_AGE }

    fun isEligible(rawAge: String?): Boolean = parse(rawAge) != null

    fun isUnder18(rawAge: String?): Boolean =
        parse(rawAge)?.let { it < ADULT_AGE } == true

    fun isAdult(rawAge: String?): Boolean =
        parse(rawAge)?.let { it >= ADULT_AGE } == true

    /** Minors must have a persisted parent/guardian review acknowledgement to enter the app. */
    fun canEnterApp(rawAge: String?, guardianReviewAcknowledged: Boolean): Boolean =
        isAdult(rawAge) || (isUnder18(rawAge) && guardianReviewAcknowledged)
}
