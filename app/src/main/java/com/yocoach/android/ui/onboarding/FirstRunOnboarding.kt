package com.yocoach.android.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.eligibility.AgeEligibility

@Composable
fun FirstRunOnboarding(
    age: Int,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    var page by rememberSaveable { mutableIntStateOf(0) }
    var goal by rememberSaveable { mutableStateOf("General fitness") }
    var location by rememberSaveable { mutableStateOf("GYM") }
    var experience by rememberSaveable { mutableStateOf("NEW") }
    var workoutDays by rememberSaveable { mutableStateOf("") }
    var safetyGuidanceRead by rememberSaveable { mutableStateOf(false) }
    val under18 = AgeEligibility.isUnder18(age.toString())
    fun toggleWorkoutDay(day: String) {
        val selected = workoutDays.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (!selected.add(day)) selected.remove(day)
        workoutDays = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
            .filter { it in selected }.joinToString(",")
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Let's set up Yo! Coach", style = MaterialTheme.typography.headlineMedium)
        Text("Step ${page + 1} of 3", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        when (page) {
            0 -> {
                Text("What would you like to focus on?", style = MaterialTheme.typography.titleLarge)
                listOf("General fitness", "Build strength", "Improve endurance", "Build healthy habits").forEach { option ->
                    FilterChip(
                        selected = goal == option,
                        onClick = { goal = option },
                        label = { Text(option) }
                    )
                }
                Text("You can change your focus later in Profile. Yo! Coach does not set a deadline.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            1 -> {
                Text("Where will you train?", style = MaterialTheme.typography.titleLarge)
                listOf("GYM" to "Gym", "HOME" to "Home", "OTHER" to "Both / not sure").forEach { (value, label) ->
                    FilterChip(
                        selected = location == value,
                        onClick = { location = value },
                        label = { Text(label) }
                    )
                }
                Text("You can create separate home and gym programmes later. Home workouts should use only equipment you actually have.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("How would you describe your training experience?", style = MaterialTheme.typography.titleMedium)
                listOf("NEW" to "New to training", "SOME" to "Some experience", "EXPERIENCED" to "Experienced").forEach { (value, label) ->
                    FilterChip(
                        selected = experience == value,
                        onClick = { experience = value },
                        label = { Text(label) }
                    )
                }
                Text("Which days usually suit you? (optional)", style = MaterialTheme.typography.titleMedium)
                listOf(
                    listOf("MON" to "Mon", "TUE" to "Tue", "WED" to "Wed", "THU" to "Thu"),
                    listOf("FRI" to "Fri", "SAT" to "Sat", "SUN" to "Sun")
                ).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { (value, label) ->
                            FilterChip(
                                selected = value in workoutDays.split(","),
                                onClick = { toggleWorkoutDay(value) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
            else -> {
                Text("A safe start matters", style = MaterialTheme.typography.titleLarge)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Before exercising", style = MaterialTheme.typography.titleMedium)
                        Text("If you have an injury, current pain, a health condition, or advice from a healthcare professional that affects exercise, speak with an appropriate healthcare professional before starting. Do not train through pain, and stop if an activity causes pain, dizziness or unusual symptoms.")
                        if (under18) {
                            Text("Because you are under 18, involve a parent or guardian in decisions about exercise, nutrition and wellbeing. This reminder is not parental consent or identity verification.")
                        }
                        Text("Yo! Coach is a fitness support tool, not a medical service or a substitute for professional advice.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = safetyGuidanceRead, onCheckedChange = { safetyGuidanceRead = it })
                    Text(if (under18) "I've read this guidance and will involve a parent or guardian." else "I've read the safety guidance.")
                }
                Text("Nutrition is optional. You can use or skip the food diary at any time. Personal calorie and macro targets are not available for users under 18.", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (page > 0) {
                OutlinedButton(onClick = { page -= 1 }, modifier = Modifier.weight(1f)) { Text("Back") }
            }
            Button(
                onClick = {
                    if (page < 2) {
                        page += 1
                    } else if (safetyGuidanceRead) {
                        ProfilePreferences.save(
                            context,
                            mapOf(
                                "goal" to goal,
                                "preferred_training_location" to location,
                                "training_experience" to experience,
                                "workout_days" to workoutDays,
                                "onboarding_completed" to "true"
                            ),
                            emptyMap()
                        )
                        onFinished()
                    }
                },
                enabled = page < 2 || safetyGuidanceRead,
                modifier = Modifier.weight(1f)
            ) { Text(if (page == 2) "Finish setup" else "Continue") }
        }
        if (!under18) {
            OutlinedButton(
                onClick = {
                    ProfilePreferences.save(
                        context,
                        mapOf(
                            "goal" to goal,
                            "preferred_training_location" to location,
                            "training_experience" to experience,
                            "workout_days" to workoutDays,
                            "onboarding_completed" to "true"
                        ),
                        emptyMap()
                    )
                    onFinished()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Skip for now") }
        }
    }
}
