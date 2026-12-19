package com.yocoach.android.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.yocoach.android.domain.eligibility.AgeEligibility

@Composable
fun AdultAgeGate(
    initialAge: String = "",
    onAgeConfirmed: (Int, Boolean) -> Unit
) {
    var ageText by rememberSaveable(initialAge) { mutableStateOf(initialAge) }
    var error by rememberSaveable(initialAge) { mutableStateOf<String?>(null) }
    var guardianConfirmed by rememberSaveable(initialAge) { mutableStateOf(false) }
    val declaredAge = ageText.toIntOrNull()
    val requiresGuardianReview = declaredAge != null &&
        declaredAge in AgeEligibility.MINIMUM_AGE until AgeEligibility.ADULT_AGE

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Welcome to Yo! Coach", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Yo! Coach is available to people aged 14 and over. If you are under 18, a parent or guardian must review and agree to your use before setup can continue. This acknowledgement is not identity verification.",
            modifier = Modifier.padding(top = 12.dp, bottom = 20.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        OutlinedTextField(
            value = ageText,
            onValueChange = {
                ageText = it.filter(Char::isDigit).take(3)
                guardianConfirmed = false
                error = null
            },
            modifier = Modifier.fillMaxWidth().testTag("age-gate-age"),
            label = { Text("Your age") },
            singleLine = true
        )
        if (requiresGuardianReview) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = guardianConfirmed, onCheckedChange = { guardianConfirmed = it }, modifier = Modifier.testTag("age-gate-guardian-review"))
                Text(
                    "A parent or guardian has reviewed Yo! Coach and agrees to my use of it.",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }
        Button(
            onClick = {
                val age = ageText.toIntOrNull()
                when {
                    !AgeEligibility.isEligible(ageText) || age == null ->
                        error = "Yo! Coach is available to people aged 14 to 120."
                    age < AgeEligibility.ADULT_AGE && !guardianConfirmed ->
                        error = "Please ask a parent or guardian to review Yo! Coach and confirm before continuing."
                    else -> onAgeConfirmed(age, age >= AgeEligibility.ADULT_AGE || guardianConfirmed)
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) { Text("Continue") }
    }
}
