package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.entity.BodyMeasurementEntity
import com.yocoach.android.data.local.entity.BodyWeightEntryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Source-level regression coverage for editing and deleting saved progress records. */
@RunWith(AndroidJUnit4::class)
class ProgressRecordsPersistenceTest {
    @Test
    fun weightAndMeasurementRecordsCanBeEditedAndDeletedWithoutChangingTheirIdentity() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.progressDao()
            val originalWeight = BodyWeightEntryEntity(
                id = "weight-1",
                weightKilograms = 82.5,
                loggedAtEpochMillis = 1_000L,
                localDate = "2026-12-01",
                note = "Morning"
            )
            val originalMeasurement = BodyMeasurementEntity(
                id = "measurement-1",
                measurementType = "WAIST",
                valueCentimetres = 86.0,
                loggedAtEpochMillis = 2_000L,
                localDate = "2026-12-02",
                note = null
            )
            dao.insertWeight(originalWeight)
            dao.insertMeasurement(originalMeasurement)

            dao.updateWeight(originalWeight.copy(weightKilograms = 81.8, note = "Updated"))
            dao.updateMeasurement(originalMeasurement.copy(valueCentimetres = 85.5, note = "Relaxed"))

            val editedWeight = dao.observeWeights().first().single()
            val editedMeasurement = dao.observeMeasurements().first().single()
            assertEquals("weight-1", editedWeight.id)
            assertEquals(81.8, editedWeight.weightKilograms, 0.001)
            assertEquals("2026-12-01", editedWeight.localDate)
            assertEquals(1_000L, editedWeight.loggedAtEpochMillis)
            assertEquals("Updated", editedWeight.note)

            assertEquals("measurement-1", editedMeasurement.id)
            assertEquals(85.5, editedMeasurement.valueCentimetres, 0.001)
            assertEquals("2026-12-02", editedMeasurement.localDate)
            assertEquals(2_000L, editedMeasurement.loggedAtEpochMillis)
            assertEquals("Relaxed", editedMeasurement.note)

            dao.deleteWeight("weight-1")
            dao.deleteMeasurement("measurement-1")
            assertTrue(dao.observeWeights().first().isEmpty())
            assertTrue(dao.observeMeasurements().first().isEmpty())
        } finally {
            database.close()
        }
    }
}
