package com.yocoach.android.domain.nutrition

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FoodPredictionParserTest {
    @Test
    fun ranksUnsignedScoresAndSkipsBackground() {
        val labels = listOf("__background__", "Chicken karahi", "Apple pie", "Lamb bhuna")
        val scores = byteArrayOf(250.toByte(), 90.toByte(), 230.toByte(), 160.toByte())

        val result = FoodPredictionParser.parse(scores, labels, topK = 3)

        assertEquals(listOf("Apple pie", "Lamb bhuna", "Chicken karahi"), result.map { it.label })
        assertEquals(90, result.first().scorePercent)
    }

    @Test
    fun limitsResultsToRequestedTopK() {
        val result = FoodPredictionParser.parse(
            byteArrayOf(20, 80, 120, 40),
            listOf("__background__", "A", "B", "C"),
            topK = 1
        )
        assertEquals(listOf("B"), result.map { it.label })
    }

    @Test
    fun rejectsMismatchedScoresAndLabels() {
        assertThrows(IllegalArgumentException::class.java) {
            FoodPredictionParser.parse(byteArrayOf(1), listOf("one", "two"))
        }
    }

    @Test
    fun rejectsInvalidTopK() {
        assertThrows(IllegalArgumentException::class.java) {
            FoodPredictionParser.parse(byteArrayOf(1), listOf("one"), topK = 0)
        }
    }
}
