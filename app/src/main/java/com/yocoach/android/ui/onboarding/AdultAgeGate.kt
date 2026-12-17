package com.yocoach.android.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yocoach.android.domain.eligibility.AgeEligibility

@Composable
fun AdultAgeGate(onAgeConfirmed: (Int) -> Unit) {
    var ageText by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Welcome to Yo! Coach", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Yo! Coach is available to people aged 14 and over. If you are under 18, involve a parent or guardian before using fitness, nutrition or wellbeing features. This is a self-declaration, not identity verification or parental consent.",
            modifier = Modifier.padding(top = 12.dp, bottom = 20.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        OutlinedTextField(
            value = ageText,
            onValueChange = {
                ageText = it.filter(Char::isDigit).take(3)
                error = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Your age") },
            singleLine = true
        )
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }
        Button(
            onClick = {
                val age = ageText.toIntOrNull()
                if (!AgeEligibility.isEligible(ageText) || age == null) {
                    error = "Yo! Coach is available to people aged 14 to 120."
                } else {
                    onAgeConfirmed(age)
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) { Text("Continue") }
    }
}
