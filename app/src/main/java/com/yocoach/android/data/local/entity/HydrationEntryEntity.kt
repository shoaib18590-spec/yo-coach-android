package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "hydration_entries",
    indices = [Index("localDate"), Index("loggedAtEpochMillis")]
)
data class HydrationEntryEntity(
    @PrimaryKey val id: String,
    val loggedAtEpochMillis: Long,
    /** ISO-8601 local date (yyyy-MM-dd). */
    val localDate: String,
    val volumeMillilitres: Int,
    /** WATER, or a drink type such as MILK. Drinks remain distinguishable. */
    val drinkType: String = "WATER",
    val notes: String? = null
)
