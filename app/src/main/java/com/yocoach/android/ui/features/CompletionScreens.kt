package com.yocoach.android.ui.features


import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.graphics.Bitmap
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.yocoach.android.data.notifications.CoachReminderScheduler
import com.yocoach.android.data.local.BackupExport
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.local.PersonalDataResetRepository
import com.yocoach.android.data.local.ProgressPhotoStorage
import com.yocoach.android.data.local.entity.ProgressPhotoEntity
import com.yocoach.android.data.local.entity.BodyWeightEntryEntity
import com.yocoach.android.data.local.entity.BodyMeasurementEntity
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.data.settings.WeeklyWorkoutPlanPreferences
import com.yocoach.android.domain.daily.DailyNutritionCalculator
import com.yocoach.android.ui.health.HealthConnectStepsCard
import com.yocoach.android.ui.onboarding.AiConnectionsPanel
import com.yocoach.android.data.settings.UnitConversions
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.domain.training.WorkoutAchievementRules
import com.yocoach.android.data.repository.TrainingAdjustmentProposalRepository
import com.yocoach.android.data.repository.CoachLocalContextRepository
import com.yocoach.android.data.repository.ProgrammeRepository
import com.yocoach.android.data.local.dao.ExerciseStrengthTrendRow
import com.yocoach.android.data.local.entity.HabitEntity
import com.yocoach.android.data.local.entity.HabitCompletionEntity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.data.settings.CoachSharingPreferences
import com.yocoach.android.domain.coach.CoachContextCategory

@Composable
internal fun UnsavedEditorExitGuard(
    isDirty: Boolean,
    onSave: () -> Unit,
    onDiscard: () -> Unit
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = isDirty && !showDialog) { showDialog = true }
    if (showDialog) {
        UnsavedWorkExitDialog(
            onSave = { showDialog = false; onSave() },
            onDiscard = { showDialog = false; onDiscard() },
            onCancel = { showDialog = false }
        )
    }
}

