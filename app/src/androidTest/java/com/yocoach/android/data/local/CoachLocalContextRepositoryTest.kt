package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.entity.FoodLogEntity
import com.yocoach.android.data.local.entity.HydrationEntryEntity
import com.yocoach.android.data.repository.CoachLocalContextRepository
import com.yocoach.android.data.settings.ProfilePreferences
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class CoachLocalContextRepositoryTest {
    @Test
    fun emptyDiaryIsNotReportedAsZeroAndRoutineFeedbackIsRespected() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
            .edit().clear().commit()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val today = LocalDate.of(2026, 12, 15)
            val zone = ZoneId.systemDefault()
            listOf(28L, 21L, 14L, 7L).forEachIndexed { index, daysAgo ->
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

            val repository = CoachLocalContextRepository(database, context) { today }
            val first = repository.build()
            assertNull("No food logged today must be represented as missing data", first.nutritionSummary)
            assertNull("Milk must not be counted as water", first.hydrationSummary)
            assertTrue(first.routineSummary.orEmpty().contains("food logging"))
            assertTrue(first.routineSummary.orEmpty().contains("4 observations across 4 weeks"))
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
