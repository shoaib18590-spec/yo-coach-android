package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "planned_meals", indices = [Index("localDate"), Index("mealSlot")])
data class PlannedMealEntity(
    @PrimaryKey val id: String,
    val localDate: String,
    val mealSlot: String,
    val name: String,
    val createdAtEpochMillis: Long
)
