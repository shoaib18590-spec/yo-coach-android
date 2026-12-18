package com.yocoach.android.ui.onboarding

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class OnboardingYouthSafeguardsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun underEighteenCannotContinueUntilGuardianReviewIsAcknowledged() {
        composeRule.setContent { OnboardingScreen(onComplete = {}) }

        composeRule.onNodeWithTag("onboarding-age").performTextInput("16")
        composeRule.onNodeWithTag("onboarding-continue").assertIsNotEnabled()
        composeRule.onNodeWithTag("onboarding-guardian-review").performClick()
        composeRule.onNodeWithTag("onboarding-continue").assertIsEnabled()
    }

    @Test
    fun adultDoesNotNeedGuardianReview() {
        composeRule.setContent { OnboardingScreen(onComplete = {}) }

        composeRule.onNodeWithTag("onboarding-age").performTextInput("18")
        composeRule.onAllNodesWithTag("onboarding-guardian-review").assertCountEquals(0)
        composeRule.onNodeWithTag("onboarding-continue").assertIsEnabled()
    }
}
