package com.yocoach.android.domain.training

import com.yocoach.android.data.local.entity.ExerciseEntity

/**
 * Fail-closed gate for exercise recommendations shown to users under 18.
 *
 * No exercise has yet been approved by a qualified youth-exercise professional
 * for this product, so the release allowlist is intentionally empty. Do not add
 * IDs here based only on engineering judgement or catalogue difficulty labels.
 * Populate this list only after a documented professional review.
 */
object YouthExerciseSafetyPolicy {
    private val APPROVED_EXERCISE_IDS: Set<String> = emptySet()

    fun isApproved(exercise: ExerciseEntity): Boolean =
        exercise.isPublished && exercise.id in APPROVED_EXERCISE_IDS

    fun filterApproved(exercises: List<ExerciseEntity>): List<ExerciseEntity> =
        exercises.filter(::isApproved)
}
