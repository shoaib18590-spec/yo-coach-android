package com.yocoach.android.ui.onboarding

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AdultAgeGateTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rejectsUnderageAndRequiresGuardianReviewForMinor() {
        var confirmedAge: Int? = null
        var guardianAcknowledged = false
        composeRule.setContent {
            AdultAgeGate { age, guardian ->
                confirmedAge = age
                guardianAcknowledged = guardian
            }
        }

        val ageField = composeRule.onNodeWithTag("age-gate-age")
        ageField.performTextInput("13")
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("Yo! Coach is available to people aged 14 to 120.").assertIsDisplayed()
        composeRule.runOnIdle { assertNull(confirmedAge) }

        ageField.performTextClearance()
        ageField.performTextInput("14")
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("Please ask a parent or guardian to review Yo! Coach and confirm before continuing.")
            .assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(null, confirmedAge) }

        composeRule.onNodeWithTag("age-gate-guardian-review").performClick()
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.runOnIdle {
            assertEquals(14, confirmedAge)
            assertTrue(guardianAcknowledged)
        }
    }

    @Test
    fun adultsCanContinueWithoutGuardianAcknowledgement() {
        var confirmedAge: Int? = null
        var guardianAcknowledged = false
        composeRule.setContent {
            AdultAgeGate { age, guardian ->
                confirmedAge = age
                guardianAcknowledged = guardian
            }
        }
        composeRule.onNodeWithTag("age-gate-age").performTextInput("18")
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.runOnIdle {
            assertEquals(18, confirmedAge)
            assertTrue(guardianAcknowledged)
        }
        composeRule.onAllNodesWithTag("age-gate-guardian-review").assertCountEquals(0)
    }
}
