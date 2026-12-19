package com.yocoach.android.domain.coach

import java.util.Locale

/** Bounded factual summaries from local records. Never includes free-form diary notes or photo paths. */
data class CoachContextFacts(
    val goal: String? = null,
    val targetWeightKilograms: Double? = null,
    val targetSessionsPerWeek: Int? = null,
    val completedWorkoutsLastSevenDays: Int? = null,
    val activeProgrammeNames: List<String> = emptyList(),
    val trainingLocation: String? = null,
    val todayCaloriesKcal: Double? = null,
    val todayProteinGrams: Double? = null,
    val todayCarbohydrateGrams: Double? = null,
    val todayFatGrams: Double? = null,
    val lastSevenDaysCaloriesKcal: Double? = null,
    val lastSevenDaysProteinGrams: Double? = null,
    val lastSevenDaysCarbohydrateGrams: Double? = null,
    val lastSevenDaysFatGrams: Double? = null,
    val lastSevenDaysFoodDays: Int? = null,
    val todayWaterMillilitres: Int? = null,
    val lastSevenDaysWaterMillilitres: Long? = null,
    val lastSevenDaysHydrationDays: Int? = null,
    val latestWeightKilograms: Double? = null,
    val latestWeightDate: String? = null,
    val previousWeightKilograms: Double? = null,
    val previousWeightDate: String? = null,
    val recoveryDate: String? = null,
    val recoveryReadiness: String? = null,
    val energyLevel: Int? = null,
    val sorenessLevel: Int? = null,
    val painReported: Boolean? = null,
    val recoveryTrendSummary: String? = null,
    val workSituation: String? = null,
    val shiftPattern: String? = null,
    val nextShift: String? = null,
    val shiftStart: String? = null,
    val shiftEnd: String? = null,
    val availability: String? = null
)

