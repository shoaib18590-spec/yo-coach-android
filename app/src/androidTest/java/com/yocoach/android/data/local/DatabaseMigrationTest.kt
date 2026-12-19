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
                assertEquals(18, migrated.version)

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
                migrated.query("SELECT pausedAtEpochMillis, totalPausedDurationMillis FROM workout_sessions WHERE id = 'workout-1'").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertTrue("Legacy workout must not be marked as paused", cursor.isNull(0))
                    assertEquals("Legacy workout must start with zero accumulated pause time", 0L, cursor.getLong(1))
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
                migrated.query("SELECT COUNT(*) FROM habits").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
                migrated.query("SELECT COUNT(*) FROM habit_completions").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
                migrated.query("SELECT COUNT(*) FROM planned_meals").use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
                migrated.query("PRAGMA table_info(programmes)").use { cursor ->
                    val columns = buildSet {
                        while (cursor.moveToNext()) add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
                    }
                    assertTrue("Programme completion timestamp must be migrated", "completedAtEpochMillis" in columns)
                }
                migrated.query("PRAGMA foreign_key_check").use { cursor ->
                    assertTrue("Migrated database must have no foreign-key violations", !cursor.moveToFirst())
                }
                migrated.query("PRAGMA table_info(progress_photos)").use { cursor ->
                    val columns = mutableSetOf<String>()
                    while (cursor.moveToNext()) columns += cursor.getString(1)
                    assertTrue("Progress photo migration must preserve private photo paths", "photoPath" in columns)
                    assertTrue("Progress photo migration must preserve the date", "localDate" in columns)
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
    fun versionSeventeenMigrationAddsOptionalStressWithoutChangingExistingCheckIns() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "recovery-stress-migration-test-${UUID.randomUUID()}.db"
        context.deleteDatabase(databaseName)
        val callback = object : SupportSQLiteOpenHelper.Callback(17) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE recovery_check_ins (
                        id TEXT NOT NULL PRIMARY KEY,
                        localDate TEXT NOT NULL,
                        loggedAtEpochMillis INTEGER NOT NULL,
                        readiness TEXT NOT NULL,
                        energyLevel INTEGER,
                        sorenessLevel INTEGER,
                        painReported INTEGER NOT NULL,
                        painNotes TEXT,
                        sleepHours REAL
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO recovery_check_ins (
                        id, localDate, loggedAtEpochMillis, readiness, energyLevel,
                        sorenessLevel, painReported, painNotes, sleepHours
                    ) VALUES ('existing', '2026-12-01', 1000, 'READY', 4, 2, 0, NULL, NULL)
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
            val database = helper.writableDatabase
            MIGRATION_17_18.migrate(database)
            database.query("SELECT energyLevel, sorenessLevel, stressLevel FROM recovery_check_ins WHERE id = 'existing'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(4, cursor.getInt(0))
                assertEquals(2, cursor.getInt(1))
                assertTrue("Existing records must start with no inferred stress value", cursor.isNull(2))
            }
            database.query("PRAGMA table_info(recovery_check_ins)").use { cursor ->
                var stressDefault: String? = null
                while (cursor.moveToNext()) {
                    if (cursor.getString(1) == "stressLevel") stressDefault = cursor.getString(4)
                }
                assertEquals("NULL", stressDefault)
            }
        } finally {
            helper.close()
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun versionTwelveMigrationClearsLegacySleepValues() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "sleep-migration-test-${UUID.randomUUID()}.db"
        context.deleteDatabase(databaseName)
        val callback = object : SupportSQLiteOpenHelper.Callback(12) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE recovery_check_ins (
                        id TEXT NOT NULL PRIMARY KEY,
                        localDate TEXT NOT NULL,
                        loggedAtEpochMillis INTEGER NOT NULL,
                        readiness TEXT NOT NULL,
                        energyLevel INTEGER,
                        sorenessLevel INTEGER,
                        painReported INTEGER NOT NULL,
                        painNotes TEXT,
                        sleepHours REAL
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO recovery_check_ins (
                        id, localDate, loggedAtEpochMillis, readiness, painReported, sleepHours
                    ) VALUES ('legacy', '2026-12-01', 1000, 'READY', 0, 7.5)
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
            val database = helper.writableDatabase
            MIGRATION_12_13.migrate(database)
            database.query("SELECT sleepHours FROM recovery_check_ins WHERE id = 'legacy'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue("Legacy sleep data must be cleared", cursor.isNull(0))
            }
        } finally {
            helper.close()
            context.deleteDatabase(databaseName)
        }
    }

}
