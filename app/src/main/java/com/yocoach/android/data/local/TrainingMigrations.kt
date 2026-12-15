package com.yocoach.android.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds training programmes, catalogue references and resumable set-level workout records. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS programmes (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                description TEXT,
                origin TEXT NOT NULL,
                trainingLocation TEXT NOT NULL,
                goal TEXT NOT NULL,
                isActive INTEGER NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL,
                updatedAtEpochMillis INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_programmes_isActive ON programmes(isActive)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_programmes_createdAtEpochMillis ON programmes(createdAtEpochMillis)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS exercises (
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
        db.execSQL("CREATE INDEX IF NOT EXISTS index_exercises_name ON exercises(name)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_exercises_primaryMuscleGroup ON exercises(primaryMuscleGroup)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_exercises_equipment ON exercises(equipment)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS programme_exercises (
                id TEXT NOT NULL PRIMARY KEY,
                programmeId TEXT NOT NULL,
                exerciseId TEXT NOT NULL,
                sortOrder INTEGER NOT NULL,
                dayLabel TEXT NOT NULL,
                targetSets INTEGER NOT NULL,
                minReps INTEGER NOT NULL,
                maxReps INTEGER NOT NULL,
                restSeconds INTEGER NOT NULL,
                notes TEXT,
                FOREIGN KEY(programmeId) REFERENCES programmes(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(exerciseId) REFERENCES exercises(id) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_programme_exercises_programmeId ON programme_exercises(programmeId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_programme_exercises_exerciseId ON programme_exercises(exerciseId)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS workout_session_exercises (
                id TEXT NOT NULL PRIMARY KEY,
                sessionId TEXT NOT NULL,
                exerciseId TEXT NOT NULL,
                sortOrder INTEGER NOT NULL,
                exerciseNameSnapshot TEXT NOT NULL,
                targetSets INTEGER NOT NULL,
                targetMinReps INTEGER NOT NULL,
                targetMaxReps INTEGER NOT NULL,
                restSeconds INTEGER NOT NULL,
                notes TEXT,
                FOREIGN KEY(sessionId) REFERENCES workout_sessions(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(exerciseId) REFERENCES exercises(id) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_workout_session_exercises_sessionId ON workout_session_exercises(sessionId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_workout_session_exercises_exerciseId ON workout_session_exercises(exerciseId)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS workout_sets (
                id TEXT NOT NULL PRIMARY KEY,
                sessionExerciseId TEXT NOT NULL,
                setNumber INTEGER NOT NULL,
                targetReps INTEGER NOT NULL,
                completedReps INTEGER,
                weightKilograms REAL,
                isCompleted INTEGER NOT NULL,
                completedAtEpochMillis INTEGER,
                perceivedEffort INTEGER,
                notes TEXT,
                FOREIGN KEY(sessionExerciseId) REFERENCES workout_session_exercises(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_workout_sets_sessionExerciseId ON workout_sets(sessionExerciseId)")
    }
}
