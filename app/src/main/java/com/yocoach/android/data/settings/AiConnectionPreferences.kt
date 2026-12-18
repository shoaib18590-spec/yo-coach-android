package com.yocoach.android.data.settings

import android.content.Context

/** Locally persisted first-run AI connection choices. */
object AiConnectionPreferences {
    private const val FILE = "yo_coach_ai_connections"
    private const val KEY_SETUP_COMPLETED = "setup_completed"
    private const val KEY_AUTOMATIC_FALLBACK = "automatic_fallback"
    private const val KEY_SELECTED_PROVIDER_IDS = "selected_provider_ids"
    private const val KEY_PROVIDER_ORDER = "provider_order"
    private const val KEY_PAID_USAGE_APPROVALS = "paid_usage_approvals"
    private const val KEY_ON_DEVICE_AI_AVAILABLE = "on_device_ai_available"
    private const val KEY_PAID_AI_SERVICES_ENABLED = "paid_ai_services_enabled"

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun isSetupCompleted(context: Context): Boolean =
        preferences(context).getBoolean(KEY_SETUP_COMPLETED, false)

    fun automaticFallbackEnabled(context: Context): Boolean =
        preferences(context).getBoolean(KEY_AUTOMATIC_FALLBACK, true)

    fun selectedProviderIds(context: Context): Set<String> =
        preferences(context).getStringSet(KEY_SELECTED_PROVIDER_IDS, emptySet())?.toSet().orEmpty()

    /** Paid AI requests are blocked unless the user explicitly enables this master switch. */
    fun paidAiServicesEnabled(context: Context): Boolean =
        preferences(context).getBoolean(KEY_PAID_AI_SERVICES_ENABLED, false)

    fun setPaidAiServicesEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit().putBoolean(KEY_PAID_AI_SERVICES_ENABLED, enabled).apply()
    }

    fun onDeviceAiAvailable(context: Context): Boolean =
        preferences(context).getBoolean(KEY_ON_DEVICE_AI_AVAILABLE, false)

    fun setOnDeviceAiAvailable(context: Context, available: Boolean) {
        preferences(context).edit().putBoolean(KEY_ON_DEVICE_AI_AVAILABLE, available).apply()
    }

    fun paidUsageApprovals(context: Context): Set<String> =
        preferences(context).getStringSet(KEY_PAID_USAGE_APPROVALS, emptySet())?.toSet().orEmpty()

    fun paidUsageApproved(context: Context, providerId: String): Boolean =
        providerId in paidUsageApprovals(context)

    fun setPaidUsageApproval(context: Context, providerId: String, approved: Boolean) {
        val values = paidUsageApprovals(context).toMutableSet()
        if (approved) values.add(providerId) else values.remove(providerId)
        preferences(context).edit().putStringSet(KEY_PAID_USAGE_APPROVALS, values).apply()
    }

    fun providerOrder(context: Context): List<String> =
        preferences(context).getString(KEY_PROVIDER_ORDER, null)
            ?.split(",")?.filter { it.isNotBlank() }?.distinct()
            ?: selectedProviderIds(context).sorted()

    fun setProviderEnabled(context: Context, providerId: String, enabled: Boolean) {
        val order = providerOrder(context).toMutableList()
        if (enabled && providerId !in order) order.add(providerId)
        if (!enabled) order.remove(providerId)
        saveProviderOrder(context, order)
    }

    fun moveProvider(context: Context, providerId: String, direction: Int) {
        val order = providerOrder(context).toMutableList()
        val index = order.indexOf(providerId)
        val target = index + direction
        if (index < 0 || target !in order.indices) return
        val item = order.removeAt(index)
        order.add(target, item)
        saveProviderOrder(context, order)
    }

    private fun saveProviderOrder(context: Context, order: List<String>) {
        preferences(context).edit()
            .putStringSet(KEY_SELECTED_PROVIDER_IDS, order.toSet())
            .putString(KEY_PROVIDER_ORDER, order.distinct().joinToString(","))
            .apply()
    }

    /** Restricts provider selection without marking first-run AI setup as completed. */
    fun restrictToProviders(context: Context, allowedProviderIds: Set<String>) {
        val allowedOrder = providerOrder(context).filter { it in allowedProviderIds }.distinct()
        saveProviderOrder(context, allowedOrder)
        preferences(context).edit().putBoolean(KEY_AUTOMATIC_FALLBACK, false).apply()
    }

    fun saveSetup(
        context: Context,
        automaticFallback: Boolean,
        selectedIds: Set<String> = selectedProviderIds(context)
    ) {
        val currentOrder = providerOrder(context)
        val ordered = currentOrder.filter { it in selectedIds } +
            selectedIds.filterNot { it in currentOrder }
        preferences(context).edit()
            .putBoolean(KEY_SETUP_COMPLETED, true)
            .putBoolean(KEY_AUTOMATIC_FALLBACK, automaticFallback)
            .putStringSet(KEY_SELECTED_PROVIDER_IDS, selectedIds.toSet())
            .putString(KEY_PROVIDER_ORDER, ordered.distinct().joinToString(","))
            .apply()
    }

    /** Clears all provider choices and paid-use approvals during an explicit full data reset. */
    fun clearAll(context: Context) {
        check(preferences(context).edit().clear().commit()) {
            "Could not clear AI connection preferences."
        }
    }
}
