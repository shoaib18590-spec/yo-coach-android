package com.yocoach.android.ui.profile

import androidx.activity.compose.BackHandler
import com.yocoach.android.AppRoutes
import com.yocoach.android.ui.features.UnsavedWorkExitDialog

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.local.BackupExport
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.local.PersonalDataResetRepository
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.ui.health.HealthConnectStepsCard
import com.yocoach.android.data.settings.UnitConversions
import com.yocoach.android.data.notifications.CoachReminderScheduler
import com.yocoach.android.data.notifications.ReminderTimeParser
import com.yocoach.android.domain.progress.BodyWeightReferenceRangeCalculator
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.data.settings.Under18PrivacyGuard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProfileScreen(onOpenFeature: (String) -> Unit = {}, onAgeSaved: (String) -> Unit = {}, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val activityContext = LocalContext.current
    val context = activityContext.applicationContext
    val uriHandler = LocalUriHandler.current
    var height by remember {
        mutableStateOf(ProfilePreferences.read(context, "height").toDoubleOrNull()?.let {
            if (ProfilePreferences.usesImperial(context)) UnitConversions.centimetresToInches(it).toString() else it.toString()
        }.orEmpty())
    }
    val savedAgeAtOpen = remember { ProfilePreferences.read(context, "age") }
    var age by remember { mutableStateOf(savedAgeAtOpen) }
    var guardianReviewAcknowledged by remember { mutableStateOf(ProfilePreferences.readFlag(context, "guardian_review_acknowledged")) }
    var imagery by remember { mutableStateOf(ProfilePreferences.read(context, "sex", "Not set")) }
    var units by remember { mutableStateOf(ProfilePreferences.read(context, "units", "Metric (kg / cm)")) }
    var goal by remember { mutableStateOf(ProfilePreferences.read(context, "goal", "General fitness")) }
    var bodyGoal by remember { mutableStateOf(ProfilePreferences.read(context, "body_goal", "Not set")) }
    var targetWeight by remember {
        mutableStateOf(ProfilePreferences.read(context, "target_weight").toDoubleOrNull()?.let {
            if (ProfilePreferences.usesImperial(context)) UnitConversions.kilogramsToPounds(it).toString() else it.toString()
        }.orEmpty())
    }
    var targetSessions by remember { mutableStateOf(ProfilePreferences.read(context, "target_sessions_per_week", "4").toIntOrNull()?.coerceIn(1, 7)?.toString() ?: "4") }
    var targetCalories by remember { mutableStateOf(ProfilePreferences.read(context, "target_calories_kcal")) }
    var targetProtein by remember { mutableStateOf(ProfilePreferences.read(context, "target_protein_grams")) }
    var targetCarbs by remember { mutableStateOf(ProfilePreferences.read(context, "target_carbs_grams")) }
    var targetFat by remember { mutableStateOf(ProfilePreferences.read(context, "target_fat_grams")) }
    var workSituation by remember { mutableStateOf(ProfilePreferences.read(context, "work_situation", "Not set")) }
    var shiftPattern by remember { mutableStateOf(ProfilePreferences.read(context, "shift", "")) }
    var availability by remember { mutableStateOf(ProfilePreferences.read(context, "availability", "")) }
    var nextShift by remember { mutableStateOf(ProfilePreferences.read(context, "next_shift", "Not set")) }
    var shiftStart by remember { mutableStateOf(ProfilePreferences.read(context, "shift_start")) }
    var shiftEnd by remember { mutableStateOf(ProfilePreferences.read(context, "shift_end")) }
    var workoutNotifications by remember { mutableStateOf(ProfilePreferences.readFlag(context, "workout_notifications", false)) }
    var nutritionNotifications by remember { mutableStateOf(ProfilePreferences.readFlag(context, "nutrition_notifications", false)) }
    var recoveryNotifications by remember { mutableStateOf(ProfilePreferences.readFlag(context, "recovery_notifications", false)) }
    var workoutTime by remember { mutableStateOf(ProfilePreferences.read(context, "workout_time", "18:00")) }
    var nutritionTime by remember { mutableStateOf(ProfilePreferences.read(context, "nutrition_time", "12:30")) }
    var recoveryTime by remember { mutableStateOf(ProfilePreferences.read(context, "recovery_time", "21:00")) }
    var saved by remember { mutableStateOf(false) }
    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }
    var showUnsavedExitDialog by rememberSaveable { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var notificationPermissionDenied by remember { mutableStateOf(false) }
    var backupStatus by remember { mutableStateOf<String?>(null) }
    var backupInProgress by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var deleteInProgress by remember { mutableStateOf(false) }
    var deleteStatus by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val under18 = AgeEligibility.isUnder18(age)
    val youthGoals = setOf("General fitness", "Build strength", "Improve endurance", "Build healthy habits")

    fun changed() { saved = false; hasUnsavedChanges = true; validationError = null; notificationPermissionDenied = false }
    LaunchedEffect(hasUnsavedChanges) { onDirtyStateChanged(hasUnsavedChanges) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationPermissionDenied = !granted
        if (granted) CoachReminderScheduler.scheduleAll(context)
    }
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            backupInProgress = true
            backupStatus = "Creating your data archive…"
            coroutineScope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) { BackupExport.export(context, uri) }
                }
                backupInProgress = false
                backupStatus = result.fold(
                    onSuccess = { archive ->
                        "Backup created: ${archive.photoCount} food photos and ${archive.progressPhotoCount} progress photos included."
                    },
                    onFailure = { failure -> "Backup export failed: ${failure.message ?: "unknown error"}" }
                )
            }
        }
    }
    fun saveProfile(exitAfterSave: Boolean = false) {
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
                !AgeEligibility.isEligible(age) -> "Yo! Coach is available to people aged 14 to 120."
                under18 && age != savedAgeAtOpen && !guardianReviewAcknowledged -> "Confirm that a parent or guardian has reviewed Yo! Coach before changing this profile to under-18 mode."
                goal.length > 80 || (!under18 && (imagery.length > 40 || workSituation.length > 40 ||
                    shiftPattern.length > 80 || nextShift.length > 40 || availability.length > 250)) ->
                    "Some profile text is too long. Shorten the relevant field and try again."
                !under18 && height.isNotBlank() && (heightValue == null || !heightValue.isFinite() || heightValue !in if (units == ProfilePreferences.IMPERIAL_UNITS) 19.7..102.4 else 50.0..260.0) -> if (units == ProfilePreferences.IMPERIAL_UNITS) "Enter a height between 19.7 and 102.4 in." else "Enter a height between 50 and 260 cm."
                !under18 && targetWeight.isNotBlank() && (targetWeightValue == null || !targetWeightValue.isFinite() || targetWeightValue !in if (units == ProfilePreferences.IMPERIAL_UNITS) 44.0..1102.0 else 20.0..500.0) -> if (units == ProfilePreferences.IMPERIAL_UNITS) "Enter a target weight between 44 and 1,102 lb." else "Enter a target weight between 20 and 500 kg."
                !under18 && (targetSessionsValue == null || targetSessionsValue !in 1..7) -> "Enter a weekly workout target from 1 to 7 days."
                !under18 && !validNutritionTarget(targetCalories, targetCaloriesValue, 500.0..10000.0) -> "Enter a calorie target between 500 and 10,000 kcal, or leave it blank."
                !under18 && (!validNutritionTarget(targetProtein, targetProteinValue, 1.0..1000.0) ||
                    !validNutritionTarget(targetCarbs, targetCarbsValue, 1.0..1000.0) ||
                    !validNutritionTarget(targetFat, targetFatValue, 1.0..1000.0)) -> "Enter macro targets between 1 and 1,000 g, or leave them blank."
                !under18 && (!validTime(shiftStart) || !validTime(shiftEnd)) -> "Enter shift times in 24-hour HH:mm format."
                !under18 && (!validReminderTime(workoutTime) || !validReminderTime(nutritionTime) || !validReminderTime(recoveryTime)) -> "Enter reminder times in 24-hour HH:mm format."
                !under18 && shiftStart.isBlank() != shiftEnd.isBlank() -> "Enter both shift start and end times, or leave both blank."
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
                        "workout_time" to if (under18) "" else workoutTime, "nutrition_time" to if (under18) "" else nutritionTime, "recovery_time" to if (under18) "" else recoveryTime
                    ),
                    mapOf(
                        "workout_notifications" to (workoutNotifications && !under18),
                        "nutrition_notifications" to (nutritionNotifications && !under18),
                        "recovery_notifications" to (recoveryNotifications && !under18),
                        "guardian_review_acknowledged" to if (age != savedAgeAtOpen && under18) guardianReviewAcknowledged else ProfilePreferences.readFlag(context, "guardian_review_acknowledged")
                    ))
                if (under18) Under18PrivacyGuard.enforce(context)
                onAgeSaved(age)
                saved = true
                hasUnsavedChanges = false
                if (exitAfterSave) {
                    showUnsavedExitDialog = false
                    onOpenFeature(AppRoutes.HOME)
                }
                // Alarm scheduling is independent of notification permission. This also
                // cancels disabled reminders even when Android notifications are denied.
                CoachReminderScheduler.scheduleAll(context)
                if (!under18 && (workoutNotifications || nutritionNotifications || recoveryNotifications) &&
                    Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                saved = false
                showUnsavedExitDialog = false
            }
    }

    fun resetProfileForm() {
        units = ProfilePreferences.read(context, "units", "Metric (kg / cm)")
        val imperial = units == ProfilePreferences.IMPERIAL_UNITS
        height = ProfilePreferences.read(context, "height").toDoubleOrNull()?.let {
            if (imperial) UnitConversions.centimetresToInches(it).toString() else it.toString()
        }.orEmpty()
        age = ProfilePreferences.read(context, "age")
        imagery = ProfilePreferences.read(context, "sex", "Not set")
        goal = ProfilePreferences.read(context, "goal", "General fitness")
        bodyGoal = ProfilePreferences.read(context, "body_goal", "Not set")
        targetWeight = ProfilePreferences.read(context, "target_weight").toDoubleOrNull()?.let {
            if (imperial) UnitConversions.kilogramsToPounds(it).toString() else it.toString()
        }.orEmpty()
        targetSessions = ProfilePreferences.read(context, "target_sessions_per_week", "4").toIntOrNull()?.coerceIn(1, 7)?.toString() ?: "4"
        targetCalories = ProfilePreferences.read(context, "target_calories_kcal")
        targetProtein = ProfilePreferences.read(context, "target_protein_grams")
        targetCarbs = ProfilePreferences.read(context, "target_carbs_grams")
        targetFat = ProfilePreferences.read(context, "target_fat_grams")
        workSituation = ProfilePreferences.read(context, "work_situation", "Not set")
        shiftPattern = ProfilePreferences.read(context, "shift", "")
        availability = ProfilePreferences.read(context, "availability", "")
        nextShift = ProfilePreferences.read(context, "next_shift", "Not set")
        shiftStart = ProfilePreferences.read(context, "shift_start")
        shiftEnd = ProfilePreferences.read(context, "shift_end")
        workoutNotifications = ProfilePreferences.readFlag(context, "workout_notifications", false)
        nutritionNotifications = ProfilePreferences.readFlag(context, "nutrition_notifications", false)
        recoveryNotifications = ProfilePreferences.readFlag(context, "recovery_notifications", false)
        workoutTime = ProfilePreferences.read(context, "workout_time", "18:00")
        nutritionTime = ProfilePreferences.read(context, "nutrition_time", "12:30")
        recoveryTime = ProfilePreferences.read(context, "recovery_time", "21:00")
        saved = false
        validationError = null
        notificationPermissionDenied = false
        hasUnsavedChanges = false
    }

    BackHandler(
        enabled = hasUnsavedChanges && !showUnsavedExitDialog && !showDeleteConfirmation && !backupInProgress && !deleteInProgress
    ) { showUnsavedExitDialog = true }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Your profile", style = MaterialTheme.typography.headlineMedium, color = com.yocoach.android.ui.theme.YoCoachCategoryColors.profile)
        Text("Set the context your coach should use. Everything here is optional except what you choose to enter.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dedicated settings", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(onClick = { onOpenFeature("work_schedule") }, modifier = Modifier.fillMaxWidth()) { Text("Work schedule") }
                OutlinedButton(onClick = { onOpenFeature("my_targets") }, modifier = Modifier.fillMaxWidth()) { Text("My targets") }
                OutlinedButton(onClick = { onOpenFeature("recovery_preferences") }, modifier = Modifier.fillMaxWidth()) { Text("Recovery preferences") }
                OutlinedButton(onClick = { onOpenFeature("notifications_settings") }, modifier = Modifier.fillMaxWidth()) { Text("Notifications") }
                OutlinedButton(onClick = { onOpenFeature("ai_data_sharing") }, modifier = Modifier.fillMaxWidth()) { Text("AI data sharing") }
                OutlinedButton(onClick = { onOpenFeature("habit_tracker") }, modifier = Modifier.fillMaxWidth()) { Text("Habit tracker") }
                OutlinedButton(onClick = { onOpenFeature("personal_info") }, modifier = Modifier.fillMaxWidth()) { Text("Personal information") }
                OutlinedButton(onClick = { onOpenFeature("goal_selection") }, modifier = Modifier.fillMaxWidth()) { Text("Choose goals") }
                OutlinedButton(onClick = { onOpenFeature("training_setup") }, modifier = Modifier.fillMaxWidth()) { Text("Training setup") }
                OutlinedButton(onClick = { onOpenFeature("integrations") }, modifier = Modifier.fillMaxWidth()) { Text("Integrations") }
                OutlinedButton(onClick = { onOpenFeature("data_backup") }, modifier = Modifier.fillMaxWidth()) { Text("Data backup") }
                OutlinedButton(onClick = { onOpenFeature("export_data") }, modifier = Modifier.fillMaxWidth()) { Text("Export data") }
                OutlinedButton(onClick = { onOpenFeature("reset_options") }, modifier = Modifier.fillMaxWidth()) { Text("Reset options") }
                OutlinedButton(onClick = { onOpenFeature("plan_approval") }, modifier = Modifier.fillMaxWidth()) { Text("Plan approval") }
                OutlinedButton(onClick = { onOpenFeature("progression_assistant") }, modifier = Modifier.fillMaxWidth()) { Text("Progression assistant") }
                OutlinedButton(onClick = { onOpenFeature("weekly_coach_review") }, modifier = Modifier.fillMaxWidth()) { Text("Weekly coach review") }
                OutlinedButton(onClick = { onOpenFeature("progress_photos") }, modifier = Modifier.fillMaxWidth()) { Text("Progress photos") }
                OutlinedButton(onClick = { onOpenFeature("permissions") }, modifier = Modifier.fillMaxWidth()) { Text("Permissions") }
                OutlinedButton(onClick = { onOpenFeature("app_settings") }, modifier = Modifier.fillMaxWidth()) { Text("App settings") }
                OutlinedButton(onClick = { onOpenFeature("export_share") }, modifier = Modifier.fillMaxWidth()) { Text("Export & share") }
            }
        }
        if (!under18) {
            Text("Settings & connections", style = MaterialTheme.typography.titleLarge)
            PaidAiServicesCard()
            HealthConnectStepsCard()
            GoogleAccountCard()
        }
        PrivacyPolicyCard()

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("About you", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(age, {
                    val updatedAge = it.filter(Char::isDigit).take(3)
                    age = updatedAge
                    if (updatedAge != savedAgeAtOpen && AgeEligibility.isUnder18(updatedAge)) {
                        guardianReviewAcknowledged = false
                    }
                    if (AgeEligibility.isUnder18(updatedAge) && goal !in youthGoals) {
                        goal = "Build healthy habits"
                    }
                    changed()
                }, label = { Text("Age (14+)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                if (under18 && age != savedAgeAtOpen) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(
                            checked = guardianReviewAcknowledged,
                            onCheckedChange = { guardianReviewAcknowledged = it; changed() }
                        )
                        Text(
                            "A parent or guardian has reviewed Yo! Coach and agrees to my use of it.",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        "This records an acknowledgement only. It does not verify the adult's identity or establish independently verified parental consent.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!under18) {
                    OutlinedTextField(height, { height = it.filter { c -> c.isDigit() || c == '.' }.take(7); changed() }, label = { Text("Height (${if (units == ProfilePreferences.IMPERIAL_UNITS) "in" else "cm"})") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    val heightCm = height.toDoubleOrNull()?.let {
                        if (units == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.inchesToCentimetres(it) else it
                    }
                    val ageForReference = age.toIntOrNull()
                    if (ageForReference != null && ageForReference in 18..120) {
                        BodyWeightReferenceRangeCalculator.calculate(heightCm)?.let { range ->
                            val minimum = if (units == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.kilogramsToPounds(range.minimumKg) else range.minimumKg
                            val maximum = if (units == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.kilogramsToPounds(range.maximumKg) else range.maximumKg
                            val unit = if (units == ProfilePreferences.IMPERIAL_UNITS) "lb" else "kg"
                            Text("Adult BMI reference range: ${"%.1f".format(minimum)}–${"%.1f".format(maximum)} $unit",
                                style = MaterialTheme.typography.bodyMedium)
                            Text("A general reference only. BMI does not distinguish muscle from fat and is not a personal target.",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    OutlinedTextField(imagery, { imagery = it; changed() }, label = { Text("Exercise imagery preference (e.g. male / female)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                } else {
                    Text(
                        "Under-18 mode does not collect height, body-composition or exercise-imagery profile data.",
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
                    Text("Choose a positive activity goal. Body-weight, body-composition and calorie targets are not available in under-18 mode.")
                    youthGoals.forEach { option ->
                        Row(
                            Modifier.fillMaxWidth().clickable { goal = option; changed() },
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(selected = goal == option, onClick = { goal = option; changed() })
                            Text(option, modifier = Modifier.padding(top = 12.dp))
                        }
                    }
                } else {
                    OutlinedTextField(goal, { goal = it; changed() }, label = { Text("Main goal") }, modifier = Modifier.fillMaxWidth())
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
                    OutlinedTextField(targetSessions, { targetSessions = it.filter(Char::isDigit).take(2); changed() }, label = { Text("Target workout days per week") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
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
    
        }

        if (!under18) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Notification preferences", style = MaterialTheme.typography.titleLarge)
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
    
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Your data and privacy", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Your training, nutrition, progress, coach conversations, profile preferences and private photographs are stored locally. Yo! Coach does not upload backups to a cloud service.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    if (under18) "Local backup export is unavailable in under-18 mode. Restore is currently disabled for everyone."
                    else "You can create an adult-profile backup before changing phones or uninstalling the app. Restore is currently disabled for everyone, so an archive cannot yet be imported into this installation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { backupLauncher.launch("YoCoach-backup-${java.time.LocalDate.now()}.zip") },
                    enabled = !under18 && !backupInProgress && !deleteInProgress,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (backupInProgress || deleteInProgress) "Working…" else "Create local backup") }
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Restore temporarily unavailable") }
                Text(
                    "The archive includes the local Room database, referenced food and progress photos, profile preferences and explicit coach-sharing choices. Provider credentials and Android Keystore secrets are excluded. The ZIP is not encrypted; store it privately. Restore is disabled for all profiles until its recovery process has separate approval and complete verification.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                backupStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = if (it.contains("failed", ignoreCase = true)) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                }
                TextButton(
                    onClick = { showDeleteConfirmation = true },
                    enabled = !backupInProgress && !deleteInProgress
                ) {
                    Text("Delete all local data", color = MaterialTheme.colorScheme.error)
                }
                deleteStatus?.let {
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

        Button(onClick = { saveProfile() }, modifier = Modifier.fillMaxWidth()) { Text("Save profile") }

        if (showUnsavedExitDialog) {
            UnsavedWorkExitDialog(
                onSave = { saveProfile(exitAfterSave = true) },
                onDiscard = {
                    showUnsavedExitDialog = false
                    resetProfileForm()
                    onOpenFeature(AppRoutes.HOME)
                },
                onCancel = { showUnsavedExitDialog = false }
            )
        }
        validationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (saved) Text("Profile and preferences saved on this device.", color = MaterialTheme.colorScheme.primary)
        Text(
            if (under18) "Under-18 mode keeps coaching notes on this device. No AI provider is available for under-18 profiles in this release; AI data sharing and external credentials are disabled."
            else "Your profile is stored locally. If you enable sharing categories in Coach, selected context may be sent to your connected AI provider when you send a message. Provider credentials remain encrypted on this device.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = { if (!deleteInProgress) showDeleteConfirmation = false },
                title = { Text("Permanently delete all local data?") },
                text = {
                    Text(
                        "This permanently deletes workouts, nutrition logs, progress, coach conversations, profile preferences, saved AI provider keys and private food/progress photographs from this installation. The app will return to first-run onboarding. Exported ZIP backups saved outside the app are not deleted and must be removed separately. This cannot be undone."
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = !deleteInProgress,
                        onClick = {
                            showDeleteConfirmation = false
                            deleteInProgress = true
                            deleteStatus = null
                            coroutineScope.launch {
                                val result = runCatching {
                                    withContext(Dispatchers.IO) {
                                        PersonalDataResetRepository.deleteAll(context, DatabaseProvider.get(context))
                                    }
                                }
                                deleteInProgress = false
                                result.onSuccess { reset ->
                                    if (reset.complete) {
                                        val launchIntent = activityContext.packageManager
                                            .getLaunchIntentForPackage(activityContext.packageName)
                                        if (launchIntent != null) {
                                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                            activityContext.startActivity(launchIntent)
                                        }
                                    } else {
                                        deleteStatus = buildString {
                                            append(if (reset.databaseCleared) "Personal records were cleared, but cleanup remains: " else "Data reset failed: ")
                                            append(reset.cleanupFailures.joinToString("; "))
                                            append(" Select Delete all local data again to retry cleanup.")
                                        }
                                    }
                                }.onFailure { failure ->
                                    deleteStatus = "Local data deletion could not be completed: ${failure.message ?: "unknown error"}"
                                }
                            }
                        }
                    ) { Text(if (deleteInProgress) "Deleting…" else "Delete permanently", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(
                        enabled = !deleteInProgress,
                        onClick = { showDeleteConfirmation = false }
                    ) { Text("Cancel") }
                }
            )
        }


    }
}

@Composable
private fun PreferenceSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
