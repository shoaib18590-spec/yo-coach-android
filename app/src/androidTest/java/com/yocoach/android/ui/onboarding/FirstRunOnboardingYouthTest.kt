package com.yocoach.android.ui.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FirstRunOnboardingYouthTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun underEighteenMustReadSafetyGuidanceAndCannotSkipSetup() {
        composeRule.setContent {
            FirstRunOnboarding(age = 14, onFinished = {})
        }

        assertTrue(composeRule.onAllNodesWithText("Skip preferences").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("Where will you train?").assertIsDisplayed()
        composeRule.onNodeWithText("Continue").performClick()

        composeRule.onNodeWithText("A safe start matters").assertIsDisplayed()
        composeRule.onNodeWithText("Finish setup").assertIsNotEnabled()
        composeRule.onAllNodes(isToggleable()).onFirst().performClick()
        composeRule.onNodeWithText("Finish setup").assertIsEnabled()
    }
}


class FirstRunOnboardingAdultSafetyTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun skippingOptionalPreferencesStillRequiresSafetyAcknowledgement() {
        var finished = false
        composeRule.setContent {
            FirstRunOnboarding(age = 18, onFinished = { finished = true })
        }

        composeRule.onNodeWithText("Skip preferences").performClick()
        composeRule.onNodeWithText("A safe start matters").assertIsDisplayed()
        composeRule.onNodeWithText("Finish setup").assertIsNotEnabled()
        composeRule.onAllNodes(isToggleable()).onFirst().performClick()
        composeRule.onNodeWithText("Finish setup").assertIsEnabled()
        composeRule.onNodeWithText("Finish setup").performClick()
        assertTrue(finished)
    }
}
