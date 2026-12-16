package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room

/**
 * Single process-wide database instance. Keep construction centralised so
 * migrations and test database injection can be added without UI changes.
 */
object DatabaseProvider {
    @Volatile
    private var instance: YoCoachDatabase? = null

    fun get(context: Context): YoCoachDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                YoCoachDatabase::class.java,
                "yo-coach.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7).build().also { instance = it }
        }
}
