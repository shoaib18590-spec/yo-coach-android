package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.entity.ExerciseMediaAssetEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExerciseMediaCatalogPersistenceTest {
    @Test
    fun reviewedMediaAndLinksSeedIdempotently() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            ExerciseCatalogSeeder.seedCatalog(database.exerciseCatalogDao())
            val mediaDao = database.exerciseMediaAssetDao()
            ExerciseMediaCatalogSeeder.seed(mediaDao)
            val firstCount = mediaDao.observeApproved().let { flow -> flow.first().size }
            assertTrue("The reviewed media catalogue should contain approved assets", firstCount > 0)
            ExerciseMediaCatalogSeeder.seed(mediaDao)
            assertEquals(firstCount, mediaDao.observeApproved().first().size)
            assertNotNull(database.exerciseCatalogDao().getPublishedById("chest_machine_press")?.demonstrationMediaAssetId)
        } finally {
            database.close()
        }
    }

    @Test
    fun missingExerciseRollsBackMediaAndLinksAsOneTransaction() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val mediaDao = database.exerciseMediaAssetDao()
            val asset = ExerciseMediaAssetEntity(
                assetId = "media_transaction_probe",
                startAssetPath = "exercise_media/probe_start.webp",
                endAssetPath = null,
                mimeType = "image/webp",
                sourceName = "Test",
                sourceUrl = null,
                attributionText = "Test asset",
                licenseName = "Test",
                licenseUrl = null,
                reviewedAtEpochMillis = 1L,
                isApproved = true,
                isActive = true
            )
            try {
                mediaDao.saveAllAndLink(listOf(asset), mapOf("missing_exercise" to asset.assetId))
                fail("A missing exercise must abort media publication.")
            } catch (_: IllegalStateException) {
                // Expected: the @Transaction wrapper must roll back the inserted asset.
            }
            assertNull(mediaDao.getById(asset.assetId))
            assertEquals(0, mediaDao.observeApproved().first().size)
        } finally {
            database.close()
        }
    }
}
