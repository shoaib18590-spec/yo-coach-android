package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** A dated measurement in centimetres. measurementType uses stable values such as WAIST or CHEST. */
@Entity(tableName = "body_measurements", indices = [Index("measurementType"), Index("localDate"), Index("loggedAtEpochMillis")])
data class BodyMeasurementEntity(
    @PrimaryKey val id: String,
    val measurementType: String,
    val valueCentimetres: Double,
    val loggedAtEpochMillis: Long,
    /** ISO-8601 local date (yyyy-MM-dd). */
    val localDate: String,
    val note: String? = null
)
