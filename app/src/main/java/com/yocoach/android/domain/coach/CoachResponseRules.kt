package com.yocoach.android.domain.coach

/**
 * Validates untrusted model output before it is shown or persisted.
 * Suggested actions remain proposals and are never executable without app-side approval.
 */
object CoachResponseRules {
    const val MAX_RESPONSE_LENGTH = 4_000
    const val MAX_SUGGESTIONS = 5
    const val MAX_ACTION_TYPE_LENGTH = 40
    const val MAX_ACTION_TITLE_LENGTH = 100
    const val MAX_ACTION_EXPLANATION_LENGTH = 500

    fun validate(reply: CoachAiReply): CoachAiReply {
        require(reply.content.isNotBlank()) { "The coach returned an empty response." }
        require(reply.content.length <= MAX_RESPONSE_LENGTH) {
            "The coach response is longer than the supported limit."
        }
        require(reply.suggestions.size <= MAX_SUGGESTIONS) {
            "The coach returned too many suggestions."
        }
        reply.suggestions.forEach { action ->
            require(action.type.isNotBlank() && action.type.length <= MAX_ACTION_TYPE_LENGTH) {
                "A suggested action has an invalid type."
            }
            require(action.title.isNotBlank() && action.title.length <= MAX_ACTION_TITLE_LENGTH) {
                "A suggested action has an invalid title."
            }
            require(action.explanation.isNotBlank() &&
                action.explanation.length <= MAX_ACTION_EXPLANATION_LENGTH
            ) { "A suggested action has an invalid explanation." }
        }
        return reply
    }
}
