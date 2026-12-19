package com.yocoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "habits", indices = [Index("isArchived"), Index("createdAtEpochMillis")])
data class HabitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAtEpochMillis: Long,
    val isArchived: Boolean = false
)

@Entity(
    tableName = "habit_completions",
    foreignKeys = [ForeignKey(
        entity = HabitEntity::class,
        parentColumns = ["id"],
        childColumns = ["habitId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["habitId", "localDate"], unique = true), Index("localDate")]
)
data class HabitCompletionEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val localDate: String,
    val completedAtEpochMillis: Long
)
