package com.yocoach.android.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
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
import com.yocoach.android.domain.eligibility.AgeEligibility as SharedAgeEligibility

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val context = LocalContext.current.applicationContext
    var step by rememberSaveable { mutableStateOf(0) }
    var age by rememberSaveable { mutableStateOf("") }
    var height by rememberSaveable { mutableStateOf("") }
    var units by rememberSaveable { mutableStateOf(ProfilePreferences.METRIC_UNITS) }
    var goals by rememberSaveable { mutableStateOf(setOf("Build muscle")) }
    var trainingLocation by rememberSaveable { mutableStateOf("Gym") }
    var targetSessionsPerWeek by rememberSaveable { mutableStateOf(4) }
    var healthScreening by rememberSaveable { mutableStateOf("Prefer not to say") }
    var nutritionEnabled by rememberSaveable { mutableStateOf(false) }
    var targetCalories by rememberSaveable { mutableStateOf("") }
    var targetProtein by rememberSaveable { mutableStateOf("") }
    var guardianReviewAcknowledged by rememberSaveable { mutableStateOf(false) }
    val under18 = SharedAgeEligibility.isUnder18(age)
    val youthGoals = setOf("General fitness", "Build strength", "Improve endurance", "Build healthy habits")
    val ageEligibility = OnboardingRules.ageEligibility(age)
    val heightValid = OnboardingRules.isHeightValid(height, units)
    val caloriesValid = targetCalories.isBlank() || targetCalories.toIntOrNull()?.let { it in 500..10000 } == true
    val proteinValid = targetProtein.isBlank() || targetProtein.toIntOrNull()?.let { it in 1..500 } == true
    val nutritionTargetsValid = !nutritionEnabled || (caloriesValid && proteinValid)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
    Column(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("YO! COACH", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Let's build your starting plan", style = MaterialTheme.typography.headlineMedium)
        Text("Step ${step + 1} of 3", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        when (step) {
            0 -> {
                Text("About you", style = MaterialTheme.typography.titleLarge)
                Text(
                    if (under18) "Yo! Coach is age-restricted. Your age is required to continue. Under-18 mode does not collect body measurements."
                    else "Yo! Coach is an age-restricted app. Your age is required to continue. Height is optional and helps calculate useful progress references."
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = {
                        age = it.filter(Char::isDigit).take(3)
                        guardianReviewAcknowledged = false
                        if (SharedAgeEligibility.isUnder18(age) && goals.any { it !in youthGoals }) {
                            goals = setOf("Build healthy habits")
                        }
                    },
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
                if (under18) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = guardianReviewAcknowledged,
                            onCheckedChange = { guardianReviewAcknowledged = it },
                            modifier = Modifier.testTag("onboarding-guardian-review")
                        )
                        Text(
                            "A parent or guardian has reviewed Yo! Coach and agrees to my use of it.",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        "This acknowledgement records a review; it does not verify identity or replace appropriate parental supervision.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("Units", style = MaterialTheme.typography.titleMedium)
                ChoiceRow("Metric (kg / cm)", units == ProfilePreferences.METRIC_UNITS) { units = ProfilePreferences.METRIC_UNITS }
                ChoiceRow("Imperial (lb / in)", units == ProfilePreferences.IMPERIAL_UNITS) { units = ProfilePreferences.IMPERIAL_UNITS }
                if (!under18) {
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
            }
            1 -> {
                Text("Your goals", style = MaterialTheme.typography.titleLarge)
                Text("Choose every result that matters. Yo! Coach will balance your goals together.")
                (if (under18) youthGoals.toList() else listOf("Build muscle", "Lose body fat", "Improve strength", "Improve fitness", "General fitness")).forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = option in goals, onCheckedChange = { checked ->
                            goals = if (checked) goals + option else goals - option
                        })
                        Text(option, modifier = Modifier.weight(1f))
                    }
                }
                if (goals.isEmpty()) Text("Choose at least one goal to continue.", color = MaterialTheme.colorScheme.error)
                Text("Where do you train?", style = MaterialTheme.typography.titleMedium)
                ChoiceRow("Gym", trainingLocation == "Gym") { trainingLocation = "Gym" }
                ChoiceRow("At home", trainingLocation == "Home") { trainingLocation = "Home" }
                if (trainingLocation == "Home") {
                    Text("Home workouts will start with no equipment assumed. You can adapt exercises later.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (!under18) {
                    Text("Weekly workout target", style = MaterialTheme.typography.titleMedium)
                    Text("$targetSessionsPerWeek training days per week", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = targetSessionsPerWeek.toFloat(),
                        onValueChange = { targetSessionsPerWeek = it.toInt().coerceIn(1, 7) },
                        valueRange = 1f..7f,
                        steps = 5
                    )
                } else {
                    Text(
                        "We'll focus on enjoyable movement and healthy habits rather than a weight, body-composition or weekly exercise target.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
                if (under18) {
                    Text(
                        "Nutrition is optional. Under-18 accounts use a meal journal without calorie or macro targets. For individual nutrition advice, involve a parent or guardian and a qualified health professional.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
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
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            if (step > 0) TextButton(onClick = { step-- }) { Text("Back") } else Text(" ")
            if (step < 2) {
                Button(
                    modifier = Modifier.testTag("onboarding-continue"),
                    onClick = { step++ },
                    enabled = when (step) {
                        0 -> ageEligibility == AgeEligibility.ELIGIBLE && (under18 || heightValid) && (!under18 || guardianReviewAcknowledged)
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
                                "height" to if (under18) "" else (heightCm?.toString() ?: ""),
                                "units" to units,
                                "goal" to (goals.firstOrNull() ?: "General fitness"),
                                "goals" to (if (under18) goals.filter { it in youthGoals } else goals).joinToString("|"),
                                "training_location" to trainingLocation,
                                "target_sessions_per_week" to if (under18) "" else targetSessionsPerWeek.toString(),
                                "home_equipment" to if (trainingLocation == "Home") "None" else "",
                                "health_screening" to healthScreening,
                                "nutrition_enabled" to (nutritionEnabled && !under18).toString(),
                                "target_calories_kcal" to if (nutritionEnabled && !under18) targetCalories else "",
                                "target_protein_grams" to if (nutritionEnabled && !under18) targetProtein else ""
                            ),
                            flags = mapOf(
                                "guardian_review_acknowledged" to (!under18 || guardianReviewAcknowledged)
                            )
                        )
                        onComplete()
                    },
                    enabled = nutritionTargetsValid && goals.isNotEmpty()
                ) { Text("Complete setup") }
            }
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
