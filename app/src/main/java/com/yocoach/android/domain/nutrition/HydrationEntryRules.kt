package com.yocoach.android.domain.nutrition

import java.util.Locale

object HydrationEntryRules {
    private val supportedDrinkTypes = setOf("WATER", "MILK", "JUICE", "OTHER")

    fun parseVolumeMillilitres(input: String): Int? =
        input.trim().toIntOrNull()?.takeIf { it in 1..5000 }

    fun normalizeDrinkType(value: String): String? =
        value.trim().uppercase(Locale.ROOT).takeIf { it in supportedDrinkTypes }
}
