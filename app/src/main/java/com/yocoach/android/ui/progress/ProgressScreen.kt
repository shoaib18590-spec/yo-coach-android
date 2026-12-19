package com.yocoach.android.ui.progress

import androidx.activity.compose.BackHandler
import com.yocoach.android.ui.features.UnsavedWorkExitDialog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.local.dao.WorkoutStrengthHistoryRow
import com.yocoach.android.data.local.dao.WorkoutVolumeDayRow
import com.yocoach.android.data.local.dao.ExerciseStrengthTrendRow
import com.yocoach.android.data.local.dao.MuscleGroupWorkloadRow
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.progress.BodyMetricsCalculator
import com.yocoach.android.domain.progress.DailyTrainingVolume
import com.yocoach.android.domain.progress.TrainingVolumeCalculator
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.data.local.entity.BodyMeasurementEntity
import com.yocoach.android.data.local.entity.BodyWeightEntryEntity
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlin.math.max

@Composable
fun ProgressScreen(onExit: () -> Unit = {}, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val progressDao = remember { database.progressDao() }
    val sessionDao = remember { database.workoutSessionDao() }
    val trainingDao = remember { database.trainingSessionDao() }
    val weightsFlow = if (under18) flowOf(emptyList<BodyWeightEntryEntity>()) else progressDao.observeWeights()
    val measurementsFlow = if (under18) flowOf(emptyList<BodyMeasurementEntity>()) else progressDao.observeMeasurements()
    val strengthHistoryFlow = if (under18) flowOf(emptyList<WorkoutStrengthHistoryRow>()) else trainingDao.observeStrengthHistory()
    val exerciseTrendsFlow = if (under18) flowOf(emptyList<ExerciseStrengthTrendRow>()) else trainingDao.observeExerciseStrengthTrends()
    val volumeFlow = if (under18) flowOf(emptyList<WorkoutVolumeDayRow>()) else trainingDao.observeDailyWorkoutVolume()
    val muscleWorkloadSince = remember { System.currentTimeMillis() - 28L * 24L * 60L * 60L * 1000L }
    val muscleWorkloadFlow = if (under18) flowOf(emptyList<MuscleGroupWorkloadRow>())
        else trainingDao.observeMuscleGroupWorkloadSince(muscleWorkloadSince)
    val muscleWorkload by muscleWorkloadFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val weights by weightsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val measurements by measurementsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val completedSessions by sessionDao.observeCompletedCount().collectAsStateWithLifecycle(initialValue = 0)
    val strengthHistory by strengthHistoryFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val exerciseStrengthTrends by exerciseTrendsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val exerciseTrendGroups = remember(exerciseStrengthTrends) {
        exerciseStrengthTrends.groupBy { it.exerciseId }.values
            .map { rows -> rows.sortedBy { it.completedAtEpochMillis ?: 0L } }
            .filter { rows ->
                rows.count { it.maximumLoadKilograms != null } >= 2 ||
                    rows.count { it.maximumCompletedReps != null } >= 2
            }
            .sortedByDescending { it.lastOrNull()?.completedAtEpochMillis ?: 0L }
    }
    val dailyTrainingVolume by volumeFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val weeklyTrainingVolume = remember(dailyTrainingVolume) {
        TrainingVolumeCalculator.weeklySummaries(dailyTrainingVolume.map {
            DailyTrainingVolume(
                localDate = it.localDate,
                weightedVolumeKilograms = it.weightedVolumeKilograms,
                completedSets = it.completedSets,
                completedSessions = it.completedSessions
            )
        })
    }
    var showAllStrengthHistory by rememberSaveable { mutableStateOf(false) }
    var showAllExerciseTrends by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var today by remember { mutableStateOf(LocalDate.now().toString()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                today = LocalDate.now().toString()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val heightCentimetres = if (under18) null else ProfilePreferences.heightCentimetres(context)
    val adultBmiReferenceApplies = AgeEligibility.isAdult(ProfilePreferences.read(context, "age"))

    var weightInput by rememberSaveable { mutableStateOf("") }
    var weightNote by rememberSaveable { mutableStateOf("") }
    var measurementInput by rememberSaveable { mutableStateOf("") }
    var measurementNote by rememberSaveable { mutableStateOf("") }
    var measurementType by rememberSaveable { mutableStateOf("WAIST") }
    var editingWeightId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingMeasurementId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDeleteType by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var weightRange by rememberSaveable { mutableStateOf("All") }
    var error by remember { mutableStateOf<String?>(null) }
    var showUnsavedProgressExitDialog by rememberSaveable { mutableStateOf(false) }
    var savingProgressDraft by remember { mutableStateOf(false) }
    val hasUnsavedProgressDraft = weightInput.isNotBlank() || weightNote.isNotBlank() || measurementInput.isNotBlank() || measurementNote.isNotBlank()
    LaunchedEffect(hasUnsavedProgressDraft) { onDirtyStateChanged(hasUnsavedProgressDraft) }



    fun saveProgressDraft(
        exitAfterSave: Boolean = false,
        includeWeight: Boolean = true,
        includeMeasurement: Boolean = true
    ) {
        if (savingProgressDraft) return
        val shouldSaveWeight = includeWeight && (weightInput.isNotBlank() || weightNote.isNotBlank())
        val shouldSaveMeasurement = includeMeasurement && (measurementInput.isNotBlank() || measurementNote.isNotBlank())
        if (!shouldSaveWeight && !shouldSaveMeasurement) {
            error = "Enter a weight or measurement value before saving."
            showUnsavedProgressExitDialog = false
            return
        }
        val weightValue = if (shouldSaveWeight) {
            weightInput.toDoubleOrNull()?.takeIf { it.isFinite() }?.let { ProfilePreferences.storeWeight(context, it) }
        } else null
        val measurementValue = if (shouldSaveMeasurement) {
            measurementInput.toDoubleOrNull()?.takeIf { it.isFinite() }?.let { ProfilePreferences.storeMeasurement(context, it) }
        } else null
        if (shouldSaveWeight && (weightValue == null || weightValue !in 20.0..500.0)) {
            error = if (ProfilePreferences.usesImperial(context)) "Enter a valid weight between 44 and 1,102 lb." else "Enter a valid weight between 20 and 500 kg."
            showUnsavedProgressExitDialog = false
            return
        }
        if (shouldSaveMeasurement && (measurementValue == null || measurementValue !in 5.0..300.0)) {
            error = if (ProfilePreferences.usesImperial(context)) "Enter a valid measurement between 2 and 118 in." else "Enter a valid measurement between 5 and 300 cm."
            showUnsavedProgressExitDialog = false
            return
        }
        savingProgressDraft = true
        scope.launch {
            try {
                if (shouldSaveWeight && weightValue != null) {
                    val editing = editingWeightId?.let { id -> weights.firstOrNull { it.id == id } }
                    val entry = BodyWeightEntryEntity(
                        id = editing?.id ?: UUID.randomUUID().toString(),
                        weightKilograms = weightValue,
                        loggedAtEpochMillis = editing?.loggedAtEpochMillis ?: System.currentTimeMillis(),
                        localDate = editing?.localDate ?: today,
                        note = weightNote.trim().ifBlank { null }
                    )
                    if (editing == null) progressDao.insertWeight(entry) else progressDao.updateWeight(entry)
                    weightInput = ""
                    weightNote = ""
                    editingWeightId = null
                }
                if (shouldSaveMeasurement && measurementValue != null) {
                    val editing = editingMeasurementId?.let { id -> measurements.firstOrNull { it.id == id } }
                    val entry = BodyMeasurementEntity(
                        id = editing?.id ?: UUID.randomUUID().toString(),
                        measurementType = editing?.measurementType ?: measurementType,
                        valueCentimetres = measurementValue,
                        loggedAtEpochMillis = editing?.loggedAtEpochMillis ?: System.currentTimeMillis(),
                        localDate = editing?.localDate ?: today,
                        note = measurementNote.trim().ifBlank { null }
                    )
                    if (editing == null) progressDao.insertMeasurement(entry) else progressDao.updateMeasurement(entry)
                    measurementInput = ""
                    measurementNote = ""
                    editingMeasurementId = null
                }
                error = null
                showUnsavedProgressExitDialog = false
                if (exitAfterSave) onExit()
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Couldn't save your progress entry. Your draft is still here; please try again."
                showUnsavedProgressExitDialog = false
            } finally {
                savingProgressDraft = false
            }
        }
    }

    BackHandler(enabled = hasUnsavedProgressDraft && !showUnsavedProgressExitDialog && !savingProgressDraft) {
        showUnsavedProgressExitDialog = true
    }

    if (under18) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (pendingDeleteType != null && pendingDeleteId != null) {
            AlertDialog(
                onDismissRequest = { pendingDeleteType = null; pendingDeleteId = null },
                title = { Text("Delete progress record?") },
                text = { Text("This permanently removes the selected saved entry from your progress history.") },
                confirmButton = {
                    TextButton(onClick = {
                        val type = pendingDeleteType
                        val id = pendingDeleteId
                        scope.launch {
                            runCatching {
                                if (type == "WEIGHT" && id != null) progressDao.deleteWeight(id)
                                if (type == "MEASUREMENT" && id != null) progressDao.deleteMeasurement(id)
                            }.onFailure { error = "Could not delete this progress record. Please try again." }
                            if (editingWeightId == id) { editingWeightId = null; weightInput = ""; weightNote = "" }
                            if (editingMeasurementId == id) { editingMeasurementId = null; measurementInput = ""; measurementNote = "" }
                            pendingDeleteType = null
                            pendingDeleteId = null
                        }
                    }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = { pendingDeleteType = null; pendingDeleteId = null }) { Text("Cancel") } }
            )
        }
        Text("Progress", style = MaterialTheme.typography.headlineMedium, color = com.yocoach.android.ui.theme.YoCoachCategoryColors.dashboard)
            Text("Build confidence through consistency, skills and enjoyable activity.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            SummaryCard("Workouts completed", completedSessions.toString(), Modifier.fillMaxWidth())
            Text("Body-weight, BMI and body-measurement tracking are unavailable in under-18 mode. For individual health or growth questions, speak with a parent or guardian and a qualified health professional.")
        }
        return
    }

    val latestWeight = weights.firstOrNull()
    val oldestWeight = weights.lastOrNull()
    val weightChange = if (weights.size > 1) latestWeight!!.weightKilograms - oldestWeight!!.weightKilograms else null
    val targetWeightKilograms = ProfilePreferences.read(context, "target_weight").toDoubleOrNull()
        ?.takeIf { it.isFinite() && it in 20.0..500.0 }
    val weightGoalProgress = if (weights.size >= 2 && targetWeightKilograms != null) {
        val baseline = oldestWeight!!.weightKilograms
        val current = latestWeight!!.weightKilograms
        val targetDelta = targetWeightKilograms - baseline
        if (kotlin.math.abs(targetDelta) < 0.01) {
            if (kotlin.math.abs(current - targetWeightKilograms) <= 0.5) 1f else 0f
        } else ((current - baseline) / targetDelta).toFloat().coerceIn(0f, 1f)
    } else null
    val weightCutoff = when (weightRange) {
        "1M" -> LocalDate.parse(today).minusDays(29)
        "3M" -> LocalDate.parse(today).minusDays(89)
        "6M" -> LocalDate.parse(today).minusDays(179)
        else -> null
    }
    val visibleWeights = remember(weights, weightCutoff) {
        if (weightCutoff == null) weights else weights.filter { entry ->
            runCatching { !LocalDate.parse(entry.localDate).isBefore(weightCutoff) }.getOrDefault(false)
        }
    }
    val measurementTypes = listOf("WAIST", "CHEST", "HIPS", "ARM", "THIGH")
    val measurementsForType = measurements.filter { it.measurementType == measurementType }
    val latestMeasurement = measurementsForType.firstOrNull()
    val previousMeasurement = measurementsForType.getOrNull(1)
    val measurementChange = latestMeasurement?.let { latest ->
        previousMeasurement?.let { latest.valueCentimetres - it.valueCentimetres }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showUnsavedProgressExitDialog) {
            UnsavedWorkExitDialog(
                saving = savingProgressDraft,
                onSave = { saveProgressDraft(exitAfterSave = true) },
                onDiscard = {
                    weightInput = ""
                    weightNote = ""
                    measurementInput = ""
                    measurementNote = ""
                    error = null
                    showUnsavedProgressExitDialog = false
                    onExit()
                },
                onCancel = { showUnsavedProgressExitDialog = false }
            )
        }
        Text("Progress", style = MaterialTheme.typography.headlineMedium, color = com.yocoach.android.ui.theme.YoCoachCategoryColors.dashboard)
        Text("Your history, measured over time.", color = MaterialTheme.colorScheme.onSurfaceVariant)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryCard("Current weight", latestWeight?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it.weightKilograms))} ${ProfilePreferences.weightLabel(context)}" } ?: "Not logged", Modifier.weight(1f))
            SummaryCard("Workouts completed", completedSessions.toString(), Modifier.weight(1f))
        }
        if (targetWeightKilograms != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (weightGoalProgress != null) {
                        WeightGoalProgressRing(weightGoalProgress)
                    } else {
                        Box(
                            Modifier.size(88.dp).clip(RoundedCornerShape(44.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("—", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Weight goal", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Target %.1f %s".format(
                                ProfilePreferences.displayWeight(context, targetWeightKilograms),
                                ProfilePreferences.weightLabel(context)
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            if (weightGoalProgress == null) "Add two weigh-ins to see progress from your starting point."
                            else "Progress from your earliest saved weigh-in · ${"%.0f".format(weightGoalProgress * 100f)}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        if (weightChange != null) {
            Text(
                "Change across recorded history: ${if (weightChange > 0) "+" else ""}${"%.1f".format(ProfilePreferences.displayWeight(context, weightChange))} ${ProfilePreferences.weightLabel(context)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val currentBmi = if (adultBmiReferenceApplies) {
            latestWeight?.let { weight ->
                heightCentimetres?.let { height -> BodyMetricsCalculator.bmi(weight.weightKilograms, height) }
            }
        } else null
        SummaryCard(
            "BMI",
            when {
                !adultBmiReferenceApplies -> "Adult reference unavailable"
                currentBmi != null -> "%.1f".format(currentBmi)
                else -> "Add height in Profile"
            },
            Modifier.fillMaxWidth()
        )
        Text(
            if (adultBmiReferenceApplies) {
                "BMI is a screening measure, not a diagnosis or a measure of body composition. It does not distinguish muscle from fat."
            } else {
                "Adult BMI interpretation is not shown unless an age of 18 or over is entered. Children and teenagers need age- and sex-specific assessment."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text("Weight trend", style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("1M", "3M", "6M", "All").forEach { option ->
                FilterChip(
                    selected = weightRange == option,
                    onClick = { weightRange = option },
                    label = { Text(option) }
                )
            }
        }
        if (visibleWeights.size >= 2) {
            WeightTrendChart(weights = visibleWeights.reversed())
            Text("Showing ${visibleWeights.size} recorded weigh-ins, oldest to newest.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text(
                if (visibleWeights.isEmpty()) "No weigh-ins are recorded in this range."
                else "Log another weigh-in in this range to see your trend line.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text("Recent strength performance", style = MaterialTheme.typography.titleLarge)
        if (strengthHistory.isEmpty()) {
            Text(
                "Completed workout sets will appear here, helping you see how your strength develops over time.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            strengthHistory.let { if (showAllStrengthHistory) it else it.take(10) }.forEach { entry ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(entry.exerciseName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${entry.sessionName} · ${entry.localDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val repsText = when {
                            entry.minimumCompletedReps == null -> "Reps not recorded"
                            entry.minimumCompletedReps == entry.maximumCompletedReps ->
                                "${entry.minimumCompletedReps} reps"
                            else -> "${entry.minimumCompletedReps}–${entry.maximumCompletedReps} reps"
                        }
                        val loadText = when {
                            entry.minimumLoadKilograms == null -> "Load not logged"
                            else -> {
                                val low = ProfilePreferences.displayWeight(context, entry.minimumLoadKilograms)
                                val high = ProfilePreferences.displayWeight(context, entry.maximumLoadKilograms ?: entry.minimumLoadKilograms)
                                val range = if (kotlin.math.abs(high - low) < 0.05) {
                                    "${"%.1f".format(low)}"
                                } else {
                                    "${"%.1f".format(low)}–${"%.1f".format(high)}"
                                }
                                "$range ${ProfilePreferences.weightLabel(context)}"
                            }
                        }
                        Text(
                            "${entry.completedSets}/${entry.plannedSets} sets · $repsText · $loadText",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            if (strengthHistory.size > 10) {
                TextButton(onClick = { showAllStrengthHistory = !showAllStrengthHistory }) {
                    Text(if (showAllStrengthHistory) "Show less" else "Show all ${strengthHistory.size} records")
                }
            }
        }

        Text("Exercise progress trends", style = MaterialTheme.typography.titleLarge)
        if (exerciseTrendGroups.isEmpty()) {
            Text(
                "Log the same exercise in at least two completed workouts to see its performance trend.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val visibleTrendGroups = if (showAllExerciseTrends) exerciseTrendGroups else exerciseTrendGroups.take(5)
            visibleTrendGroups.forEach { history ->
                val useLoad = history.count { it.maximumLoadKilograms != null } >= 2
                val values = if (useLoad) {
                    history.mapNotNull { it.maximumLoadKilograms }
                        .map { ProfilePreferences.displayWeight(context, it) }
                } else {
                    history.mapNotNull { it.maximumCompletedReps?.toDouble() }
                }.takeLast(12)
                val latest = values.lastOrNull()
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(history.last().exerciseName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (useLoad) "Top logged load · ${ProfilePreferences.weightLabel(context)}"
                            else "Best completed reps",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ExerciseStrengthTrendChart(values)
                        Text(
                            "Latest: ${latest?.let { "%.1f".format(it) } ?: "Not recorded"} ${if (useLoad) ProfilePreferences.weightLabel(context) else "reps"} · ${history.size} completed sessions",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            if (exerciseTrendGroups.size > 5) {
                TextButton(onClick = { showAllExerciseTrends = !showAllExerciseTrends }) {
                    Text(if (showAllExerciseTrends) "Show fewer exercises" else "Show all ${exerciseTrendGroups.size} exercise trends")
                }
            }
        }

        Text("Weekly training volume · last 12 weeks", style = MaterialTheme.typography.titleLarge)
        if (weeklyTrainingVolume.isEmpty()) {
            Text(
                "Complete workouts to build a weekly training history. Weighted volume appears when you record a load and repetitions for a set.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val recentWeeks = weeklyTrainingVolume.takeLast(12)
            val latestWeek = recentWeeks.last()
            val latestVolume = ProfilePreferences.displayWeight(context, latestWeek.weightedVolumeKilograms)
            SummaryCard(
                "Most recent recorded week",
                "${"%.0f".format(latestVolume)} ${ProfilePreferences.weightLabel(context)}·reps",
                Modifier.fillMaxWidth()
            )
            Text(
                "${latestWeek.completedSessions} completed sessions · ${latestWeek.completedSets} completed sets",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TrainingVolumeChart(
                labels = recentWeeks.mapIndexed { index, week ->
                    if (index % 2 == 0 || index == recentWeeks.lastIndex) {
                        LocalDate.parse(week.weekStarting).format(DateTimeFormatter.ofPattern("d MMM", Locale.UK))
                    } else ""
                },
                values = recentWeeks.map {
                    ProfilePreferences.displayWeight(context, it.weightedVolumeKilograms)
                }
            )
            Text(
                "Weighted volume is logged load × completed reps. Bodyweight-only sets count toward completed sets, not the weighted-volume total.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text("Muscle-group workload · last 28 days", style = MaterialTheme.typography.titleLarge)
        if (muscleWorkload.isEmpty()) {
            Text(
                "Complete workouts to see how your training sets are distributed across muscle groups.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val maximumSets = muscleWorkload.maxOf { it.completedSets }.coerceAtLeast(1)
            muscleWorkload.forEach { workload ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        workload.muscleGroup.lowercase().replaceFirstChar { it.uppercase() },
                        modifier = Modifier.width(88.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Box(
                        modifier = Modifier.weight(1f).height(9.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxHeight()
                                .fillMaxWidth(workload.completedSets.toFloat() / maximumSets)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    Text(
                        "${workload.completedSets} sets",
                        modifier = Modifier.width(54.dp),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Text(
                "Each set is counted under its exercise's primary muscle group only. Secondary muscles are not double-counted.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Log body weight", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(7); error = null },
                    label = { Text("Weight (${ProfilePreferences.weightLabel(context)})") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = weightNote,
                    onValueChange = { weightNote = it.take(500) },
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Button(onClick = { saveProgressDraft(includeWeight = true, includeMeasurement = false) }, enabled = !savingProgressDraft, modifier = Modifier.fillMaxWidth()) { Text(if (savingProgressDraft) "Saving…" else if (editingWeightId != null) "Update weight" else "Save weight") }
            }
        }

        Text("Body measurements", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            measurementTypes.forEach { type ->
                FilterChip(
                    selected = measurementType == type,
                    onClick = { measurementType = type; error = null },
                    label = { Text(type.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        Text(
            latestMeasurement?.let { "Latest ${measurementType.lowercase()}: ${"%.1f".format(ProfilePreferences.displayMeasurement(context, it.valueCentimetres))} ${ProfilePreferences.measurementLabel(context)}" }
                ?: "No ${measurementType.lowercase()} measurement recorded yet.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (measurementChange != null) {
            Text(
                "Change since previous: ${if (measurementChange > 0) "+" else ""}${"%.1f".format(ProfilePreferences.displayMeasurement(context, measurementChange))} ${ProfilePreferences.measurementLabel(context)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (measurementsForType.size >= 2) {
            Text("Measurement trend", style = MaterialTheme.typography.titleMedium)
            MeasurementTrendChart(measurements = measurementsForType.reversed())
            Text(
                "Showing ${measurementsForType.size} ${measurementType.lowercase()} measurements, oldest to newest.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                "Log at least two ${measurementType.lowercase()} measurements to see a trend line.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedTextField(
            value = measurementInput,
            onValueChange = { measurementInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(7); error = null },
            label = { Text("Measurement (${ProfilePreferences.measurementLabel(context)})") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true
        )
        OutlinedTextField(
            value = measurementNote,
            onValueChange = { measurementNote = it.take(500) },
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { saveProgressDraft(includeWeight = false, includeMeasurement = true) }, enabled = !savingProgressDraft, modifier = Modifier.fillMaxWidth()) { Text(if (savingProgressDraft) "Saving…" else if (editingMeasurementId != null) "Update measurement" else "Save measurement") }

        Text("Recent weigh-ins", style = MaterialTheme.typography.titleLarge)
        if (weights.isEmpty()) {
            Text("Your weight history will appear here once you log your first entry.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            weights.forEach { entry ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${"%.1f".format(ProfilePreferences.displayWeight(context, entry.weightKilograms))} ${ProfilePreferences.weightLabel(context)}")
                        Text(entry.localDate + (entry.note?.let { " · $it" } ?: ""), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = {
                        editingWeightId = entry.id
                        editingMeasurementId = null
                        weightInput = "%.1f".format(ProfilePreferences.displayWeight(context, entry.weightKilograms))
                        weightNote = entry.note.orEmpty()
                        measurementInput = ""
                        measurementNote = ""
                        error = null
                    }) { Text("Edit") }
                    TextButton(onClick = { pendingDeleteType = "WEIGHT"; pendingDeleteId = entry.id }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                }
            }
        }

        Text("Recent measurements", style = MaterialTheme.typography.titleLarge)
        if (measurementsForType.isEmpty()) {
            Text("Your measurement history will appear here.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            measurementsForType.forEach { entry ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${entry.measurementType.lowercase().replaceFirstChar { it.uppercase() }} · ${"%.1f".format(ProfilePreferences.displayMeasurement(context, entry.valueCentimetres))} ${ProfilePreferences.measurementLabel(context)}")
                        Text(entry.localDate + (entry.note?.let { " · $it" } ?: ""), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = {
                        editingMeasurementId = entry.id
                        editingWeightId = null
                        measurementType = entry.measurementType
                        measurementInput = "%.1f".format(ProfilePreferences.displayMeasurement(context, entry.valueCentimetres))
                        measurementNote = entry.note.orEmpty()
                        weightInput = ""
                        weightNote = ""
                        error = null
                    }) { Text("Edit") }
                    TextButton(onClick = { pendingDeleteType = "MEASUREMENT"; pendingDeleteId = entry.id }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
        Text("Adult BMI guidance is shown only when your age and height are available in Profile. It is a screening measure, not a measure of body composition.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun ExerciseStrengthTrendChart(values: List<Double>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.tertiary
    if (values.isEmpty()) return
    val minimum = values.minOrNull() ?: 0.0
    val maximum = values.maxOrNull() ?: minimum
    val range = max(0.5, maximum - minimum)
    val direction = trendDirection(values.first(), values.last())
    val description = "Exercise strength trend chart. ${values.size} recorded sessions. First value ${values.first()}, latest value ${values.last()}. Trend $direction."
    Canvas(Modifier.fillMaxWidth().height(90.dp).semantics { contentDescription = description }) {
        val left = 12.dp.toPx()
        val right = size.width - 12.dp.toPx()
        val top = 10.dp.toPx()
        val bottom = size.height - 10.dp.toPx()
        val points = values.mapIndexed { index, value ->
            val x = if (values.size == 1) (left + right) / 2f
                else left + (right - left) * index / (values.size - 1).toFloat()
            val y = bottom - ((value - minimum) / range).toFloat() * (bottom - top)
            Offset(x, y)
        }
        for (index in 0 until points.lastIndex) {
            drawLine(lineColor, points[index], points[index + 1], strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
        }
        points.forEach { point ->
            drawCircle(pointColor, radius = 4.dp.toPx(), center = point)
        }
    }
}

@Composable
private fun TrainingVolumeChart(labels: List<String>, values: List<Double>) {
    val barColor = MaterialTheme.colorScheme.primary
    val maximum = values.maxOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: 1.0
    val totalVolume = values.filter { it.isFinite() && it > 0.0 }.sum()
    val description = "Training volume chart. ${values.size} weeks shown. Total recorded load-times-repetitions volume ${"%.1f".format(totalVolume)} in your selected weight unit."
    Canvas(Modifier.fillMaxWidth().height(130.dp).semantics { contentDescription = description }) {
        if (values.isNotEmpty()) {
            val left = 14.dp.toPx()
            val right = size.width - 14.dp.toPx()
            val top = 12.dp.toPx()
            val bottom = size.height - 12.dp.toPx()
            val slotWidth = (right - left) / values.size
            val barWidth = (slotWidth * 0.48f).coerceAtMost(24.dp.toPx())
            values.forEachIndexed { index, rawValue ->
                val value = rawValue.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
                val heightFraction = (value / maximum).toFloat().coerceIn(0f, 1f)
                val x = left + slotWidth * (index + 0.5f)
                val y = bottom - (bottom - top) * heightFraction
                if (heightFraction > 0f) {
                    drawLine(
                        color = barColor,
                        start = Offset(x, bottom),
                        end = Offset(x, y),
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        labels.forEach { label ->
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun WeightTrendChart(weights: List<BodyWeightEntryEntity>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.tertiary
    val values = weights.map { it.weightKilograms }
    val minValue = values.minOrNull() ?: 0.0
    val maxValue = values.maxOrNull() ?: minValue
    val range = max(0.5, maxValue - minValue)
    val context = LocalContext.current
    val unit = if (ProfilePreferences.usesImperial(context)) "pounds" else "kilograms"
    val displayValues = values.map { if (unit == "pounds") ProfilePreferences.displayWeight(context, it) else it }
    val description = "Weight trend chart. ${values.size} records. First ${"%.1f".format(displayValues.first())} $unit, latest ${"%.1f".format(displayValues.last())} $unit. Trend ${trendDirection(displayValues.first(), displayValues.last())}."
    Canvas(Modifier.fillMaxWidth().height(150.dp).semantics { contentDescription = description }) {
        val left = 12.dp.toPx()
        val right = size.width - 12.dp.toPx()
        val top = 12.dp.toPx()
        val bottom = size.height - 12.dp.toPx()
        val points = values.mapIndexed { index, value ->
            val x = if (values.size == 1) (left + right) / 2f
                else left + (right - left) * index / (values.size - 1).toFloat()
            val y = bottom - ((value - minValue) / range).toFloat() * (bottom - top)
            Offset(x, y)
        }
        for (index in 0 until points.lastIndex) {
            drawLine(lineColor, points[index], points[index + 1], strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        }
        points.forEach { point ->
            drawCircle(pointColor, radius = 5.dp.toPx(), center = point)
        }
    }
}

@Composable
private fun MeasurementTrendChart(measurements: List<BodyMeasurementEntity>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.tertiary
    val values = measurements.map { it.valueCentimetres }
    val minValue = values.minOrNull() ?: 0.0
    val maxValue = values.maxOrNull() ?: minValue
    val range = max(0.5, maxValue - minValue)
    val description = "Body measurement trend chart. ${values.size} records. First ${"%.1f".format(values.first())} centimetres, latest ${"%.1f".format(values.last())} centimetres. Trend ${trendDirection(values.first(), values.last())}."
    Canvas(Modifier.fillMaxWidth().height(130.dp).semantics { contentDescription = description }) {
        val left = 12.dp.toPx()
        val right = size.width - 12.dp.toPx()
        val top = 12.dp.toPx()
        val bottom = size.height - 12.dp.toPx()
        val points = values.mapIndexed { index, value ->
            val x = if (values.size == 1) (left + right) / 2f
                else left + (right - left) * index / (values.size - 1).toFloat()
            val y = bottom - ((value - minValue) / range).toFloat() * (bottom - top)
            Offset(x, y)
        }
        for (index in 0 until points.lastIndex) {
            drawLine(lineColor, points[index], points[index + 1], strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        }
        points.forEach { point ->
            drawCircle(pointColor, radius = 5.dp.toPx(), center = point)
        }
    }
}


private fun trendDirection(first: Double, last: Double): String = when {
    last > first + 0.05 -> "increasing"
    last < first - 0.05 -> "decreasing"
    else -> "roughly unchanged"
}


@Composable
private fun WeightGoalProgressRing(progress: Float) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val progressColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier.size(88.dp).semantics {
            contentDescription = "Weight goal progress ${(progress * 100f).toInt()} percent"
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth, cap = StrokeCap.Round)
            )
        }
        Text("${(progress * 100f).toInt()}%", style = MaterialTheme.typography.titleMedium)
    }
}
