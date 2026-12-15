package com.yocoach.android.data.local

import android.content.Context
import android.graphics.Bitmap
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.entity.FoodLogEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

/** Verifies a food-photo path survives closing and reopening the Room database. */
@RunWith(AndroidJUnit4::class)
class FoodPhotoPersistenceTest {
    @Test
    fun foodPhotoReferenceSurvivesDatabaseCloseAndReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "food-photo-test-${UUID.randomUUID()}.db"
        val bitmap = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888)
        val photoPath = try {
            FoodPhotoStorage.save(context, bitmap)
        } finally {
            bitmap.recycle()
        }

        val firstDatabase = Room.databaseBuilder(context, YoCoachDatabase::class.java, databaseName).build()
        try {
            firstDatabase.foodLogDao().upsert(
                FoodLogEntity(
                    id = "photo-entry",
                    description = "Test meal",
                    loggedAtEpochMillis = 1_000L,
                    localDate = "2026-12-15",
                    energyKcal = 400.0,
                    proteinGrams = 30.0,
                    carbohydrateGrams = 40.0,
                    fatGrams = 12.0,
                    photoPath = photoPath,
                    source = "PHOTO_REVIEWED_MANUAL"
                )
            )
        } finally {
            firstDatabase.close()
        }

        val reopenedDatabase = Room.databaseBuilder(context, YoCoachDatabase::class.java, databaseName).build()
        try {
            val entry = reopenedDatabase.foodLogDao().observeAll().first().single()
            assertEquals(photoPath, entry.photoPath)
            assertEquals(1, reopenedDatabase.foodLogDao().countByPhotoPath(photoPath))
            assertTrue(File(entry.photoPath!!).isFile)

            // Two diary entries may intentionally share a previously selected photograph.
            reopenedDatabase.foodLogDao().upsert(entry.copy(id = "photo-entry-2"))
            reopenedDatabase.foodLogDao().delete(entry.id)
            assertEquals(1, reopenedDatabase.foodLogDao().countByPhotoPath(photoPath))
            assertTrue("Deleting one reference must not delete a shared photo", File(photoPath).isFile)

            reopenedDatabase.foodLogDao().delete("photo-entry-2")
            assertEquals(0, reopenedDatabase.foodLogDao().countByPhotoPath(photoPath))
            assertTrue(FoodPhotoStorage.delete(context, photoPath))
        } finally {
            reopenedDatabase.close()
            context.deleteDatabase(databaseName)
            FoodPhotoStorage.delete(context, photoPath)
        }
    }
}
