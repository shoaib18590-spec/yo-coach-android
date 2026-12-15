package com.yocoach.android.data.local

import android.content.Context
import com.yocoach.android.data.local.dao.FoodCatalogDao
import com.yocoach.android.data.local.entity.FoodCatalogEntity
import org.json.JSONObject

/** Imports the bundled, public-domain-derived reference food data into the local Room catalogue. */
object FoodCatalogSeeder {
    suspend fun seed(context: Context, dao: FoodCatalogDao) {
        if (dao.count() > 0) return
        val json = context.assets.open("food_catalog_usda.json").bufferedReader().use { it.readText() }
        val foods = JSONObject(json).getJSONArray("foods")
        val entries = buildList {
            for (index in 0 until foods.length()) {
                val item = foods.getJSONObject(index)
                val portions = item.optJSONArray("portions")
                val portion = portions?.optJSONObject(0)
                add(
                    FoodCatalogEntity(
                        id = item.getString("id"),
                        name = item.getString("name"),
                        category = item.getString("category"),
                        sourceDescription = item.getString("description"),
                        fdcId = item.getInt("fdcId"),
                        energyKcalPer100g = item.getDouble("kcal"),
                        proteinGramsPer100g = item.getDouble("protein"),
                        carbohydrateGramsPer100g = item.getDouble("carbs"),
                        fatGramsPer100g = item.getDouble("fat"),
                        defaultPortionLabel = portion?.optString("label")?.takeIf { !it.isNullOrBlank() },
                        defaultPortionGrams = portion?.optDouble("grams")?.takeIf { it.isFinite() && it > 0.0 }
                    )
                )
            }
        }
        dao.refresh(entries)
    }
}
