package com.yocoach.android.domain.nutrition

object HydrationEntryRules {
    fun parseVolumeMillilitres(input: String): Int? =
        input.trim().toIntOrNull()?.takeIf { it in 1..5000 }

    fun normalizeDrinkType(value: String): String? =
        value.trim().uppercase().takeIf { it in setOf("WATER", "MILK", "JUICE", "OTHER") }
}
