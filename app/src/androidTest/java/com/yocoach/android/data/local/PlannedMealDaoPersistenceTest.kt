package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.entity.PlannedMealEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlannedMealDaoPersistenceTest {
    @Test
    fun legacyBulkImportIgnoresDuplicateIdsAndKeepsExistingMeal() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.plannedMealDao()
            dao.insert(PlannedMealEntity("existing", "2026-12-19", "Dinner", "Chicken karahi", 100L))
            dao.insertAllIgnore(
                listOf(
                    PlannedMealEntity("existing", "2026-12-19", "Dinner", "Overwritten legacy value", 200L),
                    PlannedMealEntity("new", "2026-12-20", "Lunch", "Beef keema", 300L)
                )
            )

            val meals = dao.observeAll().first().associateBy { it.id }
            assertEquals(2, meals.size)
            assertEquals("Chicken karahi", meals.getValue("existing").name)
            assertEquals("Beef keema", meals.getValue("new").name)
        } finally {
            database.close()
        }
    }
}
