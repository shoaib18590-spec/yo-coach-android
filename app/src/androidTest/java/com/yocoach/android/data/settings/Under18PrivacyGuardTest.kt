package com.yocoach.android.data.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.ai.GeminiApiKeyStore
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

        profile.edit()
            .putString("age", "16")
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

        Under18PrivacyGuard.enforce(context)

        assertFalse(profile.contains("height"))
        assertFalse(profile.contains("work_situation"))
        assertFalse(profile.contains("target_calories_kcal"))
        assertFalse(profile.contains("target_sessions_per_week"))
        assertFalse(profile.contains("routine_feedback_weekday"))
        assertFalse(profile.getBoolean("workout_notifications", true))
        assertFalse(profile.getBoolean("nutrition_notifications", true))
        assertFalse(profile.getBoolean("recovery_notifications", true))
        assertTrue(sharing.all.isEmpty())
        assertTrue(CoachSharingPreferences.read(context).enabledCategories.isEmpty())
        assertFalse(GeminiApiKeyStore.hasKey(context))
    }
}
