package com.yocoach.android.domain.nutrition

/** Conservative filter for obvious non-halal items in the generic reference-food catalogue. */
object HalalFoodRules {
    private val excludedWords = setOf(
        "pork", "bacon", "ham", "prosciutto", "pepperoni", "salami",
        "lard", "gelatin", "blood", "boar", "pancetta", "chorizo", "mortadella",
        "beer", "wine", "vodka", "whiskey", "whisky", "rum", "gin", "brandy",
        "sherry", "cider", "sake", "liqueur", "champagne", "tequila", "bourbon",
        "scotch", "sausage", "bologna"
    )

    fun isCatalogueItemCompatible(name: String, category: String, description: String): Boolean {
        if (category.equals("alcoholic-drinks", ignoreCase = true)) return false
        val text = "$name $description".lowercase()
        val words = Regex("[a-z]+").findAll(text).map { it.value }.toSet()
        return excludedWords.none { it in words }
    }
}
