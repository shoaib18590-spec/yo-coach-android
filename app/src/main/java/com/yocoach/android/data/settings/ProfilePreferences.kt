package com.yocoach.android.data.settings

import android.content.Context
import java.util.Locale

/** Locally stored profile preferences. No account or network dependency. */
object ProfilePreferences {
    private const val FILE = "yo_coach_profile"
    const val METRIC_UNITS = "Metric (kg / cm)"
    const val IMPERIAL_UNITS = "Imperial (lb / in)"

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun read(context: Context, key: String, fallback: String = ""): String =
        preferences(context).getString(key, fallback) ?: fallback

    fun readFlag(context: Context, key: String, fallback: Boolean = true): Boolean =
        preferences(context).getBoolean(key, fallback)

    fun save(context: Context, values: Map<String, String>, flags: Map<String, Boolean>) {
        preferences(context).edit().apply {
            values.forEach { (key, value) -> putString(key, value) }
            flags.forEach { (key, value) -> putBoolean(key, value) }
        }.apply()
    }

    fun usesImperial(context: Context): Boolean =
        read(context, "units", METRIC_UNITS) == IMPERIAL_UNITS

    fun weightLabel(context: Context): String = if (usesImperial(context)) "lb" else "kg"
    fun measurementLabel(context: Context): String = if (usesImperial(context)) "in" else "cm"

    fun displayWeight(context: Context, kilograms: Double): Double =
        if (usesImperial(context)) kilograms * 2.2046226218 else kilograms

    fun storeWeight(context: Context, displayedWeight: Double): Double =
        if (usesImperial(context)) displayedWeight / 2.2046226218 else displayedWeight

    fun displayMeasurement(context: Context, centimetres: Double): Double =
        if (usesImperial(context)) centimetres / 2.54 else centimetres

    fun storeMeasurement(context: Context, displayedMeasurement: Double): Double =
        if (usesImperial(context)) displayedMeasurement * 2.54 else displayedMeasurement

    fun heightCentimetres(context: Context): Double? =
        read(context, "height").toDoubleOrNull()?.takeIf { it.isFinite() && it in 50.0..260.0 }
}
