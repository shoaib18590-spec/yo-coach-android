package com.yocoach.android.data.settings

import android.content.Context

/**
 * Stores explicit choices among provider adapters that are actually integrated by Yo! Coach.
 * This is not an Android-wide installed-app discovery mechanism.
 */
object CoachProviderPreferences {
    const val GEMINI = "GEMINI"
    const val PREFERENCES_NAME = "yo_coach_ai_providers"
    private const val KEY_ENABLED = "enabled_provider_ids"

    fun enabledProviders(context: Context): Set<String> =
        context.applicationContext
            .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_ENABLED, setOf(GEMINI))
            ?.toSet()
            .orEmpty()
            .intersect(setOf(GEMINI))

    fun isEnabled(context: Context, providerId: String): Boolean =
        providerId in enabledProviders(context)

    fun setEnabled(context: Context, providerId: String, enabled: Boolean) {
        require(providerId == GEMINI) { "This AI provider is not integrated in this app version." }
        val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        val updated = enabledProviders(context).toMutableSet()
        if (enabled) updated += providerId else updated -= providerId
        check(preferences.edit().putStringSet(KEY_ENABLED, updated).commit()) {
            "Could not save AI provider selection."
        }
    }

    fun disableAll(context: Context) {
        check(context.applicationContext
            .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY_ENABLED, emptySet()).commit()) {
            "Could not clear AI provider selection."
        }
    }
}
