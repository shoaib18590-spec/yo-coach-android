package com.yocoach.android.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.onboarding.AgeEligibility
import com.yocoach.android.domain.onboarding.OnboardingRules

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val context = LocalContext.current.applicationContext
    var step by rememberSaveable { mutableStateOf(0) }
    var age by rememberSaveable { mutableStateOf("") }
    var height by rememberSaveable { mutableStateOf("") }
    var units by rememberSaveable { mutableStateOf(ProfilePreferences.METRIC_UNITS) }
    var goal by rememberSaveable { mutableStateOf("Build muscle") }
    var trainingLocation by rememberSaveable { mutableStateOf("Gym") }
    var targetSessionsPerWeek by rememberSaveable { mutableStateOf(4) }
    var healthScreening by rememberSaveable { mutableStateOf("Prefer not to say") }
    var nutritionEnabled by rememberSaveable { mutableStateOf(false) }
    var targetCalories by rememberSaveable { mutableStateOf("") }
    var targetProtein by rememberSaveable { mutableStateOf("") }
    val ageEligibility = OnboardingRules.ageEligibility(age)
    val heightValid = OnboardingRules.isHeightValid(height, units)
    val caloriesValid = targetCalories.isBlank() || targetCalories.toIntOrNull()?.let { it in 500..10000 } == true
    val proteinValid = targetProtein.isBlank() || targetProtein.toIntOrNull()?.let { it in 1..500 } == true
    val nutritionTargetsValid = !nutritionEnabled || (caloriesValid && proteinValid)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("YO! COACH", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Let's build your starting plan", style = MaterialTheme.typography.headlineMedium)
        Text("Step ${step + 1} of 3", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        when (step) {
            0 -> {
                Text("About you", style = MaterialTheme.typography.titleLarge)
                Text("Yo! Coach is an age-restricted app. Your age is required to continue. Height is optional and helps calculate useful progress references.")
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it.filter(Char::isDigit).take(3) },
                    label = { Text("Age") },
                    supportingText = { Text("You must be 14 or over.") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("onboarding-age")
                )
                when (ageEligibility) {
                    AgeEligibility.UNDER_14 -> Text("Yo! Coach is only available to people aged 14 and over.", color = MaterialTheme.colorScheme.error)
                    AgeEligibility.INVALID -> Text("Enter a valid age from 14 to 120.", color = MaterialTheme.colorScheme.error)
                    else -> Unit
                }
                Text("Units", style = MaterialTheme.typography.titleMedium)
                ChoiceRow("Metric (kg / cm)", units == ProfilePreferences.METRIC_UNITS) { units = ProfilePreferences.METRIC_UNITS }
                ChoiceRow("Imperial (lb / in)", units == ProfilePreferences.IMPERIAL_UNITS) { units = ProfilePreferences.IMPERIAL_UNITS }
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it.filter { c -> c.isDigit() || c == '.' }.take(7) },
                    label = { Text("Height (${if (units == ProfilePreferences.METRIC_UNITS) "cm" else "in"}, optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!heightValid) Text("Enter a height between 50 and 260 cm (19.7 and 102.4 in), or leave it blank.", color = MaterialTheme.colorScheme.error)
            }
            1 -> {
                Text("Your goal", style = MaterialTheme.typography.titleLarge)
                Text("Choose the main result you want Yo! Coach to help you work towards. You can change this later.")
                listOf("Build muscle", "Lose body fat", "Improve strength", "Improve fitness", "General fitness").forEach { option ->
                    ChoiceRow(option, goal == option) { goal = option }
                }
                Text("Where do you train?", style = MaterialTheme.typography.titleMedium)
                ChoiceRow("Gym", trainingLocation == "Gym") { trainingLocation = "Gym" }
                ChoiceRow("At home", trainingLocation == "Home") { trainingLocation = "Home" }
                if (trainingLocation == "Home") {
                    Text("Home workouts will start with no equipment assumed. You can adapt exercises later.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Weekly workout target", style = MaterialTheme.typography.titleMedium)
                Text("$targetSessionsPerWeek training days per week", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = targetSessionsPerWeek.toFloat(),
                    onValueChange = { targetSessionsPerWeek = it.toInt().coerceIn(1, 7) },
                    valueRange = 1f..7f,
                    steps = 5
                )
            }
            2 -> {
                Text("Health and nutrition", style = MaterialTheme.typography.titleLarge)
                Text("A quick safety check helps the app avoid treating pain or restrictions as ordinary training fatigue.")
                listOf("No", "Yes", "Prefer not to say").forEach { option ->
                    ChoiceRow(option, healthScreening == option) { healthScreening = option }
                }
                if (healthScreening == "Yes") {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Take care before training", style = MaterialTheme.typography.titleMedium)
                            Text("Yo! Coach won't diagnose or prescribe treatment. If pain, injury or a medical restriction affects exercise, get advice from a qualified healthcare professional before following a training recommendation.")
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Set nutrition targets now", style = MaterialTheme.typography.titleMedium)
                        Text("Optional. You can leave nutrition setup until later.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = nutritionEnabled, onCheckedChange = { nutritionEnabled = it })
                }
                if (nutritionEnabled) {
                    OutlinedTextField(
                        value = targetCalories,
                        onValueChange = { targetCalories = it.filter(Char::isDigit).take(5) },
                        label = { Text("Daily calorie target (optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = targetProtein,
                        onValueChange = { targetProtein = it.filter(Char::isDigit).take(3) },
                        label = { Text("Daily protein target in grams (optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    if (!nutritionTargetsValid) Text("Calories must be 500–10,000 kcal and protein 1–500 g, or leave either target blank.", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            if (step > 0) TextButton(onClick = { step-- }) { Text("Back") } else Text(" ")
            if (step < 2) {
                Button(
                    modifier = Modifier.testTag("onboarding-continue"),
                    onClick = { step++ },
                    enabled = when (step) {
                        0 -> ageEligibility == AgeEligibility.ELIGIBLE && heightValid
                        else -> true
                    }
                ) { Text("Continue") }
            } else {
                Button(
                    modifier = Modifier.testTag("onboarding-complete"),
                    onClick = {
                        val heightCm = OnboardingRules.heightCentimetres(height, units)
                        ProfilePreferences.save(
                            context = context,
                            values = mapOf(
                                "age" to age.trim(),
                                "height" to (heightCm?.toString() ?: ""),
                                "units" to units,
                                "goal" to goal,
                                "training_location" to trainingLocation,
                                "target_sessions_per_week" to targetSessionsPerWeek.toString(),
                                "home_equipment" to if (trainingLocation == "Home") "None" else "",
                                "health_screening" to healthScreening,
                                "nutrition_enabled" to nutritionEnabled.toString(),
                                "target_calories_kcal" to if (nutritionEnabled) targetCalories else "",
                                "target_protein_grams" to if (nutritionEnabled) targetProtein else ""
                            ),
                            flags = emptyMap()
                        )
                        onComplete()
                    },
                    enabled = nutritionTargetsValid
                ) { Text("Complete setup") }
            }
        }
    }
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}
