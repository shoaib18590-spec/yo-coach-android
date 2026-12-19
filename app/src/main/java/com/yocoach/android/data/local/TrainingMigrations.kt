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

/** Adds dated body-weight and circumference history without altering existing records. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS body_weight_entries (
                id TEXT NOT NULL PRIMARY KEY,
                weightKilograms REAL NOT NULL,
                loggedAtEpochMillis INTEGER NOT NULL,
                localDate TEXT NOT NULL,
                note TEXT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_body_weight_entries_localDate ON body_weight_entries(localDate)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_body_weight_entries_loggedAtEpochMillis ON body_weight_entries(loggedAtEpochMillis)")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS body_measurements (
                id TEXT NOT NULL PRIMARY KEY,
                measurementType TEXT NOT NULL,
                valueCentimetres REAL NOT NULL,
                loggedAtEpochMillis INTEGER NOT NULL,
                localDate TEXT NOT NULL,
                note TEXT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_body_measurements_measurementType ON body_measurements(measurementType)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_body_measurements_localDate ON body_measurements(localDate)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_body_measurements_loggedAtEpochMillis ON body_measurements(loggedAtEpochMillis)")
    }
}


/** Adds private, on-device daily recovery check-ins. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS recovery_check_ins (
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
        db.execSQL("CREATE INDEX IF NOT EXISTS index_recovery_check_ins_localDate ON recovery_check_ins(localDate)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_recovery_check_ins_loggedAtEpochMillis ON recovery_check_ins(loggedAtEpochMillis)")
    }
}


/** Adds optional target loads and the explicit user approval queue for training changes. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE programme_exercises ADD COLUMN targetWeightKilograms REAL")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS training_adjustment_proposals (
                id TEXT NOT NULL PRIMARY KEY,
                programmeExerciseId TEXT NOT NULL,
                exerciseNameSnapshot TEXT NOT NULL,
                currentWeightKilograms REAL,
                proposedWeightKilograms REAL NOT NULL,
                reason TEXT NOT NULL,
                status TEXT NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL,
                decidedAtEpochMillis INTEGER,
                FOREIGN KEY(programmeExerciseId) REFERENCES programme_exercises(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_training_adjustment_proposals_programmeExerciseId ON training_adjustment_proposals(programmeExerciseId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_training_adjustment_proposals_status ON training_adjustment_proposals(status)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_training_adjustment_proposals_createdAtEpochMillis ON training_adjustment_proposals(createdAtEpochMillis)")
    }
}


/** Links workout exercise snapshots to the exact programme prescription they came from. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE workout_session_exercises ADD COLUMN programmeExerciseId TEXT")
        db.execSQL("ALTER TABLE workout_session_exercises ADD COLUMN targetWeightKilograms REAL")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_workout_session_exercises_programmeExerciseId ON workout_session_exercises(programmeExerciseId)")
    }
}


/** Adds an optional private on-device photograph path to food diary entries. */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE food_logs ADD COLUMN photoPath TEXT")
    }
}


/** Adds step-by-step instructions and optional form tips to the exercise catalogue. */
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE exercises ADD COLUMN instructions TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE exercises ADD COLUMN formTips TEXT")
    }
}


/** Adds the bundled, searchable offline generic-food reference catalogue. */
val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS food_catalog (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                sourceDescription TEXT NOT NULL,
                fdcId INTEGER NOT NULL,
                energyKcalPer100g REAL NOT NULL,
                proteinGramsPer100g REAL NOT NULL,
                carbohydrateGramsPer100g REAL NOT NULL,
                fatGramsPer100g REAL NOT NULL,
                defaultPortionLabel TEXT,
                defaultPortionGrams REAL
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_food_catalog_name ON food_catalog(name)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_food_catalog_category ON food_catalog(category)")
    }
}