@Composable
fun WorkScheduleScreen(onExit: () -> Unit = {}, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    var situation by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "work_situation", "Not set")) }
    var pattern by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "shift", "")) }
    var nextShift by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "next_shift", "")) }
    var start by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "shift_start", "")) }
    var end by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "shift_end", "")) }
    var availability by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "availability", "")) }
    var saved by rememberSaveable { mutableStateOf(false) }
    var dirty by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(dirty) { onDirtyStateChanged(dirty) }

    fun save(exit: Boolean = false) {
        ProfilePreferences.save(context, mapOf(
            "work_situation" to situation, "shift" to pattern, "next_shift" to nextShift,
            "shift_start" to start, "shift_end" to end, "availability" to availability
        ), emptyMap())
        saved = true
        dirty = false
        if (exit) onExit()
    }
    fun discard() {
        situation = ProfilePreferences.read(context, "work_situation", "Not set")
        pattern = ProfilePreferences.read(context, "shift", "")
        nextShift = ProfilePreferences.read(context, "next_shift", "")
        start = ProfilePreferences.read(context, "shift_start", "")
        end = ProfilePreferences.read(context, "shift_end", "")
        availability = ProfilePreferences.read(context, "availability", "")
        saved = false
        dirty = false
        onExit()
    }
    fun changed() { saved = false; dirty = true }

    FeaturePage("Work schedule", "Optional context to help place sessions around your real availability.") {
        UnsavedEditorExitGuard(isDirty = dirty, onSave = { save(exit = true) }, onDiscard = { discard() })
        listOf("Not set", "Not working", "Self-employed", "Fixed working hours", "Rotating shifts", "Flexible / variable hours").forEach { choice ->
            Row(Modifier.fillMaxWidth().clickable {
                situation = choice
                if (choice == "Not set" || choice == "Not working") {
                    pattern = ""; nextShift = ""; start = ""; end = ""; availability = ""
                }
                changed()
            }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RadioButton(selected = situation == choice, onClick = {
                    situation = choice
                    if (choice == "Not set" || choice == "Not working") {
                        pattern = ""; nextShift = ""; start = ""; end = ""; availability = ""
                    }
                    changed()
                })
                Text(choice, modifier = Modifier.padding(top = 12.dp))
            }
        }
        if (situation != "Not set" && situation != "Not working") {
            OutlinedTextField(pattern, { pattern = it; changed() }, Modifier.fillMaxWidth(), label = { Text("Shift pattern / rotation") })
            OutlinedTextField(nextShift, { nextShift = it; changed() }, Modifier.fillMaxWidth(), label = { Text("Next shift or working day") })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(start, { start = it; changed() }, Modifier.weight(1f), label = { Text("Start (HH:MM)") }, singleLine = true)
                OutlinedTextField(end, { end = it; changed() }, Modifier.weight(1f), label = { Text("End (HH:MM)") }, singleLine = true)
            }
            OutlinedTextField(availability, { availability = it; changed() }, Modifier.fillMaxWidth(), label = { Text("Preferred training availability") })
        }
        Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) { Text("Save work schedule") }
        if (saved) Text("Your work schedule has been saved on this device.", color = MaterialTheme.colorScheme.primary)
        Text("This context helps suggest realistic timing. It never changes your programme automatically.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun MyTargetsScreen(onExit: () -> Unit = {}, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val imperial = ProfilePreferences.usesImperial(context)
    val today = remember { LocalDate.now() }
    val weekStart = remember(today) {
        today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
    }
    val weights by (if (under18) kotlinx.coroutines.flow.flowOf(emptyList<BodyWeightEntryEntity>())
        else database.progressDao().observeWeights()).collectAsStateWithLifecycle(emptyList())
    val sessions by database.workoutSessionDao().observeBetweenDates(
        weekStart.toString(), weekStart.plusDays(6).toString()
    ).collectAsStateWithLifecycle(emptyList())
    var weight by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_weight").toDoubleOrNull()?.let { if (imperial) UnitConversions.kilogramsToPounds(it).toString() else it.toString() }.orEmpty()) }
    var sessionTarget by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_sessions_per_week", "4")) }
    var calories by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_calories_kcal")) }
    var protein by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_protein_grams")) }
    var carbs by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_carbs_grams")) }
    var fat by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_fat_grams")) }
    var saved by rememberSaveable { mutableStateOf(false) }
    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }
    var showUnsavedExitDialog by rememberSaveable { mutableStateOf(false) }
    val completedThisWeek = sessions.count { it.status == "COMPLETED" }
    val targetSessions = sessionTarget.toIntOrNull()?.takeIf { it in 1..7 }
    val targetWeightKilograms = ProfilePreferences.read(context, "target_weight").toDoubleOrNull()
        ?.takeIf { it.isFinite() && it in 20.0..500.0 }
    val weightProgress = if (!under18 && weights.size >= 2 && targetWeightKilograms != null) {
        val baseline = weights.last().weightKilograms
        val current = weights.first().weightKilograms
        val targetDelta = targetWeightKilograms - baseline
        if (kotlin.math.abs(targetDelta) < 0.01) {
            if (kotlin.math.abs(current - targetWeightKilograms) <= 0.5) 1f else 0f
        } else ((current - baseline) / targetDelta).toFloat().coerceIn(0f, 1f)
    } else null
    val weightRange = if (imperial) 44.0..1102.0 else 20.0..500.0
    val valid = (weight.isBlank() || (weight.toDoubleOrNull()?.let { it in weightRange } == true)) &&
        (sessionTarget.isBlank() || sessionTarget.toIntOrNull()?.let { it in 1..7 } == true) &&
        (calories.isBlank() || calories.toIntOrNull()?.let { it in 500..10000 } == true) &&
        listOf(protein, carbs, fat).all { it.isBlank() || it.toIntOrNull()?.let { value -> value in 1..1000 } == true }

    fun saveTargets(exitAfterSave: Boolean = false) {
        if (!valid) {
            showUnsavedExitDialog = false
            return
        }
        ProfilePreferences.save(context, mapOf(
            "target_weight" to (weight.toDoubleOrNull()?.let { if (imperial) UnitConversions.poundsToKilograms(it) else it }?.toString() ?: ""),
            "target_sessions_per_week" to sessionTarget, "target_calories_kcal" to calories,
            "target_protein_grams" to protein, "target_carbs_grams" to carbs, "target_fat_grams" to fat
        ), emptyMap())
        saved = true
        hasUnsavedChanges = false
        if (exitAfterSave) {
            showUnsavedExitDialog = false
            onExit()
        }
    }

    fun resetTargets() {
        weight = ProfilePreferences.read(context, "target_weight").toDoubleOrNull()?.let {
            if (imperial) UnitConversions.kilogramsToPounds(it).toString() else it.toString()
        }.orEmpty()
        sessionTarget = ProfilePreferences.read(context, "target_sessions_per_week", "4")
        calories = ProfilePreferences.read(context, "target_calories_kcal")
        protein = ProfilePreferences.read(context, "target_protein_grams")
        carbs = ProfilePreferences.read(context, "target_carbs_grams")
        fat = ProfilePreferences.read(context, "target_fat_grams")
        saved = false
        hasUnsavedChanges = false
    }

    LaunchedEffect(hasUnsavedChanges) { onDirtyStateChanged(hasUnsavedChanges) }

    BackHandler(enabled = hasUnsavedChanges && !showUnsavedExitDialog) {
        showUnsavedExitDialog = true
    }

    FeaturePage("My targets", "Targets are optional, editable and never changed by the coach without your approval.") {
        if (showUnsavedExitDialog) {
            UnsavedWorkExitDialog(
                onSave = { saveTargets(exitAfterSave = true) },
                onDiscard = {
                    resetTargets()
                    showUnsavedExitDialog = false
                    onExit()
                },
                onCancel = { showUnsavedExitDialog = false }
            )
        }
        if (under18) {
            FeatureCard("Activity goals", "Under-18 mode keeps the focus on positive activity and healthy habits. Weight and calorie targets are unavailable.")
            Text("Your current activity goal: " + ProfilePreferences.read(context, "goal", "Build healthy habits"))
            FeatureCard(
                "Weekly activity",
                "$completedThisWeek completed workout(s) recorded this week. Choose a comfortable routine and focus on consistency, not a numeric weight or calorie target."
            )
        } else {
            Text("Your current progress", style = MaterialTheme.typography.titleMedium)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Weekly workouts", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (targetSessions != null) "$completedThisWeek of $targetSessions completed this week"
                        else "$completedThisWeek completed this week · no weekly target set",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (targetSessions != null) {
                        LinearProgressIndicator(
                            progress = (completedThisWeek.toFloat() / targetSessions.coerceAtLeast(1)).coerceIn(0f, 1f),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            if (targetWeightKilograms != null) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Weight target", style = MaterialTheme.typography.titleMedium)
                        val latestWeight = weights.firstOrNull()
                        Text(
                            if (latestWeight == null) "No weigh-in recorded yet · Target " +
                                "%.1f %s".format(ProfilePreferences.displayWeight(context, targetWeightKilograms), ProfilePreferences.weightLabel(context))
                            else "Current %.1f %s · Target %.1f %s".format(
                                ProfilePreferences.displayWeight(context, latestWeight.weightKilograms),
                                ProfilePreferences.weightLabel(context),
                                ProfilePreferences.displayWeight(context, targetWeightKilograms),
                                ProfilePreferences.weightLabel(context)
                            )
                        )
                        if (weightProgress != null) {
                            LinearProgressIndicator(progress = weightProgress, modifier = Modifier.fillMaxWidth())
                            Text("%.0f%% progress from your earliest saved weigh-in".format(weightProgress * 100f),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Text("Save at least two weigh-ins to show progress from your starting point.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            OutlinedTextField(weight, { weight = it.filter { ch -> ch.isDigit() || ch == '.' }; saved = false; hasUnsavedChanges = true }, Modifier.fillMaxWidth(), label = { Text("Target weight (${if (imperial) "lb" else "kg"})") })
            OutlinedTextField(sessionTarget, { sessionTarget = it.filter(Char::isDigit).take(1); saved = false; hasUnsavedChanges = true }, Modifier.fillMaxWidth(), label = { Text("Workout days per week (1–7)") })
            OutlinedTextField(calories, { calories = it.filter(Char::isDigit); saved = false; hasUnsavedChanges = true }, Modifier.fillMaxWidth(), label = { Text("Daily calorie target (optional)") })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(protein, { protein = it.filter(Char::isDigit); saved = false; hasUnsavedChanges = true }, Modifier.weight(1f), label = { Text("Protein g") })
                OutlinedTextField(carbs, { carbs = it.filter(Char::isDigit); saved = false; hasUnsavedChanges = true }, Modifier.weight(1f), label = { Text("Carbs g") })
                OutlinedTextField(fat, { fat = it.filter(Char::isDigit); saved = false; hasUnsavedChanges = true }, Modifier.weight(1f), label = { Text("Fat g") })
            }
            Button(onClick = { saveTargets() }, enabled = valid, modifier = Modifier.fillMaxWidth()) { Text("Save targets") }
            if (!valid) Text("Check the values or leave an optional target blank.", color = MaterialTheme.colorScheme.error)
            if (saved) Text("Targets saved.", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun RecoveryPreferencesScreen() {
    val context = LocalContext.current
    var askReadiness by remember { mutableStateOf(ProfilePreferences.readFlag(context, "recovery_readiness_prompt", true)) }
    var painCaution by remember { mutableStateOf(ProfilePreferences.readFlag(context, "recovery_pain_caution", true)) }
    var recoverySuggestions by remember { mutableStateOf(ProfilePreferences.readFlag(context, "recovery_suggestions", true)) }
    FeaturePage("Recovery preferences", "Choose how Yo! Coach presents recovery check-ins and guidance.") {
        listOf(Triple("readiness_prompt", "Readiness check-in reminders", askReadiness), Triple("pain_caution", "Highlight pain or unusual symptoms", painCaution), Triple("recovery_suggestions", "Show recovery suggestions", recoverySuggestions)).forEach { (key, label, checked) ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, modifier = Modifier.weight(1f).padding(end = 12.dp))
                Switch(checked = checked, onCheckedChange = { value ->
                    val preferenceKey = when (key) {
                        "readiness_prompt" -> "recovery_readiness_prompt"
                        "pain_caution" -> "recovery_pain_caution"
                        else -> "recovery_suggestions"
                    }
                    ProfilePreferences.save(context, emptyMap(), mapOf(preferenceKey to value))
                    when (key) { "readiness_prompt" -> askReadiness = value; "pain_caution" -> painCaution = value; else -> recoverySuggestions = value }
                })
            }
        }
        FeatureCard("Your control stays central", "These preferences only affect reminders and how guidance is presented. Yo! Coach never changes or cancels a workout automatically.")
    }
}

@Composable
fun NotificationsSettingsScreen() {
    val context = LocalContext.current
    var workout by remember { mutableStateOf(ProfilePreferences.readFlag(context, "workout_notifications")) }
    var nutrition by remember { mutableStateOf(ProfilePreferences.readFlag(context, "nutrition_notifications")) }
    var recovery by remember { mutableStateOf(ProfilePreferences.readFlag(context, "recovery_notifications")) }
    var workoutTime by remember { mutableStateOf(ProfilePreferences.read(context, "workout_time", "18:00")) }
    var nutritionTime by remember { mutableStateOf(ProfilePreferences.read(context, "nutrition_time", "12:30")) }
    var recoveryTime by remember { mutableStateOf(ProfilePreferences.read(context, "recovery_time", "21:00")) }
    var permissionDenied by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
        if (granted) CoachReminderScheduler.scheduleAll(context)
    }
    fun saveAndSchedule() {
        ProfilePreferences.save(context, mapOf("workout_time" to workoutTime, "nutrition_time" to nutritionTime, "recovery_time" to recoveryTime),
            mapOf("workout_notifications" to workout, "nutrition_notifications" to nutrition, "recovery_notifications" to recovery))
        CoachReminderScheduler.scheduleAll(context)
    }
    FeaturePage("Notifications", "Choose which optional reminders Yo! Coach may send and when.") {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            Button(onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }, modifier = Modifier.fillMaxWidth()) { Text("Allow notifications") }
            if (permissionDenied) Text("Permission was not granted. Settings are saved, but reminders cannot appear until permission is allowed.", color = MaterialTheme.colorScheme.error)
        }
        listOf("Workout", "Nutrition", "Recovery").forEach { label ->
            val enabled = when (label) { "Workout" -> workout; "Nutrition" -> nutrition; else -> recovery }
            val time = when (label) { "Workout" -> workoutTime; "Nutrition" -> nutritionTime; else -> recoveryTime }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Switch(checked = enabled, onCheckedChange = { value ->
                            when (label) { "Workout" -> workout = value; "Nutrition" -> nutrition = value; else -> recovery = value }
                            saveAndSchedule()
                        })
                    }
                    OutlinedTextField(time, { new ->
                        val filtered = new.filter { it.isDigit() || it == ':' }.take(5)
                        when (label) { "Workout" -> workoutTime = filtered; "Nutrition" -> nutritionTime = filtered; else -> recoveryTime = filtered }
                    }, Modifier.fillMaxWidth(), label = { Text("Time (HH:MM)") }, singleLine = true)
                }
            }
        }
        val timesValid = listOf(workoutTime, nutritionTime, recoveryTime).all { time ->
            time.matches(Regex("\\d{2}:\\d{2}")) &&
                (time.substring(0, 2).toIntOrNull()?.let { it in 0..23 } == true) &&
                (time.substring(3, 5).toIntOrNull()?.let { it in 0..59 } == true)
        }
        Button(enabled = timesValid, onClick = { saveAndSchedule() }, modifier = Modifier.fillMaxWidth()) { Text("Save reminder settings") }
        if (!timesValid) Text("Enter reminder times in 24-hour HH:MM format.", color = MaterialTheme.colorScheme.error)
        Text("Reminders are optional, scheduled locally and can be disabled at any time.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AiDataSharingScreen() {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    var consent by remember { mutableStateOf(CoachSharingPreferences.read(context)) }
    var paidEnabled by remember { mutableStateOf(AiConnectionPreferences.paidAiServicesEnabled(context)) }
    FeaturePage("AI data sharing", if (under18) "AI providers are unavailable for under-18 profiles in this release." else "Choose what may be shared with a connected AI provider.") {
        if (under18) {
            FeatureCard("AI sharing is unavailable", "No AI provider is available for under-18 profiles in this release. Provider access, data sharing and paid AI services are disabled.")
        } else {
        CoachContextCategory.entries.forEach { category ->
            val checked = category in consent.enabledCategories
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(category.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f).padding(end = 12.dp))
                        Switch(checked = checked, onCheckedChange = { value ->
                            CoachSharingPreferences.setEnabled(context, category, value)
                            consent = CoachSharingPreferences.read(context)
                        })
                    }
                    Text(category.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        FeatureCard("Paid AI services", "Paid providers can incur charges or use external services. They remain off unless you explicitly enable them.")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Allow paid AI services", modifier = Modifier.weight(1f))
            Switch(checked = paidEnabled, onCheckedChange = {
                AiConnectionPreferences.setPaidAiServicesEnabled(context, it)
                paidEnabled = it
            })
        }
        TextButton(onClick = {
            CoachSharingPreferences.disableAll(context)
            consent = CoachSharingPreferences.read(context)
            AiConnectionPreferences.setPaidAiServicesEnabled(context, false)
            paidEnabled = false
        }) { Text("Turn off all AI sharing and paid services", color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
fun HabitTrackerScreen() {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val dao = remember(database) { database.habitDao() }
    val scope = rememberCoroutineScope()
    val habits by dao.observeActive().collectAsStateWithLifecycle(emptyList())
    var selectedDateText by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    val selectedDate = remember(selectedDateText) {
        runCatching { LocalDate.parse(selectedDateText) }.getOrDefault(LocalDate.now())
    }
    val completions by dao.observeCompletions(selectedDate.toString()).collectAsStateWithLifecycle(emptyList())
    val completedIds = remember(completions) { completions.map { it.habitId }.toSet() }
    var newHabit by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    FeaturePage("Habit tracker", "Build a gentle routine with habits you choose. Your entries stay on this device.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { selectedDateText = selectedDate.minusDays(1).toString() }) { Text("Previous day") }
            Text(selectedDate.toString(), style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { selectedDateText = selectedDate.plusDays(1).toString() }) { Text("Next day") }
        }
        OutlinedTextField(
            value = newHabit,
            onValueChange = { newHabit = it.take(40); error = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("New habit") },
            singleLine = true
        )
        Button(
            enabled = newHabit.trim().length >= 2,
            onClick = {
                val name = newHabit.trim()
                if (name.length < 2) error = "Enter at least two characters."
                else {
                    val now = System.currentTimeMillis()
                    scope.launch {
                        runCatching {
                            dao.insertHabit(HabitEntity(UUID.randomUUID().toString(), name, now))
                        }.onSuccess { newHabit = ""; error = null }
                            .onFailure { error = "Could not save this habit. Please try again." }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Add habit") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (habits.isEmpty()) {
            FeatureCard("Start with one small habit", "Add a routine you want to practise, such as a short walk, stretching or preparing for tomorrow.")
        } else {
            Text(completedIds.size.toString() + " of " + habits.size + " completed", style = MaterialTheme.typography.titleMedium)
            habits.forEach { habit ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(habit.name, style = MaterialTheme.typography.titleMedium)
                            Text(if (habit.id in completedIds) "Completed for this day" else "Not yet completed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = habit.id in completedIds,
                            onCheckedChange = { checked ->
                                scope.launch {
                                    if (checked) dao.markComplete(HabitCompletionEntity(
                                        UUID.randomUUID().toString(), habit.id, selectedDate.toString(), System.currentTimeMillis()
                                    )) else dao.unmarkComplete(habit.id, selectedDate.toString())
                                }
                            }
                        )
                    }
                    TextButton(onClick = {
                        scope.launch {
                            dao.updateHabit(habit.copy(isArchived = true))
                        }
                    }, modifier = Modifier.padding(start = 8.dp)) { Text("Archive habit") }
                }
            }
        }
        FeatureCard("A kinder scorecard", "Missed days are simply blank entries. There are no streak penalties, guilt messages or automatic changes to your training plan.")
    }
}

@Composable
fun DataBackupScreen() {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val scope = rememberCoroutineScope()
    var busy by rememberSaveable { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            busy = true
            status = "Preparing a consistent local archive…"
            scope.launch {
                val result = runCatching { withContext(Dispatchers.IO) { BackupExport.export(context, uri) } }
                busy = false
                status = result.fold(
                    onSuccess = { "Backup created. Food photos: ${it.photoCount}; progress photos: ${it.progressPhotoCount}. Keep this file somewhere safe." },
                    onFailure = { "Backup failed: ${it.message ?: "unknown error"}. Your existing app data was not intentionally changed." }
                )
            }
        }
    }
    FeaturePage("Data backup", "Yo! Coach stores your records locally. Backups are manual and only happen when you choose a destination.") {
        FeatureCard("Included", "A consistent database snapshot, profile settings, category-level AI sharing choices and private food/progress photos.")
        FeatureCard("Not included", "AI provider credentials and secrets are excluded. No automatic cloud backup is enabled.")
        if (under18) {
            FeatureCard("Not available in this mode", "Manual archive export is disabled in under-18 mode.")
        } else {
            Button(enabled = !busy, onClick = { launcher.launch("yo-coach-backup.zip") }, modifier = Modifier.fillMaxWidth()) {
                Text(if (busy) "Creating backup…" else "Create backup archive")
            }
        }
        FeatureCard("Restore", "Restoring an archive is intentionally disabled until separate recovery verification and release approval. This screen will not overwrite existing records.")
        status?.let { Text(it, color = if (it.startsWith("Backup failed")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
fun ExportDataScreen() {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val scope = rememberCoroutineScope()
    var busy by rememberSaveable { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            busy = true
            status = "Exporting selected archive…"
            scope.launch {
                val result = runCatching { withContext(Dispatchers.IO) { BackupExport.export(context, uri) } }
                busy = false
                status = result.fold(
                    onSuccess = { "Export saved. The archive includes the local database and private photos; credentials are excluded." },
                    onFailure = { "Export failed: ${it.message ?: "unknown error"}" }
                )
            }
        }
    }
    FeaturePage("Export data", "Choose a destination for a copy of your personal Yo! Coach records.") {
        FeatureCard("Privacy", "The archive is created only after you choose a destination. It is not uploaded by Yo! Coach. Review the destination before sharing it.")
        FeatureCard("Format", "A versioned ZIP archive containing a consistent database snapshot and supported private media.")
        if (under18) {
            FeatureCard("Not available in this mode", "Manual archive export is disabled in under-18 mode.")
        } else {
            Button(enabled = !busy, onClick = { launcher.launch("yo-coach-data-export.zip") }, modifier = Modifier.fillMaxWidth()) {
                Text(if (busy) "Exporting…" else "Choose export destination")
            }
        }
        status?.let { Text(it, color = if (it.startsWith("Export failed")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
fun ResetOptionsScreen(onResetComplete: () -> Unit = {}) {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val scope = rememberCoroutineScope()
    var confirm by rememberSaveable { mutableStateOf(false) }
    var busy by rememberSaveable { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    FeaturePage("Reset options", "Choose carefully. Personal-data deletion cannot be undone unless you have a backup.") {
        FeatureCard("Delete personal data", "Removes workout history, programmes, food and hydration logs, measurements, recovery check-ins, coach messages, progress photos, habits, profile settings and AI sharing choices. Bundled catalogues remain.")
        Button(enabled = !busy, onClick = { confirm = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
            Text("Review personal-data reset")
        }
        status?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (confirm) {
            AlertDialog(
                onDismissRequest = { if (!busy) confirm = false },
                title = { Text("Delete personal data?") },
                text = { Text("This removes your saved records and local settings from this device. Export a backup first if you may need them. This action cannot be undone.") },
                confirmButton = {
                    TextButton(enabled = !busy, onClick = {
                        confirm = false
                        busy = true
                        scope.launch {
                            val result = withContext(Dispatchers.IO) { PersonalDataResetRepository.deleteAll(context, database) }
                            busy = false
                            status = if (result.complete) {
                                onResetComplete()
                                "Personal data reset completed. The bundled catalogues were preserved."
                            } else "Database cleared: ${result.databaseCleared}. Some cleanup needs attention: ${result.cleanupFailures.joinToString("; ")}"
                        }
                    }) { Text(if (busy) "Deleting…" else "Delete personal data", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(enabled = !busy, onClick = { confirm = false }) { Text("Cancel") } }
            )
        }
    }
}

@Composable
fun CoachPlanApprovalScreen() {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val repository = remember(database) { TrainingAdjustmentProposalRepository(database.trainingAdjustmentProposalDao()) }
    val proposals by repository.observePending().collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    var busyId by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    FeaturePage("Plan approval", "Review proposed training changes before anything is applied.") {
        if (under18) {
            FeatureCard("Unavailable in this mode", "Training-load progression proposals are disabled in under-18 mode.")
        } else if (proposals.isEmpty()) {
            FeatureCard("Nothing waiting for approval", "When the progression rules identify a suitable load increase, it will appear here for your decision.")
        } else {
            proposals.forEach { proposal ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(proposal.exerciseNameSnapshot, style = MaterialTheme.typography.titleMedium)
                        Text("Current: " + (proposal.currentWeightKilograms?.let { "%.1f".format(ProfilePreferences.displayWeight(context, it)) + " " + ProfilePreferences.weightLabel(context) } ?: "Not set"))
                        Text("Proposed: " + "%.1f".format(ProfilePreferences.displayWeight(context, proposal.proposedWeightKilograms)) + " " + ProfilePreferences.weightLabel(context), color = MaterialTheme.colorScheme.primary)
                        Text(proposal.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(enabled = busyId == null, onClick = {
                                busyId = proposal.id
                                message = null
                                scope.launch {
                                    val result = runCatching { repository.accept(proposal.id, System.currentTimeMillis()) }
                                    busyId = null
                                    message = result.fold({ "Approved. The saved programme load has been updated." }, { it.message ?: "Could not apply this proposal. Review the programme again." })
                                }
                            }, modifier = Modifier.weight(1f)) { Text(if (busyId == proposal.id) "Applying…" else "Approve") }
                            OutlinedButton(enabled = busyId == null, onClick = {
                                busyId = proposal.id
                                message = null
                                scope.launch {
                                    val result = runCatching { repository.reject(proposal.id, System.currentTimeMillis()) }
                                    busyId = null
                                    message = result.fold({ "Proposal rejected. Your programme was left unchanged." }, { it.message ?: "Could not reject this proposal." })
                                }
                            }, modifier = Modifier.weight(1f)) { Text("Reject") }
                        }
                    }
                }
            }
        }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        FeatureCard("No silent changes", "Approval is explicit. Rejecting or leaving this screen never changes your programme. If the programme changed after a proposal was created, approval is blocked and you must review the current prescription.")
    }
}

@Composable
fun ProgressionAssistantScreen(onOpenTraining: () -> Unit, onOpenApproval: () -> Unit) {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val pending by database.trainingAdjustmentProposalDao().observePending().collectAsStateWithLifecycle(emptyList())
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    FeaturePage("Progression assistant", "Suggestions are based on logged performance and recovery context, not guesswork.") {
        if (under18) {
            FeatureCard("Progression safeguards", "Under-18 mode does not generate prescribed load increases. Focus on technique, consistency and age-appropriate coaching.")
        } else {
            FeatureCard("How suggestions are created", "The training progression rules look for repeated completion of prescribed sets and minimum reps at the current programme load, while checking recent recovery and pain reports. A suggestion is only a proposal.")
            FeatureCard("Waiting for your decision", pending.size.toString() + " load proposal(s) awaiting review.")
            if (pending.isNotEmpty()) {
                Text("Suggested adjustments", style = MaterialTheme.typography.titleMedium)
                pending.forEach { proposal ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(proposal.exerciseNameSnapshot, style = MaterialTheme.typography.titleMedium)
                            Text(
                                (proposal.currentWeightKilograms?.let { "%.1f kg".format(it) } ?: "No current load") +
                                    " → " + "%.1f kg".format(proposal.proposedWeightKilograms),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(proposal.reason, style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = onOpenApproval) { Text("Review and decide") }
                        }
                    }
                }
            } else {
                FeatureCard("No pending suggestions", "Complete prescribed sets at your current programme load. Eligible suggestions appear here only when the progression rules have enough evidence.")
            }
            Button(onClick = onOpenTraining, modifier = Modifier.fillMaxWidth()) { Text("Open Train to review exercise evidence") }
            OutlinedButton(onClick = onOpenApproval, modifier = Modifier.fillMaxWidth()) { Text("Review proposals awaiting approval") }
        }
    }
}

@Composable
fun WeeklyCoachReviewScreen(onAskCoach: () -> Unit = {}) {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    var loading by remember { mutableStateOf(!under18) }
    var review by remember { mutableStateOf<com.yocoach.android.domain.coach.CoachUserContext?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(database, under18) {
        if (under18) return@LaunchedEffect
        runCatching { CoachLocalContextRepository(database, context).build() }
            .onSuccess { review = it }
            .onFailure { error = "Your local review could not be prepared. Try again." }
        loading = false
    }
    FeaturePage("Weekly coach review", "A factual summary of the latest seven days using records saved on this device.") {
        if (under18) {
            FeatureCard("Youth-safe review", "Weekly coaching summaries with adult body-weight and calorie metrics are not shown in under-18 mode.")
        } else if (loading) {
            CircularProgressIndicator()
        } else if (error != null) {
            FeatureCard("Review unavailable", error ?: "")
        } else {
            val data = review
            if (data == null || listOf(data.trainingSummary, data.nutritionSummary, data.hydrationSummary, data.progressSummary, data.recoverySummary).all { it.isNullOrBlank() }) {
                FeatureCard("Not enough recent data yet", "Log a workout, meal, water entry or progress check-in to build your first review.")
            } else {
                data.trainingSummary?.let { FeatureCard("Training", it) }
                data.nutritionSummary?.let { FeatureCard("Nutrition", it) }
                data.hydrationSummary?.let { FeatureCard("Hydration", it) }
                data.progressSummary?.let { FeatureCard("Progress", it) }
                data.recoverySummary?.let { FeatureCard("Recovery", it) }
                data.scheduleSummary?.let { FeatureCard("Work schedule", it) }
                data.routineSummary?.let { FeatureCard("Emerging routines", it) }
                Button(onClick = onAskCoach, modifier = Modifier.fillMaxWidth()) {
                    Text("Discuss this review with Coach")
                }
                Text(
                    "This opens an editable message. Nothing is sent until you choose Send, and only the Coach context categories and message permission you have enabled can be used.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        FeatureCard("AI commentary", "This review is deterministic by default and uses your local records. You can ask Coach to discuss it, but no message is sent automatically. Coach-message and context sharing permissions remain separate and optional.")
    }
}

@Composable
fun ProgressPhotosScreen() {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val database = remember(context) { DatabaseProvider.get(context) }
    val dao = remember(database) { database.progressPhotoDao() }
    val photos by dao.observeAll().collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    var selectedIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var pendingDelete by remember { mutableStateOf<ProgressPhotoEntity?>(null) }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    var importing by rememberSaveable { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(GetContent()) { uri ->
        if (uri != null) {
            importing = true
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        val path = ProgressPhotoStorage.importFromUri(context, uri)
                        try {
                            dao.insert(ProgressPhotoEntity(
                                id = UUID.randomUUID().toString(),
                                localDate = LocalDate.now().toString(),
                                takenAtEpochMillis = System.currentTimeMillis(),
                                photoPath = path
                            ))
                            path
                        } catch (failure: Throwable) {
                            ProgressPhotoStorage.delete(context, path)
                            throw failure
                        }
                    }
                }
                importing = false
                status = result.fold({ "Photo saved privately on this device." }, { "Photo could not be saved: ${it.message ?: "unknown error"}" })
            }
        }
    }
    FeaturePage("Progress photos", "A private timeline of photos stored in this app's local storage. No cloud upload.") {
        if (under18) {
            FeatureCard("Not available in this mode", "Progress-photo tracking is disabled in under-18 mode.")
        } else {
        Button(enabled = !importing, onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
            Text(if (importing) "Saving photo…" else "Add progress photo")
        }
        status?.let { Text(it, color = if (it.startsWith("Photo could")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
        if (photos.isEmpty()) {
            FeatureCard("Your timeline starts here", "Add a photo when you choose. Photos remain private to this app and are included only in a manual backup you create.")
        } else {
            Text("Select up to two photos to compare", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { selectedIds = emptyList() }) { Text("Clear comparison") }
                Text((selectedIds.size.coerceAtMost(2)).toString() + " selected", color = MaterialTheme.colorScheme.primary)
            }
            photos.forEach { photo ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProgressPhotoPreview(photo.photoPath, photo.localDate)
                        Row(horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(photo.localDate, style = MaterialTheme.typography.titleSmall)
                                Text("Stored privately on this device", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = {
                                selectedIds = if (photo.id in selectedIds) selectedIds - photo.id
                                else (selectedIds + photo.id).takeLast(2)
                            }) { Text(if (photo.id in selectedIds) "Selected" else "Compare") }
                            TextButton(onClick = { pendingDelete = photo }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
            if (selectedIds.size == 2) {
                Text("Photo comparison", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedIds.mapNotNull { id -> photos.firstOrNull { it.id == id } }.forEach { photo ->
                        Column(Modifier.weight(1f)) {
                            ProgressPhotoPreview(photo.photoPath, photo.localDate)
                            Text(photo.localDate, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        FeatureCard("Privacy", "Photos are stored in the app's private directory. Deleting a timeline entry also removes its private image when no other entry references it.")
        pendingDelete?.let { photo ->
            ConfirmDeleteDialog(
                itemName = "progress photo from ${photo.localDate}",
                onCancel = { pendingDelete = null },
                onDelete = {
                    scope.launch {
                        val result = runCatching {
                            withContext(Dispatchers.IO) {
                                dao.delete(photo.id)
                                if (dao.countByPhotoPath(photo.photoPath) == 0) {
                                    check(ProgressPhotoStorage.delete(context, photo.photoPath)) { "The private photo file could not be deleted." }
                                }
                            }
                        }
                        if (result.isSuccess) {
                            selectedIds = selectedIds - photo.id
                            pendingDelete = null
                            status = "Photo deleted."
                        } else {
                            status = result.exceptionOrNull()?.message ?: "The photo could not be deleted."
                        }
                    }
                }
            )
        }
        }
    }
}

@Composable
private fun ProgressPhotoPreview(path: String, description: String) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) { ProgressPhotoStorage.loadPreview(context, path) }
    }
    if (bitmap != null) {
        Image(bitmap!!.asImageBitmap(), contentDescription = "Progress photo dated $description", modifier = Modifier.fillMaxWidth().height(180.dp))
    } else {
        Card(Modifier.fillMaxWidth().height(100.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                Text("Photo preview unavailable", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun MeasurementsScreen(onAddMeasurement: (String) -> Unit) {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val database = remember(context) { DatabaseProvider.get(context) }
    val measurements by database.progressDao().observeMeasurements().collectAsStateWithLifecycle(emptyList())
    val types = listOf("WAIST", "CHEST", "HIPS", "ARM", "THIGH")
    var selectedType by rememberSaveable { mutableStateOf("WAIST") }
    FeaturePage("Measurements", "Track circumference measurements you choose to record.") {
        if (under18) {
            FeatureCard("Not available in this mode", "Body-measurement tracking is disabled in under-18 mode.")
        } else {
            FeatureCard("Measurement guide", "Use the same tape placement and posture each time. Record a relaxed measurement without pulling the tape tight. These are circumference measurements, not body-fat estimates.")
            val measurementGuideLineColor = MaterialTheme.colorScheme.onSurfaceVariant
            val measurementGuideAccentColor = MaterialTheme.colorScheme.primary
            Canvas(
                Modifier.fillMaxWidth().height(220.dp).semantics {
                    contentDescription = "Simple body measurement guide showing chest, waist, hips, upper arm and thigh tape positions."
                }
            ) {
                val centre = size.width / 2f
                val line = measurementGuideLineColor
                val accent = measurementGuideAccentColor
                val stroke = 5.dp.toPx()
                drawCircle(line, radius = 19.dp.toPx(), center = Offset(centre, 25.dp.toPx()), style = Stroke(stroke))
                drawLine(line, Offset(centre, 45.dp.toPx()), Offset(centre, 65.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(line, Offset(centre, 65.dp.toPx()), Offset(centre - 34.dp.toPx(), 135.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(line, Offset(centre, 65.dp.toPx()), Offset(centre + 34.dp.toPx(), 135.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawOval(line, Offset(centre - 28.dp.toPx(), 62.dp.toPx()), Size(56.dp.toPx(), 92.dp.toPx()), style = Stroke(stroke))
                drawLine(line, Offset(centre - 13.dp.toPx(), 153.dp.toPx()), Offset(centre - 22.dp.toPx(), 210.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(line, Offset(centre + 13.dp.toPx(), 153.dp.toPx()), Offset(centre + 22.dp.toPx(), 210.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(accent, Offset(centre - 38.dp.toPx(), 87.dp.toPx()), Offset(centre + 38.dp.toPx(), 87.dp.toPx()), strokeWidth = 3.dp.toPx())
                drawLine(accent, Offset(centre - 32.dp.toPx(), 112.dp.toPx()), Offset(centre + 32.dp.toPx(), 112.dp.toPx()), strokeWidth = 3.dp.toPx())
                drawLine(accent, Offset(centre - 34.dp.toPx(), 139.dp.toPx()), Offset(centre + 34.dp.toPx(), 139.dp.toPx()), strokeWidth = 3.dp.toPx())
            }
            Text("Tape positions are illustrative. Follow the same placement each time.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Select a body region", style = MaterialTheme.typography.titleMedium)
            types.forEach { type ->
                val latest = measurements.filter { it.measurementType == type }.maxByOrNull { it.loggedAtEpochMillis }
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { selectedType = type },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedType == type) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(type.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
                            if (selectedType == type) Text("Selected", color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelMedium)
                        }
                        Text(latest?.let {
                            "%.1f %s · %s".format(ProfilePreferences.displayMeasurement(context, it.valueCentimetres), ProfilePreferences.measurementLabel(context), it.localDate)
                        } ?: "No measurement recorded", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Button(onClick = { onAddMeasurement(selectedType) }, modifier = Modifier.fillMaxWidth()) {
                Text("Add ${selectedType.lowercase().replaceFirstChar { it.uppercase() }} measurement")
            }
            Text("History is stored locally and shown in Progress. No measurement is inferred from a photograph or body shape.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun LogWeightScreen(onExit: () -> Unit = {}, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val database = remember(context) { DatabaseProvider.get(context) }
    val scope = rememberCoroutineScope()
    var value by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    var showExitDialog by rememberSaveable { mutableStateOf(false) }
    var showEntryDialog by rememberSaveable { mutableStateOf(true) }
    val hasUnsavedWeightDraft = (showEntryDialog && (value.isNotBlank() || note.isNotBlank())) || showExitDialog
    LaunchedEffect(hasUnsavedWeightDraft) { onDirtyStateChanged(hasUnsavedWeightDraft) }

    fun saveWeight(exitAfterSave: Boolean) {
        val parsed = value.toDoubleOrNull()
        if (parsed == null || !parsed.isFinite() || parsed !in 20.0..700.0) {
            status = "Enter a valid weight before saving."
            showExitDialog = false
            return
        }
        val kg = ProfilePreferences.storeWeight(context, parsed)
        scope.launch {
            val result = runCatching {
                database.progressDao().insertWeight(BodyWeightEntryEntity(UUID.randomUUID().toString(), kg, System.currentTimeMillis(), LocalDate.now().toString(), note.trim().ifBlank { null }))
            }
            status = result.fold({ "Weight saved." }, { it.message ?: "Weight could not be saved." })
            if (result.isSuccess) {
                value = ""; note = ""; showExitDialog = false
                if (exitAfterSave) onExit()
            }
        }
    }

    BackHandler(enabled = showEntryDialog || value.isNotBlank() || note.isNotBlank()) {
        showEntryDialog = false
        if (value.isNotBlank() || note.isNotBlank()) showExitDialog = true else onExit()
    }
    FeaturePage("Log weight", "Record a measurement you have taken. Your existing history is preserved.") {
        FeatureCard("Weight history", "The value is stored in kilograms and displayed using your selected units.")
        status?.let { Text(it, color = if (it == "Weight saved.") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) }
        if (showEntryDialog && !under18) {
            AlertDialog(
                onDismissRequest = {
                    showEntryDialog = false
                    if (value.isNotBlank() || note.isNotBlank()) showExitDialog = true else onExit()
                },
                title = { Text("Log weight") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value, { value = it.filter { ch -> ch.isDigit() || ch == '.' }; status = null }, Modifier.fillMaxWidth(), label = { Text("Weight (${ProfilePreferences.weightLabel(context)})") }, singleLine = true)
                        OutlinedTextField(note, { note = it.take(200) }, Modifier.fillMaxWidth(), label = { Text("Note (optional)") })
                    }
                },
                confirmButton = {
                    val parsed = value.toDoubleOrNull()
                    Button(enabled = parsed?.let { it.isFinite() && it in 20.0..700.0 } == true, onClick = { saveWeight(true) }) { Text("Save weight") }
                },
                dismissButton = { TextButton(onClick = {
                    showEntryDialog = false
                    if (value.isNotBlank() || note.isNotBlank()) showExitDialog = true else onExit()
                }) { Text("Cancel") } }
            )
        }
        if (under18) FeatureCard("Not available in this mode", "Body-weight tracking is disabled in under-18 mode.")
        if (showExitDialog) {
            UnsavedWorkExitDialog(
                onSave = { saveWeight(true) },
                onDiscard = { value = ""; note = ""; showExitDialog = false; onExit() },
                onCancel = { showExitDialog = false; showEntryDialog = true }
            )
        }
    }
}
@Composable
fun LogMeasurementScreen(initialType: String? = null, onExit: () -> Unit = {}, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val database = remember(context) { DatabaseProvider.get(context) }
    val scope = rememberCoroutineScope()
    val types = listOf("WAIST", "CHEST", "HIPS", "ARM", "THIGH")
    var type by rememberSaveable { mutableStateOf(initialType?.takeIf { it in types } ?: "WAIST") }
    var value by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    var showExitDialog by rememberSaveable { mutableStateOf(false) }
    var showEntryDialog by rememberSaveable { mutableStateOf(true) }
    val hasUnsavedMeasurementDraft = (showEntryDialog && (value.isNotBlank() || note.isNotBlank())) || showExitDialog
    LaunchedEffect(hasUnsavedMeasurementDraft) { onDirtyStateChanged(hasUnsavedMeasurementDraft) }

    fun saveMeasurement(exitAfterSave: Boolean) {
        val parsed = value.toDoubleOrNull()
        if (parsed == null || !parsed.isFinite() || parsed !in 1.0..300.0) {
            status = "Enter a valid measurement before saving."
            showExitDialog = false
            return
        }
        val cm = ProfilePreferences.storeMeasurement(context, parsed)
        scope.launch {
            val result = runCatching {
                database.progressDao().insertMeasurement(BodyMeasurementEntity(UUID.randomUUID().toString(), type, cm, System.currentTimeMillis(), LocalDate.now().toString(), note.trim().ifBlank { null }))
            }
            status = result.fold({ "Measurement saved." }, { it.message ?: "Measurement could not be saved." })
            if (result.isSuccess) {
                value = ""; note = ""; showExitDialog = false
                if (exitAfterSave) onExit()
            }
        }
    }

    BackHandler(enabled = showEntryDialog || value.isNotBlank() || note.isNotBlank()) {
        showEntryDialog = false
        if (value.isNotBlank() || note.isNotBlank()) showExitDialog = true else onExit()
    }
    FeaturePage("Log measurement", "Record a circumference using your preferred display units.") {
        FeatureCard("Measurement history", "Choose the body region and record a tape measurement. Values are stored in centimetres.")
        status?.let { Text(it, color = if (it == "Measurement saved.") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) }
        if (showEntryDialog && !under18) {
            AlertDialog(
                onDismissRequest = {
                    showEntryDialog = false
                    if (value.isNotBlank() || note.isNotBlank()) showExitDialog = true else onExit()
                },
                title = { Text("Log measurement") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            types.forEach { option -> FilterChip(selected = type == option, onClick = { type = option }, label = { Text(option.lowercase().replaceFirstChar { it.uppercase() }) }) }
                        }
                        OutlinedTextField(value, { value = it.filter { ch -> ch.isDigit() || ch == '.' }; status = null }, Modifier.fillMaxWidth(), label = { Text("Value (${ProfilePreferences.measurementLabel(context)})") }, singleLine = true)
                        OutlinedTextField(note, { note = it.take(200) }, Modifier.fillMaxWidth(), label = { Text("Note (optional)") })
                    }
                },
                confirmButton = {
                    val parsed = value.toDoubleOrNull()
                    Button(enabled = parsed?.let { it.isFinite() && it in 1.0..300.0 } == true, onClick = { saveMeasurement(true) }) { Text("Save measurement") }
                },
                dismissButton = { TextButton(onClick = {
                    showEntryDialog = false
                    if (value.isNotBlank() || note.isNotBlank()) showExitDialog = true else onExit()
                }) { Text("Cancel") } }
            )
        }
        if (under18) FeatureCard("Not available in this mode", "Body-measurement tracking is disabled in under-18 mode.")
        if (showExitDialog) {
            UnsavedWorkExitDialog(
                onSave = { saveMeasurement(true) },
                onDiscard = { value = ""; note = ""; showExitDialog = false; onExit() },
                onCancel = { showExitDialog = false; showEntryDialog = true }
            )
        }
    }
}

@Composable
fun WeeklyPlanScreen() {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val weekStart = remember { LocalDate.now().with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)) }
    val weekEnd = weekStart.plusDays(6)
    val sessions by database.workoutSessionDao().observeBetweenDates(weekStart.toString(), weekEnd.toString()).collectAsStateWithLifecycle(emptyList())
    var plannedDates by remember { mutableStateOf(WeeklyWorkoutPlanPreferences.plannedDates(context)) }
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var recoveryFocus by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "weekly_plan_recovery_$selectedDate")) }
    var nutritionFocus by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "weekly_plan_nutrition_$selectedDate")) }
    FeaturePage("Weekly plan", "Plan the week around your real training schedule. Nothing is added to your workout history until you start and save a session.") {
        Text(weekStart.toString() + " to " + weekEnd.toString(), style = MaterialTheme.typography.titleMedium)
        (0..6).forEach { offset ->
            val date = weekStart.plusDays(offset.toLong())
            val dateText = date.toString()
            val dateSessions = sessions.filter { it.localDate == dateText }
            val isPlanned = date in plannedDates
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(date.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() } + " · " + dateText, style = MaterialTheme.typography.titleSmall)
                    Text(when {
                        dateSessions.any { it.status == "COMPLETED" } -> "Workout completed"
                        dateSessions.any { it.status == "IN_PROGRESS" } -> "Workout in progress"
                        isPlanned -> "Workout planned"
                        else -> "No workout planned"
                    }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            plannedDates = WeeklyWorkoutPlanPreferences.toggle(context, date)
                        }, enabled = dateSessions.none { it.status == "COMPLETED" || it.status == "IN_PROGRESS" }) {
                            Text(if (isPlanned) "Remove plan" else "Plan workout")
                        }
                        TextButton(onClick = {
                            selectedDate = dateText
                            recoveryFocus = ProfilePreferences.read(context, "weekly_plan_recovery_$dateText")
                            nutritionFocus = ProfilePreferences.read(context, "weekly_plan_nutrition_$dateText")
                        }) { Text("Edit focus") }
                    }
                }
            }
        }
        FeatureCard("Selected day · $selectedDate", "Add optional recovery and nutrition focus notes for this day.")
        OutlinedTextField(recoveryFocus, { recoveryFocus = it.take(180) }, Modifier.fillMaxWidth(), label = { Text("Recovery focus") })
        OutlinedTextField(nutritionFocus, { nutritionFocus = it.take(180) }, Modifier.fillMaxWidth(), label = { Text("Nutrition focus") })
        Button(onClick = {
            ProfilePreferences.save(context, mapOf(
                "weekly_plan_recovery_$selectedDate" to recoveryFocus.trim(),
                "weekly_plan_nutrition_$selectedDate" to nutritionFocus.trim()
            ), emptyMap())
        }, modifier = Modifier.fillMaxWidth()) { Text("Save day focus") }
        Text("Plans and notes are stored locally. A planned day does not create a workout or change your active programme.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PermissionsScreen() {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val notificationsGranted = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    FeaturePage("Permissions", "Review the access Yo! Coach uses. Permissions are requested only when you choose a feature that needs them.") {
        if (under18) {
            FeatureCard("Health Connect", "Health Connect step integration is unavailable in under-18 mode.")
        } else {
            FeatureCard("Health Connect", "Yo! Coach requests read access to step totals only. It does not write health records or read sleep data.")
            HealthConnectStepsCard()
        }
        FeatureCard("Notifications", if (notificationsGranted) "Notification permission is currently allowed or not required on this Android version." else "Notification permission is not currently granted. You can allow it below or continue using the app without reminders.")
        Button(onClick = {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName)))
        }, modifier = Modifier.fillMaxWidth()) { Text("Open Android app permissions") }
        FeatureCard("Photos and files", "Photo selection uses Android's system photo picker or document picker. Yo! Coach does not request broad storage access.")
    }
}

@Composable
fun AppSettingsScreen() {
    val context = LocalContext.current
    var units by remember { mutableStateOf(ProfilePreferences.read(context, "units", ProfilePreferences.METRIC_UNITS)) }
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "Unknown"
    }
    FeaturePage("App settings", "Manage local preferences and Android-level app controls.") {
        FeatureCard("Display units", "Your saved weight and circumference records remain stored in kg and cm. This choice changes how they are displayed.")
        listOf(ProfilePreferences.METRIC_UNITS, ProfilePreferences.IMPERIAL_UNITS).forEach { option ->
            Row(Modifier.fillMaxWidth().clickable {
                units = option
                ProfilePreferences.save(context, mapOf("units" to option), emptyMap())
            }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RadioButton(selected = units == option, onClick = {
                    units = option
                    ProfilePreferences.save(context, mapOf("units" to option), emptyMap())
                })
                Text(option, modifier = Modifier.padding(top = 12.dp))
            }
        }
        FeatureCard("Privacy and storage", "Your workout, nutrition and progress records are stored locally. Backups and exports happen only when you explicitly create them.")
        Button(onClick = {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName)))
        }, modifier = Modifier.fillMaxWidth()) { Text("Open Android app settings") }
        FeatureCard("About Yo! Coach", "Version $version")
    }
}

@Composable
fun ExportAndShareScreen() {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val scope = rememberCoroutineScope()
    var busy by rememberSaveable { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val result = runCatching { withContext(Dispatchers.IO) { BackupExport.export(context, uri) } }
                busy = false
                result.onSuccess {
                    status = "Archive created. Choose Share to send the file using Android's share sheet."
                    runCatching {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "application/zip"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            clipData = android.content.ClipData.newUri(context.contentResolver, "Yo! Coach export", uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(send, "Share Yo! Coach export"))
                    }.onFailure { status = "Archive saved, but Android could not open the share sheet. You can share the saved file from your file manager." }
                }.onFailure { status = "Export failed: ${it.message ?: "unknown error"}" }
            }
        }
    }
    FeaturePage("Export & share", "Create a local archive, then choose whether and how to share it.") {
        FeatureCard("Before sharing", "The archive contains your local database and supported private photos. AI credentials are excluded. Only share it with someone you trust.")
        if (under18) {
            FeatureCard("Not available in this mode", "Manual archive export and sharing are disabled in under-18 mode.")
        } else {
            Button(enabled = !busy, onClick = { launcher.launch("yo-coach-share.zip") }, modifier = Modifier.fillMaxWidth()) {
                Text(if (busy) "Preparing archive…" else "Create and share export")
            }
        }
        status?.let { Text(it, color = if (it.startsWith("Export failed")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
fun OnboardingCompleteScreen(onStartJourney: () -> Unit) {
    val context = LocalContext.current
    val age = ProfilePreferences.read(context, "age")
    val under18 = AgeEligibility.isUnder18(age)
    val goals = ProfilePreferences.readGoals(context)
    val location = ProfilePreferences.read(context, "training_location", "GYM")
    val sessions = ProfilePreferences.read(context, "target_sessions_per_week").takeIf { it.isNotBlank() }
    val equipment = ProfilePreferences.read(context, "home_equipment", "None")
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        FeaturePage("Your journey is ready", "Your setup has been saved on this device. You can change these choices later in Profile.") {
            FeatureCard("Your goals", goals.joinToString(" · ").ifBlank { "General fitness" })
            FeatureCard("Training setup", location.lowercase().replaceFirstChar { it.uppercase() } + if (location == "Home") " · " + equipment else "")
            if (!under18) {
                sessions?.let { FeatureCard("Weekly training target", "$it days per week") }
                FeatureCard("Nutrition setup", if (ProfilePreferences.read(context, "nutrition_enabled") == "true") "Optional nutrition tracking enabled" else "Nutrition tracking can be set up later")
            } else {
                FeatureCard("Youth-safe setup", "Body-weight and calorie targets are not enabled. You can focus on activity, skills and healthy habits.")
            }
            Button(onClick = onStartJourney, modifier = Modifier.fillMaxWidth()) { Text("Start my journey") }
        }
    }
}

@Composable
fun ProgrammesScreen(onOpenProgramme: (String) -> Unit, onManageInTrain: () -> Unit) {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val repository = remember(database) { ProgrammeRepository(database.programmeDao(), database.exerciseCatalogDao()) }
    val scope = rememberCoroutineScope()
    val programmes by repository.observeAll().collectAsStateWithLifecycle(emptyList())
    val activeSessions by database.workoutSessionDao().observeInProgress().collectAsStateWithLifecycle(emptyList())
    var selectedTab by rememberSaveable { mutableStateOf("Active") }
    var pendingCompleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var actionMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val active = programmes.filter { it.isActive && it.completedAtEpochMillis == null }
    val available = programmes.filter { !it.isActive && it.completedAtEpochMillis == null }
    val completed = programmes.filter { it.completedAtEpochMillis != null }
    val visible = when (selectedTab) {
        "Active" -> active
        "Completed" -> completed
        else -> available
    }
    FeaturePage("Programmes", "Manage active, available and completed programmes saved on this device.") {
        Button(onClick = onManageInTrain, modifier = Modifier.fillMaxWidth()) {
            Text("Create programme")
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Active", "Available", "Completed").forEach { tab ->
                val count = when (tab) { "Active" -> active.size; "Completed" -> completed.size; else -> available.size }
                FilterChip(selected = selectedTab == tab, onClick = { selectedTab = tab }, label = { Text(tab + " (" + count + ")") })
            }
        }
        actionMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        if (programmes.isEmpty()) {
            FeatureCard("No programmes yet", "Create your first programme in Train. You can build one manually and review it before starting.")
        } else if (visible.isEmpty()) {
            FeatureCard("No ${selectedTab.lowercase()} programmes", when (selectedTab) {
                "Active" -> "Activate an available programme in Train to see it here."
                "Completed" -> "Programmes you explicitly mark as completed will be kept here for reference."
                else -> "Create or deactivate a programme in Train to make it available here."
            })
        } else {
            visible.forEach { programme ->
                val exercises by repository.observeExercises(programme.id).collectAsStateWithLifecycle(emptyList())
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(programme.name, style = MaterialTheme.typography.titleMedium)
                        Text(programme.goal.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() } + " · " + programme.trainingLocation.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(exercises.map { it.dayLabel }.distinct().size.toString() + " training days · " + exercises.size.toString() + " prescribed exercises")
                        programme.completedAtEpochMillis?.let {
                            Text("Completed " + java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate(), style = MaterialTheme.typography.labelSmall)
                        }
                        programme.description?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onOpenProgramme(programme.id) }, modifier = Modifier.weight(1f)) { Text("View details") }
                            if (programme.completedAtEpochMillis != null) {
                                OutlinedButton(onClick = {
                                    scope.launch {
                                        val result = runCatching { repository.reactivate(programme.id, System.currentTimeMillis()) }
                                        actionMessage = if (result.getOrDefault(false)) "Programme reactivated." else "Could not reactivate this programme."
                                        if (result.isSuccess && result.getOrDefault(false)) selectedTab = "Active"
                                    }
                                }, modifier = Modifier.weight(1f)) { Text("Reactivate") }
                            } else if (programme.isActive) {
                                OutlinedButton(onClick = { pendingCompleteId = programme.id }, modifier = Modifier.weight(1f)) { Text("Mark completed") }
                            } else {
                                OutlinedButton(onClick = onManageInTrain, modifier = Modifier.weight(1f)) { Text("Manage in Train") }
                            }
                        }
                    }
                }
            }
        }
        FeatureCard("Programme history", "Marking a programme complete archives it without deleting its prescriptions or workout history. Reactivating it restores it to Active.")
        pendingCompleteId?.let { id ->
            val programme = programmes.firstOrNull { it.id == id }
            if (programme != null) {
                AlertDialog(
                    onDismissRequest = { pendingCompleteId = null },
                    title = { Text("Complete programme?") },
                    text = { Text("This will move ${programme.name} to Completed. Your saved workouts and programme details will be kept.") },
                    confirmButton = {
                        TextButton(onClick = {
                            scope.launch {
                                if (activeSessions.any { it.programmeId == id }) {
                                    actionMessage = "Finish or cancel this programme's active or paused workout before marking it completed."
                                } else {
                                    val result = runCatching { repository.markCompleted(id, System.currentTimeMillis()) }
                                    actionMessage = if (result.getOrDefault(false)) "Programme marked completed." else "Could not complete this programme."
                                    if (result.getOrDefault(false)) selectedTab = "Completed"
                                }
                                pendingCompleteId = null
                            }
                        }) { Text("Mark completed") }
                    },
                    dismissButton = { TextButton(onClick = { pendingCompleteId = null }) { Text("Cancel") } }
                )
            } else pendingCompleteId = null
        }
    }
}

@Composable
fun NutritionSummaryScreen() {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val database = remember(context) { DatabaseProvider.get(context) }
    var range by rememberSaveable { mutableStateOf("Week") }
    val today = remember { LocalDate.now() }
    val start = when (range) { "Today" -> today; "Month" -> today.minusDays(29); else -> today.minusDays(6) }
    val food by database.foodLogDao().observeBetweenDates(start.toString(), today.toString()).collectAsStateWithLifecycle(emptyList())
    val hydration by database.hydrationEntryDao().observeSince(start.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()).collectAsStateWithLifecycle(emptyList())
    val totals = remember(food) { DailyNutritionCalculator.calculate(food) }
    val days = remember(food) { food.groupBy { it.localDate } }
    val dailyCalories = remember(food) {
        food.groupBy { it.localDate }.mapValues { (_, entries) -> entries.sumOf { it.energyKcal } }
    }
    val waterMl = remember(hydration) { hydration.filter { it.drinkType == "WATER" }.sumOf { it.volumeMillilitres } }
    FeaturePage("Nutrition summary", "A factual summary of entries saved in your food diary. Nutrition values are estimates.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Today", "Week", "Month").forEach { option ->
                FilterChip(selected = range == option, onClick = { range = option }, label = { Text(option) })
            }
        }
        if (food.isEmpty() && hydration.isEmpty()) {
            FeatureCard("No entries in this period", "Save food or water entries in Nutrition to build your summary.")
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Food entries", food.size.toString(), Modifier.weight(1f))
                StatCard("Days logged", days.size.toString(), Modifier.weight(1f))
                StatCard("Water", waterMl.toString() + " ml", Modifier.weight(1f))
            }
            if (!under18) {
                FeatureCard("Estimated energy", "%.0f kcal".format(totals.energyKcal))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("Protein", "%.0f g".format(totals.proteinGrams), Modifier.weight(1f))
                    StatCard("Carbs", "%.0f g".format(totals.carbohydrateGrams), Modifier.weight(1f))
                    StatCard("Fat", "%.0f g".format(totals.fatGrams), Modifier.weight(1f))
                }
                val macroEnergy = listOf(
                    "Protein" to totals.proteinGrams * 4.0,
                    "Carbohydrate" to totals.carbohydrateGrams * 4.0,
                    "Fat" to totals.fatGrams * 9.0
                )
                val macroEnergyTotal = macroEnergy.sumOf { it.second }
                if (macroEnergyTotal > 0.0) {
                    Text("Estimated macro energy split", style = MaterialTheme.typography.titleMedium)
                    macroEnergy.forEach { (label, energy) ->
                        val share = (energy / macroEnergyTotal).toFloat().coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(label, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "%.0f%% · %.0f kcal".format(share * 100f, energy),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(progress = share, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                Text("Daily estimated energy", style = MaterialTheme.typography.titleMedium)
                val ordered = (0..(if (range == "Today") 0 else if (range == "Week") 6 else 29)).map { start.plusDays(it.toLong()).toString() }
                val values = ordered.map { dailyCalories[it] ?: 0.0 }
                val max = values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
                val chartAccent = MaterialTheme.colorScheme.primary
                Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                    val gap = 5.dp.toPx()
                    val barWidth = ((size.width - gap * (values.size + 1)) / values.size).coerceAtLeast(1f)
                    values.forEachIndexed { index, value ->
                        val barHeight = (value / max * size.height * 0.88f).toFloat()
                        drawRoundRect(
                            color = chartAccent,
                            topLeft = Offset(gap + index * (barWidth + gap), size.height - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(5.dp.toPx())
                        )
                    }
                }
                Text("Blank days mean no diary entry was recorded, not zero food intake.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                FeatureCard("Youth-safe summary", "Food and hydration logging is shown without calorie or macro totals in under-18 mode.")
            }
        }
        Text("Nutrition values depend on food database quality, portions and preparation. They are not clinical measurements.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun NutritionInsightsScreen() {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val database = remember(context) { DatabaseProvider.get(context) }
    val today = remember { LocalDate.now() }
    val start = today.minusDays(6)
    val food by database.foodLogDao().observeBetweenDates(start.toString(), today.toString()).collectAsStateWithLifecycle(emptyList())
    val hydration by database.hydrationEntryDao().observeSince(start.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()).collectAsStateWithLifecycle(emptyList())
    val loggedDays = food.map { it.localDate }.distinct().size
    val waterDays = hydration.filter { it.drinkType == "WATER" }.map { it.localDate }.distinct().size
    val mealCounts = food.groupingBy { it.mealCategory ?: "Uncategorised" }.eachCount().toList().sortedByDescending { it.second }
    val totals = remember(food) { DailyNutritionCalculator.calculate(food) }
    FeaturePage("Nutrition insights", "Simple patterns from your last seven days of saved diary entries. These are observations, not medical advice.") {
        FeatureCard("Food diary consistency", "You logged food on $loggedDays of the last 7 days. Unlogged days are unknown, not zero-intake days.")
        FeatureCard("Hydration logging", "You recorded water on $waterDays of the last 7 days. This reflects entries, not a complete measurement of fluid intake.")
        mealCounts.firstOrNull()?.let { (meal, count) ->
            FeatureCard("Most frequently logged meal", "$meal · $count entries")
        }
        if (!under18 && food.isNotEmpty()) {
            FeatureCard("Estimated logged protein", "%.0f g across %d diary entries".format(totals.proteinGrams, food.size))
            FeatureCard("Estimated logged energy", "%.0f kcal across %d diary entries".format(totals.energyKcal, food.size))
        } else if (under18) {
            FeatureCard("Youth-safe insights", "Adult calorie and macro analysis is not shown in under-18 mode.")
        }
        FeatureCard("How to use these insights", "Look for patterns over several weeks. Food database values and portion estimates can be inaccurate. No diagnosis, restriction target or programme change is generated here.")
    }
}

@Composable
fun StrengthProgressScreen() {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val database = remember(context) { DatabaseProvider.get(context) }
    val history by database.trainingSessionDao().observeExerciseStrengthTrends().collectAsStateWithLifecycle(emptyList())
    val exercises = remember(history) { history.groupBy { it.exerciseId }.toList().sortedBy { it.second.lastOrNull()?.exerciseName ?: "" } }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = exercises.firstOrNull { it.first == selectedId } ?: exercises.firstOrNull()
    val trend = selected?.second.orEmpty()
    val bestLoad = trend.mapNotNull { it.maximumLoadKilograms }.maxOrNull()
    val bestReps = trend.mapNotNull { it.maximumCompletedReps }.maxOrNull()
    FeaturePage("Strength progress", "Track your own logged performance by exercise. Only completed workout sets are included.") {
        if (under18) {
            FeatureCard("Unavailable in this mode", "Adult strength-load trend analysis is hidden in under-18 mode.")
        } else if (exercises.isEmpty()) {
            FeatureCard("No strength history yet", "Complete and save sets with a logged load to build an exercise-specific trend.")
        } else {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                exercises.take(12).forEach { (id, rows) ->
                    FilterChip(selected = selected?.first == id, onClick = { selectedId = id }, label = { Text(rows.last().exerciseName) })
                }
            }
            Text(trend.lastOrNull()?.exerciseName.orEmpty(), style = MaterialTheme.typography.titleLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Best logged load", bestLoad?.let { "%.1f %s".format(ProfilePreferences.displayWeight(context, it), ProfilePreferences.weightLabel(context)) } ?: "Not logged", Modifier.weight(1f))
                StatCard("Best reps in a set", bestReps?.toString() ?: "Not logged", Modifier.weight(1f))
            }
            val loaded = trend.filter { it.maximumLoadKilograms != null }
            if (loaded.size >= 2) {
                Text("Maximum logged load by session", style = MaterialTheme.typography.titleMedium)
                val values = loaded.map { ProfilePreferences.displayWeight(context, it.maximumLoadKilograms!!) }
                val min = values.minOrNull() ?: 0.0
                val max = values.maxOrNull() ?: 1.0
                val chartAccent = MaterialTheme.colorScheme.primary
                Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                    val points = values.mapIndexed { index, value ->
                        val x = if (values.size == 1) 0f else size.width * index / (values.size - 1)
                        val y = size.height - (((value - min) / (max - min).coerceAtLeast(0.1)) * size.height * 0.85).toFloat()
                        Offset(x, y)
                    }
                    points.zipWithNext().forEach { (a, b) -> drawLine(chartAccent, a, b, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round) }
                    points.forEach { drawCircle(chartAccent, radius = 5.dp.toPx(), center = it) }
                }
                Text("Earlier sessions appear on the left. A change in equipment, range of motion or exercise variation can affect comparability.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                FeatureCard("More sessions needed", "Log the same exercise with a load in at least two completed sessions to show a trend.")
            }
            trend.takeLast(10).asReversed().forEach { row ->
                FeatureCard(row.localDate, listOfNotNull(
                    row.maximumLoadKilograms?.let { "Max load: %.1f %s".format(ProfilePreferences.displayWeight(context, it), ProfilePreferences.weightLabel(context)) },
                    row.maximumCompletedReps?.let { "Max reps: $it" },
                    "Completed sets: ${row.completedSets}"
                ).joinToString(" · "))
            }
        }
    }
}

@Composable
fun TrainingAnalysisScreen() {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val database = remember(context) { DatabaseProvider.get(context) }
    val today = remember { LocalDate.now() }
    var rangeDays by rememberSaveable { mutableStateOf(30) }
    val rangeStart = remember(today, rangeDays) { today.minusDays((rangeDays - 1).toLong()) }
    val since = remember(today, rangeDays) {
        rangeStart.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    val daily by database.trainingSessionDao().observeDailyWorkoutVolume().collectAsStateWithLifecycle(emptyList())
    val muscles by remember(database, since) {
        database.trainingSessionDao().observeMuscleGroupWorkloadSince(since)
    }.collectAsStateWithLifecycle(emptyList())
    val recent = remember(daily, rangeStart, today) {
        daily.filter { row ->
            runCatching {
                val date = LocalDate.parse(row.localDate)
                !date.isBefore(rangeStart) && !date.isAfter(today)
            }.getOrDefault(false)
        }
    }
    val completedSessions = recent.sumOf { it.completedSessions }
    val completedSets = recent.sumOf { it.completedSets }
    val weightedVolume = recent.sumOf { it.weightedVolumeKilograms }
    val maxSets = muscles.maxOfOrNull { it.completedSets }?.coerceAtLeast(1) ?: 1
    val dateBuckets = remember(rangeStart, today) {
        (0 until rangeDays).map { index -> rangeStart.plusDays(index.toLong()) }
    }
    val chartValues = remember(recent, dateBuckets, rangeDays) {
        if (rangeDays == 90) {
            dateBuckets.chunked(7).map { dates ->
                val labels = dates.map(LocalDate::toString).toSet()
                recent.filter { it.localDate in labels }.sumOf { it.completedSets }
            }
        } else {
            dateBuckets.map { date ->
                recent.firstOrNull { it.localDate == date.toString() }?.completedSets ?: 0
            }
        }
    }

    FeaturePage("Training analysis", "Review completed workout volume over a rolling period. Incomplete sessions are excluded.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(7, 30, 90).forEach { days ->
                FilterChip(
                    selected = rangeDays == days,
                    onClick = { rangeDays = days },
                    label = { Text("$days days") }
                )
            }
        }
        if (recent.isEmpty()) {
            FeatureCard("No completed training data yet", "Complete and save workouts in this period to see session frequency, set volume and muscle-group distribution.")
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Sessions", completedSessions.toString(), Modifier.weight(1f))
                StatCard("Completed sets", completedSets.toString(), Modifier.weight(1f))
            }
            if (!under18) FeatureCard("Logged weighted volume", "%.0f kg-reps · only sets with an entered external load are included.".format(weightedVolume))
            Text(
                if (rangeDays == 90) "Weekly completed sets · last 13 weeks" else "Completed sets by day",
                style = MaterialTheme.typography.titleMedium
            )
            val max = chartValues.maxOrNull()?.coerceAtLeast(1) ?: 1
            val chartAccent = MaterialTheme.colorScheme.primary
            Canvas(Modifier.fillMaxWidth().height(130.dp)) {
                val gap = 3.dp.toPx()
                val width = ((size.width - gap * (chartValues.size + 1)) / chartValues.size).coerceAtLeast(1f)
                chartValues.forEachIndexed { index, value ->
                    val barHeight = size.height * value / max.toFloat()
                    drawRoundRect(
                        chartAccent,
                        Offset(gap + index * (width + gap), size.height - barHeight),
                        Size(width, barHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
                    )
                }
            }
            Text(
                if (rangeDays == 90) "Each bar represents up to seven days of completed sets."
                else "Each bar represents one calendar day.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (muscles.isNotEmpty()) {
                Text("Muscle-group distribution", style = MaterialTheme.typography.titleMedium)
                muscles.forEach { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.muscleGroup.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() })
                            Text(item.completedSets.toString() + " sets")
                        }
                        LinearProgressIndicator(progress = item.completedSets.toFloat() / maxSets, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        Text("Volume is a descriptive training metric, not a measure of recovery or injury risk. It should not be used alone to prescribe changes.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AchievementsScreen() {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val completed by database.workoutSessionDao().observeCompletedCount().collectAsStateWithLifecycle(0)
    val achievements = remember { WorkoutAchievementRules.newlyUnlocked(0, Int.MAX_VALUE) }
    val earned = achievements.filter { it.completedWorkoutMilestone <= completed }
    val locked = achievements.filter { it.completedWorkoutMilestone > completed }
    FeaturePage("Achievements", "Milestones unlocked through completed workouts. No streak pressure or expiry timers.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Earned", earned.size.toString(), Modifier.weight(1f))
            StatCard("Still to unlock", locked.size.toString(), Modifier.weight(1f))
        }
        if (achievements.isEmpty()) {
            FeatureCard("No milestones configured", "Achievements will appear here when a milestone is available.")
        } else {
            Text("Earned", style = MaterialTheme.typography.titleMedium)
            if (earned.isEmpty()) FeatureCard("Your first milestone awaits", "Complete and save your first workout to earn the first achievement.")
            earned.forEach { item ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(item.description)
                        Text(item.completedWorkoutMilestone.toString() + " completed workouts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Text("Locked", style = MaterialTheme.typography.titleMedium)
            locked.forEach { item ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.completedWorkoutMilestone.toString() + " completed workouts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Text("Only saved completed sessions count. Paused, cancelled and unfinished workouts do not unlock milestones.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PersonalInfoScreen(onExit: () -> Unit = {}, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    var units by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "units", ProfilePreferences.METRIC_UNITS)) }
    var height by rememberSaveable { mutableStateOf(ProfilePreferences.heightCentimetres(context)?.let {
        if (ProfilePreferences.usesImperial(context)) UnitConversions.centimetresToInches(it).toString() else it.toString()
    }.orEmpty()) }
    var saved by rememberSaveable { mutableStateOf(false) }
    var dirty by rememberSaveable { mutableStateOf(false) }
    val imperial = units == ProfilePreferences.IMPERIAL_UNITS
    val parsed = height.toDoubleOrNull()
    val heightCm = parsed?.let { if (imperial) UnitConversions.inchesToCentimetres(it) else it }
    val valid = height.isBlank() || heightCm?.let { it in 50.0..260.0 } == true
    LaunchedEffect(dirty) { onDirtyStateChanged(dirty) }

    fun save(exit: Boolean = false) {
        if (!valid) return
        ProfilePreferences.save(context, mapOf("units" to units, "height" to (heightCm?.toString() ?: "")), emptyMap())
        saved = true
        dirty = false
        if (exit) onExit()
    }
    fun discard() {
        units = ProfilePreferences.read(context, "units", ProfilePreferences.METRIC_UNITS)
        height = ProfilePreferences.heightCentimetres(context)?.let {
            if (units == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.centimetresToInches(it).toString() else it.toString()
        }.orEmpty()
        saved = false
        dirty = false
        onExit()
    }
    fun changeUnits(option: String) {
        if (option == units) return
        val currentCentimetres = height.toDoubleOrNull()?.let {
            if (units == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.inchesToCentimetres(it) else it
        }
        units = option
        height = currentCentimetres?.let {
            if (option == ProfilePreferences.IMPERIAL_UNITS) UnitConversions.centimetresToInches(it).toString() else it.toString()
        }.orEmpty()
        saved = false
        dirty = true
    }

    FeaturePage("Personal information", "Review the basic profile details used for units and progress references.") {
        UnsavedEditorExitGuard(isDirty = dirty, onSave = { save(exit = true) }, onDiscard = { discard() })
        FeatureCard("Age", ProfilePreferences.read(context, "age").ifBlank { "Not set" } + " years")
        Text("Age is managed through the age-eligibility flow so its safeguards and guardian review remain intact.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Preferred units", style = MaterialTheme.typography.titleMedium)
        listOf(ProfilePreferences.METRIC_UNITS, ProfilePreferences.IMPERIAL_UNITS).forEach { option ->
            Row(Modifier.fillMaxWidth().clickable { changeUnits(option) }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RadioButton(selected = units == option, onClick = { changeUnits(option) })
                Text(option, modifier = Modifier.padding(top = 12.dp))
            }
        }
        if (under18) {
            FeatureCard("Height", "Height entry is unavailable in under-18 mode.")
            Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) { Text("Save preferred units") }
        } else {
            OutlinedTextField(height, { height = it.filter { ch -> ch.isDigit() || ch == '.' }; saved = false; dirty = true }, Modifier.fillMaxWidth(), label = { Text("Height (${if (imperial) "in" else "cm"})") }, singleLine = true)
            if (!valid) Text("Enter a height between 50 and 260 cm, or leave it blank.", color = MaterialTheme.colorScheme.error)
            Button(enabled = valid, onClick = { save() }, modifier = Modifier.fillMaxWidth()) { Text("Save personal information") }
        }
        if (saved) Text("Profile details saved.", color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun GoalSelectionScreen(onExit: () -> Unit = {}, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val allowed = if (under18) listOf("General fitness", "Build strength", "Improve endurance", "Build healthy habits")
        else listOf("Build muscle", "Lose body fat", "Improve strength", "Improve fitness", "General fitness")
    var selected by rememberSaveable { mutableStateOf(ProfilePreferences.readGoals(context).filter { it in allowed }.toSet()) }
    var saved by rememberSaveable { mutableStateOf(false) }
    var dirty by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(dirty) { onDirtyStateChanged(dirty) }

    fun save(exit: Boolean = false) {
        if (selected.isEmpty()) return
        ProfilePreferences.save(context, mapOf("goals" to selected.joinToString("|"), "goal" to selected.first()), emptyMap())
        saved = true
        dirty = false
        if (exit) onExit()
    }
    fun discard() {
        selected = ProfilePreferences.readGoals(context).filter { it in allowed }.toSet()
        saved = false
        dirty = false
        onExit()
    }

    FeaturePage("Choose your goals", "Select the outcomes that matter to you. Yo! Coach balances these goals and never changes them without your approval.") {
        UnsavedEditorExitGuard(isDirty = dirty, onSave = { save(exit = true) }, onDiscard = { discard() })
        allowed.forEach { goal ->
            Row(Modifier.fillMaxWidth().clickable {
                selected = if (goal in selected) selected - goal else selected + goal
                saved = false
                dirty = true
            }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Checkbox(checked = goal in selected, onCheckedChange = {
                    selected = if (it) selected + goal else selected - goal
                    saved = false
                    dirty = true
                })
                Text(goal, modifier = Modifier.padding(top = 12.dp))
            }
        }
        Button(enabled = selected.isNotEmpty(), onClick = { save() }, modifier = Modifier.fillMaxWidth()) { Text("Save goals") }
        if (selected.isEmpty()) Text("Choose at least one goal before saving.", color = MaterialTheme.colorScheme.error)
        if (saved) Text("Goals saved.", color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun TrainingSetupScreen(onExit: () -> Unit = {}, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    var location by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "training_location", "GYM")) }
    var days by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "target_sessions_per_week", "4").toIntOrNull()?.coerceIn(1, 7) ?: 4) }
    var saved by rememberSaveable { mutableStateOf(false) }
    var dirty by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(dirty) { onDirtyStateChanged(dirty) }

    fun save(exit: Boolean = false) {
        ProfilePreferences.save(context, mapOf(
            "training_location" to location,
            "home_equipment" to if (location == "HOME") "None" else "",
            "target_sessions_per_week" to if (under18) "" else days.toString()
        ), emptyMap())
        saved = true
        dirty = false
        if (exit) onExit()
    }
    fun discard() {
        location = ProfilePreferences.read(context, "training_location", "GYM")
        days = ProfilePreferences.read(context, "target_sessions_per_week", "4").toIntOrNull()?.coerceIn(1, 7) ?: 4
        saved = false
        dirty = false
        onExit()
    }

    FeaturePage("Training setup", "Choose where you train and the equipment available. Home training starts with no equipment assumed.") {
        UnsavedEditorExitGuard(isDirty = dirty, onSave = { save(exit = true) }, onDiscard = { discard() })
        listOf("GYM", "HOME", "OTHER").forEach { option ->
            Row(Modifier.fillMaxWidth().clickable { location = option; saved = false; dirty = true }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RadioButton(selected = location == option, onClick = { location = option; saved = false; dirty = true })
                Text(option.lowercase().replaceFirstChar { it.uppercase() }, modifier = Modifier.padding(top = 12.dp))
            }
        }
        if (location == "HOME") {
            FeatureCard("Home training", "Home workouts assume no equipment. The exercise library will show bodyweight options rather than assuming you own weights or machines.")
        }
        if (!under18) {
            Text("Weekly training target: $days days", style = MaterialTheme.typography.titleMedium)
            Slider(value = days.toFloat(), onValueChange = { days = it.toInt().coerceIn(1, 7); saved = false; dirty = true }, valueRange = 1f..7f, steps = 5)
        } else {
            FeatureCard("Youth-safe setup", "No weekly exercise target is set. Focus on enjoyable movement and age-appropriate activity.")
        }
        Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) { Text("Save training setup") }
        if (saved) Text("Training setup saved.", color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun IntegrationsScreen(onOpenSharing: () -> Unit) {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    FeaturePage("Integrations", "Connect supported services only when you choose. Permissions and data sharing remain separate.") {
        if (under18) {
            FeatureCard("Health Connect", "Step integration is unavailable in under-18 mode.")
            FeatureCard("AI providers", "No AI provider is available in under-18 mode in this release. Coach notes stay on this device and AI data sharing is disabled.")
        } else {
            Text("Health and activity", style = MaterialTheme.typography.titleMedium)
            HealthConnectStepsCard()
            Text("AI providers", style = MaterialTheme.typography.titleMedium)
            AiConnectionsPanel()
            Button(onClick = onOpenSharing, modifier = Modifier.fillMaxWidth()) { Text("Manage AI data-sharing permissions") }
        }
    }
}
