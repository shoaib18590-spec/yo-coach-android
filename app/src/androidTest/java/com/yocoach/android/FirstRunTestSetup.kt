package com.yocoach.android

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
    // MainActivity deliberately shows the branded splash before composing onboarding or
    // navigation. Wait for that transition so tests never inspect or tap an empty splash tree.
    waitUntil(10_000) {
        onAllNodesWithTag("startup-splash").fetchSemanticsNodes().isEmpty()
    }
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
