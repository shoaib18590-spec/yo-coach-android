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
    MIGRATION_11_12
)

object DatabaseProvider {
    @Volatile
    private var instance: YoCoachDatabase? = null

    fun get(context: Context): YoCoachDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                YoCoachDatabase::class.java,
                "yo-coach.db"
            ).addMigrations(*YO_COACH_MIGRATIONS).build().also { instance = it }
        }

    /**
     * Closes the process-wide Room instance before a validated database snapshot is replaced.
     * The next get() call opens the restored database and runs any supported migrations.
     */
    internal fun close() {
        synchronized(this) {
            val current = instance
            instance = null
            if (current != null) {
                runCatching {
                    current.openHelper.writableDatabase.execSQL("PRAGMA wal_checkpoint(FULL)")
                }
                current.close()
            }
        }
    }
}
