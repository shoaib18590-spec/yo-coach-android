package com.yocoach.android.domain.eligibility

/** Shared age boundaries for access and age-specific feature safeguards. */
object AgeEligibility {
    const val MINIMUM_AGE = 14
    const val ADULT_AGE = 18
    const val MAXIMUM_AGE = 120

    fun parse(rawAge: String?): Int? =
        rawAge?.trim()?.toIntOrNull()?.takeIf { it in MINIMUM_AGE..MAXIMUM_AGE }

    fun isEligible(rawAge: String?): Boolean = parse(rawAge) != null

    fun isUnder18(rawAge: String?): Boolean =
        parse(rawAge)?.let { it < ADULT_AGE } == true

    fun isAdult(rawAge: String?): Boolean =
        parse(rawAge)?.let { it >= ADULT_AGE } == true

    /** A declared minor age is accepted only after a parent/guardian review acknowledgement. */
    fun canEnterApp(rawAge: String?, guardianReviewAcknowledged: Boolean): Boolean =
        isEligible(rawAge) && (!isUnder18(rawAge) || guardianReviewAcknowledged)

    /**
     * Under-18 profiles have no AI provider until an age-appropriate provider with
     * terms approved for this consumer app is available. Google GenAI is not suitable
     * for the current 14+ audience under its published terms.
     */
    fun allowedProviderIds(
        rawAge: String?,
        configuredProviderIds: List<String>
    ): List<String> = if (isAdult(rawAge)) configuredProviderIds.distinct() else emptyList()
}
