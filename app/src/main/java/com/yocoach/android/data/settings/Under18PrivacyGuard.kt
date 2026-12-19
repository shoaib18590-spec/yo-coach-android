package com.yocoach.android.data.settings

import android.content.Context
import com.yocoach.android.data.notifications.CoachReminderScheduler
import com.yocoach.android.data.auth.GoogleSignInManager
import com.yocoach.android.domain.coach.AiProviderId
import com.yocoach.android.domain.coach.ON_DEVICE_GEMINI_NANO_PROVIDER_ID

/**
 * Applies local-only safeguards whenever a saved profile is in the 14–17 age band.
 * Historical records are retained on-device but youth-facing screens suppress adult
 * body metrics and nutrition totals. External provider credentials and sharing choices
 * are cleared; an explicitly selected on-device provider may remain available.
 */
object Under18PrivacyGuard {
    private val youthGoals = setOf(
        "General fitness", "Build strength", "Improve endurance", "Build healthy habits"
    )

    private val restrictedProfileKeys = setOf(
        "height", "sex", "body_goal", "target_weight",
        "target_sessions_per_week", "target_calories_kcal", "target_protein_grams",
        "target_carbs_grams", "target_fat_grams", "nutrition_enabled", "work_situation", "shift",
        "next_shift", "shift_start", "shift_end", "availability",
        "workout_time", "nutrition_time", "recovery_time"
    )

    fun enforce(context: Context) = enforce(context, cancelReminders = true)

    internal fun enforce(context: Context, cancelReminders: Boolean) {
        val app = context.applicationContext
        val profile = app.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val editor = profile.edit()
        restrictedProfileKeys.forEach { editor.remove(it) }
        profile.all.keys.filter { it.startsWith("routine_feedback_") }.forEach { editor.remove(it) }
        val savedGoal = profile.getString("goal", null)
        if (savedGoal !in youthGoals) editor.putString("goal", "Build healthy habits")
        editor.putBoolean("workout_notifications", false)
        editor.putBoolean("nutrition_notifications", false)
        editor.putBoolean("recovery_notifications", false)
        check(editor.commit()) { "Could not apply the under-18 profile privacy safeguards." }

        // Firebase account features are adult-only. Clear any existing session when
        // an account enters youth mode; this never uploads or deletes local records.
        GoogleSignInManager.signOutFirebaseSession(app)
        CoachSharingPreferences.disableAll(app)
        AiConnectionPreferences.restrictToProviders(
            app,
            allowedProviderIds = setOf(ON_DEVICE_GEMINI_NANO_PROVIDER_ID)
        )
        AiProviderId.entries.forEach { provider ->
            AiConnectionPreferences.setPaidUsageApproval(app, provider.id, false)
        }
        AiCredentialStore(app).clearAll()
        if (cancelReminders) CoachReminderScheduler.cancelAll(app)
    }
}
