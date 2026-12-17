package com.yocoach.android.ui.coach

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.yocoach.android.data.ai.GeminiApiKeyStore
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CoachScreenSafetyTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun youthProfileCannotSeeProviderSetupOrSendControls() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profile = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val hadAge = profile.contains("age")
        val originalAge = profile.getString("age", null)
        try {
            profile.edit().putString("age", "17").commit()
            composeRule.setContent { CoachScreen() }

            composeRule.onNodeWithText("AI coaching is unavailable in under-18 mode").assertIsDisplayed()
            composeRule.onNodeWithText("Gemini API key").assertDoesNotExist()
            composeRule.onNodeWithText("Send to Yo! Coach").assertDoesNotExist()
            composeRule.onNodeWithText("Save note on this device").assertIsDisplayed()
        } finally {
            val editor = profile.edit()
            if (hadAge) editor.putString("age", originalAge) else editor.remove("age")
            editor.commit()
        }
    }

    @Test
    fun adultProviderSetupPersistsKeyButKeepsOutboundRequestsLocked() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profile = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val hadAge = profile.contains("age")
        val originalAge = profile.getString("age", null)
        val originalKey = GeminiApiKeyStore.read(context)
        try {
            profile.edit().putString("age", "25").commit()
            GeminiApiKeyStore.save(context, "test-gemini-api-key-for-coach-screen")
            composeRule.setContent { CoachScreen() }

            composeRule.onNodeWithText("Gemini key is saved.").assertIsDisplayed()
            composeRule.onNodeWithText("Provider setup and sharing choices are saved locally, but sending is locked until the release checks are complete.")
                .assertIsDisplayed()
            composeRule.onNodeWithText("Send to Yo! Coach").assertIsNotEnabled()
            assertTrue("Opening Coach must not erase the encrypted adult API key", GeminiApiKeyStore.hasKey(context))
        } finally {
            GeminiApiKeyStore.clear(context)
            originalKey?.let { GeminiApiKeyStore.save(context, it) }
            val editor = profile.edit()
            if (hadAge) editor.putString("age", originalAge) else editor.remove("age")
            editor.commit()
        }
    }
}
