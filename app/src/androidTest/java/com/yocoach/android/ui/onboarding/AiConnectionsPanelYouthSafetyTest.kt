package com.yocoach.android.ui.onboarding

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AiConnectionsPanelYouthSafetyTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun under18ProfileCannotAccessAnyAiConnection() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profile = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val aiConnections = context.getSharedPreferences("yo_coach_ai_connections", Context.MODE_PRIVATE)
        val originalProfile = profile.all
        val originalConnections = aiConnections.all
        try {
            profile.edit().putString("age", "17").commit()
            composeRule.setContent { AiConnectionsPanel() }
            composeRule.waitForIdle()
            composeRule.onAllNodesWithText("AI connections are unavailable for under-18 profiles.", substring = true).assertCountEquals(1)
            composeRule.onAllNodesWithText("On-device AI · Gemini Nano").assertCountEquals(0)
            composeRule.onAllNodesWithText("Google GenAI cannot be used in this 14+ app under current terms.", substring = true).assertCountEquals(1)
            listOf("Google Gemini API", "Gemini Nano", "Groq API", "OpenRouter", "OpenAI API", "Provider API key").forEach {
                composeRule.onAllNodesWithText(it).assertCountEquals(0)
            }
        } finally {
            // The Compose test rule owns the Activity content and disposes it
            // automatically after the test. Do not call setContent a second time.
            restorePreferences(profile, originalProfile)
            restorePreferences(aiConnections, originalConnections)
        }
    }

    private fun restorePreferences(preferences: android.content.SharedPreferences, values: Map<String, *>) {
        val editor = preferences.edit().clear()
        values.forEach { (key, value) ->
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        editor.commit()
    }
}
