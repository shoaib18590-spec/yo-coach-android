package com.yocoach.android.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Exercises the complete 1 -> 7 migration chain against a real SQLite database.
 * This runs on the CI emulator and does not require installing the app on a user's phone.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    @Test
    fun migrationChainPreservesExistingFoodAndAddsExpectedTrainingAndPhotoFields() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val callback = object : SupportSQLiteOpenHelper.Callback(1) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                // Minimal version-1 tables and indexes that existed before later features.
                db.execSQL(
                    """
                    CREATE TABLE food_logs (
                        id TEXT NOT NULL PRIMARY KEY,
                        description TEXT NOT NULL,
                        loggedAtEpochMillis INTEGER NOT NULL,
                        localDate TEXT NOT NULL,
                        energyKcal REAL NOT NULL,
                        proteinGrams REAL NOT NULL,
                        carbohydrateGrams REAL NOT NULL,
                        fatGrams REAL NOT NULL,
                        mealCategory TEXT,
                        portionDescription TEXT,
                        notes TEXT,
                        source TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX index_food_logs_localDate ON food_logs(localDate)")
                db.execSQL("CREATE INDEX index_food_logs_loggedAtEpochMillis ON food_logs(loggedAtEpochMillis)")
                db.execSQL("CREATE TABLE workout_sessions (id TEXT NOT NULL PRIMARY KEY)")
                db.execSQL(
                    """
                    INSERT INTO food_logs (
                        id, description, loggedAtEpochMillis, localDate,
                        energyKcal, proteinGrams, carbohydrateGrams, fatGrams, source
                    ) VALUES (
                        'food-1', 'Chicken wrap', 1000, '2026-12-01',
                        450.0, 32.0, 40.0, 15.0, 'MANUAL'
                    )
                    """.trimIndent()
                )
                db.execSQL("INSERT INTO workout_sessions (id) VALUES ('workout-1')")
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(callback)
                .build()
        )

        try {
            val db = helper.writableDatabase
            MIGRATION_1_2.migrate(db)
            MIGRATION_2_3.migrate(db)
            MIGRATION_3_4.migrate(db)
            MIGRATION_4_5.migrate(db)
            MIGRATION_5_6.migrate(db)
            MIGRATION_6_7.migrate(db)

            db.query("SELECT description, energyKcal FROM food_logs WHERE id = 'food-1'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Chicken wrap", cursor.getString(0))
                assertEquals(450.0, cursor.getDouble(1), 0.001)
            }

            assertTrue(hasColumn(db, "food_logs", "photoPath"))
            assertTrue(hasColumn(db, "programme_exercises", "targetWeightKilograms"))
            assertTrue(hasColumn(db, "workout_session_exercises", "programmeExerciseId"))
            assertTrue(hasColumn(db, "workout_session_exercises", "targetWeightKilograms"))
            assertFalse(hasColumn(db, "food_logs", "nonexistentColumn"))

            db.query("SELECT id FROM workout_sessions WHERE id = 'workout-1'").use { cursor ->
                assertTrue("Existing workout session must survive migrations", cursor.moveToFirst())
            }
            db.query("SELECT COUNT(*) FROM recovery_check_ins").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(0, cursor.getInt(0))
            }
        } finally {
            helper.close()
        }
    }

    private fun hasColumn(db: SupportSQLiteDatabase, table: String, column: String): Boolean {
        db.query("PRAGMA table_info(${table})").use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIndex) == column) return true
            }
        }
        return false
    }
}
