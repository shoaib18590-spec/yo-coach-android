package com.yocoach.android.domain.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountLifecycleRulesTest {
    @Test
    fun onlyCompletedAdultProfilesCanManageGoogleAccounts() {
        assertTrue(AccountLifecycleRules.canManageGoogleAccount("18", true))
        assertTrue(AccountLifecycleRules.canManageGoogleAccount("36", true))
        assertFalse(AccountLifecycleRules.canManageGoogleAccount("17", true))
        assertFalse(AccountLifecycleRules.canManageGoogleAccount("36", false))
        assertFalse(AccountLifecycleRules.canManageGoogleAccount("", true))
    }

    @Test
    fun reauthenticationMustMatchTheExistingGoogleAccount() {
        assertTrue(AccountLifecycleRules.isSameGoogleAccount("person@example.com", "PERSON@example.com"))
        assertFalse(AccountLifecycleRules.isSameGoogleAccount("person@example.com", "other@example.com"))
        assertFalse(AccountLifecycleRules.isSameGoogleAccount(null, "person@example.com"))
        assertFalse(AccountLifecycleRules.isSameGoogleAccount("person@example.com", null))
        assertFalse(AccountLifecycleRules.isSameGoogleAccount(" ", "person@example.com"))
    }
}
