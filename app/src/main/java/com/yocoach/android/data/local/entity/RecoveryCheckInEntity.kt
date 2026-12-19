package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey

/** A user-reported daily recovery snapshot, kept locally on this device. */
@Entity(
    tableName = "recovery_check_ins",
    indices = [Index("localDate"), Index("loggedAtEpochMillis")]
)
data class RecoveryCheckInEntity(
    @PrimaryKey val id: String,
    val localDate: String,
    val loggedAtEpochMillis: Long,
    /** READY, NOT_READY or UNKNOWN. */
    val readiness: String,
    /** 1 (very low) to 5 (excellent); optional. */
    val energyLevel: Int?,
    /** 1 (none) to 5 (very sore); optional. */
    val sorenessLevel: Int?,
    val painReported: Boolean,
    val painNotes: String? = null,
    /** User-reported stress level, 1 (low) to 5 (very high); optional. */
    @ColumnInfo(defaultValue = "NULL") val stressLevel: Int? = null,
    /** Legacy column retained for schema compatibility; no new sleep data is collected. */
    val sleepHours: Double? = null
)
