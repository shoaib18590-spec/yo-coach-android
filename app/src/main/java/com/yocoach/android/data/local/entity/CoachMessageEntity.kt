package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** A locally stored conversation message. No message is uploaded by this entity. */
@Entity(
    tableName = "coach_messages",
    indices = [Index(value = ["conversationId", "createdAtEpochMillis"])]
)
data class CoachMessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    /** USER or ASSISTANT. */
    val role: String,
    val content: String,
    val createdAtEpochMillis: Long
)
