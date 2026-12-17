package com.yocoach.android.ui.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AdultAgeGateTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rejectsAgeBelowFourteenAndAcceptsFourteen() {
        var confirmedAge: Int? = null

        composeRule.setContent {
            AdultAgeGate(onAgeConfirmed = { confirmedAge = it })
        }

        val ageField = composeRule.onAllNodes(hasSetTextAction()).onFirst()
        ageField.performTextInput("13")
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("Yo! Coach is available to people aged 14 to 120.")
            .assertIsDisplayed()
        composeRule.runOnIdle { assertNull(confirmedAge) }

        ageField.performTextClearance()
        ageField.performTextInput("14")
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.runOnIdle { assertEquals(14, confirmedAge) }
    }

    @Test
    fun ageGateClearlyExplainsUnderEighteenSafeguards() {
        composeRule.setContent {
            AdultAgeGate(onAgeConfirmed = {})
        }

        composeRule.onNodeWithText(
            "Yo! Coach is available to people aged 14 and over. If you are under 18, involve a parent or guardian before using fitness, nutrition or wellbeing features. This is a self-declaration, not identity verification or parental consent."
        ).assertIsDisplayed()
    }
}
