package com.yocoach.android.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yocoach.android.data.local.dao.CoachMessageDao
import com.yocoach.android.data.local.dao.FoodLogDao
import com.yocoach.android.data.local.dao.FoodCatalogDao
import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.dao.ExerciseMediaAssetDao
import com.yocoach.android.data.local.dao.HydrationEntryDao
import com.yocoach.android.data.local.dao.ProgrammeDao
import com.yocoach.android.data.local.dao.RecoveryCheckInDao
import com.yocoach.android.data.local.dao.ProgressDao
import com.yocoach.android.data.local.dao.PersonalDataResetDao
import com.yocoach.android.data.local.dao.ProgressPhotoDao
import com.yocoach.android.data.local.dao.HabitDao
import com.yocoach.android.data.local.dao.PlannedMealDao
import com.yocoach.android.data.local.dao.TrainingSessionDao
import com.yocoach.android.data.local.dao.TrainingAdjustmentProposalDao
import com.yocoach.android.data.local.dao.WorkoutSessionDao
import com.yocoach.android.data.local.entity.CoachMessageEntity
import com.yocoach.android.data.local.entity.ExerciseEntity
import com.yocoach.android.data.local.entity.ExerciseMediaAssetEntity
import com.yocoach.android.data.local.entity.BodyWeightEntryEntity
import com.yocoach.android.data.local.entity.RecoveryCheckInEntity
import com.yocoach.android.data.local.entity.BodyMeasurementEntity
import com.yocoach.android.data.local.entity.ProgressPhotoEntity
import com.yocoach.android.data.local.entity.HabitEntity
import com.yocoach.android.data.local.entity.HabitCompletionEntity
import com.yocoach.android.data.local.entity.PlannedMealEntity
import com.yocoach.android.data.local.entity.FoodLogEntity
import com.yocoach.android.data.local.entity.FoodCatalogEntity
import com.yocoach.android.data.local.entity.HydrationEntryEntity
import com.yocoach.android.data.local.entity.ProgrammeEntity
import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity
import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import com.yocoach.android.data.local.entity.WorkoutSessionExerciseEntity
import com.yocoach.android.data.local.entity.WorkoutSetEntity
import com.yocoach.android.data.local.entity.TrainingAdjustmentProposalEntity

@Database(
    entities = [
        FoodLogEntity::class,
        FoodCatalogEntity::class,
        WorkoutSessionEntity::class,
        HydrationEntryEntity::class,
        ProgrammeEntity::class,
        ExerciseEntity::class,
        ExerciseMediaAssetEntity::class,
        ProgrammeExerciseEntity::class,
        WorkoutSessionExerciseEntity::class,
        WorkoutSetEntity::class,
        BodyWeightEntryEntity::class,
        BodyMeasurementEntity::class,
        RecoveryCheckInEntity::class,
        TrainingAdjustmentProposalEntity::class,
        CoachMessageEntity::class,
        ProgressPhotoEntity::class,
        HabitEntity::class,
        HabitCompletionEntity::class,
        PlannedMealEntity::class
    ],
    version = 15,
    exportSchema = true
)
abstract class YoCoachDatabase : RoomDatabase() {
    abstract fun foodLogDao(): FoodLogDao
    abstract fun foodCatalogDao(): FoodCatalogDao
    abstract fun exerciseCatalogDao(): ExerciseCatalogDao
    abstract fun exerciseMediaAssetDao(): ExerciseMediaAssetDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun hydrationEntryDao(): HydrationEntryDao
    abstract fun programmeDao(): ProgrammeDao
    abstract fun trainingSessionDao(): TrainingSessionDao
    abstract fun progressDao(): ProgressDao
    abstract fun progressPhotoDao(): ProgressPhotoDao
    abstract fun recoveryCheckInDao(): RecoveryCheckInDao
    abstract fun trainingAdjustmentProposalDao(): TrainingAdjustmentProposalDao
    abstract fun coachMessageDao(): CoachMessageDao
    abstract fun personalDataResetDao(): PersonalDataResetDao
    abstract fun habitDao(): HabitDao
    abstract fun plannedMealDao(): PlannedMealDao
}