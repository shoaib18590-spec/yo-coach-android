package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.repository.RecoveryCheckInRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecoveryCheckInPersistenceTest {
    @Test
    fun checkInPersistsEnergySorenessStressAndPainLocally() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = RecoveryCheckInRepository(database.recoveryCheckInDao())
            repository.save(
                localDate = "2026-12-15",
                loggedAtEpochMillis = 1_000L,
                readiness = "READY",
                energyLevel = 4,
                sorenessLevel = 2,
                painReported = true,
                painNotes = "Mild shoulder tightness",
                stressLevel = 3
            )
            val saved = requireNotNull(database.recoveryCheckInDao().forDate("2026-12-15"))
            assertEquals("READY", saved.readiness)
            assertEquals(4, saved.energyLevel)
            assertEquals(2, saved.sorenessLevel)
            assertEquals(3, saved.stressLevel)
            assertTrue(saved.painReported)
            assertEquals("Mild shoulder tightness", saved.painNotes)
            assertEquals(null, saved.sleepHours)
            assertEquals(saved.id, repository.observeLatest().first()?.id)
        } finally {
            database.close()
        }
    }

    @Test
    fun recentHistoryKeepsOnlyTheLatestCheckInPerDate() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = RecoveryCheckInRepository(database.recoveryCheckInDao())
            repository.save("2026-12-14", 1_000L, "READY", 4, 2, false, null)
            repository.save("2026-12-14", 2_000L, "NOT_READY", 2, 4, false, null)
            repository.save("2026-12-15", 3_000L, "READY", 5, 1, false, null)
            val history = repository.observeRecentDaily().first()
            assertEquals(2, history.size)
            assertEquals("2026-12-15", history[0].localDate)
            assertEquals("2026-12-14", history[1].localDate)
            assertEquals("NOT_READY", history[1].readiness)
            assertEquals(2, history[1].energyLevel)
        } finally {
            database.close()
        }
    }

    @Test
    fun optionalRecoveryFieldsMayRemainBlankAndInvalidValuesAreRejected() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = RecoveryCheckInRepository(database.recoveryCheckInDao())
            repository.save("2026-12-15", 1_000L, "UNKNOWN", null, null, false, null)
            val saved = requireNotNull(database.recoveryCheckInDao().forDate("2026-12-15"))
            assertEquals(null, saved.energyLevel)
            assertEquals(null, saved.sorenessLevel)
            assertEquals(null, saved.stressLevel)
            assertFalse(saved.painReported)
            assertEquals(null, saved.sleepHours)

            val invalidEnergy = runCatching {
                repository.save("2026-12-16", 2_000L, "READY", 6, null, false, null)
            }
            assertTrue(invalidEnergy.isFailure)
            val invalidSoreness = runCatching {
                repository.save("2026-12-16", 2_000L, "READY", null, 0, false, null)
            }
            assertTrue(invalidSoreness.isFailure)
            val invalidStress = runCatching {
                repository.save("2026-12-16", 2_000L, "READY", null, null, false, null, 6)
            }
            assertTrue(invalidStress.isFailure)
            val impossibleDate = runCatching {
                repository.save("2026-02-30", 2_000L, "READY", null, null, false, null)
            }
            assertTrue(impossibleDate.isFailure)
            val oversizedNotes = runCatching {
                repository.save("2026-12-16", 2_000L, "READY", null, null, true, "x".repeat(501))
            }
            assertTrue(oversizedNotes.isFailure)
            assertEquals(null, database.recoveryCheckInDao().forDate("2026-12-16"))
        } finally {
            database.close()
        }
    }
}
