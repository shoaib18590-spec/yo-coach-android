package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.entity.BodyWeightEntryEntity
import com.yocoach.android.data.local.entity.FoodLogEntity
import com.yocoach.android.data.local.entity.ProgressPhotoEntity
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.data.settings.AiCredentialStore
import com.yocoach.android.data.settings.CoachSharingPreferences
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.data.notifications.CoachReminderScheduler
import com.yocoach.android.domain.coach.CoachContextCategory
import com.yocoach.android.domain.coach.AiProviderId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PersonalDataResetRepositoryTest {
    @Test
    fun resetDeletesPersonalRecordsAndPrivatePhotosButReportsCleanupStatus() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        val profile = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val sharing = context.getSharedPreferences("yo_coach_ai_sharing", Context.MODE_PRIVATE)
        val connections = context.getSharedPreferences("yo_coach_ai_connections", Context.MODE_PRIVATE)
        val healthSync = context.getSharedPreferences("yo_coach_health_sync", Context.MODE_PRIVATE)
        val credentialStore = AiCredentialStore(context)
        val originalProfile = profile.all
        val originalSharing = sharing.all
        val originalConnections = connections.all
        val originalHealthSync = healthSync.all
        val originalCredentials = AiProviderId.entries.mapNotNull { provider ->
            credentialStore.read(provider.id)?.let { provider.id to it }
        }.toMap()

        val foodDirectory = File(context.filesDir, "food_photos")
        val progressDirectory = File(context.filesDir, "progress_photos")
        val foodPreserved = File(context.cacheDir, "reset-test-food-${UUID.randomUUID()}")
        val progressPreserved = File(context.cacheDir, "reset-test-progress-${UUID.randomUUID()}")
        val originalFoodFiles = foodDirectory.listFiles()?.filter { it.isFile }.orEmpty()
        val originalProgressFiles = progressDirectory.listFiles()?.filter { it.isFile }.orEmpty()
        val foodPhoto = File(foodDirectory, "reset-test-${UUID.randomUUID()}.jpg")
        val progressPhoto = File(progressDirectory, "reset-test-${UUID.randomUUID()}.jpg")

        try {
            if (originalFoodFiles.isNotEmpty()) {
                check(foodPreserved.mkdirs())
                originalFoodFiles.forEach { it.copyTo(File(foodPreserved, it.name), overwrite = true) }
            }
            if (originalProgressFiles.isNotEmpty()) {
                check(progressPreserved.mkdirs())
                originalProgressFiles.forEach { it.copyTo(File(progressPreserved, it.name), overwrite = true) }
            }

            ProfilePreferences.save(context, mapOf("age" to "25", "height" to "180"), emptyMap())
            CoachSharingPreferences.setEnabled(context, CoachContextCategory.TRAINING, true)
            AiConnectionPreferences.saveSetup(context, automaticFallback = true, selectedIds = setOf("gemini"))
            credentialStore.save("gemini", "test-gemini-api-key-for-reset-test")
            healthSync.edit().putLong("last_steps_sync_epoch_ms", 123L).commit()

            check(foodDirectory.exists() || foodDirectory.mkdirs())
            check(progressDirectory.exists() || progressDirectory.mkdirs())
            foodPhoto.writeBytes(byteArrayOf(1, 2, 3))
            progressPhoto.writeBytes(byteArrayOf(4, 5, 6))

            val today = java.time.LocalDate.now().toString()
            database.foodLogDao().upsert(
                FoodLogEntity(
                    id = "reset-food",
                    description = "Private meal",
                    loggedAtEpochMillis = 1_000L,
                    localDate = today,
                    energyKcal = 500.0,
                    proteinGrams = 30.0,
                    carbohydrateGrams = 45.0,
                    fatGrams = 15.0,
                    photoPath = foodPhoto.absolutePath
                )
            )
            database.progressDao().insertWeight(
                BodyWeightEntryEntity("reset-weight", 80.0, 5_000L, today)
            )
            database.progressPhotoDao().insert(
                ProgressPhotoEntity(
                    id = "reset-progress-photo",
                    localDate = today,
                    takenAtEpochMillis = 6_000L,
                    photoPath = progressPhoto.absolutePath
                )
            )

            val result = PersonalDataResetRepository.deleteAll(context, database)

            assertTrue("Reset should complete: ${result.cleanupFailures}", result.complete)
            assertTrue(database.foodLogDao().observeAll().first().isEmpty())
            assertTrue(database.progressDao().observeWeights().first().isEmpty())
            assertTrue(database.progressPhotoDao().observeAll().first().isEmpty())
            assertTrue(profile.all.isEmpty())
            assertTrue(sharing.all.isEmpty())
            assertTrue(connections.all.isEmpty())
            assertTrue(healthSync.all.isEmpty())
            assertFalse(credentialStore.hasCredential("gemini"))
            assertFalse(foodPhoto.exists())
            assertFalse(progressPhoto.exists())
        } finally {
            database.close()
            restorePreferences(profile, originalProfile)
            restorePreferences(sharing, originalSharing)
            restorePreferences(connections, originalConnections)
            restorePreferences(healthSync, originalHealthSync)
            originalCredentials.forEach { (providerId, key) -> credentialStore.save(providerId, key) }
            if (foodPreserved.listFiles()?.isNotEmpty() == true) foodDirectory.mkdirs()
            if (progressPreserved.listFiles()?.isNotEmpty() == true) progressDirectory.mkdirs()
            foodPreserved.listFiles()?.forEach { it.copyTo(File(foodDirectory, it.name), overwrite = true) }
            progressPreserved.listFiles()?.forEach { it.copyTo(File(progressDirectory, it.name), overwrite = true) }
            foodPreserved.deleteRecursively()
            progressPreserved.deleteRecursively()
            foodPhoto.delete()
            progressPhoto.delete()
            if (foodDirectory.listFiles()?.isEmpty() == true) foodDirectory.delete()
            if (progressDirectory.listFiles()?.isEmpty() == true) progressDirectory.delete()
            CoachReminderScheduler.scheduleAll(context)
        }
    }

    private fun restorePreferences(
        preferences: android.content.SharedPreferences,
        original: Map<String, *>
    ) {
        val editor = preferences.edit().clear()
        original.forEach { (key, value) ->
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        check(editor.commit())
    }
}
