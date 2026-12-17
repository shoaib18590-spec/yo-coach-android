package com.yocoach.android.data.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.ai.GeminiApiKeyStore
import com.yocoach.android.data.ai.LocalCoachAiUsageLimiter
import com.yocoach.android.data.settings.CoachProviderPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Under18PrivacyGuardTest {
    @Test
    fun removesAdultProfileContextAndDisablesAiAndReminders() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profile = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val sharing = context.getSharedPreferences("yo_coach_ai_sharing", Context.MODE_PRIVATE)
        val usage = context.getSharedPreferences(LocalCoachAiUsageLimiter.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val providers = context.getSharedPreferences(CoachProviderPreferences.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val originalProfile = profile.all
        val originalSharing = sharing.all
        val originalUsage = usage.all
        val originalProviders = providers.all
        val originalGeminiKey = GeminiApiKeyStore.read(context)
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
                .putString("routine_feedback_weekday", "CONFIRMED")
                .putBoolean("workout_notifications", true)
                .putBoolean("nutrition_notifications", true)
                .putBoolean("recovery_notifications", true)
                .commit()
            sharing.edit().putBoolean("TRAINING", true).putBoolean("COACH_MESSAGES", true).commit()
            CoachProviderPreferences.setEnabled(context, CoachProviderPreferences.GEMINI, true)
            usage.edit().putString("day", "2026-12-17").putInt("count", 4).putLong("last_request_at", 100L).commit()
            GeminiApiKeyStore.save(context, "test-gemini-api-key-for-youth-test")

            Under18PrivacyGuard.enforce(context)

            assertEquals("Build healthy habits", profile.getString("goal", null))
            assertFalse(profile.contains("body_goal"))
            assertFalse(profile.contains("target_weight"))
            assertFalse(profile.contains("height"))
            assertFalse(profile.contains("work_situation"))
            assertFalse(profile.contains("target_calories_kcal"))
            assertFalse(profile.contains("target_sessions_per_week"))
            assertFalse(profile.contains("routine_feedback_weekday"))
            assertFalse(profile.getBoolean("workout_notifications", true))
            assertFalse(profile.getBoolean("nutrition_notifications", true))
            assertFalse(profile.getBoolean("recovery_notifications", true))
            assertTrue(sharing.all.isEmpty())
            assertTrue(usage.all.isEmpty())
            assertTrue(CoachProviderPreferences.enabledProviders(context).isEmpty())
            assertTrue(CoachSharingPreferences.read(context).enabledCategories.isEmpty())
            assertFalse(GeminiApiKeyStore.hasKey(context))
        } finally {
            restorePreferences(profile, originalProfile)
            restorePreferences(sharing, originalSharing)
            restorePreferences(usage, originalUsage)
            restorePreferences(providers, originalProviders)
            GeminiApiKeyStore.clear(context)
            originalGeminiKey?.let { GeminiApiKeyStore.save(context, it) }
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
        editor.commit()
    }
}
