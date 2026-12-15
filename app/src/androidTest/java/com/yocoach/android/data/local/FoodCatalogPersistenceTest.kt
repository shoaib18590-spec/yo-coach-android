package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FoodCatalogPersistenceTest {
    @Test
    fun bundledFoodCatalogueSeedsOnceAndSupportsOfflineSearch() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.foodCatalogDao()
            val source = context.assets.open("food_catalog_usda.json").bufferedReader().use { it.readText() }
            val foods = JSONObject(source).getJSONArray("foods")
            val ids = mutableSetOf<String>()
            val fdcIds = mutableSetOf<Int>()
            for (index in 0 until foods.length()) {
                val food = foods.getJSONObject(index)
                assertTrue(food.getString("name").isNotBlank())
                assertTrue(ids.add(food.getString("id")))
                assertTrue(fdcIds.add(food.getInt("fdcId")))
                listOf("kcal", "protein", "carbs", "fat").forEach { nutrient ->
                    assertTrue(food.getDouble(nutrient).isFinite() && food.getDouble(nutrient) >= 0.0)
                }
                val portions = food.optJSONArray("portions")
                if (portions != null && portions.length() > 0) {
                    assertTrue(portions.getJSONObject(0).getDouble("grams") > 0.0)
                }
            }
            FoodCatalogSeeder.seed(context, dao)
            val initialCount = dao.count()
            assertEquals(461, initialCount)
            assertEquals(461, ids.size)
            assertEquals(461, fdcIds.size)

            val banana = dao.searchFoods("banana").first()
            assertFalse(banana.isEmpty())
            assertTrue(banana.any { it.name.contains("banana", ignoreCase = true) })
            val chicken = dao.searchFoods("chicken breast").first()
            assertFalse(chicken.isEmpty())
            assertTrue(chicken.any { it.sourceDescription.contains("chicken", ignoreCase = true) })

            FoodCatalogSeeder.seed(context, dao)
            assertEquals("A second seed must not duplicate catalogue rows", initialCount, dao.count())
            val selected = requireNotNull(dao.getById("banana"))
            assertTrue(selected.energyKcalPer100g > 0.0)
            assertTrue(selected.fdcId > 0)
        } finally {
            database.close()
        }
    }
}
