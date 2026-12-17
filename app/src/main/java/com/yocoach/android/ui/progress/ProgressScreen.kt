package com.yocoach.android.ui.progress

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.yocoach.android.data.local.ProgressPhotoStorage
import com.yocoach.android.data.local.entity.ProgressPhotoEntity
import com.yocoach.android.domain.progress.ProgressPeriod
import com.yocoach.android.domain.progress.TrainingConsistencyCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.progress.BodyMetricsCalculator
import com.yocoach.android.domain.progress.WorkoutMilestoneRules
import com.yocoach.android.data.local.entity.BodyMeasurementEntity
import com.yocoach.android.data.local.entity.BodyWeightEntryEntity
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID
import kotlin.math.max

@Composable
fun ProgressScreen() {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val progressDao = remember { database.progressDao() }
    val progressPhotoDao = remember { database.progressPhotoDao() }
    val progressPhotos by progressPhotoDao.observeAll().collectAsState(initial = emptyList())
    val sessionDao = remember { database.workoutSessionDao() }
    val weights by progressDao.observeWeights().collectAsState(initial = emptyList())
    val measurements by progressDao.observeMeasurements().collectAsState(initial = emptyList())
    val sessions by sessionDao.observeAll().collectAsState(initial = emptyList())
    val strengthHistory by database.trainingSessionDao().observeAllStrengthHistory()
        .collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showAllStrength by remember { mutableStateOf(false) }
    var showAllWeights by remember { mutableStateOf(false) }
    var showAllMeasurements by remember { mutableStateOf(false) }
    var selectedPeriod by remember { mutableStateOf(ProgressPeriod.WEEK) }
    var photoStatus by remember { mutableStateOf<String?>(null) }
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
    val heightCentimetres = ProfilePreferences.heightCentimetres(context)
    val ageYears = ProfilePreferences.read(context, "age").toIntOrNull()
    val adultBmiReferenceApplies = ageYears != null && ageYears in 18..120

    var weightInput by remember { mutableStateOf("") }
    var weightNote by remember { mutableStateOf("") }
    var measurementInput by remember { mutableStateOf("") }
    var measurementNote by remember { mutableStateOf("") }
    var measurementType by remember { mutableStateOf("WAIST") }
    var error by remember { mutableStateOf<String?>(null) }

    val completedSessions = sessions.count { it.status == "COMPLETED" }
    val consistency = TrainingConsistencyCalculator.calculate(sessions, selectedPeriod, LocalDate.parse(today))
    val latestWeight = weights.firstOrNull()
    val oldestWeight = weights.lastOrNull()
    val weightChange = if (weights.size > 1) latestWeight!!.weightKilograms - oldestWeight!!.weightKilograms else null
    val measurementTypes = listOf("WAIST", "CHEST", "HIPS", "ARM", "THIGH")
    val measurementsForType = measurements.filter { it.measurementType == measurementType }
    val latestMeasurement = measurementsForType.firstOrNull()
    val previousMeasurement = measurementsForType.getOrNull(1)
    val measurementChange = latestMeasurement?.let { latest ->
        previousMeasurement?.let { latest.valueCentimetres - it.valueCentimetres }
    }

    LaunchedEffect(database) {
        val referenced = withContext(Dispatchers.IO) {
            progressPhotoDao.observeAll().first().map { it.photoPath }.toSet()
        }
        withContext(Dispatchers.IO) { ProgressPhotoStorage.cleanupOrphans(context, referenced) }
    }

    fun saveProgressPhoto(bitmap: Bitmap) {
        scope.launch {
            var savedPath: String? = null
            try {
                savedPath = withContext(Dispatchers.IO) { ProgressPhotoStorage.save(context, bitmap) }
                progressPhotoDao.insert(
                    ProgressPhotoEntity(
                        id = UUID.randomUUID().toString(),
                        localDate = LocalDate.now().toString(),
                        takenAtEpochMillis = System.currentTimeMillis(),
                        photoPath = savedPath
                    )
                )
                photoStatus = "Progress photo saved privately on this device."
            } catch (failure: Exception) {
                savedPath?.let { path -> withContext(Dispatchers.IO) { ProgressPhotoStorage.delete(context, path) } }
                photoStatus = failure.message ?: "Couldn't save this progress photo."
            } finally {
                if (!bitmap.isRecycled) bitmap.recycle()
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) saveProgressPhoto(bitmap) else photoStatus = "The camera didn't return a photo."
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                var savedPath: String? = null
                try {
                    savedPath = withContext(Dispatchers.IO) { ProgressPhotoStorage.importFromUri(context, uri) }
                    progressPhotoDao.insert(
                        ProgressPhotoEntity(
                            id = UUID.randomUUID().toString(),
                            localDate = LocalDate.now().toString(),
                            takenAtEpochMillis = System.currentTimeMillis(),
                            photoPath = savedPath
                        )
                    )
                    photoStatus = "Progress photo imported privately on this device."
                } catch (failure: Exception) {
                    savedPath?.let { path -> withContext(Dispatchers.IO) { ProgressPhotoStorage.delete(context, path) } }
                    photoStatus = failure.message ?: "Couldn't import this progress photo."
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Progress", style = MaterialTheme.typography.headlineMedium)
        Text("Your history, measured over time.", color = MaterialTheme.colorScheme.onSurfaceVariant)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryCard("Current weight", latestWeight?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it.weightKilograms))} ${ProfilePreferences.weightLabel(context)}" } ?: "Not logged", Modifier.weight(1f))
            SummaryCard("Workouts completed", completedSessions.toString(), Modifier.weight(1f))
        }
        Text("Achievements", style = MaterialTheme.typography.titleLarge)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val unlockedMilestones = WorkoutMilestoneRules.unlocked(completedSessions)
                val nextMilestone = WorkoutMilestoneRules.next(completedSessions)
                if (unlockedMilestones.isEmpty()) {
                    Text("Your first completed workout unlocks your first milestone.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    unlockedMilestones.forEach { milestone ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("🏆", style = MaterialTheme.typography.titleMedium)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(milestone.title, style = MaterialTheme.typography.titleSmall)
                                Text(milestone.description, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                nextMilestone?.let {
                    Text("Next: ${it.title} at ${it.completedWorkoutCount} completed workouts.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Text("Training consistency", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                ProgressPeriod.WEEK to "Week",
                ProgressPeriod.MONTH to "Month",
                ProgressPeriod.YEAR to "Year"
            ).forEach { (period, label) ->
                FilterChip(
                    selected = selectedPeriod == period,
                    onClick = { selectedPeriod = period },
                    label = { Text(label) }
                )
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${consistency.completedWorkouts} completed workouts", style = MaterialTheme.typography.titleMedium)
                Text("${consistency.activeTrainingDays} training days · ${consistency.activeWeeks} active weeks")
                Text("${consistency.periodStart} to ${consistency.periodEnd}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Only completed sessions count. Multiple workouts on one day count separately as workouts, but once as a training day.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        if (weights.size >= 2) {
            WeightTrendChart(weights = weights.reversed())
            Text("Showing ${weights.size} recorded weigh-ins, oldest to newest.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text("Log at least two weigh-ins to see your trend line.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Text("Recent strength performance", style = MaterialTheme.typography.titleLarge)
        if (strengthHistory.isEmpty()) {
            Text(
                "Completed workout sets will appear here, helping you see how your strength develops over time.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            (if (showAllStrength) strengthHistory else strengthHistory.take(10)).forEach { entry ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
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
                TextButton(onClick = { showAllStrength = !showAllStrength }) {
                    Text(if (showAllStrength) "Show recent strength entries" else "Show all ${strengthHistory.size} strength entries")
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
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
                Button(onClick = {
                    val displayedValue = weightInput.toDoubleOrNull()
                    val value = displayedValue?.takeIf { it.isFinite() }?.let { ProfilePreferences.storeWeight(context, it) }
                    if (value == null || !value.isFinite() || value !in 20.0..500.0) {
                        error = if (ProfilePreferences.usesImperial(context)) "Enter a valid weight between 44 and 1,102 lb." else "Enter a valid weight between 20 and 500 kg."
                    } else {
                        scope.launch {
                            progressDao.insertWeight(
                                BodyWeightEntryEntity(
                                    id = UUID.randomUUID().toString(),
                                    weightKilograms = value,
                                    loggedAtEpochMillis = System.currentTimeMillis(),
                                    localDate = today,
                                    note = weightNote.trim().ifBlank { null }
                                )
                            )
                            weightInput = ""
                            weightNote = ""
                            error = null
                        }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Save weight") }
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
        Button(onClick = {
            val displayedValue = measurementInput.toDoubleOrNull()
            val value = displayedValue?.takeIf { it.isFinite() }?.let { ProfilePreferences.storeMeasurement(context, it) }
            if (value == null || !value.isFinite() || value !in 5.0..300.0) {
                error = if (ProfilePreferences.usesImperial(context)) "Enter a valid measurement between 2 and 118 in." else "Enter a valid measurement between 5 and 300 cm."
            } else {
                scope.launch {
                    progressDao.insertMeasurement(
                        BodyMeasurementEntity(
                            id = UUID.randomUUID().toString(),
                            measurementType = measurementType,
                            valueCentimetres = value,
                            loggedAtEpochMillis = System.currentTimeMillis(),
                            localDate = today,
                            note = measurementNote.trim().ifBlank { null }
                        )
                    )
                    measurementInput = ""
                    measurementNote = ""
                    error = null
                }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Save measurement") }

        Text("Recent weigh-ins", style = MaterialTheme.typography.titleLarge)
        if (weights.isEmpty()) {
            Text("Your weight history will appear here once you log your first entry.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            (if (showAllWeights) weights else weights.take(10)).forEach { entry ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("${"%.1f".format(ProfilePreferences.displayWeight(context, entry.weightKilograms))} ${ProfilePreferences.weightLabel(context)}")
                        Text(entry.localDate, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { scope.launch { progressDao.deleteWeight(entry.id) } }) { Text("Delete") }
                }
            }
            if (weights.size > 10) {
                TextButton(onClick = { showAllWeights = !showAllWeights }) {
                    Text(if (showAllWeights) "Show recent weigh-ins" else "Show all ${weights.size} weigh-ins")
                }
            }
        }

        Text("Recent measurements", style = MaterialTheme.typography.titleLarge)
        if (measurementsForType.isEmpty()) {
            Text("Your measurement history will appear here.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            (if (showAllMeasurements) measurementsForType else measurementsForType.take(12)).forEach { entry ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("${entry.measurementType.lowercase().replaceFirstChar { it.uppercase() }} · ${"%.1f".format(ProfilePreferences.displayMeasurement(context, entry.valueCentimetres))} ${ProfilePreferences.measurementLabel(context)}")
                        Text(entry.localDate, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { scope.launch { progressDao.deleteMeasurement(entry.id) } }) { Text("Delete") }
                }
            }
            if (measurementsForType.size > 12) {
                TextButton(onClick = { showAllMeasurements = !showAllMeasurements }) {
                    Text(if (showAllMeasurements) "Show recent measurements" else "Show all ${measurementsForType.size} measurements")
                }
            }
        }

        Text("Progress photos", style = MaterialTheme.typography.titleLarge)
        Text("Optional photos stay in this app's private storage on this device. They are not sent to the AI coach.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { cameraLauncher.launch(null) }) { Text("Take photo") }
            TextButton(onClick = { galleryLauncher.launch("image/*") }) { Text("Choose photo") }
        }
        photoStatus?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (progressPhotos.isEmpty()) {
            Text("No progress photos saved. Add one whenever you want a private visual record.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            progressPhotos.forEach { photo ->
                ProgressPhotoCard(
                    photo = photo,
                    onDelete = {
                        scope.launch {
                            progressPhotoDao.delete(photo.id)
                            withContext(Dispatchers.IO) { ProgressPhotoStorage.delete(context, photo.photoPath) }
                        }
                    }
                )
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
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}


@Composable
private fun ProgressPhotoCard(
    photo: ProgressPhotoEntity,
    onDelete: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    var bitmap by remember(photo.id) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(photo.photoPath) {
        bitmap = withContext(Dispatchers.IO) { ProgressPhotoStorage.loadPreview(context, photo.photoPath) }
    }
    DisposableEffect(bitmap) {
        val bitmapToRelease = bitmap
        onDispose { bitmapToRelease?.takeIf { !it.isRecycled }?.recycle() }
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = "Progress photo from ${photo.localDate}",
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                    contentScale = ContentScale.Fit
                )
            } ?: Text("Photo preview unavailable")
            Text(photo.localDate, style = MaterialTheme.typography.labelLarge)
            TextButton(onClick = onDelete) { Text("Delete photo") }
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
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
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
    Canvas(Modifier.fillMaxWidth().height(130.dp)) {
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