/** Adds replaceable exercise media records with source and licence provenance. */
val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS exercise_media_assets (
                assetId TEXT NOT NULL PRIMARY KEY,
                startAssetPath TEXT NOT NULL,
                endAssetPath TEXT,
                mimeType TEXT NOT NULL,
                sourceName TEXT NOT NULL,
                sourceUrl TEXT,
                attributionText TEXT,
                licenseName TEXT NOT NULL,
                licenseUrl TEXT,
                reviewedAtEpochMillis INTEGER NOT NULL,
                isApproved INTEGER NOT NULL,
                isActive INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_exercise_media_assets_isApproved ON exercise_media_assets(isApproved)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_exercise_media_assets_isActive ON exercise_media_assets(isActive)")
        db.execSQL("ALTER TABLE exercises ADD COLUMN demonstrationMediaAssetId TEXT")
    }
}

/** Adds private, on-device coach conversation history. */
val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS coach_messages (
                id TEXT NOT NULL PRIMARY KEY,
                conversationId TEXT NOT NULL,
                role TEXT NOT NULL,
                content TEXT NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_coach_messages_conversationId_createdAtEpochMillis ON coach_messages(conversationId, createdAtEpochMillis)")
    }
}


/** Adds optional private body-progress photographs. */
val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS progress_photos (
                id TEXT NOT NULL PRIMARY KEY,
                localDate TEXT NOT NULL,
                takenAtEpochMillis INTEGER NOT NULL,
                photoPath TEXT NOT NULL,
                note TEXT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_progress_photos_localDate ON progress_photos(localDate)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_progress_photos_takenAtEpochMillis ON progress_photos(takenAtEpochMillis)")
    }
}


/** Clears legacy self-reported sleep values; the app no longer collects sleep data. */
val MIGRATION_12_13 = object : Migration(12, 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("UPDATE recovery_check_ins SET sleepHours = NULL")
    }
}


/** Adds user-created habit definitions and dated completion history. */
val MIGRATION_13_14 = object : Migration(13, 14) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS habits (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL,
                isArchived INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_habits_isArchived ON habits(isArchived)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_habits_createdAtEpochMillis ON habits(createdAtEpochMillis)")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS habit_completions (
                id TEXT NOT NULL PRIMARY KEY,
                habitId TEXT NOT NULL,
                localDate TEXT NOT NULL,
                completedAtEpochMillis INTEGER NOT NULL,
                FOREIGN KEY(habitId) REFERENCES habits(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_habit_completions_habitId_localDate ON habit_completions(habitId, localDate)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_habit_completions_localDate ON habit_completions(localDate)")
    }
}

/** Adds local meal planning records, separate from saved food diary entries. */
val MIGRATION_14_15 = object : Migration(14, 15) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS planned_meals (
                id TEXT NOT NULL PRIMARY KEY,
                localDate TEXT NOT NULL,
                mealSlot TEXT NOT NULL,
                name TEXT NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_planned_meals_localDate ON planned_meals(localDate)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_planned_meals_mealSlot ON planned_meals(mealSlot)")
    }
}

/** Adds an explicit completed-programme lifecycle state. */
val MIGRATION_15_16 = object : Migration(15, 16) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE programmes ADD COLUMN completedAtEpochMillis INTEGER")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_programmes_completedAtEpochMillis ON programmes(completedAtEpochMillis)")
    }
}


/** Stores pause boundaries and accumulated paused time without rewriting workout history. */
val MIGRATION_16_17 = object : Migration(16, 17) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE workout_sessions ADD COLUMN pausedAtEpochMillis INTEGER")
        db.execSQL("ALTER TABLE workout_sessions ADD COLUMN totalPausedDurationMillis INTEGER NOT NULL DEFAULT 0")
    }
}


/** Adds an optional user-reported stress score to recovery check-ins. */
val MIGRATION_17_18 = object : Migration(17, 18) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE recovery_check_ins ADD COLUMN stressLevel INTEGER DEFAULT NULL")
    }
}
