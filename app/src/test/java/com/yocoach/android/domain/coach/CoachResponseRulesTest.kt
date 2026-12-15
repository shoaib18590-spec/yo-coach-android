package com.yocoach.android.domain.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CoachResponseRulesTest {
    @Test
    fun trimsValidReplyAndSuggestions() {
        val result = CoachResponseRules.validate(
            CoachAiReply(
                "  Here's your plan.  ",
                listOf(CoachSuggestedAction(" workout ", " Add a set ", " Review this with the user. "))
            )
        )
        assertEquals("Here's your plan.", result.content)
        assertEquals("Add a set", result.suggestions.single().title)
    }

    @Test
    fun rejectsEmptyAndOversizedReplies() {
        assertThrows(IllegalArgumentException::class.java) {
            CoachResponseRules.validate(CoachAiReply("  "))
        }
        assertThrows(IllegalArgumentException::class.java) {
            CoachResponseRules.validate(CoachAiReply("x".repeat(CoachResponseRules.MAX_REPLY_LENGTH + 1)))
        }
    }

    @Test
    fun rejectsTooManyOrMalformedSuggestions() {
        val tooMany = List(CoachResponseRules.MAX_SUGGESTIONS + 1) {
            CoachSuggestedAction("training", "Suggestion", "Needs approval.")
        }
        assertThrows(IllegalArgumentException::class.java) {
            CoachResponseRules.validate(CoachAiReply("Reply", tooMany))
        }
        assertThrows(IllegalArgumentException::class.java) {
            CoachResponseRules.validate(CoachAiReply("Reply", listOf(CoachSuggestedAction("", "Title", "Reason"))))
        }
    }

    @Test
    fun suggestionsHaveNoModelControlledApprovalOverride() {
        val suggestion = CoachSuggestedAction("nutrition", "Adjust portion", "This remains a proposal.")
        assertEquals("Adjust portion", CoachResponseRules.validate(CoachAiReply("Reply", listOf(suggestion))).suggestions.single().title)
    }
}
