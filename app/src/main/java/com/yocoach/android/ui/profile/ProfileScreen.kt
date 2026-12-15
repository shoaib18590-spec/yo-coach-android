package com.yocoach.android.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.settings.ProfilePreferences

@Composable
fun ProfileScreen() {
    val context = LocalContext.current.applicationContext
    var height by remember { mutableStateOf(ProfilePreferences.read(context, "height")) }
    var age by remember { mutableStateOf(ProfilePreferences.read(context, "age")) }
    var sex by remember { mutableStateOf(ProfilePreferences.read(context, "sex", "Not set")) }
    var goal by remember { mutableStateOf(ProfilePreferences.read(context, "goal", "General fitness")) }
    var shift by remember { mutableStateOf(ProfilePreferences.read(context, "shift", "No regular shift pattern")) }
    var units by remember { mutableStateOf(ProfilePreferences.read(context, "units", "Metric (kg / cm)")) }
    var workoutNotifications by remember { mutableStateOf(ProfilePreferences.readFlag(context, "workout_notifications")) }
    var nutritionNotifications by remember { mutableStateOf(ProfilePreferences.readFlag(context, "nutrition_notifications")) }
    var recoveryNotifications by remember { mutableStateOf(ProfilePreferences.readFlag(context, "recovery_notifications")) }
    var saved by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Your profile", style = MaterialTheme.typography.headlineMedium)
        Text("A little context helps your coach make better decisions. You can leave anything blank and change it later.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("About you", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = height, onValueChange = { height = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6); saved = false; validationError = null }, label = { Text("Height in cm") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = age, onValueChange = { age = it.filter(Char::isDigit).take(3); saved = false }, label = { Text("Age (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = sex, onValueChange = { sex = it; saved = false }, label = { Text("Exercise imagery (e.g. male / female)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = units, onValueChange = { units = it; saved = false }, label = { Text("Units") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Your direction", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = goal, onValueChange = { goal = it; saved = false }, label = { Text("Main goal") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shift, onValueChange = { shift = it; saved = false }, label = { Text("Work / shift pattern (optional)") }, modifier = Modifier.fillMaxWidth())
                Text("Examples: 6am–2pm / 2pm–10pm / 10pm–6am, rotating weekly, or regular daytime hours.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Notifications", style = MaterialTheme.typography.titleLarge)
                PreferenceSwitch("Workout reminders", workoutNotifications) { workoutNotifications = it; saved = false }
                PreferenceSwitch("Nutrition nudges", nutritionNotifications) { nutritionNotifications = it; saved = false }
                PreferenceSwitch("Recovery and check-in reminders", recoveryNotifications) { recoveryNotifications = it; saved = false }
            }
        }
        Button(onClick = {
            val heightValue = height.toDoubleOrNull()
            val ageValue = age.toIntOrNull()
            validationError = when {
                height.isNotBlank() && (heightValue == null || !heightValue.isFinite() || heightValue !in 50.0..260.0) -> "Enter a height between 50 and 260 cm."
                age.isNotBlank() && (ageValue == null || ageValue !in 13..120) -> "Enter an age between 13 and 120, or leave it blank."
                else -> null
            }
            if (validationError == null) {
                ProfilePreferences.save(context,
                    mapOf("height" to height, "age" to age, "sex" to sex, "goal" to goal, "shift" to shift, "units" to units),
                    mapOf("workout_notifications" to workoutNotifications, "nutrition_notifications" to nutritionNotifications, "recovery_notifications" to recoveryNotifications))
                saved = true
            } else saved = false
        }, modifier = Modifier.fillMaxWidth()) { Text("Save profile") }
        validationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (saved) Text("Profile saved on this device.", color = MaterialTheme.colorScheme.primary)
        Text("Your profile stays on this device. No personal profile information is sent to an AI service.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun PreferenceSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
