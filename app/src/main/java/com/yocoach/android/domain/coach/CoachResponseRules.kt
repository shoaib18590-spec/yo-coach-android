package com.yocoach.android.domain.coach

/**
 * Validates untrusted model output structure and size before display or storage.
 * This is not semantic safety moderation; prompt instructions alone are not a
 * release-grade response-safety control.
 */
object CoachResponseRules {
    const val MAX_REPLY_LENGTH = 4_000
    const val MAX_SUGGESTIONS = 5
    const val MAX_SUGGESTION_TITLE_LENGTH = 120
    const val MAX_SUGGESTION_EXPLANATION_LENGTH = 600
    const val MAX_SUGGESTION_TYPE_LENGTH = 40

    fun validate(reply: CoachAiReply): CoachAiReply {
        val content = reply.content.trim()
        require(content.isNotEmpty()) { "The coach returned an empty response." }
        require(content.length <= MAX_REPLY_LENGTH) { "The coach response was too long." }
        require(reply.suggestions.size <= MAX_SUGGESTIONS) { "The coach returned too many suggestions." }
        val safeSuggestions = reply.suggestions.map { suggestion ->
            val type = suggestion.type.trim()
            val title = suggestion.title.trim()
            val explanation = suggestion.explanation.trim()
            require(type.isNotEmpty() && type.length <= MAX_SUGGESTION_TYPE_LENGTH) {
                "A coach suggestion has an invalid type."
            }
            require(title.isNotEmpty() && title.length <= MAX_SUGGESTION_TITLE_LENGTH) {
                "A coach suggestion has an invalid title."
            }
            require(explanation.isNotEmpty() && explanation.length <= MAX_SUGGESTION_EXPLANATION_LENGTH) {
                "A coach suggestion has an invalid explanation."
            }
            CoachSuggestedAction(type, title, explanation)
        }
        return CoachAiReply(content, safeSuggestions)
    }
}
