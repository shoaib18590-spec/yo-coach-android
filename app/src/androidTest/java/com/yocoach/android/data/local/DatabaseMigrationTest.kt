package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

/**
 * Seeds a genuine version-1 database, then opens it through Room with the production
 * migration chain. Room's normal schema validation runs as part of opening the database.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {
    @Test
    fun roomOpensMigratedVersionOneDatabaseAndPreservesExistingRecords() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "migration-test-${UUID.randomUUID()}.db"
        context.deleteDatabase(databaseName)

        val seedCallback = object : SupportSQLiteOpenHelper.Callback(1) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL("""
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
                """.trimIndent())
                db.execSQL("CREATE INDEX index_food_logs_localDate ON food_logs(localDate)")
                db.execSQL("CREATE INDEX index_food_logs_loggedAtEpochMillis ON food_logs(loggedAtEpochMillis)")

                db.execSQL("""
                    CREATE TABLE workout_sessions (
                        id TEXT NOT NULL PRIMARY KEY,
                        programmeId TEXT,
                        programmeName TEXT,
                        sessionName TEXT NOT NULL,
                        startedAtEpochMillis INTEGER NOT NULL,
                        completedAtEpochMillis INTEGER,
                        localDate TEXT NOT NULL,
                        status TEXT NOT NULL,
                        notes TEXT
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX index_workout_sessions_localDate ON workout_sessions(localDate)")
                db.execSQL("CREATE INDEX index_workout_sessions_programmeId ON workout_sessions(programmeId)")
                db.execSQL("CREATE INDEX index_workout_sessions_startedAtEpochMillis ON workout_sessions(startedAtEpochMillis)")

                db.execSQL("""
                    CREATE TABLE hydration_entries (
                        id TEXT NOT NULL PRIMARY KEY,
                        loggedAtEpochMillis INTEGER NOT NULL,
                        localDate TEXT NOT NULL,
                        volumeMillilitres INTEGER NOT NULL,
                        drinkType TEXT NOT NULL,
                        notes TEXT
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX index_hydration_entries_localDate ON hydration_entries(localDate)")
                db.execSQL("CREATE INDEX index_hydration_entries_loggedAtEpochMillis ON hydration_entries(loggedAtEpochMillis)")

                db.execSQL("""
                    INSERT INTO food_logs (
                        id, description, loggedAtEpochMillis, localDate,
                        energyKcal, proteinGrams, carbohydrateGrams, fatGrams, source
                    ) VALUES (
                        'food-1', 'Chicken wrap', 1000, '2026-12-01',
                        450.0, 32.0, 40.0, 15.0, 'MANUAL'
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO workout_sessions (
                        id, sessionName, startedAtEpochMillis, localDate, status
                    ) VALUES ('workout-1', 'Upper body', 2000, '2026-12-01', 'COMPLETED')
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO hydration_entries (
                        id, loggedAtEpochMillis, localDate, volumeMillilitres, drinkType
                    ) VALUES ('drink-1', 3000, '2026-12-01', 500, 'WATER')
                """.trimIndent())
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }

        val seedHelper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(databaseName)
                .callback(seedCallback)
                .build()
        )

        try {
            seedHelper.writableDatabase
            seedHelper.close()

            val roomDatabase = Room.databaseBuilder(
                context,
                YoCoachDatabase::class.java,
                databaseName
            ).addMigrations(*YO_COACH_MIGRATIONS).build()

            try {
                val migrated = roomDatabase.openHelper.writableDatabase
                assertEquals(11, migrated.version)

                migrated.query("SELECT description, energyKcal, photoPath FROM food_logs WHERE id = 'food-1'").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("Chicken wrap", cursor.getString(0))
                    assertEquals(450.0, cursor.getDouble(1), 0.001)
                    assertTrue(cursor.isNull(2))
                }
                migrated.query("SELECT sessionName FROM workout_sessions WHERE id = 'workout-1'").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("Upper body", cursor.getString(0))
                }
                migrated.query("SELECT volumeMillilitres FROM hydration_entries WHERE id = 'drink-1'").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(500, cursor.getInt(0))
                }
                migrated.query("PRAGMA table_info(exercises)").use { cursor ->
                    val columns = mutableSetOf<String>()
                    while (cursor.moveToNext()) columns += cursor.getString(1)
                    assertTrue("Exercise instructions column must exist", "instructions" in columns)
                    assertTrue("Exercise form tips column must exist", "formTips" in columns)
                }
                migrated.query("SELECT COUNT(*) FROM recovery_check_ins").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
                migrated.query("SELECT COUNT(*) FROM food_catalog").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
                migrated.query("PRAGMA table_info(food_catalog)").use { cursor ->
                    val columns = mutableSetOf<String>()
                    while (cursor.moveToNext()) columns += cursor.getString(1)
                    assertTrue("Food catalogue must include per-100 g energy", "energyKcalPer100g" in columns)
                    assertTrue("Food catalogue must include USDA source ID", "fdcId" in columns)
                }
                migrated.query("SELECT COUNT(*) FROM coach_messages").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
                migrated.query("PRAGMA table_info(coach_messages)").use { cursor ->
                    val columns = mutableSetOf<String>()
                    while (cursor.moveToNext()) columns += cursor.getString(1)
                    assertTrue("Coach messages must retain their conversation identifier", "conversationId" in columns)
                    assertTrue("Coach messages must retain their role", "role" in columns)
                }
                migrated.query("PRAGMA table_info(exercises)").use { cursor ->
                    val exerciseColumns = mutableSetOf<String>()
                    while (cursor.moveToNext()) exerciseColumns += cursor.getString(1)
                    assertTrue("Exercise catalogue must reference a demonstration asset", "demonstrationMediaAssetId" in exerciseColumns)
                }
                migrated.query("PRAGMA table_info(exercise_media_assets)").use { cursor ->
                    val columns = mutableSetOf<String>()
                    while (cursor.moveToNext()) columns += cursor.getString(1)
                    assertTrue("Exercise media must store a replaceable starting frame", "startAssetPath" in columns)
                    assertTrue("Exercise media must store an optional finishing frame", "endAssetPath" in columns)
                    assertTrue("Exercise media must retain licence provenance", "licenseName" in columns)
                    assertTrue("Exercise media must retain source attribution", "attributionText" in columns)
                    assertTrue("Exercise media must require explicit review", "isApproved" in columns)
                }
                migrated.query("SELECT COUNT(*) FROM exercise_media_assets").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
                migrated.query("PRAGMA foreign_key_check").use { cursor ->
                    assertTrue("Migrated database must have no foreign-key violations", !cursor.moveToFirst())
                }
            } finally {
                roomDatabase.close()
            }
        } finally {
            runCatching { seedHelper.close() }
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun freshInstallCreatesVersionElevenSchema() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java).build()
        try {
            val db = database.openHelper.writableDatabase
            assertEquals(11, db.version)
            listOf(
                "food_logs", "food_catalog", "workout_sessions", "hydration_entries",
                "programmes", "exercises", "exercise_media_assets", "body_weight_entries",
                "body_measurements", "recovery_check_ins", "training_adjustment_proposals",
                "coach_messages"
            ).forEach { table ->
                db.query("SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = '$table'").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("Missing fresh-install table: $table", 1, cursor.getInt(0))
                }
            }
            db.query("PRAGMA foreign_key_check").use { cursor ->
                assertTrue("Fresh database must have no foreign-key violations", !cursor.moveToFirst())
            }
        } finally {
            database.close()
        }
    }

    @Test
    fun intermediateMigrationsSevenThroughElevenAddExpectedSchema() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "intermediate-migration-${UUID.randomUUID()}.db"
        context.deleteDatabase(databaseName)
        val callback = object : SupportSQLiteOpenHelper.Callback(7) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE exercises (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        description TEXT NOT NULL,
                        primaryMuscleGroup TEXT NOT NULL,
                        secondaryMuscleGroupsJson TEXT NOT NULL,
                        equipment TEXT NOT NULL,
                        movementPattern TEXT NOT NULL,
                        difficulty TEXT NOT NULL,
                        maleMediaAssetId TEXT,
                        femaleMediaAssetId TEXT,
                        safetyNotes TEXT,
                        isPublished INTEGER NOT NULL
                    )
                """.trimIndent())
            }
            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(databaseName)
                .callback(callback)
                .build()
        )
        try {
            val db = helper.writableDatabase
            MIGRATION_7_8.migrate(db)
            db.query("PRAGMA table_info(exercises)").use { cursor ->
                val columns = mutableSetOf<String>()
                while (cursor.moveToNext()) columns += cursor.getString(1)
                assertTrue("7→8 must add instructions", "instructions" in columns)
                assertTrue("7→8 must add form tips", "formTips" in columns)
            }
            MIGRATION_8_9.migrate(db)
            db.query("PRAGMA table_info(food_catalog)").use { cursor ->
                val columns = mutableSetOf<String>()
                while (cursor.moveToNext()) columns += cursor.getString(1)
                assertTrue("8→9 must add food catalogue source ID", "fdcId" in columns)
                assertTrue("8→9 must add nutrition values", "energyKcalPer100g" in columns)
            }
            MIGRATION_9_10.migrate(db)
            db.query("PRAGMA table_info(coach_messages)").use { cursor ->
                val columns = mutableSetOf<String>()
                while (cursor.moveToNext()) columns += cursor.getString(1)
                assertTrue("9→10 must add conversation history", "conversationId" in columns)
                assertTrue("9→10 must retain message role", "role" in columns)
            }
            MIGRATION_10_11.migrate(db)
            db.query("PRAGMA table_info(exercises)").use { cursor ->
                val columns = mutableSetOf<String>()
                while (cursor.moveToNext()) columns += cursor.getString(1)
                assertTrue("10→11 must link exercise media", "demonstrationMediaAssetId" in columns)
            }
            db.query("PRAGMA table_info(exercise_media_assets)").use { cursor ->
                val columns = mutableSetOf<String>()
                while (cursor.moveToNext()) columns += cursor.getString(1)
                assertTrue("10→11 must store licence provenance", "licenseName" in columns)
                assertTrue("10→11 must store approval state", "isApproved" in columns)
            }
            db.query("PRAGMA foreign_key_check").use { cursor ->
                assertTrue("Intermediate migrations must leave foreign keys valid", !cursor.moveToFirst())
            }
        } finally {
            helper.close()
            context.deleteDatabase(databaseName)
        }
    }

}
