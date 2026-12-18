package com.yocoach.android.data.settings

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AiConnectionPreferencesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun resetPreferences() {
        AiConnectionPreferences.clearAll(context)
    }

    @Test
    fun paidServicesAreOffByDefaultAndRequireExplicitMasterActivation() {
        assertFalse(AiConnectionPreferences.paidAiServicesEnabled(context))
        AiConnectionPreferences.setPaidAiServicesEnabled(context, true)
        assertTrue(AiConnectionPreferences.paidAiServicesEnabled(context))
        AiConnectionPreferences.setPaidAiServicesEnabled(context, false)
        assertFalse(AiConnectionPreferences.paidAiServicesEnabled(context))
    }

    @Test
    fun paidProviderApprovalsAreIndependentAndDoNotEnableTheMasterSwitch() {
        AiConnectionPreferences.setPaidUsageApproval(context, "openai", true)
        assertTrue(AiConnectionPreferences.paidUsageApproved(context, "openai"))
        assertFalse(AiConnectionPreferences.paidUsageApproved(context, "groq"))
        assertFalse(AiConnectionPreferences.paidAiServicesEnabled(context))
    }
}
