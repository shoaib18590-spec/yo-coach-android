package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Generic reference food values per 100 g; branded products should use their own labels. */
@Entity(
    tableName = "food_catalog",
    indices = [Index(value = ["name"]), Index(value = ["category"])]
)
data class FoodCatalogEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val sourceDescription: String,
    val fdcId: Int,
    val energyKcalPer100g: Double,
    val proteinGramsPer100g: Double,
    val carbohydrateGramsPer100g: Double,
    val fatGramsPer100g: Double,
    val defaultPortionLabel: String?,
    val defaultPortionGrams: Double?
)
