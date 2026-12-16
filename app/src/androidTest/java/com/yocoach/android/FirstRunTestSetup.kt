package com.yocoach.android

import androidx.compose.ui.test.fetchSemanticsNodes
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.ComposeContentTestRule

/** Completes the adult and AI setup screens when an instrumentation test gets a fresh install. */
fun ComposeContentTestRule.completeFirstRunSetupIfNeeded() {
    if (onAllNodesWithTag("onboarding-age").fetchSemanticsNodes().isNotEmpty()) {
        onNodeWithTag("onboarding-age").performTextInput("36")
        onNodeWithTag("onboarding-continue").performClick()
        onNodeWithTag("onboarding-continue").performClick()
        onNodeWithTag("onboarding-complete").performClick()
    }
    if (onAllNodesWithText("Save and continue").fetchSemanticsNodes().isNotEmpty()) {
        onNodeWithText("Save and continue").performScrollTo().performClick()
    }
}
