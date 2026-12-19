package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room

/** One process-wide database instance and one authoritative migration chain. */
internal val YO_COACH_MIGRATIONS = arrayOf(
    MIGRATION_1_2,
    MIGRATION_2_3,
    MIGRATION_3_4,
    MIGRATION_4_5,
    MIGRATION_5_6,
    MIGRATION_6_7,
    MIGRATION_7_8,
    MIGRATION_8_9,
    MIGRATION_9_10,
    MIGRATION_10_11,
    MIGRATION_11_12,
    MIGRATION_12_13,
    MIGRATION_13_14,
    MIGRATION_14_15,
    MIGRATION_15_16,
    MIGRATION_16_17,
    MIGRATION_17_18
)

object DatabaseProvider {
    @Volatile
    private var instance: YoCoachDatabase? = null

    /** Close the active Room instance before replacing the database during restore. */
    fun closeForRestore() {
        synchronized(this) {
            instance?.close()
            instance = null
        }
    }

    fun get(context: Context): YoCoachDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                YoCoachDatabase::class.java,
                "yo-coach.db"
            ).addMigrations(*YO_COACH_MIGRATIONS).build().also { instance = it }
        }
}
