package com.yocoach.android.data.repository

import android.content.Context
import com.yocoach.android.data.local.YoCoachDatabase
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.coach.CoachContextFacts
import com.yocoach.android.domain.coach.CoachContextSummaryFormatter
import com.yocoach.android.domain.coach.CoachUserContext
import com.yocoach.android.domain.routine.RoutineActivityType
import com.yocoach.android.domain.routine.RoutineObservation
import com.yocoach.android.domain.routine.RoutinePatternFeedback
import com.yocoach.android.domain.routine.RoutinePatternRecognizer
import com.yocoach.android.domain.training.RecoveryCheckInFreshness
import com.yocoach.android.domain.eligibility.AgeEligibility
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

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

    private val YOUTH_GOALS = setOf("General fitness", "Build strength", "Improve endurance", "Build healthy habits")

    suspend fun build(): CoachUserContext {
        val date = today()
        val startDate = date.minusDays(6).toString()
        val todayString = date.toString()
        val zone = ZoneId.systemDefault()
        val routineStart = date.minusDays(27).atStartOfDay(zone).toInstant().toEpochMilli()
        val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(appContext, "age"))
        val profileGoal = ProfilePreferences.read(appContext, "goal").takeIf {
            it.isNotBlank() && (!under18 || it in YOUTH_GOALS)
        }
        val targetWeight = if (under18) null else ProfilePreferences.read(appContext, "target_weight").toDoubleOrNull()
            ?.takeIf { it.isFinite() && it in 20.0..500.0 }
        val targetSessions = if (under18) null else ProfilePreferences.read(appContext, "target_sessions_per_week").toIntOrNull()
            ?.takeIf { it in 0..14 }

        val allWorkouts = database.workoutSessionDao().observeAll().first()
        val workouts = allWorkouts.filter { it.status == "COMPLETED" && it.localDate in startDate..todayString }
        val routineWorkouts = allWorkouts.filter { it.status == "COMPLETED" && it.startedAtEpochMillis >= routineStart }
        val routineFood = if (under18) emptyList() else database.foodLogDao().observeSince(routineStart).first()
        val routineHydration = if (under18) emptyList() else database.hydrationEntryDao().observeSince(routineStart).first()
        val activeProgrammes = database.programmeDao().observeActiveProgrammes().first()
            .map { it.name }.take(4)
        val food = if (under18) emptyList() else database.foodLogDao().observeForDate(todayString).first()
        val waterEntries = if (under18) emptyList() else database.hydrationEntryDao().observeForDate(todayString).first()
            .filter { it.drinkType == "WATER" }
        // Sum in Long so a large local history cannot wrap an Int and report
        // a negative or otherwise misleading hydration total to the Coach.
        val water = if (under18) null else waterEntries.takeIf { it.isNotEmpty() }
            ?.sumOf { it.volumeMillilitres.toLong() }
            ?.takeIf { it in 0L..Int.MAX_VALUE.toLong() }
            ?.toInt()
        val weights = if (under18) emptyList() else database.progressDao().observeWeights().first()
            .sortedByDescending { it.loggedAtEpochMillis }.take(2)
        val recentRecovery = if (under18) emptyList() else database.recoveryCheckInDao().observeRecentDaily().first()
            .filter { RecoveryCheckInFreshness.isRecent(it.localDate, date) }
        val recovery = recentRecovery.firstOrNull()
        val recoveryConcernDays = recentRecovery.count { checkIn ->
            checkIn.readiness == "NOT_READY" ||
                checkIn.painReported ||
                checkIn.energyLevel?.let { it <= 2 } == true ||
                checkIn.sorenessLevel?.let { it >= 4 } == true
        }
        val recoveryTrend = if (recentRecovery.size >= 2 && recoveryConcernDays >= 2) {
            "Low energy, high soreness or pain was self-reported on " + recoveryConcernDays +
                " of the last " + recentRecovery.size + " logged days. Treat this as a prompt to check context and recovery, not as a diagnosis or a judgement about effort."
        } else null

        val routineObservations = if (under18) emptyList() else buildList {
            addAll(routineWorkouts.map { RoutineObservation(RoutineActivityType.WORKOUT, it.startedAtEpochMillis) })
            addAll(routineFood.map { RoutineObservation(RoutineActivityType.FOOD_LOG, it.loggedAtEpochMillis) })
            addAll(routineHydration.map { RoutineObservation(RoutineActivityType.HYDRATION, it.loggedAtEpochMillis) })
        }
        val routineCandidates = RoutinePatternRecognizer.recognize(routineObservations, date, zone)
        val feedback = routineCandidates.associate { pattern ->
            val saved = ProfilePreferences.read(appContext, "routine_feedback_${pattern.id}")
            pattern.id to when (saved) {
                "CONFIRMED" -> RoutinePatternFeedback.CONFIRMED
                "DISMISSED" -> RoutinePatternFeedback.DISMISSED
                else -> RoutinePatternFeedback.UNREVIEWED
            }
        }
        val routinePatterns = RoutinePatternRecognizer.recognize(
            routineObservations, date, zone, feedback
        ).filter { it.feedback != RoutinePatternFeedback.DISMISSED }.take(3)
        val routineSummary = routinePatterns.takeIf { it.isNotEmpty() }?.joinToString("; ") { pattern ->
            val status = if (pattern.feedback == RoutinePatternFeedback.CONFIRMED) "confirmed routine"
                else "emerging pattern, not a fixed commitment"
            "${pattern.summary()} (${pattern.occurrenceCount} observations across ${pattern.distinctWeeks} weeks; $status)"
        }?.take(500)

        val facts = CoachContextFacts(
            goal = profileGoal,
            targetWeightKilograms = targetWeight,
            targetSessionsPerWeek = targetSessions,
            completedWorkoutsLastSevenDays = workouts.size,
            activeProgrammeNames = activeProgrammes,
            todayCaloriesKcal = food.takeIf { it.isNotEmpty() && !under18 }?.sumOf { it.energyKcal },
            todayProteinGrams = food.takeIf { it.isNotEmpty() && !under18 }?.sumOf { it.proteinGrams },
            todayCarbohydrateGrams = food.takeIf { it.isNotEmpty() && !under18 }?.sumOf { it.carbohydrateGrams },
            todayFatGrams = food.takeIf { it.isNotEmpty() && !under18 }?.sumOf { it.fatGrams },
            todayWaterMillilitres = water,
            latestWeightKilograms = weights.getOrNull(0)?.weightKilograms,
            latestWeightDate = weights.getOrNull(0)?.localDate,
            previousWeightKilograms = weights.getOrNull(1)?.weightKilograms,
            previousWeightDate = weights.getOrNull(1)?.localDate,
            recoveryDate = recovery?.localDate,
            recoveryReadiness = recovery?.readiness,
            energyLevel = recovery?.energyLevel,
            sorenessLevel = recovery?.sorenessLevel,
            painReported = recovery?.painReported,
            recoveryTrendSummary = recoveryTrend,
            workSituation = if (under18) null else ProfilePreferences.read(appContext, "work_situation", "Not set"),
            shiftPattern = if (under18) null else ProfilePreferences.read(appContext, "shift"),
            nextShift = if (under18) null else ProfilePreferences.read(appContext, "next_shift"),
            shiftStart = if (under18) null else ProfilePreferences.read(appContext, "shift_start"),
            shiftEnd = if (under18) null else ProfilePreferences.read(appContext, "shift_end"),
            availability = if (under18) null else ProfilePreferences.read(appContext, "availability")
        )
        return CoachContextSummaryFormatter.format(facts).copy(routineSummary = routineSummary)
    }
}
