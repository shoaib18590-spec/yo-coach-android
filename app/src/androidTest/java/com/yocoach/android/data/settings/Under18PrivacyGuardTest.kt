package com.yocoach.android.data.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.domain.coach.ON_DEVICE_GEMINI_NANO_PROVIDER_ID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Under18PrivacyGuardTest {
    @Test
    fun removesAdultProfileContextAndExternalAiAccess() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profile = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val sharing = context.getSharedPreferences("yo_coach_ai_sharing", Context.MODE_PRIVATE)
        val connections = context.getSharedPreferences("yo_coach_ai_connections", Context.MODE_PRIVATE)
        val credentials = context.getSharedPreferences("yo_coach_ai_credentials", Context.MODE_PRIVATE)
        val originalProfile = profile.all
        val originalSharing = sharing.all
        val originalConnections = connections.all
        val originalCredentials = credentials.all
        try {
            profile.edit()
                .putString("age", "16")
                .putString("goal", "Lose weight")
                .putString("body_goal", "Build muscle")
                .putString("target_weight", "70")
                .putString("height", "180")
                .putString("work_situation", "Shift work")
                .putString("target_calories_kcal", "2200")
                .putString("target_sessions_per_week", "5")
                .putString("nutrition_enabled", "true")
                .putString("routine_feedback_weekday", "CONFIRMED")
                .putBoolean("guardian_review_acknowledged", true)
                .putBoolean("workout_notifications", true)
                .putBoolean("nutrition_notifications", true)
                .putBoolean("recovery_notifications", true)
                .commit()
            sharing.edit().putBoolean("TRAINING", true).putBoolean("COACH_MESSAGES", true).commit()
            AiConnectionPreferences.saveSetup(
                context,
                automaticFallback = true,
                selectedIds = setOf("openai", ON_DEVICE_GEMINI_NANO_PROVIDER_ID)
            )
            AiCredentialStore(context).save("openai", "test-api-key-for-youth-privacy-test")

            Under18PrivacyGuard.enforce(context, cancelReminders = false)

            assertEquals("16", profile.getString("age", null))
            assertEquals("Build healthy habits", profile.getString("goal", null))
            assertTrue(profile.getBoolean("guardian_review_acknowledged", false))
            assertFalse(profile.contains("body_goal"))
            assertFalse(profile.contains("target_weight"))
            assertFalse(profile.contains("height"))
            assertFalse(profile.contains("work_situation"))
            assertFalse(profile.contains("target_calories_kcal"))
            assertFalse(profile.contains("target_sessions_per_week"))
            assertFalse(profile.contains("nutrition_enabled"))
            assertFalse(profile.contains("routine_feedback_weekday"))
            assertFalse(profile.getBoolean("workout_notifications", true))
            assertFalse(profile.getBoolean("nutrition_notifications", true))
            assertFalse(profile.getBoolean("recovery_notifications", true))
            assertTrue(sharing.all.isEmpty())
            assertEquals(setOf(ON_DEVICE_GEMINI_NANO_PROVIDER_ID), AiConnectionPreferences.selectedProviderIds(context))
            assertFalse(AiConnectionPreferences.automaticFallbackEnabled(context))
            assertFalse(AiCredentialStore(context).hasCredential("openai"))
        } finally {
            restorePreferences(profile, originalProfile)
            restorePreferences(sharing, originalSharing)
            restorePreferences(connections, originalConnections)
            restorePreferences(credentials, originalCredentials)
        }
    }

    private fun restorePreferences(preferences: SharedPreferences, values: Map<String, *>) {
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
        check(editor.commit())
    }
}
