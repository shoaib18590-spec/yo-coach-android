package com.yocoach.android.domain.progress

import org.junit.Assert.assertEquals
import org.junit.Test

class TrainingVolumeCalculatorTest {
    @Test
    fun combinesDailyRowsIntoMondayStartingWeeks() {
        val result = TrainingVolumeCalculator.weeklySummaries(
            listOf(
                DailyTrainingVolume("2026-12-16", 1200.0, 8, 1),
                DailyTrainingVolume("2026-12-14", 800.0, 6, 1),
                DailyTrainingVolume("2026-12-21", 500.0, 4, 1)
            )
        )

        assertEquals(2, result.size)
        assertEquals("2026-12-14", result[0].weekStarting)
        assertEquals(2000.0, result[0].weightedVolumeKilograms, 0.001)
        assertEquals(14, result[0].completedSets)
        assertEquals(2, result[0].completedSessions)
        assertEquals("2026-12-21", result[1].weekStarting)
        assertEquals(500.0, result[1].weightedVolumeKilograms, 0.001)
    }

    @Test
    fun includesZeroWeeksBetweenRecordedTrainingWeeks() {
        val result = TrainingVolumeCalculator.weeklySummaries(
            listOf(
                DailyTrainingVolume("2026-12-14", 1000.0, 8, 1),
                DailyTrainingVolume("2026-12-28", 500.0, 4, 1)
            )
        )

        assertEquals(listOf("2026-12-14", "2026-12-21", "2026-12-28"), result.map { it.weekStarting })
        assertEquals(0.0, result[1].weightedVolumeKilograms, 0.001)
        assertEquals(0, result[1].completedSets)
        assertEquals(0, result[1].completedSessions)
    }

    @Test
    fun ignoresMalformedDatesAndClampsInvalidMetrics() {
        val result = TrainingVolumeCalculator.weeklySummaries(
            listOf(
                DailyTrainingVolume("not-a-date", 100.0, 2, 1),
                DailyTrainingVolume("2026-12-14", Double.NaN, -3, -1),
                DailyTrainingVolume("2026-12-15", -50.0, 5, 1)
            )
        )

        assertEquals(1, result.size)
        assertEquals("2026-12-14", result.single().weekStarting)
        assertEquals(0.0, result.single().weightedVolumeKilograms, 0.001)
        assertEquals(5, result.single().completedSets)
        assertEquals(1, result.single().completedSessions)
    }
}
