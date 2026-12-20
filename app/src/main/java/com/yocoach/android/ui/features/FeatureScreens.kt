package com.yocoach.android.ui.features

import com.yocoach.android.AppRoutes
import com.yocoach.android.ui.common.rememberCurrentLocalDate

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import com.google.android.play.core.review.ReviewManagerFactory
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.local.ExerciseCatalogSeeder
import com.yocoach.android.data.local.ExerciseMediaCatalogSeeder
import com.yocoach.android.data.local.entity.BodyWeightEntryEntity
import com.yocoach.android.data.local.entity.BodyMeasurementEntity
import com.yocoach.android.data.local.entity.PlannedMealEntity
import com.yocoach.android.data.local.dao.WorkoutStrengthHistoryRow
import com.yocoach.android.data.local.entity.ExerciseEntity
import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import com.yocoach.android.data.repository.RecoveryCheckInRepository
import com.yocoach.android.data.repository.DashboardRepository
import com.yocoach.android.data.repository.DashboardSummary
import com.yocoach.android.domain.daily.DailyNutritionCalculator
import com.yocoach.android.data.repository.WorkoutExerciseRepository
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.data.settings.WeeklyWorkoutPlanPreferences
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.domain.training.WorkoutAchievementRules
import com.yocoach.android.domain.training.TrainingLocationRules
import com.yocoach.android.domain.training.YouthExerciseSafetyPolicy
import com.yocoach.android.ui.training.RecoveryCheckInCard
import com.yocoach.android.ui.training.ExerciseMediaPreview
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth


