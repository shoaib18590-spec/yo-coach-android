package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yocoach.android.data.local.entity.CoachMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CoachMessageDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(message: CoachMessageEntity)

    @Query("SELECT * FROM coach_messages WHERE conversationId = :conversationId ORDER BY createdAtEpochMillis ASC, id ASC")
    fun observeConversation(conversationId: String): Flow<List<CoachMessageEntity>>

    @Query("SELECT * FROM coach_messages WHERE conversationId = :conversationId ORDER BY createdAtEpochMillis DESC, id DESC LIMIT :limit")
    suspend fun recentMessages(conversationId: String, limit: Int): List<CoachMessageEntity>

    @Query("DELETE FROM coach_messages WHERE conversationId = :conversationId")
    suspend fun clearConversation(conversationId: String)

    @Query("SELECT COUNT(*) FROM coach_messages WHERE conversationId = :conversationId")
    suspend fun countMessages(conversationId: String): Int
}
