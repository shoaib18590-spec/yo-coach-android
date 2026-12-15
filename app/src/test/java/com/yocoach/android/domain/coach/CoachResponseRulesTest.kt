package com.yocoach.android.domain.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachResponseRulesTest {
    @Test
    fun acceptsBoundedResponseAndSuggestionsAsProposals() {
        val reply = CoachAiReply(
            content = "Try a lighter session today.",
            suggestions = listOf(
                CoachSuggestedAction("TRAINING", "Adjust today's session", "Reduce working sets.")
            )
        )
        assertEquals(reply, CoachResponseRules.validate(reply))
        // The action model intentionally has no provider-controlled approval flag.
        assertEquals(3, CoachSuggestedAction::class.java.declaredFields.count {
            !it.isSynthetic && it.name != "Companion"
        })
    }

    @Test
    fun rejectsBlankOversizedAndExcessiveSuggestions() {
        assertTrue(runCatching {
            CoachResponseRules.validate(CoachAiReply("  "))
        }.isFailure)
        assertTrue(runCatching {
            CoachResponseRules.validate(CoachAiReply("x".repeat(4_001)))
        }.isFailure)
        assertTrue(runCatching {
            CoachResponseRules.validate(
                CoachAiReply("Hello", List(6) { CoachSuggestedAction("TRAINING", "Plan", "Reason") })
            )
        }.isFailure)
    }

    @Test
    fun rejectsMalformedSuggestionFields() {
        assertTrue(runCatching {
            CoachResponseRules.validate(
                CoachAiReply("Hello", listOf(CoachSuggestedAction("", "Plan", "Reason")))
            )
        }.isFailure)
        assertTrue(runCatching {
            CoachResponseRules.validate(
                CoachAiReply("Hello", listOf(CoachSuggestedAction("TRAINING", " ", "Reason")))
            )
        }.isFailure)
    }
}
