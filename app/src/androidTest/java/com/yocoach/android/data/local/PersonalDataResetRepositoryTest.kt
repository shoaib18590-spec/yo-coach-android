package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.ai.GeminiApiKeyStore
import com.yocoach.android.data.ai.LocalCoachAiUsageLimiter
import com.yocoach.android.data.settings.CoachSharingPreferences
import com.yocoach.android.data.notifications.CoachReminderScheduler
import com.yocoach.android.data.settings.CoachProviderPreferences
import com.yocoach.android.domain.coach.CoachContextCategory
import com.yocoach.android.data.local.entity.FoodLogEntity
import com.yocoach.android.data.local.entity.HydrationEntryEntity
import com.yocoach.android.data.local.entity.BodyWeightEntryEntity
import com.yocoach.android.data.local.entity.BodyMeasurementEntity
import com.yocoach.android.data.local.entity.RecoveryCheckInEntity
import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import com.yocoach.android.data.local.entity.CoachMessageEntity
import com.yocoach.android.data.repository.DashboardRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.LocalDate
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PersonalDataResetRepositoryTest {
    @Test
    fun fullResetClearsPersonalRecordsCredentialsPreferencesAndPrivatePhotos() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val profile = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val sharing = context.getSharedPreferences("yo_coach_ai_sharing", Context.MODE_PRIVATE)
        val providers = context.getSharedPreferences(CoachProviderPreferences.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val usage = context.getSharedPreferences(LocalCoachAiUsageLimiter.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val originalProfile = profile.all
        val originalSharing = sharing.all
        val originalProviders = providers.all
        val originalUsage = usage.all
        val originalGeminiKey = GeminiApiKeyStore.read(context)
        val photoDirectory = File(context.filesDir, "food_photos")
        val photo = File(photoDirectory, "reset-test-${UUID.randomUUID()}.jpg")
        val preservedPhotos = File(context.cacheDir, "reset-test-preserved-${UUID.randomUUID()}")
        val existingPhotos = photoDirectory.listFiles()?.filter { it.isFile }.orEmpty()
        if (existingPhotos.isNotEmpty()) {
            check(preservedPhotos.mkdirs())
            existingPhotos.forEach { it.copyTo(File(preservedPhotos, it.name), overwrite = true) }
        }
        try {
            profile.edit().putString("age", "25").putString("height", "180").commit()
            CoachSharingPreferences.setEnabled(context, CoachContextCategory.TRAINING, true)
            CoachProviderPreferences.setEnabled(context, CoachProviderPreferences.GEMINI, true)
            usage.edit().putString("day", "2026-12-17").putInt("count", 3).putLong("last_request_at", 100L).commit()
            GeminiApiKeyStore.save(context, "test-gemini-api-key-for-reset-test")
            check(photoDirectory.exists() || photoDirectory.mkdirs())
            photo.writeBytes(byteArrayOf(1, 2, 3))

            val today = LocalDate.now().toString()
            database.foodLogDao().upsert(
                FoodLogEntity(
                    id = "reset-food",
                    description = "Private meal",
                    loggedAtEpochMillis = 1_000L,
                    localDate = today,
                    energyKcal = 500.0,
                    proteinGrams = 30.0,
                    carbohydrateGrams = 45.0,
                    fatGrams = 15.0
                )
            )
            database.hydrationEntryDao().upsert(
                HydrationEntryEntity(
                    id = "reset-water",
                    loggedAtEpochMillis = 2_000L,
                    localDate = today,
                    volumeMillilitres = 500,
                    drinkType = "WATER"
                )
            )
            database.workoutSessionDao().insert(
                WorkoutSessionEntity("reset-workout", null, null, "Private workout", 3_000L, 4_000L, today, "COMPLETED")
            )
            database.progressDao().insertWeight(
                BodyWeightEntryEntity("reset-weight", 80.0, 5_000L, today)
            )
            database.progressDao().insertMeasurement(
                BodyMeasurementEntity("reset-waist", "WAIST", 90.0, 6_000L, today)
            )
            database.recoveryCheckInDao().insert(
                RecoveryCheckInEntity("reset-recovery", today, 7_000L, "READY", 4, 2, false)
            )
            database.coachMessageDao().insert(
                CoachMessageEntity("reset-message", "default", "USER", "Private coach note", 8_000L)
            )

            val result = PersonalDataResetRepository.deleteAll(context, database)

            assertTrue("Reset should report complete cleanup: ${result.cleanupFailures}", result.complete)
            assertTrue(database.foodLogDao().observeAll().first().isEmpty())
            assertTrue(database.hydrationEntryDao().observeAll().first().isEmpty())
            assertTrue(database.workoutSessionDao().observeAll().first().isEmpty())
            assertTrue(database.progressDao().observeWeights().first().isEmpty())
            assertTrue(database.progressDao().observeMeasurements().first().isEmpty())
            assertTrue(database.recoveryCheckInDao().observeRecentDaily().first().isEmpty())
            assertTrue(database.coachMessageDao().observeConversation("default").first().isEmpty())
            assertTrue(profile.all.isEmpty())
            assertTrue(sharing.all.isEmpty())
            assertTrue(CoachProviderPreferences.enabledProviders(context).isEmpty())
            assertTrue(usage.all.isEmpty())
            assertFalse(GeminiApiKeyStore.hasKey(context))
            assertFalse(photo.exists())
            assertTrue(DashboardRepository(database).observe(today, includePersonalMetrics = false).first().foodEntries.isEmpty())
        } finally {
            database.close()
            profile.edit().clear().apply()
            originalProfile.forEach { (key, value) ->
                when (value) {
                    is String -> profile.edit().putString(key, value).apply()
                    is Boolean -> profile.edit().putBoolean(key, value).apply()
                    is Int -> profile.edit().putInt(key, value).apply()
                    is Long -> profile.edit().putLong(key, value).apply()
                    is Float -> profile.edit().putFloat(key, value).apply()
                }
            }
            sharing.edit().clear().apply()
            originalSharing.forEach { (key, value) ->
                if (value is Boolean) sharing.edit().putBoolean(key, value).apply()
            }
            providers.edit().clear().apply()
            originalProviders.forEach { (key, value) ->
                if (value is Set<*>) providers.edit().putStringSet(key, value.filterIsInstance<String>().toSet()).apply()
            }
            usage.edit().clear().apply()
            originalUsage.forEach { (key, value) ->
                when (value) {
                    is String -> usage.edit().putString(key, value).apply()
                    is Boolean -> usage.edit().putBoolean(key, value).apply()
                    is Int -> usage.edit().putInt(key, value).apply()
                    is Long -> usage.edit().putLong(key, value).apply()
                    is Float -> usage.edit().putFloat(key, value).apply()
                }
            }
            originalGeminiKey?.let { GeminiApiKeyStore.save(context, it) }
            // The reset repository deliberately deletes every private food photo. Preserve
            // pre-existing app photos around this test so instrumentation never destroys
            // unrelated user/test fixtures.
            photoDirectory.mkdirs()
            preservedPhotos.listFiles()?.forEach { it.copyTo(File(photoDirectory, it.name), overwrite = true) }
            preservedPhotos.deleteRecursively()
            photo.delete()
            if (photoDirectory.listFiles()?.isEmpty() == true) photoDirectory.delete()
            CoachReminderScheduler.scheduleAll(context)
        }
    }
}
