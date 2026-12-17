package com.yocoach.android.domain.coach

/**
 * Runtime release gate for outbound AI requests. Keep false until provider terms,
 * UK data-protection design, safeguarding and cost controls have been reviewed.
 */
object CoachAiReleasePolicy {
    const val ENABLED = false
}
