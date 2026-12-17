package com.yocoach.android

import android.os.Bundle
import androidx.test.runner.AndroidJUnitRunner
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.data.settings.ProfilePreferences

/**
 * Test Orchestrator clears app data between instrumentation cases. Re-establish
 * a completed onboarding state before each Activity is launched so UI tests
 * exercise the real app screens rather than being stranded on first-run setup.
 */
class YoCoachAndroidTestRunner : AndroidJUnitRunner() {
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        val context = targetContext.applicationContext
        ProfilePreferences.save(
            context,
            mapOf(
                "age" to "36",
                "goal" to "General fitness",
                "target_sessions_per_week" to "4"
            ),
            mapOf("onboarding_completed" to true)
        )
        AiConnectionPreferences.saveSetup(
            context = context,
            automaticFallback = false,
            selectedIds = emptySet()
        )
    }
}
