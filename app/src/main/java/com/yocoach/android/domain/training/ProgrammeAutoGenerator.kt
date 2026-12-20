package com.yocoach.android.domain.training

import com.yocoach.android.data.local.entity.ExerciseEntity
import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity

/**
 * Builds a complete, editable programme from the offline exercise catalogue.
 * It never invents exercises: every prescription references a published catalogue ID.
 */
object ProgrammeAutoGenerator {
    private val allGroups = listOf("CHEST", "BACK", "SHOULDERS", "ARMS", "LEGS", "CORE")

    internal fun canonicalGroup(primaryMuscleGroup: String): String = when (primaryMuscleGroup.trim().uppercase()) {
        "GLUTES", "QUADS", "HAMSTRINGS", "CALVES" -> "LEGS"
        "BICEPS", "TRICEPS", "FOREARMS" -> "ARMS"
        "ABS", "ABDOMINALS" -> "CORE"
        else -> primaryMuscleGroup.trim().uppercase()
    }

    private fun splitFor(days: Int): List<List<String>> = when (days) {
        1 -> listOf(allGroups)
        2 -> listOf(
            listOf("CHEST", "BACK", "SHOULDERS", "ARMS"),
            listOf("LEGS", "CORE")
        )
        3 -> listOf(
            listOf("CHEST", "BACK", "LEGS"),
            listOf("SHOULDERS", "ARMS", "CORE"),
            listOf("CHEST", "BACK", "LEGS")
        )
        4 -> listOf(
            listOf("CHEST", "BACK", "SHOULDERS", "ARMS"),
            listOf("LEGS", "CORE"),
            listOf("CHEST", "BACK", "SHOULDERS", "ARMS"),
            listOf("LEGS", "CORE")
        )
        5 -> listOf(
            listOf("CHEST", "SHOULDERS", "ARMS"),
            listOf("BACK", "ARMS"),
            listOf("LEGS", "CORE"),
            listOf("CHEST", "BACK", "SHOULDERS"),
            listOf("LEGS", "CORE")
        )
        6 -> listOf(
            listOf("CHEST", "SHOULDERS", "ARMS"),
            listOf("BACK", "ARMS"),
            listOf("LEGS", "CORE"),
            listOf("CHEST", "SHOULDERS", "ARMS"),
            listOf("BACK", "ARMS"),
            listOf("LEGS", "CORE")
        )
        7 -> listOf(
            listOf("CHEST"),
            listOf("BACK"),
            listOf("LEGS"),
            listOf("SHOULDERS"),
            listOf("ARMS"),
            listOf("CORE"),
            listOf("CHEST", "BACK")
        )
        else -> throw IllegalArgumentException("Choose between 1 and 7 training days per week.")
    }

    fun generate(
        catalogue: List<ExerciseEntity>,
        daysPerWeek: Int,
        trainingLocation: String,
        goal: String,
        under18: Boolean = false
    ): List<ProgrammeExerciseEntity> {
        require(daysPerWeek in 1..7) { "Choose between 1 and 7 training days per week." }
        val canonicalLocation = TrainingLocationRules.normalise(trainingLocation)
        require(ProgrammeGoalRules.isAllowed(goal, under18)) { "Choose a training goal suitable for this profile." }

        val eligible = catalogue.asSequence()
            .filter { it.isPublished }
            .filter { !under18 || YouthExerciseSafetyPolicy.isApproved(it) }
            .filter { TrainingLocationRules.allowsExercise(canonicalLocation, it.equipment) }
            .sortedWith(compareBy<ExerciseEntity> { it.difficulty != "BEGINNER" }.thenBy { it.name })
            .toList()
        require(eligible.isNotEmpty()) {
            if (under18) "Youth exercise recommendations are unavailable until a qualified exercise professional approves the youth exercise allowlist."
            else if (canonicalLocation == TrainingLocationRules.HOME) "No published no-equipment exercises are available for a home programme."
            else "The exercise catalogue is empty. Load the offline exercise library and try again."
        }

        val byGroup = eligible.groupBy { canonicalGroup(it.primaryMuscleGroup) }
        val split = splitFor(daysPerWeek)
        val selected = mutableListOf<ProgrammeExerciseEntity>()
        val groupUseCount = mutableMapOf<String, Int>()
        val minReps = if (goal == "STRENGTH") 5 else 8
        val maxReps = if (goal == "STRENGTH") 8 else 12
        val sets = if (under18 || daysPerWeek == 7) 2 else 3
        val rest = if (goal == "STRENGTH") 120 else 90

        split.forEachIndexed { dayIndex, focusGroups ->
            val dayLabel = "Day ${dayIndex + 1}"
            val dayExercises = linkedMapOf<String, ExerciseEntity>()
            focusGroups.forEach { group ->
                val candidates = byGroup[group].orEmpty()
                if (candidates.isNotEmpty()) {
                    val offset = groupUseCount[group] ?: 0
                    val exercise = candidates[offset % candidates.size]
                    dayExercises.putIfAbsent(exercise.id, exercise)
                    groupUseCount[group] = offset + 1
                }
            }

            val targetCount = when {
                focusGroups.size == 1 -> 3
                focusGroups.size == 2 -> 3
                else -> minOf(5, focusGroups.size)
            }
            var cursor = 0
            while (dayExercises.size < targetCount && cursor < focusGroups.size * 3) {
                val group = focusGroups[cursor % focusGroups.size]
                val candidates = byGroup[group].orEmpty()
                if (candidates.isNotEmpty()) {
                    val offset = (groupUseCount[group] ?: 0) % candidates.size
                    val exercise = candidates[offset]
                    if (dayExercises.putIfAbsent(exercise.id, exercise) == null) {
                        groupUseCount[group] = (groupUseCount[group] ?: 0) + 1
                    }
                }
                cursor++
            }

            if (dayExercises.size < targetCount) {
                eligible.forEach { exercise ->
                    if (dayExercises.size < targetCount) dayExercises.putIfAbsent(exercise.id, exercise)
                }
            }

            require(dayExercises.isNotEmpty()) { "No suitable exercises are available for $dayLabel." }
            dayExercises.values.forEach { exercise ->
                selected += ProgrammeExerciseEntity(
                    id = "",
                    programmeId = "",
                    exerciseId = exercise.id,
                    sortOrder = selected.size,
                    dayLabel = dayLabel,
                    targetSets = sets,
                    minReps = minReps,
                    maxReps = maxReps,
                    restSeconds = rest,
                    targetWeightKilograms = null,
                    notes = when {
                        under18 -> "Use comfortable, technique-focused resistance with qualified supervision."
                        daysPerWeek == 7 && dayIndex == 6 -> "Keep this as a low-intensity technique/recovery session. Stop if pain or unusual fatigue occurs."
                        else -> null
                    }
                )
            }
        }
        return selected
    }
}
