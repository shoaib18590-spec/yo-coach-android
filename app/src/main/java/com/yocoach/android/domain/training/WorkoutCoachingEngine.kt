package com.yocoach.android.domain.training

import com.yocoach.android.domain.schedule.WorkContextRules
import java.util.Locale

enum class CoachingGoal {
    MUSCLE_BUILDING, FAT_LOSS, STRENGTH, CARDIO_FITNESS, GENERAL_FITNESS, UNSPECIFIED
}

data class WorkoutCoachingBrief(
    val goal: CoachingGoal,
    val goalGuidance: String,
    val scheduleContext: WorkoutRecommendationContext,
    val progressionDecision: LoadDecision,
    val recommendationGuidance: String,
    val requiresUserApproval: Boolean
)

/**
 * Deterministic orchestration layer for workout coaching.
 * It assembles trusted local facts and safety gates; it does not generate or
 * apply a programme change. A future AI provider can consume this brief.
 */
object WorkoutCoachingEngine {
    fun buildBrief(
        goalValue: String?,
        workContext: WorkContextRules.Context,
        recentSessions: List<SessionPerformanceEvidence>,
        recoveryReadiness: RecoveryReadiness,
        currentPainReported: Boolean = false,
        currentEnergyLevel: Int? = null,
        currentSorenessLevel: Int? = null,
        bodyGoalValue: String? = null
    ): WorkoutCoachingBrief {
        val normalizedPrimaryGoal = goalValue?.trim()?.uppercase(Locale.ROOT)?.replace(' ', '_')
        val primaryGoalIsGeneral = normalizedPrimaryGoal.isNullOrBlank() || normalizedPrimaryGoal?.let { it in setOf(
            "GENERAL_FITNESS", "FITNESS", "MAINTAIN", "HEALTHY_HABITS", "BUILD_HEALTHY_HABITS", "NOT_SET"
        ) } == true
        val selectedBodyGoal = bodyGoalValue?.trim()?.takeIf {
            it.isNotEmpty() && !it.equals("Not set", ignoreCase = true)
        }
        val selectedGoal = if (primaryGoalIsGeneral) selectedBodyGoal ?: goalValue else goalValue
        val goal = when (selectedGoal?.trim()?.uppercase(Locale.ROOT)?.replace(' ', '_')) {
            "MUSCLE_BUILDING", "BUILD_MUSCLE", "MUSCLE_GAIN" -> CoachingGoal.MUSCLE_BUILDING
            "FAT_LOSS", "WEIGHT_LOSS", "LOSE_WEIGHT" -> CoachingGoal.FAT_LOSS
            "STRENGTH", "BUILD_STRENGTH" -> CoachingGoal.STRENGTH
            "CARDIO_FITNESS", "CARDIO", "IMPROVE_ENDURANCE", "ENDURANCE" -> CoachingGoal.CARDIO_FITNESS
            "GENERAL_FITNESS", "FITNESS", "HEALTHY_HABITS", "BUILD_HEALTHY_HABITS", "MAINTAIN" -> CoachingGoal.GENERAL_FITNESS
            "RECOMPOSITION" -> CoachingGoal.MUSCLE_BUILDING
            else -> CoachingGoal.UNSPECIFIED
        }
        val goalGuidance = when (goal) {
            CoachingGoal.MUSCLE_BUILDING -> "Prioritise progressive resistance training, adequate recovery and sustainable muscle-building volume."
            CoachingGoal.FAT_LOSS -> "Support sustainable fat loss while preserving strength and muscle with resistance training and recoverable activity."
            CoachingGoal.STRENGTH -> "Prioritise consistent, technically sound strength work with adequate rest between demanding sessions."
            CoachingGoal.CARDIO_FITNESS -> "Prioritise gradual, recoverable cardiovascular progression while retaining appropriate strength work."
            CoachingGoal.GENERAL_FITNESS -> "Balance strength, cardiovascular fitness, mobility and consistency."
            CoachingGoal.UNSPECIFIED -> "The primary goal is not clear. Do not invent one; ask only when it is needed to tailor a programme."
        }
        val schedule = WorkoutRecommendationContextBuilder.build(workContext)
        val recoveryConcern = RecoveryReadinessRules.hasProgressionConcern(currentEnergyLevel, currentSorenessLevel)
        val progression = when {
            currentPainReported -> LoadDecision.REVIEW_RECOVERY_OR_TECHNIQUE
            recoveryConcern -> LoadDecision.HOLD
            else -> TrainingDecisionRules.evaluateLoadProgression(recentSessions, recoveryReadiness)
        }
        val progressionText = when {
            currentPainReported ->
                "Do not recommend a load increase while pain is reported. Review the affected area, recovery or technique first. Pain should prompt appropriate caution and, where needed, qualified clinical advice."
            recoveryConcern ->
                "The check-in reports low energy or high soreness. Hold load progression today and consider how the user feels before suggesting a demanding session. Do not diagnose, assume injury, or change the programme without explicit approval."
            else -> when (progression) {
            LoadDecision.CONSIDER_INCREASE ->
                "Two recent successful sessions and ready recovery allow an increase to be considered. Check exercise-specific performance and technique, explain the proposed change, and obtain explicit user approval before applying anything."
            LoadDecision.REVIEW_RECOVERY_OR_TECHNIQUE ->
                "Do not recommend a load increase. Review reported pain, recovery or technique first. Pain should prompt appropriate caution and, where needed, qualified clinical advice."
            LoadDecision.HOLD ->
                "Hold current prescribed loads for now. More successful performance evidence and confirmed readiness are needed before considering progression."
            }
        }
        val recommendation = listOf(
            goalGuidance,
            schedule.coachingInstructions,
            progressionText,
            "Treat schedule and fatigue as context, not as proof of fitness or effort. Never change the user's programme, sets, reps or weights without explicit approval."
        ).joinToString(" ")
        return WorkoutCoachingBrief(
            goal = goal,
            goalGuidance = goalGuidance,
            scheduleContext = schedule,
            progressionDecision = progression,
            recommendationGuidance = recommendation,
            requiresUserApproval = progression == LoadDecision.CONSIDER_INCREASE
        )
    }
}
