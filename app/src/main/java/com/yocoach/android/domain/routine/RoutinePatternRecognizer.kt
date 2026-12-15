package com.yocoach.android.domain.routine

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

enum class RoutineActivityType { WORKOUT, FOOD_LOG, HYDRATION }
enum class RoutinePatternFeedback { UNREVIEWED, CONFIRMED, DISMISSED }

data class RoutineObservation(
    val activityType: RoutineActivityType,
    val occurredAtEpochMillis: Long
)

data class RoutinePattern(
    val id: String,
    val activityType: RoutineActivityType,
    val weekday: DayOfWeek,
    val twoHourWindowStart: Int,
    val occurrenceCount: Int,
    val distinctWeeks: Int,
    val lastOccurredAtEpochMillis: Long,
    val confidence: Double,
    val feedback: RoutinePatternFeedback
) {
    val timeWindowLabel: String
        get() = "%02d:00–%02d:00".format(
            Locale.ROOT,
            twoHourWindowStart,
            (twoHourWindowStart + 2) % 24
        )

    fun summary(locale: Locale = Locale.getDefault()): String {
        val day = weekday.getDisplayName(TextStyle.SHORT, locale)
        val activity = when (activityType) {
            RoutineActivityType.WORKOUT -> "workouts"
            RoutineActivityType.FOOD_LOG -> "food logging"
            RoutineActivityType.HYDRATION -> "water logging"
        }
        return "$activity often happens on $day around $timeWindowLabel"
    }
}

/**
 * Finds repeat behaviour from local activity timestamps. A pattern needs at
 * least three separate dates across three separate calendar weeks in the
 * trailing 28-day window. Single events and short-lived bursts are not habits.
 *
 * Feedback is supplied by the caller so a future UI/storage layer can preserve
 * user corrections without the recognizer silently overriding them.
 */
object RoutinePatternRecognizer {
    private const val WINDOW_DAYS = 28
    private const val MIN_OCCURRENCES = 3
    private const val MIN_DISTINCT_WEEKS = 3

    private data class BucketKey(
        val activityType: RoutineActivityType,
        val weekday: DayOfWeek,
        val twoHourWindowStart: Int
    )

    fun recognize(
        observations: List<RoutineObservation>,
        today: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault(),
        feedbackByPatternId: Map<String, RoutinePatternFeedback> = emptyMap()
    ): List<RoutinePattern> {
        val startDate = today.minusDays(WINDOW_DAYS - 1L)
        val weekFields = WeekFields.ISO
        val grouped = observations.asSequence()
            .filter { it.occurredAtEpochMillis >= 0L }
            .mapNotNull { observation ->
                val dateTime = runCatching {
                    Instant.ofEpochMilli(observation.occurredAtEpochMillis).atZone(zoneId)
                }.getOrNull() ?: return@mapNotNull null
                val date = dateTime.toLocalDate()
                if (date.isBefore(startDate) || date.isAfter(today)) return@mapNotNull null
                val bucketStart = (dateTime.hour / 2) * 2
                val key = BucketKey(observation.activityType, date.dayOfWeek, bucketStart)
                Triple(key, date, observation.occurredAtEpochMillis)
            }
            .groupBy { it.first }

        return grouped.mapNotNull { (key, values) ->
            val distinctDates = values.map { it.second }.distinct()
            val distinctWeeks = distinctDates.map { date ->
                date.get(weekFields.weekBasedYear()) to date.get(weekFields.weekOfWeekBasedYear())
            }.distinct().size
            if (distinctDates.size < MIN_OCCURRENCES || distinctWeeks < MIN_DISTINCT_WEEKS) {
                return@mapNotNull null
            }
            val id = "${key.activityType.name}:${key.weekday.name}:${key.twoHourWindowStart}"
            val feedback = feedbackByPatternId[id] ?: RoutinePatternFeedback.UNREVIEWED
            if (feedback == RoutinePatternFeedback.DISMISSED) return@mapNotNull null
            val confidence = (distinctDates.size.coerceAtMost(4) / 4.0)
                .coerceAtLeast(0.0).coerceAtMost(1.0)
            RoutinePattern(
                id = id,
                activityType = key.activityType,
                weekday = key.weekday,
                twoHourWindowStart = key.twoHourWindowStart,
                occurrenceCount = distinctDates.size,
                distinctWeeks = distinctWeeks,
                lastOccurredAtEpochMillis = values.maxOf { it.third },
                confidence = confidence,
                feedback = feedback
            )
        }.sortedWith(
            compareByDescending<RoutinePattern> { it.occurrenceCount }
                .thenByDescending { it.lastOccurredAtEpochMillis }
        )
    }
}
