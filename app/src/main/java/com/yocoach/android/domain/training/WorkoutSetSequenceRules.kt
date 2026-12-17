package com.yocoach.android.domain.training

import com.yocoach.android.data.local.entity.WorkoutSetEntity

object WorkoutSetSequenceRules {
    fun ordered(sets: List<WorkoutSetEntity>): List<WorkoutSetEntity> =
        sets.sortedBy { it.setNumber }

    fun nextIncomplete(sets: List<WorkoutSetEntity>): WorkoutSetEntity? =
        ordered(sets).firstOrNull { !it.isCompleted }
}
