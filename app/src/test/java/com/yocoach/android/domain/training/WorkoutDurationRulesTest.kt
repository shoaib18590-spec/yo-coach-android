package com.yocoach.android.domain.training

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutDurationRulesTest {
    @Test fun computesElapsedTimeFromSavedStartTimestamp() {
        assertEquals(0L, WorkoutDurationRules.elapsedSeconds(10_000L, 10_000L))
        assertEquals(125L, WorkoutDurationRules.elapsedSeconds(10_000L, 135_999L))
    }

    @Test fun excludesCompletedPauseIntervals() {
        assertEquals(480L, WorkoutDurationRules.elapsedSeconds(10_000L, 610_000L, 120_000L))
    }

    @Test fun excludesTheCurrentlyOpenPauseInterval() {
        assertEquals(60L, WorkoutDurationRules.elapsedSeconds(10_000L, 190_000L, 0L, 70_000L))
    }

    @Test fun supportsMultiplePauseResumeCyclesThroughAccumulatedPauseTime() {
        assertEquals(225L, WorkoutDurationRules.elapsedSeconds(10_000L, 310_000L, 75_000L))
    }

    @Test fun durationAtPausedCompletionExcludesTheEntireFinalPause() {
        // Start 10s, first pause 70s, resume 130s, final pause 190s,
        // complete while paused at 250s. Active time is 60s + 60s.
        assertEquals(120L, WorkoutDurationRules.elapsedSeconds(10_000L, 250_000L, 60_000L, 190_000L))
    }

    @Test fun doesNotProduceNegativeDurationWhenClockMovesBackwards() {
        assertEquals(0L, WorkoutDurationRules.elapsedSeconds(20_000L, 10_000L))
    }

    @Test fun rejectsInvalidTimestampsSafely() {
        assertEquals(0L, WorkoutDurationRules.elapsedSeconds(0L, 10_000L))
        assertEquals(0L, WorkoutDurationRules.elapsedSeconds(10_000L, -1L))
        assertEquals(0L, WorkoutDurationRules.elapsedSeconds(10_000L, 20_000L, -1L))
    }
}
