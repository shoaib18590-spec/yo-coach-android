package com.yocoach.android.domain.coach

/** Central guard for provider routing; paid services require both the master switch and provider approval. */
object PaidAiRoutingPolicy {
    fun isAllowed(
        requiresPaidApproval: Boolean,
        paidServicesEnabled: Boolean,
        providerUsageApproved: Boolean
    ): Boolean = !requiresPaidApproval || (paidServicesEnabled && providerUsageApproved)
}
