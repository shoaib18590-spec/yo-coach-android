package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single food or drink entry. Users never need to choose a meal category.
 * mealCategory is nullable and may be filled by a future categorisation workflow.
 */
@Entity(
    tableName = "food_logs",
    indices = [Index("localDate"), Index("loggedAtEpochMillis")]
)
data class FoodLogEntity(
    @PrimaryKey val id: String,
    val description: String,
    val loggedAtEpochMillis: Long,
    /** ISO-8601 local date (yyyy-MM-dd) at the time of logging. */
    val localDate: String,
    val energyKcal: Double,
    val proteinGrams: Double,
    val carbohydrateGrams: Double,
    val fatGrams: Double,
    val mealCategory: String? = null,
    val portionDescription: String? = null,
    val notes: String? = null,
    val source: String = "MANUAL",
    /** Absolute path to a private, app-internal food photo, if attached. */
    val photoPath: String? = null
)
