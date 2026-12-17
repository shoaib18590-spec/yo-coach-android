package com.yocoach.android.ui.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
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
    fun rejectsAgeBelowFourteenAndAcceptsFourteen() {
        var confirmedAge: Int? = null
        var guardianAcknowledged = false

        composeRule.setContent {
            AdultAgeGate(onAgeConfirmed = { confirmed, guardian -> confirmedAge = confirmed; guardianAcknowledged = guardian })
        }

        val ageField = composeRule.onNode(hasSetTextAction())
        ageField.performTextInput("13")
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("Yo! Coach is available to people aged 14 to 120.")
            .assertIsDisplayed()
        composeRule.runOnIdle { assertNull(confirmedAge) }

        ageField.performTextClearance()
        ageField.performTextInput("14")
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("Please ask a parent or guardian to review Yo! Coach and confirm before continuing.")
            .assertIsDisplayed()
        composeRule.runOnIdle { assertNull(confirmedAge) }
        composeRule.onNode(isToggleable()).performClick()
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.runOnIdle {
            assertEquals(14, confirmedAge)
            assertTrue(guardianAcknowledged)
        }
    }

    @Test
    fun ageGateClearlyExplainsUnderEighteenSafeguards() {
        composeRule.setContent {
            AdultAgeGate(onAgeConfirmed = { _, _ -> })
        }

        composeRule.onNodeWithText(
            "Yo! Coach is available to people aged 14 and over. If you are under 18, involve a parent or guardian before using fitness, nutrition or wellbeing features. This acknowledgement is not identity verification."
        ).assertIsDisplayed()
    }
}
