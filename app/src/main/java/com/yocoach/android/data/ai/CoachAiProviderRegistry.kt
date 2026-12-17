package com.yocoach.android.data.ai

import com.yocoach.android.data.settings.CoachProviderPreferences
import com.yocoach.android.domain.coach.CoachAiProvider

/**
 * Explicit registry of provider adapters compiled into this app version.
 * It never scans arbitrary installed apps or grants them access to their models.
 */
object CoachAiProviderRegistry {
    fun createEnabledProviders(
        enabledProviderIds: Set<String>,
        geminiApiKey: String?
    ): List<CoachAiProvider> = buildList {
        if (CoachProviderPreferences.GEMINI in enabledProviderIds && !geminiApiKey.isNullOrBlank()) {
            add(GeminiCoachAiProvider(geminiApiKey))
        }
    }
}
