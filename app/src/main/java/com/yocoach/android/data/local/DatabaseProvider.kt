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
    MIGRATION_10_11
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
     * Holds the provider lock while the database file is inspected or replaced. Other
     * components cannot reopen Room in the middle of a backup snapshot or restore swap.
     * By default Room is reopened after success and failure. Restore may opt out of reopening
     * after failure so an incomplete rollback is not opened as if it were a valid database.
     */
    fun <T> withDatabaseClosed(
        context: Context,
        reopenOnFailure: Boolean = true,
        operation: () -> T
    ): T = synchronized(this) {
        instance?.close()
        instance = null
        var operationFailed = false
        try {
            operation()
        } catch (failure: Throwable) {
            operationFailed = true
            throw failure
        } finally {
            if (!operationFailed || reopenOnFailure) {
                get(context).openHelper.writableDatabase
            }
        }
    }

    /** Closes the process-wide Room handle before a validated database file is replaced. */
    fun closeForRestore() = synchronized(this) {
        instance?.close()
        instance = null
    }
}
