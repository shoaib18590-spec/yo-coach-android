package com.yocoach.android.domain.nutrition

import java.util.Locale

/**
 * Conservative bridge between classifier labels and the app's own recipe estimates.
 *
 * This deliberately uses normalized exact-name matching only. It does not use fuzzy,
 * semantic, ingredient, or "closest sounding" matches because a wrong recipe can
 * create misleading calorie and macro entries.
 */
object MealPhotoMatchResolver {
    fun resolve(
        classifierLabel: String,
        meals: List<MealSuggestion> = MealSuggestionCatalog.meals
    ): MealSuggestion? {
        val normalizedLabel = normalize(classifierLabel)
        if (normalizedLabel.isBlank()) return null
        val matches = meals.filter { normalize(it.name) == normalizedLabel }
        return matches.singleOrNull()
    }

    private fun normalize(value: String): String = value
        .trim()
        .lowercase(Locale.ROOT)
        .replace(Regex("[^a-z0-9]+"), " ")
        .trim()
        .replace(Regex("\\s+"), " ")
}
