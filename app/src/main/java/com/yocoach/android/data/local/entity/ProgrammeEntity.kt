package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** A user-owned or AI-generated training programme. Multiple programmes may be active. */
@Entity(tableName = "programmes", indices = [Index("isActive"), Index("createdAtEpochMillis"), Index("completedAtEpochMillis")])
data class ProgrammeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String? = null,
    /** USER_CREATED or AI_GENERATED */
    val origin: String,
    /** GYM, HOME, or OTHER */
    val trainingLocation: String,
    val goal: String,
    val isActive: Boolean = true,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    /** Null while available/active; populated when the user explicitly completes this programme. */
    val completedAtEpochMillis: Long? = null
)