package com.yocoach.android.data.nutrition

import org.json.JSONObject

data class BarcodeFoodProduct(
    val barcode: String,
    val name: String,
    val brand: String?,
    val packageQuantity: String?,
    val energyKcalPer100g: Double,
    val proteinGramsPer100g: Double,
    val carbohydrateGramsPer100g: Double,
    val fatGramsPer100g: Double
)

/** Strictly parses a matching Open Food Facts product record; missing nutrition is never guessed. */
object OpenFoodFactsProductParser {
    fun parse(requestedBarcode: String, json: String): BarcodeFoodProduct {
        val barcode = requestedBarcode.filter(Char::isDigit)
        require(barcode.matches(Regex("\\d{8,14}"))) { "Enter a valid 8–14 digit product barcode." }
        val root = JSONObject(json)
        require(root.optInt("status", 0) == 1) { "No product was found for this barcode." }
        val product = root.optJSONObject("product")
            ?: throw IllegalArgumentException("The product service returned no product details.")
        val returnedCode = product.optString("code").filter(Char::isDigit)
        require(returnedCode == barcode) { "The product service returned a different barcode. No nutrition was loaded." }
        val name = product.optString("product_name").trim()
        require(name.isNotBlank() && name.length <= 160) { "The barcode record has no usable product name." }
        val nutriments = product.optJSONObject("nutriments")
            ?: throw IllegalArgumentException("This product record has no nutrition panel.")
        fun number(key: String): Double? {
            val value = nutriments.optDouble(key, Double.NaN)
            return value.takeIf { it.isFinite() && it >= 0.0 }
        }
        val energy = number("energy-kcal_100g")
            ?: number("energy-kj_100g")?.div(4.184)
            ?: throw IllegalArgumentException("This product record has no energy value per 100 g.")
        val protein = number("proteins_100g")
            ?: throw IllegalArgumentException("This product record has no protein value per 100 g.")
        val carbs = number("carbohydrates_100g")
            ?: throw IllegalArgumentException("This product record has no carbohydrate value per 100 g.")
        val fat = number("fat_100g")
            ?: throw IllegalArgumentException("This product record has no fat value per 100 g.")
        require(energy <= 1000.0 && protein <= 100.0 && carbs <= 100.0 && fat <= 100.0) {
            "The product record contains implausible per-100 g values. Check the package and enter values manually."
        }
        return BarcodeFoodProduct(
            barcode = barcode,
            name = name,
            brand = product.optString("brands").trim().takeIf { it.isNotBlank() },
            packageQuantity = product.optString("quantity").trim().takeIf { it.isNotBlank() },
            energyKcalPer100g = energy,
            proteinGramsPer100g = protein,
            carbohydrateGramsPer100g = carbs,
            fatGramsPer100g = fat
        )
    }
}
