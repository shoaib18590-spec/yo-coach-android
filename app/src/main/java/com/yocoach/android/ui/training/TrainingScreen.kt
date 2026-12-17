package com.yocoach.android.ui.training

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.routine.RoutineActivityType
import com.yocoach.android.domain.routine.RoutineObservation
import com.yocoach.android.domain.routine.RoutinePatternFeedback
import com.yocoach.android.domain.routine.RoutinePatternRecognizer
import com.yocoach.android.domain.schedule.WorkContextRules
import com.yocoach.android.domain.training.WorkoutCoachingEngine
import com.yocoach.android.domain.training.RecoveryReadinessRules
import com.yocoach.android.domain.training.RecoveryReadiness
import com.yocoach.android.domain.training.SessionPerformanceEvidence
import com.yocoach.android.domain.training.ProgrammeLoadEvidence
import com.yocoach.android.domain.training.ProgrammeProgressionEligibility
import com.yocoach.android.domain.training.TrainingLocationRules
import com.yocoach.android.domain.training.WorkoutSetSequenceRules
import com.yocoach.android.data.local.ExerciseCatalogSeeder
import com.yocoach.android.data.local.ExerciseMediaCatalogSeeder
import com.yocoach.android.data.local.entity.WorkoutSessionExerciseEntity
import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity
import com.yocoach.android.data.repository.ProgrammeRepository
import com.yocoach.android.data.repository.WorkoutExerciseRepository
import com.yocoach.android.data.repository.WorkoutSessionRepository
import com.yocoach.android.data.repository.RecoveryCheckInRepository
import com.yocoach.android.data.repository.TrainingAdjustmentProposalRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun TrainingScreen() {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val programmeRepository = remember { ProgrammeRepository(database.programmeDao()) }
    val sessionRepository = remember { WorkoutSessionRepository(database.workoutSessionDao()) }
    val recoveryRepository = remember { RecoveryCheckInRepository(database.recoveryCheckInDao()) }
    val adjustmentProposalRepository = remember { TrainingAdjustmentProposalRepository(database.trainingAdjustmentProposalDao()) }
    val latestRecovery by recoveryRepository.observeLatest().collectAsState(initial = null)
    val exerciseRepository = remember {
        WorkoutExerciseRepository(database.exerciseCatalogDao(), database.trainingSessionDao())
    }
    val programmes by programmeRepository.observeAll().collectAsState(initial = emptyList())
    var today by remember { mutableStateOf(LocalDate.now().toString()) }
    // Keep date-scoped workout and recovery data current if the app remains open overnight.
    LaunchedEffect(Unit) {
        while (true) {
            today = LocalDate.now().toString()
            delay(60_000L)
        }
    }
    val sessions by sessionRepository.observeForDate(today).collectAsState(initial = emptyList())
    val allSessions by sessionRepository.observeAll().collectAsState(initial = emptyList())
    val inProgressSessions by sessionRepository.observeInProgress().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showFullHistory by rememberSaveable { mutableStateOf(false) }
    var routineFeedbackRevision by remember { mutableStateOf(0) }
    // Recalculate the rolling observation window when the local day changes.
    // Otherwise a long-running screen would keep an increasingly stale cutoff.
    val routineWindowStartEpochMillis = remember(today) {
        System.currentTimeMillis() - 30L * 24L * 60L * 60L * 1000L
    }
    val recentFoodLogs by database.foodLogDao()
        .observeSince(routineWindowStartEpochMillis).collectAsState(initial = emptyList())
    val recentHydrationEntries by database.hydrationEntryDao()
        .observeSince(routineWindowStartEpochMillis).collectAsState(initial = emptyList())
    val completedSessionsForPatterns = allSessions.filter { it.status == "COMPLETED" }
    val routineObservations = buildList {
        addAll(completedSessionsForPatterns.map {
            RoutineObservation(RoutineActivityType.WORKOUT, it.startedAtEpochMillis)
        })
        addAll(recentFoodLogs.map {
            RoutineObservation(RoutineActivityType.FOOD_LOG, it.loggedAtEpochMillis)
        })
        addAll(recentHydrationEntries.map {
            RoutineObservation(RoutineActivityType.HYDRATION, it.loggedAtEpochMillis)
        })
    }
    val routineCandidates = remember(routineObservations, today) {
        RoutinePatternRecognizer.recognize(routineObservations, LocalDate.parse(today))
    }
    val routineFeedback = remember(routineCandidates, routineFeedbackRevision) {
        routineCandidates.associate { pattern ->
            val saved = ProfilePreferences.read(context, "routine_feedback_${pattern.id}")
            pattern.id to when (saved) {
                "CONFIRMED" -> RoutinePatternFeedback.CONFIRMED
                "DISMISSED" -> RoutinePatternFeedback.DISMISSED
                else -> RoutinePatternFeedback.UNREVIEWED
            }
        }
    }
    val routinePatterns = remember(routineObservations, routineCandidates, routineFeedback, today) {
        RoutinePatternRecognizer.recognize(routineObservations, LocalDate.parse(today), feedbackByPatternId = routineFeedback)
    }
    // Read saved preferences on recomposition so profile edits are reflected immediately.
    val workContext = WorkContextRules.buildContext(
        situationValue = ProfilePreferences.read(context, "work_situation", ""),
        availability = ProfilePreferences.read(context, "availability", ""),
        shiftPattern = ProfilePreferences.read(context, "shift", ""),
        nextShift = ProfilePreferences.read(context, "next_shift", ""),
        startTime = ProfilePreferences.read(context, "shift_start", ""),
        endTime = ProfilePreferences.read(context, "shift_end", "")
    )
    val currentRecovery = latestRecovery?.takeIf { it.localDate == today }
    val recoveryReadiness = when (currentRecovery?.readiness) {
        "READY" -> RecoveryReadiness.READY
        "NOT_READY" -> RecoveryReadiness.NOT_READY
        else -> RecoveryReadiness.UNKNOWN
    }
    val currentPainReported = currentRecovery?.painReported == true
    val coachingBrief = WorkoutCoachingEngine.buildBrief(
        goalValue = ProfilePreferences.read(context, "goal", ""),
        workContext = workContext,
        recentSessions = emptyList(),
        recoveryReadiness = recoveryReadiness,
        currentPainReported = currentPainReported,
        currentEnergyLevel = currentRecovery?.energyLevel,
        currentSorenessLevel = currentRecovery?.sorenessLevel,
        currentSleepHours = currentRecovery?.sleepHours
    )

    var name by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("MUSCLE_BUILDING") }
    var location by remember {
        mutableStateOf(ProfilePreferences.read(context, "training_location", "GYM").uppercase().let { if (it in setOf("GYM", "HOME", "OTHER")) it else "GYM" })
    }
    var editingProgrammeId by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var programmeStartError by remember { mutableStateOf<String?>(null) }
    var exerciseSearch by remember { mutableStateOf("") }
    var exerciseMuscleFilter by remember { mutableStateOf("ALL") }
    var expandedExerciseDetailsId by remember { mutableStateOf<String?>(null) }
    var programmeExerciseSearch by remember { mutableStateOf("") }
    val selectedProgrammeExercises = remember { mutableStateListOf<ProgrammeExerciseEntity>() }
    val selectedProgrammeExerciseNames = remember { mutableStateMapOf<String, String>() }
    val selectedProgrammeExerciseLoads = remember { mutableStateMapOf<String, String>() }
    val selectedProgrammeExerciseEquipment = remember { mutableStateMapOf<String, String>() }
    val programmeExerciseOptions by database.exerciseCatalogDao().searchPublished(programmeExerciseSearch)
        .collectAsState(initial = emptyList())
    var selectedSessionId by remember { mutableStateOf<String?>(null) }
    val exercises by database.exerciseCatalogDao().searchPublished(exerciseSearch)
        .collectAsState(initial = emptyList())
    val activeSessions = inProgressSessions
    val selectedSession = activeSessions.firstOrNull { it.id == selectedSessionId }
        ?: activeSessions.firstOrNull()
    val activeTrainingLocation = programmes.firstOrNull { it.id == selectedSession?.programmeId }
        ?.trainingLocation ?: ProfilePreferences.read(context, "training_location", "GYM").uppercase()
    val visibleExercises = exercises.filter {
        (exerciseMuscleFilter == "ALL" || it.primaryMuscleGroup == exerciseMuscleFilter) &&
            TrainingLocationRules.allowsEquipment(activeTrainingLocation, it.equipment)
    }
    val visibleProgrammeExerciseOptions = programmeExerciseOptions.filter {
        TrainingLocationRules.allowsEquipment(location, it.equipment)
    }
    val homeEquipmentConflict = location == "HOME" && selectedProgrammeExercises.any {
        selectedProgrammeExerciseEquipment[it.exerciseId] != "BODYWEIGHT"
    }

    LaunchedEffect(database) {
        ExerciseCatalogSeeder.seedCatalog(database.exerciseCatalogDao())
        ExerciseMediaCatalogSeeder.seed(database.exerciseCatalogDao(), database.exerciseMediaAssetDao())
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Training", style = MaterialTheme.typography.headlineMedium)
        RecoveryCheckInCard(repository = recoveryRepository, latest = currentRecovery, localDate = today)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Your schedule context", style = MaterialTheme.typography.titleMedium)
                Text(coachingBrief.scheduleContext.scheduleSummary, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Training goal", style = MaterialTheme.typography.labelLarge)
                Text(coachingBrief.goalGuidance, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("How this shapes coaching", style = MaterialTheme.typography.labelLarge)
                Text(coachingBrief.scheduleContext.coachingInstructions, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Progression is reviewed separately for each exercise using logged performance and today's recovery check-in. Any programme change needs your approval.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (coachingBrief.scheduleContext.askAboutAvailability) {
                    Text("Some schedule details are missing. Yo! Coach should ask only if they affect the timing of a recommendation.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        LoadAdjustmentApprovalCard(repository = adjustmentProposalRepository)
                Text("Today's workout sessions", style = MaterialTheme.typography.titleLarge)
        if (sessions.isEmpty() && activeSessions.isEmpty()) {
            Text("No sessions started today.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            (sessions + activeSessions.filterNot { active -> sessions.any { it.id == active.id } })
                .distinctBy { it.id }
                .sortedByDescending { it.startedAtEpochMillis }
                .forEach { session ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(session.sessionName, style = MaterialTheme.typography.titleMedium)
                        Text("${session.programmeName ?: "Standalone session"} · ${session.status.replace('_', ' ')}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (session.status == "IN_PROGRESS") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    scope.launch {
                                        sessionRepository.resume(session.id)
                                        selectedSessionId = session.id
                                    }
                                }) { Text(if (selectedSession?.id == session.id) "Selected" else "Resume") }
                                TextButton(onClick = {
                                    scope.launch { sessionRepository.finish(session.id, System.currentTimeMillis()) }
                                }) { Text("Finish") }
                            }
                        }
                    }
                }
            }
        }

        if (routinePatterns.isNotEmpty()) {
            Text("Your emerging routine", style = MaterialTheme.typography.titleLarge)
            routinePatterns.forEach { pattern ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(pattern.summary(), style = MaterialTheme.typography.titleMedium)
                        Text("Seen ${pattern.occurrenceCount} times across ${pattern.distinctWeeks} separate weeks in the last four weeks. This is a pattern, not a rule.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        when (pattern.feedback) {
                            RoutinePatternFeedback.CONFIRMED -> Text("You confirmed this routine.", color = MaterialTheme.colorScheme.primary)
                            RoutinePatternFeedback.DISMISSED -> Text("You marked this as not a routine.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            RoutinePatternFeedback.UNREVIEWED -> Text("Emerging pattern. Yo! Coach will not treat it as a fixed commitment.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                ProfilePreferences.save(context, mapOf("routine_feedback_${pattern.id}" to "CONFIRMED"), emptyMap())
                                routineFeedbackRevision++
                            }) { Text("That's right") }
                            TextButton(onClick = {
                                ProfilePreferences.save(context, mapOf("routine_feedback_${pattern.id}" to "DISMISSED"), emptyMap())
                                routineFeedbackRevision++
                            }) { Text("Not a routine") }
                            if (pattern.feedback != RoutinePatternFeedback.UNREVIEWED) {
                                TextButton(onClick = {
                                    ProfilePreferences.save(context, mapOf("routine_feedback_${pattern.id}" to ""), emptyMap())
                                    routineFeedbackRevision++
                                }) { Text("Undo") }
                            }
                        }
                    }
                }
            }
        }

        val completedHistory = allSessions
            .filter { it.status == "COMPLETED" }
            .sortedByDescending { it.startedAtEpochMillis }
        val visibleHistory = if (showFullHistory) completedHistory else completedHistory.take(10)
        Text("Workout history", style = MaterialTheme.typography.titleLarge)
        if (completedHistory.isEmpty()) {
            Text("Completed workouts will appear here, with their exercises and recorded sets.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            visibleHistory.forEach { completedSession ->
                WorkoutHistoryCard(session = completedSession, repository = exerciseRepository)
            }
            if (completedHistory.size > 10) {
                TextButton(onClick = { showFullHistory = !showFullHistory }) {
                    Text(if (showFullHistory) "Show recent workouts" else "Show all ${completedHistory.size} workouts")
                }
            }
        }

        if (selectedSession != null) {
            Text("Build your workout", style = MaterialTheme.typography.titleLarge)
            Text("Adding exercises to: ${selectedSession.sessionName}",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            WorkoutDurationCard(startedAtEpochMillis = selectedSession.startedAtEpochMillis)
            WorkoutSessionExerciseList(
                sessionId = selectedSession.id,
                repository = exerciseRepository,
                goalValue = ProfilePreferences.read(context, "goal", ""),
                workContext = workContext,
                recoveryReadiness = recoveryReadiness,
                currentPainReported = currentPainReported,
                currentEnergyLevel = currentRecovery?.energyLevel,
                currentSorenessLevel = currentRecovery?.sorenessLevel,
                currentSleepHours = currentRecovery?.sleepHours,
                proposalRepository = adjustmentProposalRepository
            )
            Text("Exercise library", style = MaterialTheme.typography.titleMedium)
            if (activeTrainingLocation == "HOME") {
                Text("Home workout library: only bodyweight movements are shown. No equipment is assumed.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedTextField(
                value = exerciseSearch,
                onValueChange = { exerciseSearch = it },
                label = { Text("Search exercises") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            listOf("ALL", "CHEST", "BACK", "SHOULDERS", "ARMS", "LEGS", "GLUTES", "CORE", "CARDIO")
                .chunked(3)
                .forEach { muscleRow ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        muscleRow.forEach { muscle ->
                            FilterChip(
                                selected = exerciseMuscleFilter == muscle,
                                onClick = { exerciseMuscleFilter = muscle },
                                label = { Text(muscle.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            if (visibleExercises.isEmpty()) {
                Text("No matching exercises. Try another search.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                visibleExercises.forEach { exercise ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                            Text("${exercise.primaryMuscleGroup} · ${exercise.equipment.lowercase().replace('_', ' ')}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(exercise.description, style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = {
                                expandedExerciseDetailsId =
                                    if (expandedExerciseDetailsId == exercise.id) null else exercise.id
                            }) {
                                Text(if (expandedExerciseDetailsId == exercise.id) "Hide details" else "Exercise details")
                            }
                            if (expandedExerciseDetailsId == exercise.id) {
                                ExerciseMediaPreview(
                                    exerciseName = exercise.name,
                                    assetId = exercise.demonstrationMediaAssetId
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Movement: ${exercise.movementPattern.lowercase().replace('_', ' ')}",
                                        style = MaterialTheme.typography.bodySmall)
                                    exercise.instructions
                                        .lineSequence()
                                        .map { it.trim() }
                                        .filter { it.isNotBlank() }
                                        .toList()
                                        .takeIf { it.isNotEmpty() }
                                        ?.let { steps ->
                                            Text("How to perform", style = MaterialTheme.typography.labelLarge)
                                            steps.forEachIndexed { index, step ->
                                                Text("${index + 1}. $step", style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    Text("Difficulty: ${exercise.difficulty.lowercase().replaceFirstChar { it.uppercase() }}",
                                        style = MaterialTheme.typography.bodySmall)
                                    exercise.safetyNotes?.let {
                                        Text("Safety: $it", style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("Target muscle: ${exercise.primaryMuscleGroup.lowercase().replaceFirstChar { it.uppercase() }}",
                                        style = MaterialTheme.typography.bodySmall)
                                    exercise.secondaryMuscleGroupsJson
                                        .removePrefix("[")
                                        .removeSuffix("]")
                                        .replace("\"", "")
                                        .takeIf { it.isNotBlank() }
                                        ?.let { secondary ->
                                            Text("Also works: ${secondary.replace(",", ", ")}",
                                                style = MaterialTheme.typography.bodySmall)
                                        }
                                    Text(
                                        if (exercise.demonstrationMediaAssetId != null || exercise.maleMediaAssetId != null || exercise.femaleMediaAssetId != null)
                                            "Demonstration media is linked to a reviewed catalogue asset."
                                        else "No licensed demonstration image is packaged for this exercise yet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Button(onClick = {
                                scope.launch {
                                    runCatching {
                                        exerciseRepository.addExercise(
                                            sessionId = selectedSession.id,
                                            exerciseId = exercise.id,
                                            targetSets = 3,
                                            minReps = 8,
                                            maxReps = 12,
                                            restSeconds = 90
                                        )
                                    }.onFailure { error = it.message ?: "Couldn't add this exercise." }
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Add to workout · 3 × 8–12") }
                        }
                    }
                }
            }
            Text("Exercise demonstrations will be added using properly licensed male or female media. No unverified images are bundled.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text("Start a workout to choose exercises and record your sets.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Text("Your programmes", style = MaterialTheme.typography.titleLarge)
        Text("You can keep more than one programme active. Home and gym plans stay separate.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (programmes.isEmpty()) {
            Text("No programmes yet. Create your first plan below.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            programmes.forEach { programme ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(programme.name, style = MaterialTheme.typography.titleMedium)
                        Text("${programme.goal.replace('_', ' ')} · ${programme.trainingLocation}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(onClick = {
                                scope.launch {
                                    val prescriptions = programmeRepository.getExercises(programme.id)
                                    selectedProgrammeExercises.clear()
                                    selectedProgrammeExerciseNames.clear()
                                    selectedProgrammeExerciseLoads.clear()
                                    selectedProgrammeExerciseEquipment.clear()
                                    prescriptions.forEach { prescription ->
                                        selectedProgrammeExercises.add(prescription)
                                        selectedProgrammeExerciseLoads[prescription.exerciseId] =
                                            prescription.targetWeightKilograms?.toString() ?: ""
                                        database.exerciseCatalogDao().getPublishedById(prescription.exerciseId)
                                            ?.let {
                                                selectedProgrammeExerciseNames[prescription.exerciseId] = it.name
                                                selectedProgrammeExerciseEquipment[prescription.exerciseId] = it.equipment
                                            }
                                    }
                                    name = programme.name
                                    goal = programme.goal
                                    location = programme.trainingLocation
                                    editingProgrammeId = programme.id
                                    error = null
                                }
                            }) { Text(if (editingProgrammeId == programme.id) "Editing" else "Edit") }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (programme.isActive) "Active" else "Inactive")
                                Switch(checked = programme.isActive, onCheckedChange = { active ->
                                    scope.launch {
                                        programmeRepository.setActive(programme.id, active, System.currentTimeMillis())
                                    }
                                })
                            }
                            TextButton(onClick = { scope.launch { programmeRepository.delete(programme.id) } }) {
                                Text("Delete")
                            }
                        }
                        programmeStartError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        if (programme.isActive) {
                            Button(onClick = {
                                programmeStartError = null
                                scope.launch {
                                    val prescriptions = programmeRepository.getExercises(programme.id)
                                    val hasEquipmentConflict = programme.trainingLocation == "HOME" &&
                                        prescriptions.any { prescription ->
                                            val equipment = database.exerciseCatalogDao()
                                                .getPublishedById(prescription.exerciseId)?.equipment.orEmpty()
                                            !TrainingLocationRules.allowsEquipment(programme.trainingLocation, equipment)
                                        }
                                    if (hasEquipmentConflict) {
                                        programmeStartError = "This home programme contains equipment-based exercises. Edit it and use bodyweight movements only."
                                    } else {
                                        val sessionId = sessionRepository.start(
                                            programmeId = programme.id,
                                            programmeName = programme.name,
                                            sessionName = programme.name,
                                            startedAtEpochMillis = System.currentTimeMillis(),
                                            localDate = today
                                        )
                                        prescriptions.forEach { prescription ->
                                            exerciseRepository.addProgrammePrescription(sessionId, prescription)
                                        }
                                        selectedSessionId = sessionId
                                    }
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Start workout") }
                        }
                    }
                }
            }
        }

        Button(onClick = {
            scope.launch {
                selectedSessionId = sessionRepository.start(
                    programmeId = null,
                    programmeName = null,
                    sessionName = "Standalone workout",
                    startedAtEpochMillis = System.currentTimeMillis(),
                    localDate = today
                )
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Start standalone workout") }

        Text(if (editingProgrammeId == null) "Create a programme" else "Edit programme", style = MaterialTheme.typography.titleLarge)
        Text("Add exercises to your programme", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = programmeExerciseSearch,
            onValueChange = { programmeExerciseSearch = it },
            label = { Text("Search the exercise library") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        if (location == "HOME") {
            Text("Home programmes use bodyweight exercises only. No equipment is assumed.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        visibleProgrammeExerciseOptions.take(6).forEach { exercise ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(exercise.name, style = MaterialTheme.typography.bodyMedium)
                    Text(exercise.primaryMuscleGroup, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(
                    enabled = selectedProgrammeExercises.none { it.exerciseId == exercise.id },
                    onClick = {
                    selectedProgrammeExercises.add(
                        ProgrammeExerciseEntity(
                            id = "",
                            programmeId = "",
                            exerciseId = exercise.id,
                            sortOrder = selectedProgrammeExercises.size,
                            dayLabel = "Day 1",
                            targetSets = 3,
                            minReps = 8,
                            maxReps = 12,
                            restSeconds = 90
                        )
                    )
                    selectedProgrammeExerciseNames[exercise.id] = exercise.name
                    selectedProgrammeExerciseLoads[exercise.id] = ""
                    selectedProgrammeExerciseEquipment[exercise.id] = exercise.equipment
                }) { Text("Add") }
            }
        }
        if (selectedProgrammeExercises.isNotEmpty()) {
            Text("Selected (${selectedProgrammeExercises.size})", style = MaterialTheme.typography.titleSmall)
            selectedProgrammeExercises.forEachIndexed { index, prescription ->
                val selectedName = selectedProgrammeExerciseNames[prescription.exerciseId] ?: "Selected exercise"
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${selectedName} · ${prescription.targetSets} × ${prescription.minReps}–${prescription.maxReps}")
                        OutlinedTextField(
                            value = selectedProgrammeExerciseLoads[prescription.exerciseId] ?: prescription.targetWeightKilograms?.toString() ?: "",
                            onValueChange = { raw ->
                                val cleaned = raw.filter { ch -> ch.isDigit() || ch == '.' }.take(8)
                                selectedProgrammeExerciseLoads[prescription.exerciseId] = cleaned
                                val load = cleaned.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
                                selectedProgrammeExercises[index] = prescription.copy(
                                    targetWeightKilograms = if (cleaned.isBlank()) null else load
                                )
                            },
                            label = { Text("Starting load kg (optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }
                    TextButton(onClick = {
                        selectedProgrammeExerciseNames.remove(prescription.exerciseId)
                        selectedProgrammeExerciseLoads.remove(prescription.exerciseId)
                        selectedProgrammeExerciseEquipment.remove(prescription.exerciseId)
                        selectedProgrammeExercises.removeAt(index)
                    }) { Text("Remove") }
                }
            }
        }
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(80); error = null },
            label = { Text("Programme name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        if (homeEquipmentConflict) {
            Text("Home programmes must use bodyweight exercises. Remove equipment-based selections before saving.", color = MaterialTheme.colorScheme.error)
        }
        Text("Training location", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("GYM", "HOME", "OTHER").forEach { option ->
                FilterChip(
                    selected = location == option,
                    onClick = { location = option },
                    label = { Text(option.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        OutlinedTextField(
            value = goal,
            onValueChange = { goal = it.uppercase().replace(' ', '_'); error = null },
            label = { Text("Main goal") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = {
            if (name.isBlank()) {
                error = "Give your programme a name."
            } else if (goal.isBlank()) {
                error = "Add a training goal."
            } else if (homeEquipmentConflict) {
                error = "Remove equipment-based exercises before saving a home programme."
            } else {
                scope.launch {
                    runCatching {
                        val editingId = editingProgrammeId
                        if (editingId == null) {
                            programmeRepository.create(
                                name = name,
                                description = null,
                                origin = "USER_CREATED",
                                trainingLocation = location,
                                goal = goal,
                                prescriptions = selectedProgrammeExercises.toList(),
                                nowEpochMillis = System.currentTimeMillis()
                            )
                        } else {
                            programmeRepository.update(
                                programmeId = editingId,
                                name = name,
                                description = null,
                                trainingLocation = location,
                                goal = goal,
                                prescriptions = selectedProgrammeExercises.toList(),
                                nowEpochMillis = System.currentTimeMillis()
                            )
                        }
                    }.onSuccess {
                        name = ""
                        editingProgrammeId = null
                        selectedProgrammeExercises.clear()
                        selectedProgrammeExerciseNames.clear()
                        selectedProgrammeExerciseLoads.clear()
                        programmeExerciseSearch = ""
                        error = null
                    }.onFailure {
                        error = it.message ?: "Couldn't create this programme."
                    }
                }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text(if (editingProgrammeId == null) "Create programme" else "Save programme changes") }

        if (editingProgrammeId != null) {
            TextButton(onClick = {
                editingProgrammeId = null
                name = ""
                selectedProgrammeExercises.clear()
                selectedProgrammeExerciseNames.clear()
                selectedProgrammeExerciseLoads.clear()
                error = null
            }) { Text("Cancel editing") }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun WorkoutDurationCard(startedAtEpochMillis: Long) {
    var nowEpochMillis by remember(startedAtEpochMillis) { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startedAtEpochMillis) {
        while (true) {
            nowEpochMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }
    val elapsed = com.yocoach.android.domain.training.WorkoutDurationRules.elapsedSeconds(
        startedAtEpochMillis, nowEpochMillis
    )
    val hours = elapsed / 3_600L
    val minutes = (elapsed % 3_600L) / 60L
    val seconds = elapsed % 60L
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Workout duration", style = MaterialTheme.typography.labelLarge)
            Text(
                if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
                else "%02d:%02d".format(minutes, seconds),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Calculated from the saved start time, so it remains accurate when the app is backgrounded or the phone is locked.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WorkoutHistoryCard(
    session: com.yocoach.android.data.local.entity.WorkoutSessionEntity,
    repository: WorkoutExerciseRepository
) {
    val exercises by repository.observeExercises(session.id).collectAsState(initial = emptyList())
    val durationMinutes = session.completedAtEpochMillis
        ?.let { ((it - session.startedAtEpochMillis).coerceAtLeast(0L) / 60_000L) }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(session.sessionName, style = MaterialTheme.typography.titleMedium)
            Text(
                listOfNotNull(
                    session.localDate,
                    session.programmeName ?: "Standalone workout",
                    durationMinutes?.let { "$it min" }
                ).joinToString(" · "),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            if (exercises.isEmpty()) {
                Text("No exercise details were recorded for this session.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            } else {
                exercises.forEach { exercise ->
                    WorkoutHistoryExercise(exercise = exercise, repository = repository)
                }
            }
        }
    }
}

@Composable
private fun WorkoutHistoryExercise(
    exercise: WorkoutSessionExerciseEntity,
    repository: WorkoutExerciseRepository
) {
    val context = LocalContext.current
    val sets by repository.observeSets(exercise.id).collectAsState(initial = emptyList())
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(exercise.exerciseNameSnapshot, style = MaterialTheme.typography.titleSmall)
        if (sets.isEmpty()) {
            Text("No sets recorded", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            sets.forEach { set ->
                val result = if (set.isCompleted) {
                    "${set.completedReps ?: 0} reps" +
                        (set.weightKilograms?.let {
                            " × ${"%.1f".format(ProfilePreferences.displayWeight(context, it))} ${ProfilePreferences.weightLabel(context)}"
                        } ?: "")
                } else {
                    "Not completed"
                }
                Text("Set ${set.setNumber}: $result", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun WorkoutSessionExerciseList(
    sessionId: String,
    repository: WorkoutExerciseRepository,
    goalValue: String,
    workContext: WorkContextRules.Context,
    recoveryReadiness: RecoveryReadiness,
    currentPainReported: Boolean,
    currentEnergyLevel: Int?,
    currentSorenessLevel: Int?,
    currentSleepHours: Double?,
    proposalRepository: TrainingAdjustmentProposalRepository
) {
    val items by repository.observeExercises(sessionId).collectAsState(initial = emptyList())
    if (items.isEmpty()) {
        Text("No exercises added to this workout yet.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        items.forEach { item ->
            WorkoutExerciseCard(
                item = item, repository = repository, goalValue = goalValue,
                workContext = workContext, recoveryReadiness = recoveryReadiness,
                currentPainReported = currentPainReported,
                currentEnergyLevel = currentEnergyLevel,
                currentSorenessLevel = currentSorenessLevel,
                currentSleepHours = currentSleepHours,
                proposalRepository = proposalRepository
            )
        }
    }
}

@Composable
private fun WorkoutExerciseCard(
    item: WorkoutSessionExerciseEntity,
    repository: WorkoutExerciseRepository,
    goalValue: String,
    workContext: WorkContextRules.Context,
    recoveryReadiness: RecoveryReadiness,
    currentPainReported: Boolean,
    currentEnergyLevel: Int?,
    currentSorenessLevel: Int?,
    currentSleepHours: Double?,
    proposalRepository: TrainingAdjustmentProposalRepository
) {
    val context = LocalContext.current
    val sets by repository.observeSets(item.id).collectAsState(initial = emptyList())
    val exerciseDetails by repository.observeExerciseDetails(item.exerciseId).collectAsState(initial = null)
    val programmeRows by repository.observeRecentProgrammePerformance(item.programmeExerciseId ?: "").collectAsState(initial = emptyList())
    val evidence = programmeRows.map { row ->
        SessionPerformanceEvidence(row.plannedSets, row.completedSets, row.repTargetsMet, currentPainReported)
    }
    var proposedLoad by remember(item.id) { mutableStateOf("") }
    var proposalError by remember(item.id) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val progressionEvidence = programmeRows.map { row ->
        ProgrammeLoadEvidence(
            plannedSets = row.plannedSets,
            completedSets = row.completedSets,
            repTargetsMet = row.repTargetsMet,
            loggedLoadSetCount = row.loggedLoadSetCount,
            minLoggedLoadKilograms = row.minLoggedLoadKilograms,
            maxLoggedLoadKilograms = row.maxLoggedLoadKilograms
        )
    }
    val twoSuccessfulSessions = ProgrammeProgressionEligibility.canPrepareProposal(
        currentWeightKilograms = item.targetWeightKilograms,
        recentSessions = progressionEvidence,
        recoveryReadiness = recoveryReadiness,
        currentPainReported = currentPainReported,
        recoveryConcernReported = RecoveryReadinessRules.hasProgressionConcern(currentEnergyLevel, currentSorenessLevel, currentSleepHours)
    )
    val exerciseBrief = WorkoutCoachingEngine.buildBrief(
        goalValue = goalValue,
        workContext = workContext,
        recentSessions = evidence,
        recoveryReadiness = recoveryReadiness,
        currentPainReported = currentPainReported,
        currentEnergyLevel = currentEnergyLevel,
        currentSorenessLevel = currentSorenessLevel,
        currentSleepHours = currentSleepHours
    )
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(item.exerciseNameSnapshot, style = MaterialTheme.typography.titleMedium)
            exerciseDetails?.let { details ->
                Text(
                    "${details.primaryMuscleGroup.lowercase().replace('_', ' ')} · ${details.equipment.lowercase().replace('_', ' ')} · ${details.difficulty.lowercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(details.description, style = MaterialTheme.typography.bodySmall)
                details.safetyNotes?.takeIf { it.isNotBlank() }?.let { note ->
                    Text("Safety: $note", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(exerciseBrief.recommendationGuidance, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${item.targetSets} sets · ${item.targetMinReps}–${item.targetMaxReps} reps · ${item.restSeconds}s rest",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            item.targetWeightKilograms?.let { load ->
                Text(
                    "Programme working load: ${"%.1f".format(ProfilePreferences.displayWeight(context, load))} ${ProfilePreferences.weightLabel(context)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (item.programmeExerciseId != null) {
                Text(
                    when {
                        currentPainReported -> "Progression paused because pain has been reported today."
                        RecoveryReadinessRules.hasProgressionConcern(currentEnergyLevel, currentSorenessLevel, currentSleepHours) -> "Progression held because today's check-in reports low energy, high soreness or very short sleep."
                        recoveryReadiness != RecoveryReadiness.READY -> "Complete a ready check-in before considering progression."
                        item.targetWeightKilograms == null -> "Add a starting working load to this programme exercise before progression can be reviewed."
                        twoSuccessfulSessions -> "Two successful sessions at this programme load. A load change can be prepared for your approval."
                        else -> "Progression review needs two completed sessions meeting every prescribed set and minimum rep target at the current load."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.targetWeightKilograms != null && twoSuccessfulSessions &&
                    recoveryReadiness == RecoveryReadiness.READY && !currentPainReported &&
                    !RecoveryReadinessRules.hasProgressionConcern(currentEnergyLevel, currentSorenessLevel, currentSleepHours)
                ) {
                    OutlinedTextField(
                        value = proposedLoad,
                        onValueChange = { proposedLoad = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8); proposalError = null },
                        label = { Text("Proposed new load (${ProfilePreferences.weightLabel(context)})") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    proposalError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Button(onClick = {
                        val displayedValue = proposedLoad.toDoubleOrNull()
                        val value = displayedValue?.takeIf { it.isFinite() }?.let {
                            ProfilePreferences.storeWeight(context, it)
                        }
                        val currentDisplayedLoad = ProfilePreferences.displayWeight(context, item.targetWeightKilograms)
                        if (value == null || !value.isFinite() || value <= item.targetWeightKilograms) {
                            proposalError = "Enter a valid load greater than ${"%.1f".format(currentDisplayedLoad)} ${ProfilePreferences.weightLabel(context)}."
                        } else {
                            scope.launch {
                                runCatching {
                                    proposalRepository.proposeLoadIncrease(
                                        programmeExerciseId = item.programmeExerciseId,
                                        exerciseName = item.exerciseNameSnapshot,
                                        currentWeightKilograms = item.targetWeightKilograms,
                                        proposedWeightKilograms = value,
                                        reason = "All prescribed sets and minimum reps were completed in the last two sessions at the current programme load.",
                                        recentSessions = evidence,
                                        recoveryReadiness = recoveryReadiness,
                                        currentPainReported = currentPainReported,
                                        nowEpochMillis = System.currentTimeMillis(),
                                        recoveryConcernReported = RecoveryReadinessRules.hasProgressionConcern(currentEnergyLevel, currentSorenessLevel, currentSleepHours)
                                    )
                                }.onSuccess {
                                    proposedLoad = ""
                                    proposalError = null
                                }.onFailure {
                                    proposalError = it.message ?: "Couldn't prepare this proposal."
                                }
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Send for approval") }
                }
            }
            val orderedSets = WorkoutSetSequenceRules.ordered(sets)
            val completedSets = orderedSets.filter { it.isCompleted }
            val nextSet = WorkoutSetSequenceRules.nextIncomplete(sets)
            val latestCompletedSet = orderedSets
                .filter { it.isCompleted && it.completedAtEpochMillis != null }
                .maxByOrNull { it.completedAtEpochMillis ?: 0L }
            var dismissedRestCompletion by remember(item.id) { mutableStateOf<Long?>(null) }

            if (completedSets.isNotEmpty()) {
                Text("Completed sets", style = MaterialTheme.typography.labelLarge)
                completedSets.forEach { completed ->
                    val load = completed.weightKilograms?.let { "${"%.1f".format(it)} kg" } ?: "Bodyweight"
                    Text("Set ${completed.setNumber}: $load × ${completed.completedReps ?: completed.targetReps} reps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (nextSet != null) {
                Text(
                    "Next set: ${nextSet.setNumber} of ${orderedSets.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                WorkoutSetEditor(
                    set = nextSet,
                    repository = repository,
                    targetWeightKilograms = item.targetWeightKilograms
                )
            } else {
                Text("All sets completed for this exercise.", color = MaterialTheme.colorScheme.primary)
            }

            if (nextSet != null && latestCompletedSet?.completedAtEpochMillis != null &&
                latestCompletedSet.completedAtEpochMillis != dismissedRestCompletion
            ) {
                RestTimerDialog(
                    completedAtEpochMillis = latestCompletedSet.completedAtEpochMillis,
                    restSeconds = item.restSeconds,
                    onDismiss = { dismissedRestCompletion = latestCompletedSet.completedAtEpochMillis }
                )
            }
        }
    }
}

@Composable
private fun RestTimerDialog(
    completedAtEpochMillis: Long,
    restSeconds: Int,
    onDismiss: () -> Unit
) {
    var nowEpochMillis by remember(completedAtEpochMillis) {
        mutableStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(completedAtEpochMillis) {
        while (true) {
            nowEpochMillis = System.currentTimeMillis()
            val remaining = com.yocoach.android.domain.training.RestTimerRules.remainingSeconds(
                completedAtEpochMillis, restSeconds, nowEpochMillis
            )
            if (remaining <= 0) break
            delay(1_000L)
        }
    }

    val remainingSeconds = com.yocoach.android.domain.training.RestTimerRules.remainingSeconds(
        completedAtEpochMillis, restSeconds, nowEpochMillis
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rest timer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (remainingSeconds > 0) {
                    val minutes = remainingSeconds / 60
                    val seconds = remainingSeconds % 60
                    Text(
                        "%d:%02d remaining".format(minutes, seconds),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Your next set will be ready when the timer finishes. The timer uses the saved set completion time, so it stays accurate if you lock your phone or leave the app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text("Rest complete. You're ready for your next set.")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (remainingSeconds > 0) "Skip rest" else "Continue")
            }
        }
    )
}

@Composable
private fun WorkoutSetEditor(
    set: com.yocoach.android.data.local.entity.WorkoutSetEntity,
    repository: WorkoutExerciseRepository,
    targetWeightKilograms: Double?
) {
    val context = LocalContext.current
    val imperialUnits = ProfilePreferences.usesImperial(context)
    var reps by remember(set.id) {
        mutableStateOf((set.completedReps ?: set.targetReps).toString())
    }
    var weight by remember(set.id, imperialUnits) {
        mutableStateOf(
            (set.weightKilograms ?: targetWeightKilograms)?.let {
                "%.2f".format(ProfilePreferences.displayWeight(context, it))
            } ?: ""
        )
    }
    var error by remember(set.id) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Set ${set.setNumber}${if (set.isCompleted) " · Completed" else ""}",
            style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = reps,
                onValueChange = { reps = it.filter(Char::isDigit).take(3); error = null },
                label = { Text("Reps") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it.filter { ch -> ch.isDigit() || ch == '.' }.take(7); error = null },
                label = { Text("Weight (${ProfilePreferences.weightLabel(context)})") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = {
            val repsValue = reps.toIntOrNull()
            val displayedWeight = if (weight.isBlank()) null else weight.toDoubleOrNull()
            val weightValue = displayedWeight?.takeIf { it.isFinite() }?.let {
                ProfilePreferences.storeWeight(context, it)
            }
            if (repsValue == null) {
                error = "Enter the reps completed."
            } else if (weight.isNotBlank() && (displayedWeight == null || weightValue == null)) {
                error = "Check the weight value."
            } else {
                scope.launch {
                    runCatching {
                        repository.recordSet(
                            setId = set.id,
                            completedReps = repsValue,
                            weightKilograms = weightValue,
                            perceivedEffort = set.perceivedEffort,
                            completedAtEpochMillis = System.currentTimeMillis()
                        )
                    }.onSuccess {
                        error = null
                    }.onFailure {
                        error = it.message ?: "Couldn't save this set."
                    }
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text(if (set.isCompleted) "Update set" else "Complete set")
        }
    }
}
