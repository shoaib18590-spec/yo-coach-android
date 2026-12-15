package com.yocoach.android.data.settings

/** Pure conversion helpers. Database values remain canonical metric values. */
object UnitConversions {
    const val KILOGRAMS_TO_POUNDS = 2.2046226218
    const val CENTIMETRES_TO_INCHES = 1.0 / 2.54

    fun kilogramsToPounds(kilograms: Double): Double = kilograms * KILOGRAMS_TO_POUNDS
    fun poundsToKilograms(pounds: Double): Double = pounds / KILOGRAMS_TO_POUNDS
    fun centimetresToInches(centimetres: Double): Double = centimetres * CENTIMETRES_TO_INCHES
    fun inchesToCentimetres(inches: Double): Double = inches / CENTIMETRES_TO_INCHES
}
