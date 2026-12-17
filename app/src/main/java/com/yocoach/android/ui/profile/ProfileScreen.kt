package com.yocoach.android.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.local.BackupExport
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.local.PersonalDataResetRepository
import com.yocoach.android.data.local.BackupRestore
import com.yocoach.android.data.local.BackupRestorePolicy
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.data.settings.Under18PrivacyGuard
import com.yocoach.android.data.settings.UnitConversions
import com.yocoach.android.data.notifications.CoachReminderScheduler
import com.yocoach.android.data.notifications.ReminderTimeParser
import com.yocoach.android.domain.progress.BodyWeightReferenceRangeCalculator
import com.yocoach.android.domain.eligibility.AgeEligibility
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProfileScreen(onAgeSaved: (String) -> Unit = {}, onDataReset: () -> Unit = {}) {
    val context = LocalContext.current.applicationContext
    val uriHandler = LocalUriHandler.current
    var height by rememberSaveable {
        mutableStateOf(ProfilePreferences.read(context, "height").toDoubleOrNull()?.let {
            if (ProfilePreferences.usesImperial(context)) UnitConversions.centimetresToInches(it).toString() else it.toString()
        }.orEmpty())
    }
    val savedAgeAtOpen = remember { ProfilePreferences.read(context, "age") }
    var age by rememberSaveable { mutableStateOf(savedAgeAtOpen) }
    var guardianReviewConfirmed by rememberSaveable { mutableStateOf(ProfilePreferences.readFlag(context, "guardian_review_acknowledged")) }
    var showAdultHistoryTransitionDialog by rememberSaveable { mutableStateOf(false) }
    var adultHistoryRevealConfirmed by rememberSaveable { mutableStateOf(false) }
    var imagery by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "sex", "Not set")) }
    var units by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "units", "Metric (kg / cm)")) }
    var goal by rememberSaveable {
        mutableStateOf(ProfilePreferences.read(context, "goal", "General fitness").let { savedGoal ->
            val youthGoals = setOf("General fitness", "Build strength", "Improve endurance", "Build healthy habits")
            if (AgeEligibility.isUnder18(ProfilePreferences.read(context, "age")) && savedGoal !in youthGoals) {
                "Build healthy habits"
            } else savedGoal
        })
    }
    var bodyGoal by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "body_goal", "Not set")) }
    var targetWeight by rememberSaveable {
        mutableStateOf(ProfilePreferences.read(context, "target_weight").toDoubleOrNull()?.let {
            if (ProfilePreferences.usesImperial(context)) UnitConversions.kilogramsToPounds(it).toString() else it.toString()
        }.orEmpty())
    }
    var targetSessions by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_sessions_per_week")) }
    var targetCalories by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_calories_kcal")) }
    var targetProtein by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_protein_grams")) }
    var targetCarbs by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_carbs_grams")) }
    var targetFat by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_fat_grams")) }
    var workSituation by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "work_situation", "Not set")) }
    var shiftPattern by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "shift", "")) }
    var availability by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "availability", "")) }
    var nextShift by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "next_shift", "Not set")) }
    var shiftStart by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "shift_start")) }
    var shiftEnd by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "shift_end")) }
    var workoutNotifications by rememberSaveable { mutableStateOf(ProfilePreferences.readFlag(context, "workout_notifications", false)) }
    var nutritionNotifications by rememberSaveable { mutableStateOf(ProfilePreferences.readFlag(context, "nutrition_notifications", false)) }
    var recoveryNotifications by rememberSaveable { mutableStateOf(ProfilePreferences.readFlag(context, "recovery_notifications", false)) }
    var workoutTime by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "workout_time", "18:00")) }
    var nutritionTime by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "nutrition_time", "12:30")) }
    var recoveryTime by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "recovery_time", "21:00")) }
    var workoutDays by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "workout_days")) }
    var trainingExperience by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "training_experience", "NEW")) }
    var saved by rememberSaveable { mutableStateOf(false) }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }
    var notificationPermissionDenied by rememberSaveable { mutableStateOf(false) }
    var backupStatus by rememberSaveable { mutableStateOf<String?>(null) }
    var backupInProgress by rememberSaveable { mutableStateOf(false) }
    var restoreInProgress by rememberSaveable { mutableStateOf(false) }
    var restoreCandidate by remember { mutableStateOf<Uri?>(null) }
    var showResetConfirmation by rememberSaveable { mutableStateOf(false) }
    var resetInProgress by rememberSaveable { mutableStateOf(false) }
    var resetStatus by rememberSaveable { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val requestedUnder18 = AgeEligibility.isUnder18(age)
    val savedAgeUnder18 = AgeEligibility.isUnder18(savedAgeAtOpen)
    val under18 = requestedUnder18 || (savedAgeUnder18 && !adultHistoryRevealConfirmed)
    val youthGoals = listOf("General fitness", "Build strength", "Improve endurance", "Build healthy habits")

    fun changed() { saved = false; validationError = null; notificationPermissionDenied = false }
    fun toggleWorkoutDay(day: String) {
        val selected = workoutDays.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (!selected.add(day)) selected.remove(day)
        workoutDays = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
            .filter { it in selected }.joinToString(",")
        changed()
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationPermissionDenied = !granted
        if (granted) CoachReminderScheduler.scheduleAll(context)
    }
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            backupInProgress = true
            backupStatus = "Creating your data archive…"
            coroutineScope.launch {
                val result = runCancellable {
                    withContext(Dispatchers.IO) { BackupExport.export(context, uri) }
                }
                backupInProgress = false
                backupStatus = result.fold(
                    onSuccess = { archive -> "Data archive exported: ${archive.photoCount} food photos included. Keep the ZIP somewhere private." },
                    onFailure = { failure -> "Archive export failed: ${failure.message ?: "unknown error"}" }
                )
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        restoreCandidate = uri
    }
    if (showAdultHistoryTransitionDialog) {
        AlertDialog(
            onDismissRequest = { showAdultHistoryTransitionDialog = false },
            title = { Text("Adult-only history may become visible") },
            text = {
                Text("Changing your saved age from under 18 to 18 or over changes which parts of this device's existing history are available. Previously hidden adult-only records may become visible, including body measurements, weight history and nutrition values. Nothing is deleted by this change. Only continue if this is your own profile and you understand that the age is self-declared.")
            },
            confirmButton = {
                TextButton(onClick = {
                    adultHistoryRevealConfirmed = true
                    showAdultHistoryTransitionDialog = false
                    validationError = "Review the age change, then select Save profile again to apply it."
                    saved = false
                }) { Text("I understand") }
            },
            dismissButton = {
                TextButton(onClick = { showAdultHistoryTransitionDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showResetConfirmation) {
        AlertDialog(
            onDismissRequest = { if (!resetInProgress) showResetConfirmation = false },
            title = { Text("Delete all Yo! Coach data?") },
            text = {
                Text("This permanently deletes your workout programmes and history, food and hydration journal, food photographs, progress records, recovery check-ins, Coach notes, profile settings, notification schedules and stored AI credentials from this device. Built-in exercise and food libraries are kept. This cannot be undone. Export your data first if you want to keep a copy.")
            },
            confirmButton = {
                TextButton(
                    enabled = !resetInProgress && !backupInProgress && !restoreInProgress,
                    onClick = {
                        resetInProgress = true
                        resetStatus = "Deleting personal data…"
                        coroutineScope.launch {
                            val result = runCancellable {
                                withContext(Dispatchers.IO) {
                                    PersonalDataResetRepository.deleteAll(context, DatabaseProvider.get(context))
                                }
                            }
                            resetInProgress = false
                            showResetConfirmation = false
                            result.fold(
                                onSuccess = { reset ->
                                    if (reset.complete) {
                                        onDataReset()
                                    } else {
                                        resetStatus = buildString {
                                            append(if (reset.databaseCleared) "Personal records were cleared, but some cleanup remains: " else "Data reset failed: ")
                                            append(reset.cleanupFailures.joinToString("; "))
                                            append(" Select Delete all data again to retry cleanup.")
                                        }
                                    }
                                },
                                onFailure = { failure ->
                                    resetStatus = "Data reset failed: " + (failure.message ?: "unknown error") + ". Your data may not have been fully cleared."
                                }
                            )
                        }
                    }
                ) { Text(if (resetInProgress) "Deleting…" else "Delete all data") }
            },
            dismissButton = {
                TextButton(enabled = !resetInProgress, onClick = { showResetConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    restoreCandidate?.let { selectedBackup ->
        AlertDialog(
            onDismissRequest = { if (!restoreInProgress) restoreCandidate = null },
            title = { Text("Replace this app's local data?") },
            text = {
                Text("Restoring replaces the current training, nutrition, progress, profile and food-photo data with the selected backup. This cannot be undone. Export a fresh backup first if you want to keep the current records.")
            },
            confirmButton = {
                TextButton(
                    enabled = !restoreInProgress,
                    onClick = {
                        restoreInProgress = true
                        backupStatus = "Validating backup and restoring data…"
                        coroutineScope.launch {
                            val result = runCancellable {
                                withContext(Dispatchers.IO) { BackupRestore.restore(context, selectedBackup) }
                            }
                            restoreInProgress = false
                            restoreCandidate = null
                            backupStatus = result.fold(
                                onSuccess = { restored ->
                                    "Restore complete: ${restored.photoCount} food photos restored. Close and reopen Yo! Coach to refresh every screen."
                                },
                                onFailure = { failure ->
                                    "Restore failed: ${failure.message ?: "unknown error"}"
                                }
                            )
                        }
                    }
                ) { Text("Replace and restore") }
            },
            dismissButton = {
                TextButton(enabled = !restoreInProgress, onClick = { restoreCandidate = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Your profile", style = MaterialTheme.typography.headlineMedium)
        Text("Set the context your coach should use. Everything here is optional except what you choose to enter.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("About you", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(age, { next ->
                    val updatedAge = next.filter(Char::isDigit).take(3)
                    if (updatedAge != age) guardianReviewConfirmed = false
                    age = updatedAge
                    adultHistoryRevealConfirmed = false
                    changed()
                }, label = { Text("Age (14+)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                if (requestedUnder18) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(
                            checked = guardianReviewConfirmed,
                            onCheckedChange = { guardianReviewConfirmed = it; changed() }
                        )
                        Text(
                            "A parent or guardian has reviewed Yo! Coach and agrees to my use of it.",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                if (!under18) {
                    OutlinedTextField(height, { height = it.filter { c -> c.isDigit() || c == '.' }.take(7); changed() }, label = { Text("Height (${if (units == ProfilePreferences.IMPERIAL_UNITS) "in" else "cm"})") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    val heightCm = height.toDoubleOrNull()?.let {
                        if (units == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.inchesToCentimetres(it) else it
                    }
                    BodyWeightReferenceRangeCalculator.calculate(heightCm)?.let { range ->
                        val minimum = if (units == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.kilogramsToPounds(range.minimumKg) else range.minimumKg
                        val maximum = if (units == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.kilogramsToPounds(range.maximumKg) else range.maximumKg
                        val unit = if (units == ProfilePreferences.IMPERIAL_UNITS) "lb" else "kg"
                        Text("Adult BMI reference range: ${"%.1f".format(minimum)}–${"%.1f".format(maximum)} $unit",
                            style = MaterialTheme.typography.bodyMedium)
                        Text("A general reference only. BMI does not distinguish muscle from fat and is not a personal target.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedTextField(imagery, { imagery = it; changed() }, label = { Text("Exercise imagery preference (e.g. male / female)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                } else {
                    Text(
                        "Height and exercise-imagery details are not required or collected in under-18 mode.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("Units preference", style = MaterialTheme.typography.titleMedium)
                listOf(ProfilePreferences.METRIC_UNITS, ProfilePreferences.IMPERIAL_UNITS).forEach { option ->
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            if ((units == ProfilePreferences.IMPERIAL_UNITS) != (option == ProfilePreferences.IMPERIAL_UNITS)) {
                                height = height.toDoubleOrNull()?.let { if (option == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.centimetresToInches(it).toString() else UnitConversions.inchesToCentimetres(it).toString() }.orEmpty()
                                targetWeight = targetWeight.toDoubleOrNull()?.let { if (option == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.kilogramsToPounds(it).toString() else UnitConversions.poundsToKilograms(it).toString() }.orEmpty()
                            }
                            units = option
                            changed()
                        },
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RadioButton(selected = units == option, onClick = {
                            if ((units == ProfilePreferences.IMPERIAL_UNITS) != (option == ProfilePreferences.IMPERIAL_UNITS)) {
                                height = height.toDoubleOrNull()?.let { if (option == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.centimetresToInches(it).toString() else UnitConversions.inchesToCentimetres(it).toString() }.orEmpty()
                                targetWeight = targetWeight.toDoubleOrNull()?.let { if (option == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.kilogramsToPounds(it).toString() else UnitConversions.poundsToKilograms(it).toString() }.orEmpty()
                            }
                            units = option
                            changed()
                        })
                        Text(option, modifier = Modifier.padding(top = 12.dp))
                    }
                }
                Text("Your records stay stored in kg and cm. The Progress screen converts entries and history to your chosen display units.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Goals and targets", style = MaterialTheme.typography.titleLarge)
                if (under18) {
                    Text("Fitness focus", style = MaterialTheme.typography.titleMedium)
                    youthGoals.forEach { option ->
                        FilterChip(
                            selected = goal == option,
                            onClick = { goal = option; changed() },
                            label = { Text(option) }
                        )
                    }
                } else {
                    OutlinedTextField(goal, { goal = it; changed() }, label = { Text("Main goal") }, modifier = Modifier.fillMaxWidth())
                }
                if (under18) {
                    Text(
                        "For users under 18, Yo! Coach focuses on fitness, strength and balanced habits. Weight-loss goals, target weights and calorie or macro targets are unavailable. If you have concerns about growth, food or weight, speak with a parent or guardian and a qualified health professional.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text("Body goal", style = MaterialTheme.typography.titleMedium)
                    listOf("Not set", "Lose weight", "Build muscle", "Recomposition", "Maintain").forEach { option ->
                        Row(
                            Modifier.fillMaxWidth().clickable { bodyGoal = option; changed() },
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(selected = bodyGoal == option, onClick = { bodyGoal = option; changed() })
                            Text(option, modifier = Modifier.padding(top = 12.dp))
                        }
                    }
                    OutlinedTextField(targetWeight, { targetWeight = it.filter { c -> c.isDigit() || c == '.' }.take(7); changed() }, label = { Text("Target weight (${if (units == ProfilePreferences.IMPERIAL_UNITS) "lb" else "kg"}, optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Text("Nutrition targets (optional)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(targetCalories, { targetCalories = it.filter { c -> c.isDigit() || c == '.' }.take(7); changed() }, label = { Text("Daily calorie target (kcal)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(targetProtein, { targetProtein = it.filter { c -> c.isDigit() || c == '.' }.take(7); changed() }, label = { Text("Protein (g)") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(targetCarbs, { targetCarbs = it.filter { c -> c.isDigit() || c == '.' }.take(7); changed() }, label = { Text("Carbs (g)") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(targetFat, { targetFat = it.filter { c -> c.isDigit() || c == '.' }.take(7); changed() }, label = { Text("Fat (g)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Text("Targets are optional and user-controlled. Leave any field blank if you don't want to track it. Your coach must not silently change them.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("These are your targets, not automatic programme changes. Yo! Coach should flag concerns and ask before changing them.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (!under18) {
                    OutlinedTextField(targetSessions, { targetSessions = it.filter(Char::isDigit).take(2); changed() }, label = { Text("Target workouts per week (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
            }
        }

        if (!under18) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Work and availability", style = MaterialTheme.typography.titleLarge)
                    Text("Your work situation is optional. Yo! Coach will never assume that you have a job or a shift pattern.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf("Not set", "Not working", "Self-employed", "Fixed working hours", "Rotating shifts", "Flexible / variable hours").forEach { option ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                workSituation = option
                                if (option == "Not set" || option == "Not working") {
                                    shiftPattern = ""; nextShift = ""; shiftStart = ""; shiftEnd = ""; availability = ""
                                } else if (option == "Self-employed" || option == "Flexible / variable hours") {
                                    nextShift = ""; shiftStart = ""; shiftEnd = ""; shiftPattern = ""
                                }
                                changed()
                            },
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(selected = workSituation == option, onClick = {
                                workSituation = option
                                if (option == "Not set" || option == "Not working") {
                                    shiftPattern = ""; nextShift = ""; shiftStart = ""; shiftEnd = ""; availability = ""
                                } else if (option == "Self-employed" || option == "Flexible / variable hours") {
                                    nextShift = ""; shiftStart = ""; shiftEnd = ""; shiftPattern = ""
                                }
                                changed()
                            })
                            Text(option, modifier = Modifier.padding(top = 12.dp))
                        }
                    }
                    if (workSituation == "Fixed working hours" || workSituation == "Rotating shifts") {
                        OutlinedTextField(shiftPattern, { shiftPattern = it; changed() },
                            label = { Text(if (workSituation == "Rotating shifts") "Usual rotation (e.g. early / late / nights)" else "Usual working days / pattern") },
                            modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(nextShift, { nextShift = it; changed() },
                            label = { Text("Current / next shift (optional)") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(shiftStart, { shiftStart = it.take(5); changed() }, label = { Text("Start (HH:mm)") }, modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(shiftEnd, { shiftEnd = it.take(5); changed() }, label = { Text("End (HH:mm)") }, modifier = Modifier.weight(1f), singleLine = true)
                        }
                        Text("Only enter times when they are useful. For overnight shifts, the end time may be earlier than the start time.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else if (workSituation == "Self-employed") {
                        OutlinedTextField(availability, { availability = it; changed() },
                            label = { Text("Usual availability (optional)") },
                            supportingText = { Text("For example: mornings, school hours, or varies day to day.") },
                            modifier = Modifier.fillMaxWidth())
                    } else if (workSituation == "Flexible / variable hours") {
                        OutlinedTextField(availability, { availability = it; changed() },
                            label = { Text("Usual availability (optional)") },
                            supportingText = { Text("Describe any regular windows, or leave blank if it changes.") },
                            modifier = Modifier.fillMaxWidth())
                    } else {
                        Text("No work schedule is needed. Your coach can plan around the availability you choose to share elsewhere.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
    
    
        } else {
            Card(Modifier.fillMaxWidth()) {
                Text(
                    "Work and availability details are not collected in under-18 mode.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Planned workout days", style = MaterialTheme.typography.titleLarge)
                Text("Choose the days you usually aim to train. You can leave this blank if your shifts or routine change week to week.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                listOf(
                    listOf("MON" to "Mon", "TUE" to "Tue", "WED" to "Wed", "THU" to "Thu"),
                    listOf("FRI" to "Fri", "SAT" to "Sat", "SUN" to "Sun")
                ).forEach { dayRow ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        dayRow.forEach { (value, label) ->
                            FilterChip(
                                selected = value in workoutDays.split(","),
                                onClick = { toggleWorkoutDay(value) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
                Text("Training experience", style = MaterialTheme.typography.titleMedium)
                listOf("NEW" to "New", "SOME" to "Some experience", "EXPERIENCED" to "Experienced").forEach { (value, label) ->
                    FilterChip(
                        selected = trainingExperience == value,
                        onClick = { trainingExperience = value; changed() },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (!under18) {
            Card(Modifier.fillMaxWidth().testTag("profile-notification-preferences")) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Notification preferences", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Reminders are optional. On Android 13 and newer, Android will ask for notification permission when you save an enabled reminder. You can deny or later revoke that permission in system settings; your training and food diary will continue to work.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PreferenceSwitch("Workout reminders", workoutNotifications) { workoutNotifications = it; changed() }
                    PreferenceSwitch("Nutrition nudges", nutritionNotifications) { nutritionNotifications = it; changed() }
                    PreferenceSwitch("Recovery and check-in reminders", recoveryNotifications) { recoveryNotifications = it; changed() }
                    OutlinedTextField(workoutTime, { workoutTime = it.take(5); changed() }, label = { Text("Workout reminder time (HH:mm)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(nutritionTime, { nutritionTime = it.take(5); changed() }, label = { Text("Nutrition reminder time (HH:mm)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(recoveryTime, { recoveryTime = it.take(5); changed() }, label = { Text("Recovery reminder time (HH:mm)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    if (notificationPermissionDenied) {
                        Text(
                            "Reminder settings are saved, but Android notifications are blocked. Allow notifications in system settings to receive them.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Text("Reminders repeat daily at your chosen local times. Android may deliver inexact alarms a little later to save battery.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            Card(Modifier.fillMaxWidth()) {
                Text(
                    "Notifications are disabled in under-18 mode pending guardian and privacy review.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Your data and privacy", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Your training, nutrition, progress and food photographs are stored locally on this device. The app does not currently use cloud sync or automatic backups.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Uninstalling Yo! Coach or clearing its app storage permanently removes local records and photographs. Export a backup before changing devices or reinstalling.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                if (under18) {
                    Text(
                        "Data export is temporarily unavailable in under-18 mode. The current archive format includes historical records that are hidden in this mode, so exporting it could disclose information that this profile is not allowed to view. This restriction can be revisited after the retention and child-privacy policy is settled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { backupLauncher.launch("YoCoach-backup-${java.time.LocalDate.now()}.zip") },
                    enabled = !under18 && !backupInProgress && !restoreInProgress,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (backupInProgress) "Creating backup…" else "Export data archive to ZIP") }
                Button(
                    onClick = { restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream")) },
                    enabled = BackupRestorePolicy.ENABLED && !backupInProgress && !restoreInProgress,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (restoreInProgress) "Restoring backup…" else if (BackupRestorePolicy.ENABLED) "Restore from backup ZIP" else "Restore disabled pending verification") }
                Text(
                    "The archive contains your local database (including diary and coach notes), food photos and profile settings. AI credentials and secrets are excluded. The ZIP is not encrypted, so store it privately. Restore code is prepared but deliberately disabled until rollback, interruption and cross-device recovery tests pass.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                backupStatus?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = if (it.startsWith("Archive export failed") || it.startsWith("Restore failed")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
                Button(
                    onClick = { showResetConfirmation = true; resetStatus = null },
                    enabled = !backupInProgress && !restoreInProgress && !resetInProgress,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Delete all personal data from this device") }
                resetStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Exercise library credits", style = MaterialTheme.typography.titleLarge)
                Text("Exercise instructions and catalogue data include content from RepDB's free exercise dataset. The free tier permits in-app commercial use with attribution.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = { uriHandler.openUri("https://repdb.co") }) {
                    Text("Exercise data by RepDB (repdb.co)")
                }
                Text(
                    "The exercise demonstration illustrations are from Open Exercise Illustrations and are released under CC0 1.0. They are visual aids only, not professional form validation or a substitute for safe technique.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = {
                    uriHandler.openUri("https://github.com/MarvinNazari/exercise-images")
                }) {
                    Text("Open Exercise Illustrations (CC0)")
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Meal suggestion photo credits", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Some meal ideas include illustrative photographs. They are resized for the app and may not show the exact recipe or portion.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Chicken Karahi: Miansari66, public domain.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Chicken_Karahi.JPG") }) {
                    Text("Chicken Karahi photo source")
                }
                Text("Chicken Shawarma: Zebaarts, CC BY-SA 4.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Chicken_Shawarma.jpg") }) {
                    Text("Chicken Shawarma photo source")
                }
                Text("Seekh Kebabs: Delhifoodwalks, CC BY-SA 4.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Seekh_Kebabs.jpg") }) {
                    Text("Seekh Kebabs photo source")
                }
                Text("Lamb Curry Pot: CoralBrowne, CC BY-SA 4.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Lamb_Curry_Pot.JPG") }) {
                    Text("Lamb curry photo source")
                }
                Text("Beef curry from Kerala: Hegeljoseph, CC BY-SA 4.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Beef_curry_from_Kerala.jpg") }) {
                    Text("Beef curry photo source")
                }
                Text("Chicken Soup: Miansari66, CC0 1.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Chicken_Soup.JPG") }) {
                    Text("Chicken soup photo source")
                }
                Text("Dal: Neha Sonal, CC BY-SA 4.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Dal,_part_of_the_Indian_staple_diet.jpg") }) {
                    Text("Dal photo source")
                }
                Text("Chicken Pasta: TourismSchool, CC BY-SA 4.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Chicken_Pasta_in_White_Sauce.jpg") }) {
                    Text("Chicken pasta photo source")
                }
                Text("Beef burger: pelican, CC BY-SA 2.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Beef_burger_(3352570237).jpg") }) {
                    Text("Beef burger photo source")
                }
                Text("Lamb chops: Klearchos Kapoutsis, CC BY 2.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Lamb_chops_(4589716291).jpg") }) {
                    Text("Lamb chops photo source")
                }
                Text("Chicken tikka: Minaxibose1992, CC BY-SA 4.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Chicken-Tikka.jpg") }) {
                    Text("Chicken tikka photo source")
                }
                Text("Peri-peri chicken: CNEcija12345, CC BY-SA 4.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Peri-Peri_Chicken_dish.jpg") }) {
                    Text("Peri-peri chicken photo source")
                }
                Text("Chicken burger: milo-photo, CC BY 2.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Chicken_burger_(26765418241).jpg") }) {
                    Text("Chicken burger photo source")
                }
                Text("Beef steak: nadiiapuspita, CC BY-SA 4.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Beef_Steak.jpg") }) {
                    Text("Beef steak photo source")
                }
                Text("Stuffed pepper: Darwin Bell, CC BY 2.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Stuffed_pepper.jpg") }) {
                    Text("Stuffed pepper photo source")
                }
                Text("Baked potatoes: Wildfeuer, CC BY-SA 3.0.")
                TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:2008-01-08BakedPotatoes01.jpg") }) {
                    Text("Baked potato photo source")
                }
                Text(
                    "CC BY-SA photographs are distributed under their respective share-alike licences; CC BY and CC0 photographs retain their listed terms. Full attribution is also included in the app assets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(onClick = {
            if (savedAgeUnder18 && !requestedUnder18 && !adultHistoryRevealConfirmed) {
                showAdultHistoryTransitionDialog = true
            } else {
            val heightValue = height.toDoubleOrNull()
            val targetWeightValue = targetWeight.toDoubleOrNull()
            val targetSessionsValue = targetSessions.toIntOrNull()
            val targetCaloriesValue = targetCalories.toDoubleOrNull()
            val targetProteinValue = targetProtein.toDoubleOrNull()
            val targetCarbsValue = targetCarbs.toDoubleOrNull()
            val targetFatValue = targetFat.toDoubleOrNull()
            fun validNutritionTarget(raw: String, parsed: Double?, range: ClosedFloatingPointRange<Double>) =
                raw.isBlank() || (parsed != null && parsed.isFinite() && parsed in range)
            fun validTime(value: String) = value.isBlank() || ReminderTimeParser.parse(value) != null
            fun validReminderTime(value: String) = ReminderTimeParser.parse(value) != null
            validationError = when {
                imagery.length > 40 || goal.length > 80 || (!under18 && (workSituation.length > 40 ||
                    shiftPattern.length > 80 || nextShift.length > 40 || availability.length > 250)) ->
                    "Some profile text is too long. Shorten the relevant field and try again."
                !under18 && height.isNotBlank() && (heightValue == null || !heightValue.isFinite() || heightValue !in if (units == ProfilePreferences.IMPERIAL_UNITS) 19.7..102.4 else 50.0..260.0) -> if (units == ProfilePreferences.IMPERIAL_UNITS) "Enter a height between 19.7 and 102.4 in." else "Enter a height between 50 and 260 cm."
                !AgeEligibility.isEligible(age) -> "Yo! Coach is available to people aged 14 to 120. Enter a valid age to continue."
                requestedUnder18 && !guardianReviewConfirmed -> "Please ask a parent or guardian to review Yo! Coach and confirm before saving this age."
                !under18 && targetWeight.isNotBlank() && (targetWeightValue == null || !targetWeightValue.isFinite() || targetWeightValue !in if (units == ProfilePreferences.IMPERIAL_UNITS) 44.0..1102.0 else 20.0..500.0) -> if (units == ProfilePreferences.IMPERIAL_UNITS) "Enter a target weight between 44 and 1,102 lb." else "Enter a target weight between 20 and 500 kg."
                targetSessions.isNotBlank() && (targetSessionsValue == null || targetSessionsValue !in 0..14) -> "Enter a weekly workout target from 0 to 14."
                (!under18 && !validNutritionTarget(targetCalories, targetCaloriesValue, 500.0..10000.0)) -> "Enter a calorie target between 500 and 10,000 kcal, or leave it blank."
                !under18 && (!validNutritionTarget(targetProtein, targetProteinValue, 1.0..1000.0) ||
                    !validNutritionTarget(targetCarbs, targetCarbsValue, 1.0..1000.0) ||
                    !validNutritionTarget(targetFat, targetFatValue, 1.0..1000.0)) -> "Enter macro targets between 1 and 1,000 g, or leave them blank."
                (!under18 && (!validTime(shiftStart) || !validTime(shiftEnd))) -> "Enter shift times in 24-hour HH:mm format."
                (!under18 && (!validReminderTime(workoutTime) || !validReminderTime(nutritionTime) || !validReminderTime(recoveryTime))) -> "Enter reminder times in 24-hour HH:mm format."
                (!under18 && shiftStart.isBlank() != shiftEnd.isBlank()) -> "Enter both shift start and end times, or leave both blank."
                else -> null
            }
            if (validationError == null) {
                ProfilePreferences.save(context,
                    mapOf(
                        "height" to if (under18) "" else (heightValue?.let { if (units == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.inchesToCentimetres(it) else it }?.toString() ?: ""), "age" to age, "sex" to if (under18) "" else imagery, "units" to units,
                        "goal" to if (under18 && goal !in youthGoals) "Build healthy habits" else goal, "body_goal" to if (under18) "Not set" else bodyGoal, "target_weight" to if (under18) "" else (targetWeightValue?.let { if (units == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.poundsToKilograms(it) else it }?.toString() ?: ""), "target_sessions_per_week" to if (under18) "" else targetSessions,
                        "target_calories_kcal" to if (under18) "" else targetCalories, "target_protein_grams" to if (under18) "" else targetProtein,
                        "target_carbs_grams" to if (under18) "" else targetCarbs, "target_fat_grams" to if (under18) "" else targetFat,
                        "work_situation" to if (under18) "Not set" else workSituation, "shift" to if (under18) "" else shiftPattern, "next_shift" to if (under18) "Not set" else nextShift, "shift_start" to if (under18) "" else shiftStart, "shift_end" to if (under18) "" else shiftEnd, "availability" to if (under18) "" else availability,
                        "workout_time" to workoutTime, "nutrition_time" to nutritionTime, "recovery_time" to recoveryTime, "workout_days" to workoutDays, "training_experience" to trainingExperience
                    ),
                    mapOf(
                        "workout_notifications" to (workoutNotifications && !under18),
                        "nutrition_notifications" to (nutritionNotifications && !under18),
                        "recovery_notifications" to (recoveryNotifications && !under18),
                        "guardian_review_acknowledged" to (requestedUnder18 && guardianReviewConfirmed)
                    ))
                if (under18) {
                    workoutNotifications = false
                    nutritionNotifications = false
                    recoveryNotifications = false
                    targetSessions = ""
                    Under18PrivacyGuard.enforce(context)
                }
                onAgeSaved(age)
                saved = true
                // Alarm scheduling is independent of notification permission. This also
                // cancels disabled reminders even when Android notifications are denied.
                CoachReminderScheduler.scheduleAll(context)
                if ((workoutNotifications || nutritionNotifications || recoveryNotifications) &&
                    Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else saved = false
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Save profile") }

        validationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (saved) Text("Profile and preferences saved on this device.", color = MaterialTheme.colorScheme.primary)
        Text(
            if (under18) {
                "Your profile and logs stay on this device. AI sharing is unavailable in under-18 mode."
            } else {
                "Your profile and logs stay on this device. AI requests are currently disabled; no personal data is sent to Gemini in this build."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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

private suspend fun <T> runCancellable(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (failure: Exception) {
    Result.failure(failure)
}
