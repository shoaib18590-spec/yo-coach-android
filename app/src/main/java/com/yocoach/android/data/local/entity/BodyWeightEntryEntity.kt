package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "body_weight_entries", indices = [Index("localDate"), Index("loggedAtEpochMillis")])
data class BodyWeightEntryEntity(
    @PrimaryKey val id: String,
    val weightKilograms: Double,
    val loggedAtEpochMillis: Long,
    /** ISO-8601 local date (yyyy-MM-dd). */
    val localDate: String,
    val note: String? = null
)