@Composable
fun SuggestedTopicsScreen(onSelectTopic: (String) -> Unit) {
    val topics = listOf(
        Triple("Training", "Build a routine, improve technique or plan your next session.", Icons.Filled.FitnessCenter),
        Triple("Nutrition", "Understand meals, portions and practical food choices.", Icons.Filled.Restaurant),
        Triple("Progress", "Review trends using the records saved in your app.", Icons.Filled.TrendingUp),
        Triple("Recovery", "Talk through energy, soreness and sensible recovery.", Icons.Filled.SelfImprovement),
        Triple("Goals", "Set realistic targets and break them into steps.", Icons.Filled.Flag),
        Triple("Hydration", "Build a simple, consistent water routine.", Icons.Filled.WaterDrop)
    )
    FeaturePage("Suggested topics", "Choose a starting point. You can edit the message before sending it.") {
        topics.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (title, description, icon) ->
                    Card(
                        modifier = Modifier.weight(1f).clickable { onSelectTopic(title.lowercase()) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(title, style = MaterialTheme.typography.titleMedium)
                            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun HomeStatsScreen() {
    val context = LocalContext.current
    val db = remember { DatabaseProvider.get(context) }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val weights by (if (under18) flowOf(emptyList<BodyWeightEntryEntity>()) else db.progressDao().observeWeights()).collectAsStateWithLifecycle(emptyList())
    val measurements by (if (under18) flowOf(emptyList<BodyMeasurementEntity>()) else db.progressDao().observeMeasurements()).collectAsStateWithLifecycle(emptyList())
    val strength by (if (under18) flowOf(emptyList<WorkoutStrengthHistoryRow>()) else db.trainingSessionDao().observeStrengthHistory()).collectAsStateWithLifecycle(emptyList())
    val completed by db.workoutSessionDao().observeCompletedCount().collectAsStateWithLifecycle(0)
    val today = rememberCurrentLocalDate().toString()
    val dailySummary by remember(db, today, under18) {
        DashboardRepository(db).observe(today, includePersonalMetrics = !under18)
    }.collectAsStateWithLifecycle(DashboardSummary.empty())
    val nutrition = remember(dailySummary.foodEntries) {
        DailyNutritionCalculator.calculate(dailySummary.foodEntries)
    }

    FeaturePage("Home stats", "Your saved records, not estimates.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Completed workouts", completed.toString(), Modifier.weight(1f))
            StatCard("Water today", dailySummary.waterMillilitres.toString() + " ml", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Energy logged", if (under18) "Hidden" else nutrition.energyKcal.toInt().toString() + " kcal", Modifier.weight(1f))
            StatCard("Food entries", if (under18) "Hidden" else dailySummary.foodEntryCount.toString(), Modifier.weight(1f))
        }
        if (!under18) {
            FeatureCard(
                "Today's macros",
                "Protein " + nutrition.proteinGrams.toInt() + " g · Carbs " + nutrition.carbohydrateGrams.toInt() + " g · Fat " + nutrition.fatGrams.toInt() + " g"
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Weight entries", if (under18) "Hidden" else weights.size.toString(), Modifier.weight(1f))
            StatCard("Measurements", if (under18) "Hidden" else measurements.size.toString(), Modifier.weight(1f))
        }
        StatCard("Strength records", if (under18) "Hidden" else strength.size.toString())
        if (!under18) {
            val latestWeight = weights.firstOrNull()
            val latestMeasurement = measurements.firstOrNull()
            FeatureCard("Latest weight", latestWeight?.let { "%.1f".format(ProfilePreferences.displayWeight(context, it.weightKilograms)) + " " + ProfilePreferences.weightLabel(context) + " · " + it.localDate } ?: "No weight entries saved yet.")
            FeatureCard("Latest measurement", latestMeasurement?.let { it.measurementType.replace("_", " ").lowercase().replaceFirstChar { ch -> ch.uppercase() } + " · %.1f".format(ProfilePreferences.displayMeasurement(context, it.valueCentimetres)) + " " + ProfilePreferences.measurementLabel(context) + " · " + it.localDate } ?: "No measurements saved yet.")
            FeatureCard("Recent strength history", if (strength.isEmpty()) "No completed set records yet." else strength.take(10).joinToString("\n") { it.localDate + " · " + it.exerciseName + " · " + it.completedSets + "/" + it.plannedSets + " sets" })
        } else {
            FeatureCard("Personal metrics", "Body metrics and nutrition totals are not displayed in under-18 mode.")
        }
    }
}

@Composable
fun RecoveryCheckInScreen() {
    val context = LocalContext.current
    val db = remember { DatabaseProvider.get(context) }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val repository = remember(db) { RecoveryCheckInRepository(db.recoveryCheckInDao()) }
    val latest by repository.observeLatest().collectAsStateWithLifecycle(null)
    val today = rememberCurrentLocalDate().toString()
    FeaturePage("Recovery check-in", "A quick snapshot of how you feel today.") {
        if (under18) FeatureCard("Unavailable in this mode", "Recovery check-ins are restricted in under-18 mode.")
        else RecoveryCheckInCard(repository, latest?.takeIf { it.localDate == today }, today)
    }
}


@Composable
fun WorkoutSchedulingScreen() {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val startDate = rememberCurrentLocalDate()
    val endDate = remember(startDate) { startDate.plusDays(20) }
    val sessions by database.workoutSessionDao()
        .observeBetweenDates(startDate.toString(), endDate.toString())
        .collectAsStateWithLifecycle(emptyList())
    var plannedDates by remember(context) {
        mutableStateOf(WeeklyWorkoutPlanPreferences.plannedDates(context))
    }
    var pendingRemovalDate by rememberSaveable { mutableStateOf<String?>(null) }
    val sessionsByDate = remember(sessions) { sessions.groupBy { it.localDate } }

    FeaturePage("Workout scheduling", "Plan training days around your week. Unplanned days are rest days, not missed sessions.") {
        Text("Next 3 weeks", style = MaterialTheme.typography.titleMedium)
        (0L..20L).forEach { offset ->
            val date = startDate.plusDays(offset)
            val daySessions = sessionsByDate[date.toString()].orEmpty()
            val hasCompleted = daySessions.any { it.status == "COMPLETED" }
            val hasActive = daySessions.any { it.status == "IN_PROGRESS" || it.status == "PAUSED" }
            val isPlanned = date in plannedDates
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(date.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() } + " · " + date, style = MaterialTheme.typography.titleSmall)
                        Text(
                            when {
                                hasActive -> "Workout in progress"
                                hasCompleted -> "${daySessions.count { it.status == "COMPLETED" }} workout(s) completed"
                                isPlanned -> "Planned training day"
                                else -> "Rest or unplanned day"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (hasCompleted || hasActive) {
                        Text("Logged", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    } else {
                        TextButton(onClick = {
                            if (isPlanned) pendingRemovalDate = date.toString()
                            else plannedDates = WeeklyWorkoutPlanPreferences.toggle(context, date)
                        }) {
                            Text(if (isPlanned) "Reschedule" else "Plan day")
                        }
                    }
                }
            }
        }
        Text(
            "Plans are stored locally on this device. Scheduling does not create a workout, change a programme or send information to an AI provider.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        pendingRemovalDate?.let { dateText ->
            AlertDialog(
                onDismissRequest = { pendingRemovalDate = null },
                title = { Text("Remove planned workout?") },
                text = { Text("The planned day on $dateText will be cleared. You can choose another day afterwards.") },
                confirmButton = {
                    TextButton(onClick = {
                        val date = runCatching { LocalDate.parse(dateText) }.getOrNull()
                        if (date != null && date in plannedDates) {
                            plannedDates = WeeklyWorkoutPlanPreferences.toggle(context, date)
                        }
                        pendingRemovalDate = null
                    }) { Text("Remove plan") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingRemovalDate = null }) { Text("Keep plan") }
                }
            )
        }
    }
}

@Composable
fun WorkoutCalendarScreen() {
    val context = LocalContext.current
    val db = remember(context) { DatabaseProvider.get(context) }
    val today = rememberCurrentLocalDate()
    val currentMonth = YearMonth.from(today)
    var followsToday by rememberSaveable { mutableStateOf(true) }
    var monthText by rememberSaveable { mutableStateOf(currentMonth.toString()) }
    var selected by rememberSaveable { mutableStateOf(today.toString()) }
    LaunchedEffect(today) {
        if (followsToday) {
            monthText = currentMonth.toString()
            selected = today.toString()
        }
    }
    val month = remember(monthText, currentMonth) {
        runCatching { YearMonth.parse(monthText) }.getOrDefault(currentMonth)
    }
    var plannedDates by remember(context) {
        mutableStateOf(WeeklyWorkoutPlanPreferences.plannedDates(context))
    }
    val sessions by db.workoutSessionDao().observeBetweenDates(month.atDay(1).toString(), month.atEndOfMonth().toString()).collectAsStateWithLifecycle(emptyList())
    val grouped = remember(sessions) { sessions.groupBy { it.localDate } }
    val selectedDate = remember(selected, today) { runCatching { LocalDate.parse(selected) }.getOrDefault(today) }
    val selectedSessions = grouped[selectedDate.toString()].orEmpty()
    val hasProtectedSession = selectedSessions.any { it.status == "COMPLETED" || it.status == "IN_PROGRESS" || it.status == "PAUSED" }
    val selectedIsPlanned = selectedDate in plannedDates

    FeaturePage("Workout calendar", "Browse completed sessions, active workouts and your planned training days.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { followsToday = false; monthText = month.minusMonths(1).toString(); selected = month.minusMonths(1).atDay(1).toString() }) { Text("Previous") }
            Text(month.month.name.lowercase().replaceFirstChar { it.uppercase() } + " " + month.year, style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { followsToday = true; monthText = currentMonth.toString(); selected = today.toString() }) { Text("Today") }
            TextButton(onClick = { followsToday = false; monthText = month.plusMonths(1).toString(); selected = month.plusMonths(1).atDay(1).toString() }) { Text("Next") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                Text(it, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
        val calendarCells = List(month.atDay(1).dayOfWeek.value - 1) { 0 } + (1..month.lengthOfMonth()).toList()
        calendarCells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day ->
                    if (day == 0) Spacer(Modifier.weight(1f))
                    else {
                        val date = month.atDay(day)
                        val daySessions = grouped[date.toString()].orEmpty()
                        val completedCount = daySessions.count { it.status == "COMPLETED" }
                        val activeCount = daySessions.count { it.status == "IN_PROGRESS" || it.status == "PAUSED" }
                        val marker = when {
                            completedCount > 0 -> "✓" + if (completedCount > 1) completedCount.toString() else ""
                            activeCount > 0 -> "●"
                            date in plannedDates -> "Plan"
                            else -> "Rest"
                        }
                        Surface(
                            Modifier.weight(1f).clickable { followsToday = false; selected = date.toString() }.testTag("workout-calendar-day-$date"),
                            color = if (selected == date.toString()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                                Text(day.toString())
                                Text(marker, style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        completedCount > 0 -> MaterialTheme.colorScheme.primary
                                        activeCount > 0 -> MaterialTheme.colorScheme.tertiary
                                        date in plannedDates -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    })
                            }
                        }
                    }
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("✓ Completed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text("● Active / paused", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Plan = planned workout", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Text("Rest = no plan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        FeatureCard("Selected date", selectedDate.toString())
        if (selectedSessions.isEmpty()) {
            FeatureCard(
                if (selectedIsPlanned) "Workout planned" else "Rest day",
                if (selectedIsPlanned) "You have marked this date for training. Choose a programme in Train when you're ready."
                else "No workout is planned or recorded for this date. Unplanned days are treated as rest days, not missed sessions."
            )
        } else {
            selectedSessions.forEach { session ->
                FeatureCard(
                    session.sessionName,
                    (session.programmeName ?: "Standalone workout") + " · " + session.status.lowercase().replaceFirstChar { it.uppercase() }
                )
            }
        }
        OutlinedButton(
            onClick = {
                plannedDates = WeeklyWorkoutPlanPreferences.toggle(context, selectedDate)
            },
            enabled = !hasProtectedSession,
            modifier = Modifier.fillMaxWidth().testTag("workout-calendar-plan-toggle")
        ) {
            Text(if (selectedIsPlanned) "Remove planned workout" else "Plan a workout")
        }
        if (hasProtectedSession) {
            Text(
                "This date already has a saved or active workout. Its plan cannot be changed here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        FeatureCard(
            "Monthly total",
            sessions.count { it.status == "COMPLETED" }.toString() + " completed workouts · " +
                plannedDates.count { it.year == month.year && it.month == month.month }.toString() + " planned days"
        )
    }
}

@Composable
fun WorkoutHistoryScreen() {
    val context = LocalContext.current
    val db = remember(context) { DatabaseProvider.get(context) }
    val sessions by db.workoutSessionDao().observeAll().collectAsStateWithLifecycle(emptyList())
    val repository = remember(db) { WorkoutExerciseRepository(db.exerciseCatalogDao(), db.trainingSessionDao()) }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(LocalContext.current, "age"))
    FeaturePage("Workout history", "Open a saved session to inspect its exercises and sets.") {
        if (sessions.isEmpty()) FeatureCard("No workout history yet", "Saved workouts will appear here after you train.")
        sessions.forEach { session -> HistorySessionCard(session, repository, under18) }
    }
}

@Composable
private fun HistorySessionCard(session: WorkoutSessionEntity, repository: WorkoutExerciseRepository, under18: Boolean) {
    val context = LocalContext.current
    var expanded by rememberSaveable(session.id) { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(session.sessionName, style = MaterialTheme.typography.titleMedium)
            Text(session.localDate + " · " + (session.programmeName ?: "Standalone workout") + " · " + session.status, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide details" else "Inspect workout") }
            if (expanded) {
                val exercises by repository.observeExercises(session.id).collectAsStateWithLifecycle(emptyList())
                if (exercises.isEmpty()) Text("No exercises were saved.")
                exercises.sortedBy { it.sortOrder }.forEach { exercise ->
                    val sets by repository.observeSets(exercise.id).collectAsStateWithLifecycle(emptyList())
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(exercise.exerciseNameSnapshot, style = MaterialTheme.typography.titleSmall)
                        Text("Target: " + exercise.targetSets + " sets · " + exercise.targetMinReps + "-" + exercise.targetMaxReps + " reps", style = MaterialTheme.typography.bodySmall)
                        sets.sortedBy { it.setNumber }.forEach { set ->
                            Text(if (set.isCompleted) "Set " + set.setNumber + ": " + (set.completedReps ?: 0) + " reps" + (set.weightKilograms?.let { if (under18) " · load logged" else " · %.1f ".format(ProfilePreferences.displayWeight(context, it)) + ProfilePreferences.weightLabel(context) } ?: "") else "Set " + set.setNumber + ": Not completed", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseLibraryScreen(onOpenExercise: (String) -> Unit) {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val db = remember(context) { DatabaseProvider.get(context) }
    var query by rememberSaveable { mutableStateOf("") }
    var muscle by rememberSaveable { mutableStateOf("ALL") }
    var equipment by rememberSaveable { mutableStateOf("ALL") }
    var trainingLocation by rememberSaveable {
        mutableStateOf(
            TrainingLocationRules.normalise(
                ProfilePreferences.read(
                    context,
                    "training_location",
                    ProfilePreferences.read(context, "preferred_training_location", "GYM")
                )
            )
        )
    }
    var loadError by remember { mutableStateOf<String?>(null) }
    var catalogReady by remember(db) { mutableStateOf(false) }
    LaunchedEffect(db) {
        catalogReady = false
        loadError = null
        runCatching { withContext(Dispatchers.IO) {
            ExerciseCatalogSeeder.seedCatalog(db.exerciseCatalogDao())
            ExerciseMediaCatalogSeeder.seed(db.exerciseMediaAssetDao())
        } }.onSuccess {
            catalogReady = true
        }.onFailure {
            loadError = "The reviewed exercise catalogue could not be loaded. Open Train and retry."
        }
    }
    val exercises by db.exerciseCatalogDao().searchPublished(query).collectAsStateWithLifecycle(emptyList())
    val visible = remember(exercises, muscle, equipment, trainingLocation, under18) {
        exercises.filter {
            (!under18 || YouthExerciseSafetyPolicy.isApproved(it)) &&
                TrainingLocationRules.allowsExercise(trainingLocation, it.equipment) &&
                (muscle == "ALL" || it.primaryMuscleGroup.equals(muscle, true)) &&
                (equipment == "ALL" || it.equipment.equals(equipment, true))
        }
    }
    FeaturePage("Exercise library", "Choose where you train, then search and filter reviewed exercises.") {
        Text("Where do you train?", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(TrainingLocationRules.GYM, TrainingLocationRules.HOME, TrainingLocationRules.OTHER).forEach { value ->
                FilterChip(
                    modifier = Modifier.testTag("exercise-library-location-${value.lowercase()}"),
                    selected = trainingLocation == value,
                    onClick = {
                        trainingLocation = value
                        equipment = "ALL"
                        ProfilePreferences.save(context, mapOf("training_location" to value), emptyMap())
                    },
                    label = { Text(when (value) {
                        TrainingLocationRules.HOME -> "At home"
                        TrainingLocationRules.OTHER -> "Both / not sure"
                        else -> "Gym"
                    }) }
                )
            }
        }
        if (trainingLocation == TrainingLocationRules.HOME) {
            Text(
                "Home mode: only no-equipment bodyweight exercises are shown.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().testTag("exercise-library-search"), label = { Text("Search exercises") }, singleLine = true)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("ALL", "CHEST", "BACK", "SHOULDERS", "ARMS", "LEGS", "GLUTES", "CORE", "CARDIO").forEach { value -> FilterChip(muscle == value, { muscle = value }, label = { Text(value.lowercase().replaceFirstChar { it.uppercase() }) }) }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            val equipmentOptions = if (trainingLocation == TrainingLocationRules.HOME) listOf("ALL", "BODYWEIGHT") else
                listOf("ALL", "BODYWEIGHT", "DUMBBELL", "BARBELL", "CABLE", "MACHINE", "BOX", "TREADMILL", "BIKE", "ELLIPTICAL", "PULL_UP_BAR")
            equipmentOptions.forEach { value -> FilterChip(equipment == value, { equipment = value }, label = { Text(if (value == "ALL") "Any" else value.lowercase().replaceFirstChar { it.uppercase() }) }) }
        }
        loadError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (!catalogReady && loadError == null) {
            Text("Loading reviewed exercises…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else if (catalogReady) {
            Text(visible.size.toString() + " exercises", color = MaterialTheme.colorScheme.primary)
            if (visible.isEmpty()) {
                if (under18) FeatureCard("No youth-approved exercises", "No exercises are currently approved for under-18 use. Exercise browsing and workout creation remain unavailable until a qualified youth-exercise professional reviews the catalogue.")
                else FeatureCard("No matching exercises", "Change your search or filters.")
            }
        }
        if (catalogReady) visible.forEach { exercise ->
            Card(
                onClick = { onOpenExercise(exercise.id) },
                modifier = Modifier.fillMaxWidth()
                    .testTag("exercise-library-item-${exercise.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    ExerciseMediaPreview(
                        exerciseName = exercise.name,
                        assetId = exercise.demonstrationMediaAssetId,
                        compact = true
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            exercise.primaryMuscleGroup + " · " + exercise.equipment + " · " + exercise.difficulty,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(exercise.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseDetailsScreen(exerciseId: String, onAddToWorkout: (String) -> Unit = {}) {
    val context = LocalContext.current
    val db = remember(context) { DatabaseProvider.get(context) }
    val exercise by db.exerciseCatalogDao()
        .observePublishedById(exerciseId)
        .collectAsStateWithLifecycle(initialValue = null)
    var isLoading by remember(exerciseId) { mutableStateOf(true) }
    var loadError by remember(exerciseId) { mutableStateOf<String?>(null) }
    var retryToken by rememberSaveable(exerciseId) { mutableIntStateOf(0) }

    LaunchedEffect(db, exerciseId, retryToken) {
        isLoading = true
        loadError = null
        // A details destination can be restored or opened independently of the
        // library. Ensure its published record exists, then observe the Room row
        // so the screen also receives the committed catalogue update.
        val result = runCatching {
            withContext(Dispatchers.IO) {
                val dao = db.exerciseCatalogDao()
                if (dao.getPublishedById(exerciseId) == null) {
                    ExerciseCatalogSeeder.seedCatalog(dao)
                }
            }
        }
        loadError = result.exceptionOrNull()?.message
        isLoading = false
    }

    FeaturePage(exercise?.name ?: "Exercise details", "Technique and safety information from the reviewed catalogue.", testTag = "exercise-details-screen") {
        val item = exercise
        when {
            item != null -> {
                ExerciseMediaPreview(
                    exerciseName = item.name,
                    assetId = item.demonstrationMediaAssetId
                )
                FeatureCard("Overview", item.description)
                FeatureCard("How to perform it", item.instructions.ifBlank {
                    "Detailed steps have not yet been published for this exercise. Use the overview and safety guidance, and choose a movement you can perform comfortably."
                })
                val steps = item.instructions.lines().map { it.trim() }.filter { it.isNotEmpty() }
                if (steps.isNotEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(
                            Modifier.fillMaxWidth().padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Step-by-step", style = MaterialTheme.typography.titleMedium)
                            steps.forEachIndexed { index, step ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.Top
                                ) {
                                    Text(
                                        (index + 1).toString(),
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(step, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
                FeatureCard("Muscle group", item.primaryMuscleGroup)
                FeatureCard("Equipment and difficulty", item.equipment + " · " + item.difficulty)
                FeatureCard("Movement pattern", item.movementPattern)
                item.formTips?.takeIf { it.isNotBlank() }?.let { FeatureCard("Form tips", it) }
                item.safetyNotes?.takeIf { it.isNotBlank() }?.let { FeatureCard("Safety notes", it) }
                Button(
                    onClick = { onAddToWorkout(item.id) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Add to Workout") }
                Text(
                    "This opens Train with the exercise selected. Choose or start a workout before adding it; no prescription or session is created automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            isLoading -> {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Loading the reviewed exercise guide…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            loadError != null -> {
                FeatureCard("Exercise guide unavailable", loadError ?: "The catalogue could not be loaded.")
                Button(onClick = { retryToken++ }) { Text("Retry") }
            }
            else -> FeatureCard(
                "Exercise unavailable",
                "This exercise is not in the published catalogue. Return to the library and choose an available exercise."
            )
        }
    }
}

@Composable
internal fun FeaturePage(title: String, subtitle: String, testTag: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val pageModifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp)
    Column(if (testTag == null) pageModifier else pageModifier.testTag(testTag), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("YO! COACH", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

@Composable
internal fun FeatureCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}


@Composable
fun PersonalRecordsScreen() {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val history by (if (under18) flowOf(emptyList<WorkoutStrengthHistoryRow>())
        else database.trainingSessionDao().observeStrengthHistory())
        .collectAsStateWithLifecycle(emptyList())
    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }

    val records = remember(history, selectedFilter) {
        val completed = history.filter { it.completedSets > 0 }
        val grouped = completed.groupBy { it.exerciseName }
        grouped.mapNotNull { (exerciseName, performances) ->
            val topLoad = performances.mapNotNull { it.maximumLoadKilograms }.maxOrNull()
            val topReps = performances.mapNotNull { it.maximumCompletedReps }.maxOrNull()
            val latest = performances.maxByOrNull { it.completedAtEpochMillis ?: 0L }
            if (latest == null) null else PersonalRecordSummary(
                exerciseName = exerciseName,
                topLoadKilograms = topLoad,
                topReps = topReps,
                latestDate = latest.localDate,
                sessions = performances.size
            )
        }.filter { record ->
            when (selectedFilter) {
                "LOAD" -> record.topLoadKilograms != null
                "REPS" -> record.topReps != null
                else -> true
            }
        }.sortedWith(
            compareByDescending<PersonalRecordSummary> { it.topLoadKilograms ?: -1.0 }
                .thenByDescending { it.topReps ?: -1 }
                .thenBy { it.exerciseName }
        )
    }

    FeaturePage("Personal records", "Best recorded performances from completed workouts on this device.") {
        if (under18) {
            FeatureCard("Unavailable in this mode", "Personal performance records are hidden in under-18 mode.")
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All", "LOAD" to "Load", "REPS" to "Reps").forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label) }
                    )
                }
            }
            if (records.isEmpty()) {
                FeatureCard(
                    "No records yet",
                    if (history.isEmpty()) "Complete and save a workout to start building your personal records."
                    else "No completed sets match this filter. Try another record type."
                )
            } else {
                Text("${records.size} exercises with recorded performances", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                records.forEach { record ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(record.exerciseName, style = MaterialTheme.typography.titleMedium)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (record.topLoadKilograms != null) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Heaviest logged load", style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "${"%.1f".format(ProfilePreferences.displayWeight(context, record.topLoadKilograms))} ${ProfilePreferences.weightLabel(context)}",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                if (record.topReps != null) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Most reps in a set", style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${record.topReps}", style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            Text("Latest recorded: ${record.latestDate} · ${record.sessions} completed session${if (record.sessions == 1) "" else "s"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

private data class PersonalRecordSummary(
    val exerciseName: String,
    val topLoadKilograms: Double?,
    val topReps: Int?,
    val latestDate: String,
    val sessions: Int
)


@Composable
fun RewardsScreen() {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val completedWorkouts by database.workoutSessionDao().observeCompletedCount()
        .collectAsStateWithLifecycle(0)
    val milestones = remember { listOf(1, 5, 10, 25, 50) }
    val earned = remember(completedWorkouts) {
        WorkoutAchievementRules.newlyUnlocked(0, completedWorkouts)
            .map { it.completedWorkoutMilestone }.toSet()
    }
    val nextMilestone = milestones.firstOrNull { it > completedWorkouts }
    FeaturePage("Rewards", "Milestones earned from workouts you have actually completed.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Completed workouts", completedWorkouts.toString(), Modifier.weight(1f))
            StatCard("Milestones earned", earned.size.toString(), Modifier.weight(1f))
        }
        nextMilestone?.let { next ->
            FeatureCard(
                "Next milestone",
                "${next - completedWorkouts} more completed workout${if (next - completedWorkouts == 1) "" else "s"} to reach $next."
            )
        } ?: FeatureCard("All current milestones reached", "You have reached every milestone currently available. Keep training at a pace that works for you.")
        WorkoutAchievementRules.newlyUnlocked(0, Int.MAX_VALUE).forEach { achievement ->
            val unlocked = achievement.completedWorkoutMilestone <= completedWorkouts
            Card(colors = CardDefaults.cardColors(
                containerColor = if (unlocked) MaterialTheme.colorScheme.surfaceContainerHigh
                    else MaterialTheme.colorScheme.surfaceContainerLow
            )) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(achievement.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (unlocked) "Earned" else "Locked",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (unlocked) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(achievement.description, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${achievement.completedWorkoutMilestone} completed workouts",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text("Rewards reflect completed sessions only. There are no streak penalties, expiry timers or limited-time unlocks.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}


@Composable
fun QuickLogScreen(
    onOpenWorkout: () -> Unit,
    onOpenNutrition: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenWeight: () -> Unit = onOpenProgress,
    onOpenMeasurement: () -> Unit = onOpenProgress,
    onOpenFood: () -> Unit = onOpenNutrition,
    onOpenWater: () -> Unit = onOpenNutrition
) {
    FeaturePage(
        "Quick log",
        "Choose where to record an update. Your entries continue to use the app's existing local-first screens."
    ) {
        listOf(
            Triple("Workout", "Start or resume a session and record completed sets.", onOpenWorkout),
            Triple("Food", "Open the quick-add meal popup.", onOpenFood),
            Triple("Water", "Open the drink-volume popup.", onOpenWater),
            Triple("Weight", "Record a weigh-in with a dedicated save flow.", onOpenWeight),
            Triple("Measurement", "Record a circumference measurement.", onOpenMeasurement)
        ).forEach { (title, description, action) ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable(onClick = action),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(description, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Open", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Text(
            "Quick Log opens the existing feature destination. It does not create an entry until you complete and save the relevant form.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@Composable
fun HomeWidgetsScreen() {
    val context = LocalContext.current
    val keys = listOf("training", "nutrition", "hydration", "steps", "progress")
    val labels = listOf("Training summary", "Nutrition summary", "Hydration", "Health Connect steps", "Progress snapshot")
    val prefs = remember(context) { context.getSharedPreferences("yo_coach_dashboard", android.content.Context.MODE_PRIVATE) }
    var enabled by remember { mutableStateOf(keys.associateWith { prefs.getBoolean("show_" + it, true) }) }
    FeaturePage("Home widgets", "Configure supported in-app dashboard cards. These are not Android launcher widgets.") {
        keys.forEachIndexed { index, key ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(labels[index], style = MaterialTheme.typography.titleMedium)
                        Text("Dashboard card preview", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = enabled[key] == true, modifier = Modifier.testTag("home-widget-" + key), onCheckedChange = { value ->
                        prefs.edit().putBoolean("show_" + key, value).apply()
                        enabled = enabled.toMutableMap().apply { put(key, value) }
                    })
                }
            }
        }
        Text("Changes are saved locally and immediately control the matching cards on the Home dashboard. These are in-app cards, not Android launcher widgets.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ConfirmDeleteDialog(itemName: String, onCancel: () -> Unit, onDelete: () -> Unit, deleting: Boolean = false) {
    AlertDialog(
        onDismissRequest = { if (!deleting) onCancel() },
        title = { Text("Delete " + itemName + "?") },
        text = { Text("This action cannot be undone. The selected " + itemName + " will be permanently deleted.") },
        confirmButton = { TextButton(enabled = !deleting, onClick = onDelete, modifier = Modifier.testTag("confirm-delete")) { Text(if (deleting) "Deleting…" else "Delete", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(enabled = !deleting, onClick = onCancel) { Text("Cancel") } }
    )
}

enum class HealthSyncOutcome { SUCCESS, PARTIAL, FAILURE }

@Composable
fun SyncCompleteDialog(outcome: HealthSyncOutcome, detail: String, lastSyncLabel: String?, onDismiss: () -> Unit, onRetry: (() -> Unit)? = null) {
    val heading = when (outcome) {
        HealthSyncOutcome.SUCCESS -> "Health Connect read complete"
        HealthSyncOutcome.PARTIAL -> "Partially read"
        HealthSyncOutcome.FAILURE -> "Read unavailable"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(heading) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(detail)
            lastSyncLabel?.let { Text("Last successful read: " + it, style = MaterialTheme.typography.bodySmall) }
        } },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        dismissButton = { if (onRetry != null) TextButton(onClick = onRetry) { Text("Retry") } }
    )
}

@Composable
fun WhatsNewScreen() {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull()?.takeIf { it.isNotBlank() } ?: "Installed version"
    }
    FeaturePage("What's new", "A short guide to features available in this build.") {
        FeatureCard("Version " + version + " · Yo! Coach", "Recent improvements")
        FeatureCard("Personal records", "Review best recorded loads and repetitions from completed workouts.")
        FeatureCard("Rewards", "See milestones earned from completed training sessions.")
        FeatureCard("Quick Log", "Jump to workout, food, water, weight and measurement entry areas.")
        FeatureCard("Help & Support", "Search practical answers and browse help topics.")
        Text("Release notes are stored in the app and remain available offline. They describe implemented areas, not a claim that every feature is verified.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun RateAppScreen() {
    val context = LocalContext.current
    val activity = context as? android.app.Activity
    val manager = remember(context) { ReviewManagerFactory.create(context) }
    var unavailable by rememberSaveable { mutableStateOf(false) }
    var launching by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }

    fun openStoreListing() {
        val market = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("market://details?id=" + context.packageName))
        val web = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://play.google.com/store/apps/details?id=" + context.packageName))
        runCatching { context.startActivity(market) }.onFailure {
            runCatching { context.startActivity(web) }.onFailure { unavailable = true }
        }
    }

    FeaturePage("Rate Yo! Coach", "Feedback is optional. Google Play decides whether to display its in-app review prompt.") {
        FeatureCard("Enjoying the app?", "Leave an honest review if you choose. The app does not repeatedly prompt you.")
        Button(enabled = !launching, onClick = {
            if (activity == null) {
                openStoreListing()
            } else {
                launching = true
                message = null
                manager.requestReviewFlow().addOnCompleteListener { request ->
                    if (request.isSuccessful) {
                        manager.launchReviewFlow(activity, request.result).addOnCompleteListener {
                            launching = false
                            message = "Google Play completed the review flow. Whether a review was submitted is controlled by Google Play."
                        }
                    } else {
                        launching = false
                        message = "The in-app review prompt is unavailable. You can open the Play Store listing instead."
                    }
                }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text(if (launching) "Opening review…" else "Rate in Google Play") }
        OutlinedButton(onClick = { openStoreListing() }, modifier = Modifier.fillMaxWidth()) { Text("Open Play Store listing") }
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (unavailable) Text("Google Play is unavailable on this device. You can rate the app later from its Play Store listing.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun MealPlannerScreen(onLoadToDiary: (String) -> Unit, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val database = remember(context) { DatabaseProvider.get(context) }
    val dao = remember(database) { database.plannedMealDao() }
    val scope = rememberCoroutineScope()
    val meals by dao.observeAll().collectAsStateWithLifecycle(emptyList())
    LaunchedEffect(database) {
        val legacy = context.getSharedPreferences("yo_coach_meal_planner", android.content.Context.MODE_PRIVATE)
        if (!legacy.getBoolean("room_migration_complete", false)) {
            val migrated = runCatching {
                val array = org.json.JSONArray(legacy.getString("planned_meals", "[]"))
                val entries = (0 until array.length()).mapNotNull { index ->
                    val item = array.optJSONObject(index) ?: return@mapNotNull null
                    val dateValue = item.optString("date")
                    val slotValue = item.optString("slot")
                    val nameValue = item.optString("name").trim()
                    if (runCatching { LocalDate.parse(dateValue) }.isFailure ||
                        slotValue !in listOf("Breakfast", "Lunch", "Dinner", "Snack") || nameValue.isBlank()
                    ) null else PlannedMealEntity(
                        id = item.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                        localDate = dateValue,
                        mealSlot = slotValue,
                        name = nameValue,
                        createdAtEpochMillis = System.currentTimeMillis()
                    )
                }
                withContext(Dispatchers.IO) { if (entries.isNotEmpty()) dao.insertAllIgnore(entries) }
                true
            }.getOrDefault(false)
            if (migrated) legacy.edit().clear().putBoolean("room_migration_complete", true).apply()
        }
    }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var slot by rememberSaveable { mutableStateOf("Breakfast") }
    var name by rememberSaveable { mutableStateOf("") }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var showUnsavedExitDialog by rememberSaveable { mutableStateOf(false) }
    var showMealDialog by rememberSaveable { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val hasUnsavedMealDraft = showMealDialog || showUnsavedExitDialog || name.isNotBlank() || editingId != null
    LaunchedEffect(hasUnsavedMealDraft) { onDirtyStateChanged(hasUnsavedMealDraft) }

    fun saveMeal() {
        val parsedDate = runCatching { LocalDate.parse(date) }.getOrNull()
        if (name.isBlank() || parsedDate == null) {
            status = "Enter a valid date and meal name."
            return
        }
        scope.launch {
            val now = System.currentTimeMillis()
            val existing = meals.firstOrNull { it.id == editingId }
            val meal = PlannedMealEntity(
                id = editingId ?: java.util.UUID.randomUUID().toString(),
                localDate = parsedDate.toString(),
                mealSlot = slot,
                name = name.trim(),
                createdAtEpochMillis = existing?.createdAtEpochMillis ?: now
            )
            val result = runCatching {
                if (editingId == null) dao.insert(meal) else dao.update(meal)
            }
            if (result.isSuccess) {
                name = ""
                editingId = null
                status = "Meal plan saved."
                showUnsavedExitDialog = false
                showMealDialog = false
            } else {
                status = result.exceptionOrNull()?.message ?: "The meal plan could not be saved."
            }
        }
    }

    BackHandler(enabled = showMealDialog || name.isNotBlank() || editingId != null) {
        showMealDialog = false
        if (name.isNotBlank() || editingId != null) showUnsavedExitDialog = true
    }
    val visible = meals.filter { it.localDate == date }
        .sortedBy { listOf("Breakfast", "Lunch", "Dinner", "Snack").indexOf(it.mealSlot) }

    FeaturePage("Meal planner", "Plan meals by day and meal slot. Plans are stored locally; no grocery list is created.") {
        Button(onClick = {
            editingId = null
            name = ""
            status = null
            showMealDialog = true
        }, modifier = Modifier.fillMaxWidth()) { Text("Add planned meal") }
        if (showMealDialog) {
            AlertDialog(
                onDismissRequest = {
                    showMealDialog = false
                    if (name.isNotBlank() || editingId != null) showUnsavedExitDialog = true
                },
                title = { Text(if (editingId == null) "Add planned meal" else "Edit planned meal") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(date, { date = it; status = null }, Modifier.fillMaxWidth(), label = { Text("Date (YYYY-MM-DD)") }, singleLine = true)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Breakfast", "Lunch", "Dinner", "Snack").forEach { option ->
                                FilterChip(selected = slot == option, onClick = { slot = option }, label = { Text(option) })
                            }
                        }
                        OutlinedTextField(name, { name = it; status = null }, Modifier.fillMaxWidth(), label = { Text("Meal name") }, singleLine = true)
                    }
                },
                confirmButton = {
                    Button(
                        enabled = name.isNotBlank() && runCatching { LocalDate.parse(date); true }.getOrDefault(false),
                        onClick = { saveMeal() }
                    ) { Text("Save meal") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showMealDialog = false
                        if (name.isNotBlank() || editingId != null) showUnsavedExitDialog = true
                    }) { Text("Cancel") }
                }
            )
        }
        status?.let { Text(it, color = if (it.contains("saved")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) }
        if (visible.isEmpty()) FeatureCard("Nothing planned for this day", "Add a meal above to start your plan.")
        visible.forEach { meal ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(meal.mealSlot, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(meal.name, style = MaterialTheme.typography.titleMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { editingId = meal.id; name = meal.name; slot = meal.mealSlot; status = null; showMealDialog = true }) { Text("Edit") }
                        TextButton(onClick = { pendingDeleteId = meal.id }) { Text("Remove", color = MaterialTheme.colorScheme.error) }
                        TextButton(onClick = { onLoadToDiary(meal.name) }) { Text("Load to today’s diary") }
                    }
                }
            }
        }
        if (under18) Text("Under-18 meal-journal mode: calorie and macro targets are not shown.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Loading a planned meal opens today’s editable Nutrition diary with its name prefilled. No diary record is created until you save it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (showUnsavedExitDialog) {
            UnsavedWorkExitDialog(
                onSave = { saveMeal() },
                onDiscard = { editingId = null; name = ""; showMealDialog = false; showUnsavedExitDialog = false },
                onCancel = { showUnsavedExitDialog = false; showMealDialog = true }
            )
        }
        pendingDeleteId?.let { id ->
            val selected = meals.firstOrNull { it.id == id }
            if (selected != null) ConfirmDeleteDialog(
                itemName = selected.name,
                onCancel = { pendingDeleteId = null },
                onDelete = {
                    scope.launch {
                        val result = runCatching { dao.delete(id) }
                        status = result.fold({ "Planned meal removed." }, { it.message ?: "Could not remove the planned meal." })
                        pendingDeleteId = null
                    }
                }
            ) else pendingDeleteId = null
        }
    }
}

@Composable
fun BodyCompositionScreen(
    onExit: () -> Unit = {},
    onDirtyStateChanged: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    var bodyFat by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "body_fat_percent")) }
    var muscleMass by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "muscle_mass_kg")) }
    var measuredDate by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "body_composition_measured_date")) }
    var saved by rememberSaveable { mutableStateOf(false) }
    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }
    var showUnsavedExitDialog by rememberSaveable { mutableStateOf(false) }
    val fatValue = bodyFat.toDoubleOrNull()
    val muscleValue = muscleMass.toDoubleOrNull()
    val valid = (bodyFat.isBlank() || fatValue?.let { it in 1.0..75.0 } == true) &&
        (muscleMass.isBlank() || muscleValue?.let { it in 1.0..250.0 } == true) &&
        (bodyFat.isNotBlank() || muscleMass.isNotBlank()) &&
        runCatching { java.time.LocalDate.parse(measuredDate); true }.getOrDefault(false)

    LaunchedEffect(hasUnsavedChanges) { onDirtyStateChanged(hasUnsavedChanges) }
    BackHandler(enabled = hasUnsavedChanges && !showUnsavedExitDialog) {
        showUnsavedExitDialog = true
    }

    fun saveBodyComposition(exitAfterSave: Boolean = false) {
        if (!valid) {
            showUnsavedExitDialog = false
            return
        }
        ProfilePreferences.save(context, mapOf(
            "body_fat_percent" to bodyFat,
            "muscle_mass_kg" to muscleMass,
            "body_composition_measured_date" to measuredDate
        ), emptyMap())
        saved = true
        hasUnsavedChanges = false
        if (exitAfterSave) {
            showUnsavedExitDialog = false
            onExit()
        }
    }

    fun resetBodyComposition() {
        bodyFat = ProfilePreferences.read(context, "body_fat_percent")
        muscleMass = ProfilePreferences.read(context, "muscle_mass_kg")
        measuredDate = ProfilePreferences.read(context, "body_composition_measured_date")
        saved = false
        hasUnsavedChanges = false
    }

    FeaturePage("Body composition", "Enter values from a measurement device or qualified assessment. Yo! Coach never estimates these metrics.") {
        if (showUnsavedExitDialog) {
            UnsavedWorkExitDialog(
                onSave = { saveBodyComposition(exitAfterSave = true) },
                onDiscard = {
                    resetBodyComposition()
                    showUnsavedExitDialog = false
                    onExit()
                },
                onCancel = { showUnsavedExitDialog = false }
            )
        }
        if (under18) FeatureCard("Not available in this mode", "Body-composition metrics are hidden in under-18 mode.")
        else {
            FeatureCard("Measured values only", "Record body-fat percentage or muscle mass only when you have a real measurement. Keep the date from the measurement source.")
            OutlinedTextField(bodyFat, { bodyFat = it.filter { ch -> ch.isDigit() || ch == '.' }; saved = false; hasUnsavedChanges = true }, Modifier.fillMaxWidth(), label = { Text("Measured body fat (%)") }, singleLine = true)
            OutlinedTextField(muscleMass, { muscleMass = it.filter { ch -> ch.isDigit() || ch == '.' }; saved = false; hasUnsavedChanges = true }, Modifier.fillMaxWidth(), label = { Text("Measured muscle mass (kg)") }, singleLine = true)
            OutlinedTextField(measuredDate, { measuredDate = it.take(10); saved = false; hasUnsavedChanges = true }, Modifier.fillMaxWidth(), label = { Text("Measurement date (YYYY-MM-DD)") }, singleLine = true)
            Button(enabled = valid, onClick = { saveBodyComposition() }, modifier = Modifier.fillMaxWidth()) { Text("Save measured values") }
            if (!valid) Text("Enter a valid date and at least one measured value within the supported range.", color = MaterialTheme.colorScheme.error)
            if (saved) Text("Measured values saved on this device.", color = MaterialTheme.colorScheme.primary)
            val savedFat = ProfilePreferences.read(context, "body_fat_percent")
            val savedMuscle = ProfilePreferences.read(context, "muscle_mass_kg")
            val savedDate = ProfilePreferences.read(context, "body_composition_measured_date")
            if (savedFat.isNotBlank() || savedMuscle.isNotBlank()) {
                FeatureCard("Last saved measurement · $savedDate", listOfNotNull(savedFat.takeIf { it.isNotBlank() }?.let { "Body fat: $it%" }, savedMuscle.takeIf { it.isNotBlank() }?.let { "Muscle mass: $it kg" }).joinToString("\n"))
            }
            Text("Tape measurements remain separately available in Progress. They are not body-fat or muscle-mass measurements.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TipsGuidanceScreen() {
    val uriHandler = LocalUriHandler.current
    val sections = listOf(
        "Training" to listOf("Build consistency before adding complexity.", "Use a range of motion you can control and stop if movement causes sharp pain.", "Increase training difficulty gradually."),
        "Nutrition" to listOf("Choose varied meals with protein foods, vegetables or fruit, and fibre-rich carbohydrates.", "Treat food-database and recipe values as estimates; check portions and package labels."),
        "Recovery" to listOf("Allow recovery between demanding sessions and adjust effort when unusually fatigued.", "Persistent or concerning symptoms deserve advice from a qualified health professional."),
        "Hydration" to listOf("Drink regularly and increase fluids when heat or activity increases needs.", "Thirst and urine colour are everyday cues, not medical tests."),
        "Progress" to listOf("Review trends over several weeks rather than reacting to one weigh-in.", "Compare like-for-like measurements and record them consistently.")
    )
    FeaturePage("Tips & guidance", "Practical general education, not a diagnosis or personalised medical plan.") {
        sections.forEach { (title, tips) -> FeatureCard(title, tips.joinToString("\n\n")) }
        FeatureCard("Sources and limitations", "General principles align with NHS and WHO public-health guidance on physical activity and healthy eating. Individual needs vary; this screen does not diagnose conditions or change your programme.")
        Text("Official guidance", style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = { uriHandler.openUri("https://www.nhs.uk/live-well/exercise/physical-activity-guidelines-for-adults-aged-19-to-64/") }) { Text("NHS physical activity guidance") }
        TextButton(onClick = { uriHandler.openUri("https://www.nhs.uk/live-well/eat-well/food-guidelines-and-food-labels/the-eatwell-guide/") }) { Text("NHS Eatwell Guide") }
        TextButton(onClick = { uriHandler.openUri("https://www.who.int/news-room/fact-sheets/detail/physical-activity") }) { Text("WHO physical activity fact sheet") }
    }
}


/** Only render this dialog when the owning form has unsaved user changes. */
@Composable
fun UnsavedWorkExitDialog(
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onCancel: () -> Unit,
    saving: Boolean = false
) {
    AlertDialog(
        onDismissRequest = { if (!saving) onCancel() },
        title = { Text("Leave without saving?") },
        text = { Text("You have unsaved changes. Save them, discard them, or return to your work.") },
        confirmButton = { TextButton(enabled = !saving, onClick = onSave) { Text(if (saving) "Saving…" else "Save") } },
        dismissButton = {
            Row {
                TextButton(enabled = !saving, onClick = onCancel) { Text("Cancel") }
                TextButton(enabled = !saving, onClick = onDiscard) { Text("Discard", color = MaterialTheme.colorScheme.error) }
            }
        }
    )
}
