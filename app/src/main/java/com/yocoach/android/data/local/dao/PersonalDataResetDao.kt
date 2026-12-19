package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Query

/**
 * Deletes user-created records only. Bundled food/exercise catalogues and media metadata
 * deliberately have no delete operation here.
 */
@Dao
interface PersonalDataResetDao {
    @Query("DELETE FROM workout_sets")
    suspend fun deleteWorkoutSets()

    @Query("DELETE FROM workout_session_exercises")
    suspend fun deleteWorkoutSessionExercises()

    @Query("DELETE FROM training_adjustment_proposals")
    suspend fun deleteTrainingAdjustmentProposals()

    @Query("DELETE FROM workout_sessions")
    suspend fun deleteWorkoutSessions()

    @Query("DELETE FROM programme_exercises")
    suspend fun deleteProgrammeExercises()

    @Query("DELETE FROM programmes")
    suspend fun deleteProgrammes()

    @Query("DELETE FROM food_logs")
    suspend fun deleteFoodLogs()

    @Query("DELETE FROM hydration_entries")
    suspend fun deleteHydrationEntries()

    @Query("DELETE FROM body_weight_entries")
    suspend fun deleteBodyWeightEntries()

    @Query("DELETE FROM body_measurements")
    suspend fun deleteBodyMeasurements()

    @Query("DELETE FROM recovery_check_ins")
    suspend fun deleteRecoveryCheckIns()

    @Query("DELETE FROM coach_messages")
    suspend fun deleteCoachMessages()

    @Query("DELETE FROM progress_photos")
    suspend fun deleteProgressPhotos()

    @Query("DELETE FROM habit_completions")
    suspend fun deleteHabitCompletions()

    @Query("DELETE FROM habits")
    suspend fun deleteHabits()

    @Query("DELETE FROM planned_meals")
    suspend fun deletePlannedMeals()
}
