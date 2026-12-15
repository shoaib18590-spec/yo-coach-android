package com.yocoach.android.data.repository

import android.content.Context
import com.yocoach.android.data.local.YoCoachDatabase
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.coach.CoachContextFacts
import com.yocoach.android.domain.coach.CoachContextSummaryFormatter
import com.yocoach.android.domain.coach.CoachUserContext
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Builds a factual snapshot from local records. The caller must still apply CoachContextPolicy
 * before any provider request. No free-form food notes, pain notes, photos or profile imagery are included.
 */
class CoachLocalContextRepository(
    private val database: YoCoachDatabase,
    context: Context,
    private val today: () -> LocalDate = { LocalDate.now() }
) {
    private val appContext = context.applicationContext

    suspend fun build(): CoachUserContext {
        val date = today()
        val startDate = date.minusDays(6).toString()
        val todayString = date.toString()
        val profileGoal = ProfilePreferences.read(appContext, "goal").takeIf { it.isNotBlank() }
        val targetWeight = ProfilePreferences.read(appContext, "target_weight").toDoubleOrNull()
            ?.takeIf { it.isFinite() && it in 20.0..500.0 }
        val targetSessions = ProfilePreferences.read(appContext, "target_sessions_per_week").toIntOrNull()
            ?.takeIf { it in 0..14 }

        val workouts = database.workoutSessionDao().observeAll().first()
            .filter { it.status == "COMPLETED" && it.localDate in startDate..todayString }
        val activeProgrammes = database.programmeDao().observeActiveProgrammes().first()
            .map { it.name }.take(4)
        val food = database.foodLogDao().observeForDate(todayString).first()
        val water = database.hydrationEntryDao().observeForDate(todayString).first()
            .filter { it.drinkType == "WATER" }.sumOf { it.volumeMillilitres }
        val weights = database.progressDao().observeWeights().first()
            .sortedByDescending { it.loggedAtEpochMillis }.take(2)
        val recovery = database.recoveryCheckInDao().latest()

        val facts = CoachContextFacts(
            goal = profileGoal,
            targetWeightKilograms = targetWeight,
            targetSessionsPerWeek = targetSessions,
            completedWorkoutsLastSevenDays = workouts.size,
            activeProgrammeNames = activeProgrammes,
            todayCaloriesKcal = food.sumOf { it.energyKcal },
            todayProteinGrams = food.sumOf { it.proteinGrams },
            todayCarbohydrateGrams = food.sumOf { it.carbohydrateGrams },
            todayFatGrams = food.sumOf { it.fatGrams },
            todayWaterMillilitres = water,
            latestWeightKilograms = weights.getOrNull(0)?.weightKilograms,
            latestWeightDate = weights.getOrNull(0)?.localDate,
            previousWeightKilograms = weights.getOrNull(1)?.weightKilograms,
            previousWeightDate = weights.getOrNull(1)?.localDate,
            recoveryDate = recovery?.localDate,
            recoveryReadiness = recovery?.readiness,
            energyLevel = recovery?.energyLevel,
            sorenessLevel = recovery?.sorenessLevel,
            sleepHours = recovery?.sleepHours,
            painReported = recovery?.painReported,
            workSituation = ProfilePreferences.read(appContext, "work_situation", "Not set"),
            shiftPattern = ProfilePreferences.read(appContext, "shift"),
            nextShift = ProfilePreferences.read(appContext, "next_shift"),
            shiftStart = ProfilePreferences.read(appContext, "shift_start"),
            shiftEnd = ProfilePreferences.read(appContext, "shift_end"),
            availability = ProfilePreferences.read(appContext, "availability")
        )
        return CoachContextSummaryFormatter.format(facts)
    }
}
