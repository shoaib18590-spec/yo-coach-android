package com.yocoach.android.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yocoach.android.data.local.dao.FoodLogDao
import com.yocoach.android.data.local.dao.HydrationEntryDao
import com.yocoach.android.data.local.dao.WorkoutSessionDao
import com.yocoach.android.data.local.entity.FoodLogEntity
import com.yocoach.android.data.local.entity.HydrationEntryEntity
import com.yocoach.android.data.local.entity.WorkoutSessionEntity

@Database(
    entities = [
        FoodLogEntity::class,
        WorkoutSessionEntity::class,
        HydrationEntryEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class YoCoachDatabase : RoomDatabase() {
    abstract fun foodLogDao(): FoodLogDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun hydrationEntryDao(): HydrationEntryDao
}
