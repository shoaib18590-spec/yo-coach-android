package com.yocoach.android.data.nutrition

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** Uses the public Open Food Facts product API. Product records are community-sourced, not guaranteed. */
class OpenFoodFactsRepository {
    suspend fun lookup(barcode: String): BarcodeFoodProduct = withContext(Dispatchers.IO) {
        val normalized = barcode.filter(Char::isDigit)
        require(normalized.matches(Regex("\\d{8,14}"))) {
            "Enter a valid 8–14 digit product barcode."
        }
        val connection = (URL(
            "https://world.openfoodfacts.org/api/v2/product/$normalized.json?fields=code,product_name,brands,quantity,nutriments"
        ).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "YoCoachAndroid/0.2.0-trial2")
        }
        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            require(status in 200..299) {
                "Product lookup is temporarily unavailable (HTTP $status). You can enter the package values manually."
            }
            OpenFoodFactsProductParser.parse(normalized, body)
        } finally {
            connection.disconnect()
        }
    }
}