object CoachContextSummaryFormatter {
    fun format(facts: CoachContextFacts): CoachUserContext {
        val goal = buildList {
            facts.goal?.takeIf { it.isNotBlank() }?.let { add("Main goal: ${it.take(100)}.") }
            facts.targetWeightKilograms?.takeIf { it.isFinite() && it in 20.0..500.0 }
                ?.let { add("Target weight: ${number(it)} kg.") }
            facts.targetSessionsPerWeek?.takeIf { it in 0..14 }
                ?.let { add("Target workouts: $it per week.") }
        }.joinToString(" ").ifBlank { null }

        val progress = buildList {
            facts.latestWeightKilograms?.takeIf { it.isFinite() && it in 20.0..500.0 }?.let {
                add("Latest logged weight: ${number(it)} kg${facts.latestWeightDate?.let { date -> " ($date)" }.orEmpty()}.")
            }
            facts.previousWeightKilograms?.takeIf { it.isFinite() && it in 20.0..500.0 }?.let {
                add("Previous logged weight: ${number(it)} kg${facts.previousWeightDate?.let { date -> " ($date)" }.orEmpty()}.")
            }
            val latest = facts.latestWeightKilograms?.takeIf { it.isFinite() && it in 20.0..500.0 }
            val previous = facts.previousWeightKilograms?.takeIf { it.isFinite() && it in 20.0..500.0 }
            if (latest != null && previous != null) add("Difference between these entries: ${number(latest - previous)} kg.")
        }.joinToString(" ").ifBlank { null }

        val training = buildList {
            facts.completedWorkoutsLastSevenDays?.takeIf { it >= 0 }
                ?.let { add("$it completed workout(s) in the last 7 days.") }
            val names = facts.activeProgrammeNames.map { it.trim().take(80) }
                .filter { it.isNotBlank() }.distinct().take(4)
            if (names.isNotEmpty()) add("Active programmes: ${names.joinToString(", ")}.")
            when (facts.trainingLocation?.uppercase(Locale.ROOT)) {
                "HOME" -> add("Training environment: home workouts with no equipment assumed; recommend bodyweight movements only.")
                "GYM" -> add("Training environment: gym equipment is available.")
                "OTHER" -> add("Training environment: other; check available equipment before recommending exercises.")
            }
            facts.targetSessionsPerWeek?.takeIf { it in 0..14 }
                ?.let { add("Weekly target: $it session(s).") }
        }.joinToString(" ").ifBlank { null }

        val nutrition = if (listOf(facts.todayCaloriesKcal, facts.todayProteinGrams,
                facts.todayCarbohydrateGrams, facts.todayFatGrams)
                .any { it?.isFinite() == true && it >= 0.0 }) {
            buildList {
                add("Today's logged intake:")
                facts.todayCaloriesKcal?.takeIf { it.isFinite() && it >= 0.0 }?.let { add("${number(it)} kcal") }
                facts.todayProteinGrams?.takeIf { it.isFinite() && it >= 0.0 }?.let { add("${number(it)} g protein") }
                facts.todayCarbohydrateGrams?.takeIf { it.isFinite() && it >= 0.0 }?.let { add("${number(it)} g carbohydrate") }
                facts.todayFatGrams?.takeIf { it.isFinite() && it >= 0.0 }?.let { add("${number(it)} g fat") }
            }.joinToString(", ")
        } else null

        val nutritionWithWeekly = run {
            val weeklyValues = listOf(
                facts.lastSevenDaysCaloriesKcal,
                facts.lastSevenDaysProteinGrams,
                facts.lastSevenDaysCarbohydrateGrams,
                facts.lastSevenDaysFatGrams
            )
            val weeklyHasValues = weeklyValues.any { it?.isFinite() == true && it >= 0.0 }
            when {
                !weeklyHasValues -> nutrition
                else -> {
                    val weekly = buildList {
                        facts.lastSevenDaysCaloriesKcal?.takeIf { it.isFinite() && it >= 0.0 }?.let { add("${number(it)} kcal") }
                        facts.lastSevenDaysProteinGrams?.takeIf { it.isFinite() && it >= 0.0 }?.let { add("${number(it)} g protein") }
                        facts.lastSevenDaysCarbohydrateGrams?.takeIf { it.isFinite() && it >= 0.0 }?.let { add("${number(it)} g carbohydrate") }
                        facts.lastSevenDaysFatGrams?.takeIf { it.isFinite() && it >= 0.0 }?.let { add("${number(it)} g fat") }
                    }.joinToString(", ")
                    val days = facts.lastSevenDaysFoodDays?.takeIf { it in 1..7 }
                    listOfNotNull(
                        nutrition ?: "No food logged today.",
                        "Last 7 days" + (days?.let { " across $it logged day(s)" } ?: "") + ": " + weekly + "."
                    ).joinToString(" ")
                }
            }
        }

        val hydration = buildList {
            facts.todayWaterMillilitres?.takeIf { it >= 0 }?.let { add("Water logged today: $it ml.") }
            facts.lastSevenDaysWaterMillilitres?.takeIf { it >= 0L }?.let { total ->
                val days = facts.lastSevenDaysHydrationDays?.takeIf { it in 1..7 }
                add("Water logged in the last 7 days" +
                    (days?.let { " across $it logged day(s)" } ?: "") +
                    ": $total ml.")
            }
        }.joinToString(" ").ifBlank { null }

        val recovery = buildList {
            facts.recoveryDate?.takeIf { it.isNotBlank() }?.let { add("Latest check-in: $it.") }
            facts.recoveryReadiness?.takeIf { it in setOf("READY", "NOT_READY", "UNKNOWN") }
                ?.let { add("Readiness: ${it.lowercase(Locale.ROOT)}.") }
            facts.energyLevel?.takeIf { it in 1..5 }?.let { add("Energy: $it/5.") }
            facts.sorenessLevel?.takeIf { it in 1..5 }?.let { add("Soreness: $it/5.") }
            facts.painReported?.let { add(if (it) "Pain was reported." else "No pain reported.") }
            facts.recoveryTrendSummary?.takeIf { it.isNotBlank() }?.let { add(it.take(240)) }
        }.joinToString(" ").ifBlank { null }

        val situation = facts.workSituation?.trim().orEmpty()
        val schedule = if (situation.isBlank() || situation == "Not set" || situation == "Not working") null
        else buildList {
            add("Work situation: ${situation.take(80)}.")
            facts.shiftPattern?.takeIf { it.isNotBlank() }?.let { add("Pattern: ${it.take(100)}.") }
            facts.nextShift?.takeIf { it.isNotBlank() && it != "Not set" }?.let { add("Current/next shift: ${it.take(80)}.") }
            facts.shiftStart?.takeIf { it.isNotBlank() }?.let { add("Shift starts: ${it.take(5)}.") }
            facts.shiftEnd?.takeIf { it.isNotBlank() }?.let { add("Shift ends: ${it.take(5)}.") }
            facts.availability?.takeIf { it.isNotBlank() }?.let { add("Availability: ${it.take(100)}.") }
        }.joinToString(" ").ifBlank { null }

        return CoachUserContext(
            goal = goal,
            progressSummary = progress,
            trainingSummary = training,
            nutritionSummary = nutritionWithWeekly,
            hydrationSummary = hydration,
            recoverySummary = recovery,
            scheduleSummary = schedule
        )
    }

    private fun number(value: Double): String = String.format(Locale.ROOT, "%.1f", value)
}
