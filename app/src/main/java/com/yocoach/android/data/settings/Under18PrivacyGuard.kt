package com.yocoach.android.data.settings

import android.content.Context
import com.yocoach.android.data.ai.GeminiApiKeyStore
import com.yocoach.android.data.ai.LocalCoachAiUsageLimiter
import com.yocoach.android.data.settings.CoachProviderPreferences
import com.yocoach.android.data.notifications.CoachReminderScheduler

/**
 * Applies local-only safeguards whenever a saved profile is in the 14–17 age band.
 * Historical diary and progress records are deliberately retained pending a clear
 * retention decision; this guard removes adult profile context and disables sharing.
 */
object Under18PrivacyGuard {
    private val youthGoals = setOf("General fitness", "Build strength", "Improve endurance", "Build healthy habits")

    private val restrictedProfileKeys = setOf(
        "height", "sex", "body_goal", "target_weight",
        "target_sessions_per_week", "target_calories_kcal", "target_protein_grams",
        "target_carbs_grams", "target_fat_grams", "work_situation", "shift",
        "next_shift", "shift_start", "shift_end", "availability",
        "workout_time", "nutrition_time", "recovery_time"
    )

    fun enforce(context: Context) {
        val app = context.applicationContext
        val profile = app.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val editor = profile.edit()
        restrictedProfileKeys.forEach { key -> editor.remove(key) }
        profile.all.keys.filter { it.startsWith("routine_feedback_") }.forEach { key -> editor.remove(key) }
        val savedGoal = profile.getString("goal", null)
        if (savedGoal !in youthGoals) editor.putString("goal", "Build healthy habits")
        editor.putBoolean("workout_notifications", false)
        editor.putBoolean("nutrition_notifications", false)
        editor.putBoolean("recovery_notifications", false)
        check(editor.commit()) { "Could not apply the under-18 profile privacy safeguards." }

        CoachSharingPreferences.disableAll(app)
        CoachProviderPreferences.disableAll(app)
        GeminiApiKeyStore.clear(app)
        check(app.getSharedPreferences(LocalCoachAiUsageLimiter.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit()) {
            "Could not clear the under-18 AI usage history."
        }
        CoachReminderScheduler.cancelAll(app)
    }
}
