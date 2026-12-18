package com.yocoach.android.data.nutrition

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OpenFoodFactsProductParserTest {
    private fun response(
        code: String = "5000159484695",
        status: Int = 1,
        nutriments: String = """
            "energy-kcal_100g": 250,
            "proteins_100g": 8.5,
            "carbohydrates_100g": 32.0,
            "fat_100g": 9.2
        """.trimIndent()
    ) = """
        {
          "status": $status,
          "product": {
            "code": "$code",
            "product_name": "Example packaged food",
            "brands": "Example Brand",
            "quantity": "200 g",
            "nutriments": { $nutriments }
          }
        }
    """.trimIndent()

    @Test
    fun parsesOnlyTheExactRequestedBarcodeAndPer100gValues() {
        val product = OpenFoodFactsProductParser.parse("5000159484695", response())
        assertEquals("5000159484695", product.barcode)
        assertEquals("Example packaged food", product.name)
        assertEquals("Example Brand", product.brand)
        assertEquals(250.0, product.energyKcalPer100g, 0.001)
        assertEquals(8.5, product.proteinGramsPer100g, 0.001)
        assertEquals(32.0, product.carbohydrateGramsPer100g, 0.001)
        assertEquals(9.2, product.fatGramsPer100g, 0.001)
    }

    @Test
    fun convertsKilojoulesWhenKcalIsNotProvided() {
        val product = OpenFoodFactsProductParser.parse(
            "5000159484695",
            response(nutriments = """
                "energy-kj_100g": 1046,
                "proteins_100g": 8.5,
                "carbohydrates_100g": 32.0,
                "fat_100g": 9.2
            """.trimIndent())
        )
        assertEquals(250.0, product.energyKcalPer100g, 0.2)
    }

    @Test
    fun rejectsUnknownProductsMismatchedBarcodesAndMissingMacros() {
        assertThrows(IllegalArgumentException::class.java) {
            OpenFoodFactsProductParser.parse("5000159484695", response(status = 0))
        }
        assertThrows(IllegalArgumentException::class.java) {
            OpenFoodFactsProductParser.parse("5000159484695", response(code = "5000159484696"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            OpenFoodFactsProductParser.parse(
                "5000159484695",
                response(nutriments = "\"energy-kcal_100g\": 100")
            )
        }
    }

    @Test
    fun rejectsMalformedBarcodesAndImplausibleNutrition() {
        assertThrows(IllegalArgumentException::class.java) {
            OpenFoodFactsProductParser.parse("1234", response(code = "1234"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            OpenFoodFactsProductParser.parse(
                "5000159484695",
                response(nutriments = """
                    "energy-kcal_100g": 250,
                    "proteins_100g": 180,
                    "carbohydrates_100g": 32,
                    "fat_100g": 9
                """.trimIndent())
            )
        }
    }
}
