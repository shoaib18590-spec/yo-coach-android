package com.yocoach.android.data.settings

import android.content.Context

/**
 * Stores the user's first-run AI connection choices locally.
 *
 * Provider IDs are deliberately opaque and only become selectable when a real, supported
 * connector is installed in the app. Installed assistant apps are not treated as permission
 * to use their subscriptions or private model endpoints.
 */
object AiConnectionPreferences {
    private const val FILE = "yo_coach_ai_connections"
    private const val KEY_SETUP_COMPLETED = "setup_completed"
    private const val KEY_AUTOMATIC_FALLBACK = "automatic_fallback"
    private const val KEY_SELECTED_PROVIDER_IDS = "selected_provider_ids"

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun isSetupCompleted(context: Context): Boolean =
        preferences(context).getBoolean(KEY_SETUP_COMPLETED, false)

    fun automaticFallbackEnabled(context: Context): Boolean =
        preferences(context).getBoolean(KEY_AUTOMATIC_FALLBACK, true)

    fun selectedProviderIds(context: Context): Set<String> =
        preferences(context).getStringSet(KEY_SELECTED_PROVIDER_IDS, emptySet())?.toSet().orEmpty()

    fun saveSetup(
        context: Context,
        automaticFallback: Boolean,
        selectedProviderIds: Set<String> = emptySet()
    ) {
        preferences(context).edit()
            .putBoolean(KEY_SETUP_COMPLETED, true)
            .putBoolean(KEY_AUTOMATIC_FALLBACK, automaticFallback)
            .putStringSet(KEY_SELECTED_PROVIDER_IDS, selectedProviderIds.toSet())
            .apply()
    }
}
