package com.yocoach.android.domain.nutrition

/**
 * Conservative catalogue filter for clearly named pork products and alcoholic ingredients.
 * It is not a halal certifier: generic meat entries still require the user to verify sourcing,
 * preparation, stocks, sauces and other ingredients with the supplier.
 */
object HalalFoodRules {
    private val clearlyNonHalalTokens = setOf(
        "pork", "bacon", "ham", "prosciutto", "pepperoni", "salami", "lard",
        "boar", "pancetta", "chorizo", "mortadella", "blood",
        "beer", "wine", "vodka", "whiskey", "whisky", "rum", "gin", "brandy",
        "sherry", "sake", "liqueur", "champagne", "tequila", "bourbon", "scotch",
        "alcohol", "ethanol"
    )

    fun isCatalogueItemCompatible(
        name: String,
        category: String?,
        sourceDescription: String?
    ): Boolean {
        val combined = listOfNotNull(name, category, sourceDescription)
            .joinToString(" ")
            .lowercase()
        return clearlyNonHalalTokens.none { token -> hasUnqualifiedToken(combined, token) }
    }

    private fun hasUnqualifiedToken(text: String, token: String): Boolean {
        val pattern = Regex("\\b${Regex.escape(token)}\\b")
        return pattern.findAll(text).any { match ->
            val prefix = text.substring((match.range.first - 18).coerceAtLeast(0), match.range.first)
            val suffix = text.substring(match.range.last + 1, (match.range.last + 19).coerceAtMost(text.length))
            val explicitlyFree = Regex("(?:no|without|free from|free of)\\s*$").containsMatchIn(prefix) ||
                Regex("\\b(?:no|without|free from|free of)\\b[^.]{0,24}\\b(?:or|and)\\s*$").containsMatchIn(prefix) ||
                suffix.startsWith("-free") || suffix.startsWith(" free")
            !explicitlyFree
        }
    }
}
