package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.entity.FoodLogEntity
import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import com.yocoach.android.data.repository.DashboardRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DashboardRepositoryIntegrationTest {
    @Test
    fun dashboardReadModelReflectsPersistedFoodAndWorkoutRecords() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val today = LocalDate.now().toString()
            database.foodLogDao().upsert(
                FoodLogEntity(
                    id = "dashboard-food",
                    description = "Chicken karahi",
                    loggedAtEpochMillis = 10_000L,
                    localDate = today,
                    energyKcal = 540.0,
                    proteinGrams = 42.0,
                    carbohydrateGrams = 36.0,
                    fatGrams = 24.0
                )
            )
            database.workoutSessionDao().insert(
                WorkoutSessionEntity(
                    id = "dashboard-workout",
                    programmeId = null,
                    programmeName = null,
                    sessionName = "Upper body",
                    startedAtEpochMillis = 20_000L,
                    completedAtEpochMillis = 23_000L,
                    localDate = today,
                    status = "COMPLETED"
                )
            )

            val summary = DashboardRepository(database).observe(today).first()

            assertEquals("Chicken karahi", summary.foodEntries.single().description)
            assertEquals(540.0, summary.foodEntries.single().energyKcal, 0.001)
            assertEquals("dashboard-workout", summary.workoutSessions.single().id)
            assertEquals("COMPLETED", summary.workoutSessions.single().status)
        } finally {
            database.close()
        }
    }
}
