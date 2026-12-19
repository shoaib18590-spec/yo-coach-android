package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.entity.FoodLogEntity
import com.yocoach.android.data.local.entity.HydrationEntryEntity
import com.yocoach.android.data.local.entity.RecoveryCheckInEntity
import com.yocoach.android.data.repository.CoachLocalContextRepository
import com.yocoach.android.data.settings.ProfilePreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class CoachLocalContextRepositoryTest {
    @Test
    fun recentRecoveryReturnsOneDeterministicLatestCheckInPerDayWhenTimestampsTie() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val date = LocalDate.of(2026, 12, 16)
            val timestamp = date.atTime(20, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            listOf("earlier-id", "later-id").forEach { id ->
                database.recoveryCheckInDao().insert(
                    RecoveryCheckInEntity(
                        id = id,
                        localDate = date.toString(),
                        loggedAtEpochMillis = timestamp,
                        readiness = "READY",
                        energyLevel = 4,
                        sorenessLevel = 2,
                        painReported = false
                    )
                )
            }
            val recent = database.recoveryCheckInDao().observeRecentDaily().first()
            assertTrue("Only one check-in should represent a calendar day", recent.size == 1)
            assertTrue("Equal timestamps must resolve deterministically", recent.single().id == "later-id")
        } finally {
            database.close()
        }
    }

    @Test
    fun notReadyCheckInsContributeToRecoveryTrendEvenWithoutOtherFlags() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
            .edit().clear().commit()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val today = LocalDate.of(2026, 12, 16)
            listOf(today, today.minusDays(1)).forEachIndexed { index, date ->
                database.recoveryCheckInDao().insert(
                    RecoveryCheckInEntity(
                        id = "not-ready-$index",
                        localDate = date.toString(),
                        loggedAtEpochMillis = date.atTime(20, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                        readiness = "NOT_READY",
                        energyLevel = 3,
                        sorenessLevel = 2,
                        painReported = false,
                        painNotes = null,
                        sleepHours = 7.0
                    )
                )
            }
            val summary = CoachLocalContextRepository(database, context) { today }.build().recoverySummary
            assertTrue(summary.orEmpty().contains("2 of the last 2 logged days"))
        } finally {
            database.close()
            context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
                .edit().clear().commit()
        }
    }

    @Test
    fun dailyWaterTotalDoesNotOverflowThirtyTwoBitInteger() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val date = LocalDate.of(2026, 12, 16)
            listOf(1_500_000_000, 1_500_000_000).forEachIndexed { index, volume ->
                database.hydrationEntryDao().upsert(
                    HydrationEntryEntity(
                        id = "large-water-$index",
                        loggedAtEpochMillis = date.atTime(12, index).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                        localDate = date.toString(),
                        volumeMillilitres = volume,
                        drinkType = "WATER"
                    )
                )
            }

            assertTrue(
                database.hydrationEntryDao().observeWaterMillilitres(date.toString()).first() ==
                    3_000_000_000L
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun missingTodayDiaryRetainsWeeklyNutritionAndRoutineFeedbackIsRespected() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
            .edit().clear().commit()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val today = LocalDate.of(2026, 12, 15)
            val zone = ZoneId.systemDefault()
            listOf(27L, 20L, 13L, 6L).forEachIndexed { index, daysAgo ->
                val date = today.minusDays(daysAgo)
                val timestamp = date.atTime(18, 30).atZone(zone).toInstant().toEpochMilli()
                database.foodLogDao().upsert(
                    FoodLogEntity(
                        id = "routine-food-$index",
                        description = "Private meal description",
                        loggedAtEpochMillis = timestamp,
                        localDate = date.toString(),
                        energyKcal = 500.0,
                        proteinGrams = 30.0,
                        carbohydrateGrams = 45.0,
                        fatGrams = 15.0,
                        notes = "Private diary note",
                        photoPath = "/private/photo.jpg"
                    )
                )
            }
            database.hydrationEntryDao().upsert(
                HydrationEntryEntity(
                    id = "milk-only",
                    loggedAtEpochMillis = today.atTime(19, 0).atZone(zone).toInstant().toEpochMilli(),
                    localDate = today.toString(),
                    volumeMillilitres = 250,
                    drinkType = "MILK"
                )
            )

            database.recoveryCheckInDao().insert(
                RecoveryCheckInEntity(
                    id = "recovery-today",
                    localDate = today.toString(),
                    loggedAtEpochMillis = today.atTime(21, 0).atZone(zone).toInstant().toEpochMilli(),
                    readiness = "NOT_READY",
                    energyLevel = 2,
                    sorenessLevel = 4,
                    painReported = false,
                    painNotes = "Private recovery note",
                    sleepHours = 3.5
                )
            )
            val yesterday = today.minusDays(1)
            database.recoveryCheckInDao().insert(
                RecoveryCheckInEntity(
                    id = "recovery-yesterday",
                    localDate = yesterday.toString(),
                    loggedAtEpochMillis = yesterday.atTime(21, 0).atZone(zone).toInstant().toEpochMilli(),
                    readiness = "NOT_READY",
                    energyLevel = 2,
                    sorenessLevel = 4,
                    painReported = true,
                    painNotes = "Another private note",
                    sleepHours = 3.0
                )
            )
            val staleDate = today.minusDays(8)
            database.recoveryCheckInDao().insert(
                RecoveryCheckInEntity(
                    id = "recovery-stale",
                    localDate = staleDate.toString(),
                    loggedAtEpochMillis = staleDate.atTime(21, 0).atZone(zone).toInstant().toEpochMilli(),
                    readiness = "NOT_READY",
                    energyLevel = 1,
                    sorenessLevel = 5,
                    painReported = true,
                    painNotes = "Old private note",
                    sleepHours = 2.0
                )
            )

            val repository = CoachLocalContextRepository(database, context) { today }
            val first = repository.build()
            val nutritionSummary = first.nutritionSummary.orEmpty()
            assertTrue(
                "No food logged today must remain explicit when only historical entries exist",
                nutritionSummary.contains("No food logged today.")
            )
            assertTrue(
                "Food logged six days ago must remain in the seven-day nutrition summary",
                nutritionSummary.contains(
                    "Last 7 days across 1 logged day(s): 500.0 kcal, 30.0 g protein, 45.0 g carbohydrate, 15.0 g fat."
                )
            )
            assertNull("Milk must not be counted as water", first.hydrationSummary)
            assertTrue(first.routineSummary.orEmpty().contains("food logging"))
            assertTrue(first.routineSummary.orEmpty().contains("4 observations across 4 weeks"))
            assertTrue(first.recoverySummary.orEmpty().contains("2 of the last 2 logged days"))
            assertTrue("Legacy sleep values must not be shared with Coach", !first.recoverySummary.orEmpty().contains("Sleep"))
            assertTrue(first.recoverySummary.orEmpty().contains("Latest check-in: 2026-12-15"))
            assertTrue(!first.recoverySummary.orEmpty().contains("2026-12-07"))
            assertTrue(!first.toString().contains("Private recovery note"))
            assertTrue(!first.toString().contains("Another private note"))
            assertTrue(!first.toString().contains("Old private note"))
            assertTrue(!first.toString().contains("Private diary note"))
            assertTrue(!first.toString().contains("/private/photo.jpg"))
            assertTrue(!first.toString().contains("Private meal description"))

            ProfilePreferences.save(
                context,
                mapOf("routine_feedback_FOOD_LOG:WEDNESDAY:18" to "DISMISSED"),
                emptyMap()
            )
            val dismissed = repository.build()
            assertNull("Dismissed routine patterns must not be sent to the coach", dismissed.routineSummary)

            database.hydrationEntryDao().upsert(
                HydrationEntryEntity(
                    id = "water-today",
                    loggedAtEpochMillis = today.atTime(20, 0).atZone(zone).toInstant().toEpochMilli(),
                    localDate = today.toString(),
                    volumeMillilitres = 300,
                    drinkType = "WATER"
                )
            )
            val withWater = repository.build()
            assertTrue(withWater.hydrationSummary.orEmpty().contains("300 ml"))
        } finally {
            database.close()
            context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
                .edit().clear().commit()
        }
    }
}
