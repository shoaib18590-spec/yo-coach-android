package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Optional body-progress photo stored only in the app's private files directory. */
@Entity(
    tableName = "progress_photos",
    indices = [Index("localDate"), Index("takenAtEpochMillis")]
)
data class ProgressPhotoEntity(
    @PrimaryKey val id: String,
    val localDate: String,
    val takenAtEpochMillis: Long,
    val photoPath: String,
    val note: String? = null
)
