package com.yocoach.android.data.settings

import android.content.Context

/** Locally stored profile preferences. No account or network dependency. */
object ProfilePreferences {
    private const val FILE = "yo_coach_profile"
    const val METRIC_UNITS = "Metric (kg / cm)"
    const val IMPERIAL_UNITS = "Imperial (lb / in)"

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun read(context: Context, key: String, fallback: String = ""): String =
        preferences(context).getString(key, fallback) ?: fallback

    fun readFlag(context: Context, key: String, fallback: Boolean = false): Boolean =
        preferences(context).getBoolean(key, fallback)

    /** Reads multi-goal profiles while supporting older single-goal installs. */
    fun readGoals(context: Context): List<String> = read(context, "goals")
        .split('|').map(String::trim).filter(String::isNotEmpty).distinct()
        .ifEmpty { listOf(read(context, "goal", "General fitness")) }

    fun save(context: Context, values: Map<String, String>, flags: Map<String, Boolean>) {
        preferences(context).edit().apply {
            values.forEach { (key, value) -> putString(key, value) }
            flags.forEach { (key, value) -> putBoolean(key, value) }
        }.apply()
    }

    /** Clears every saved profile/onboarding preference as part of an explicit full reset. */
    fun clearAll(context: Context) {
        check(preferences(context).edit().clear().commit()) {
            "Could not clear saved profile settings."
        }
    }

    fun usesImperial(context: Context): Boolean =
        read(context, "units", METRIC_UNITS) == IMPERIAL_UNITS

    fun weightLabel(context: Context): String = if (usesImperial(context)) "lb" else "kg"
    fun measurementLabel(context: Context): String = if (usesImperial(context)) "in" else "cm"

    fun displayWeight(context: Context, kilograms: Double): Double =
        if (usesImperial(context)) UnitConversions.kilogramsToPounds(kilograms) else kilograms

    fun storeWeight(context: Context, displayedWeight: Double): Double =
        if (usesImperial(context)) UnitConversions.poundsToKilograms(displayedWeight) else displayedWeight

    fun displayMeasurement(context: Context, centimetres: Double): Double =
        if (usesImperial(context)) UnitConversions.centimetresToInches(centimetres) else centimetres

    fun storeMeasurement(context: Context, displayedMeasurement: Double): Double =
        if (usesImperial(context)) UnitConversions.inchesToCentimetres(displayedMeasurement) else displayedMeasurement

    fun heightCentimetres(context: Context): Double? =
        read(context, "height").toDoubleOrNull()?.takeIf { it.isFinite() && it in 50.0..260.0 }
}
