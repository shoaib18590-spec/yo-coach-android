package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.repository.CoachConversationRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CoachConversationPersistenceTest {
    @Test
    fun messagesPersistAndCanBeClearedWithoutAProviderConnection() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = CoachConversationRepository(database.coachMessageDao())
            val saved = repository.saveUserMessage("Help me plan my next workout.", 1_000L)
            assertEquals("USER", saved.role)
            assertEquals("Help me plan my next workout.", saved.content)
            assertEquals(1, repository.observeConversation().first().size)
            assertEquals(saved.id, repository.recentContextMessages().single().id)

            repository.clearConversation()
            assertTrue(repository.observeConversation().first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun rejectsBlankOversizedAndInvalidTimestampMessages() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = CoachConversationRepository(database.coachMessageDao())
            assertTrue(runCatching { repository.saveUserMessage("  ", 1L) }.isFailure)
            assertTrue(runCatching { repository.saveUserMessage("x".repeat(4001), 1L) }.isFailure)
            assertTrue(runCatching { repository.saveUserMessage("Question", -1L) }.isFailure)
            assertEquals(0, database.coachMessageDao().countMessages("main"))
        } finally {
            database.close()
        }
    }
}
