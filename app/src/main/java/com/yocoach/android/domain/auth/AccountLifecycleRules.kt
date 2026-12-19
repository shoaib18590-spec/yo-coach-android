package com.yocoach.android.domain.auth

import com.yocoach.android.domain.eligibility.AgeEligibility

/** Pure account lifecycle gates shared by the UI and Firebase authentication boundary. */
object AccountLifecycleRules {
    fun canManageGoogleAccount(age: String?, onboardingCompleted: Boolean): Boolean =
        AgeEligibility.isAdult(age) && onboardingCompleted

    fun isSameGoogleAccount(signedInEmail: String?, reauthenticatedEmail: String?): Boolean {
        val signedIn = signedInEmail?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        val reauthenticated = reauthenticatedEmail?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        return signedIn.equals(reauthenticated, ignoreCase = true)
    }
}
