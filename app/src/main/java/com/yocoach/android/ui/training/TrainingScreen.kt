package com.yocoach.android.ui.training

import com.yocoach.android.AppRoutes

import android.content.Intent

import androidx.activity.compose.BackHandler
import com.yocoach.android.ui.features.UnsavedWorkExitDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.routine.RoutineActivityType
import com.yocoach.android.domain.routine.RoutineObservation
import com.yocoach.android.domain.routine.RoutinePatternFeedback
import com.yocoach.android.domain.routine.RoutinePatternRecognizer
import com.yocoach.android.domain.schedule.WorkContextRules
import com.yocoach.android.domain.training.WorkoutCoachingEngine
import com.yocoach.android.domain.training.TrainingLocationRules
import com.yocoach.android.domain.training.ProgrammeGoalRules
import com.yocoach.android.domain.training.WorkoutAchievement
import com.yocoach.android.domain.training.WorkoutAchievementRules
import com.yocoach.android.domain.training.ProgrammeDayRules
import com.yocoach.android.domain.training.ProgrammeAutoGenerator
import com.yocoach.android.domain.training.RecoveryReadinessRules
import com.yocoach.android.domain.training.RecoveryCheckInPromptRules
import com.yocoach.android.domain.training.YouthExerciseSafetyPolicy
import com.yocoach.android.domain.training.RecoveryReadiness
import com.yocoach.android.domain.training.SessionPerformanceEvidence
import com.yocoach.android.domain.training.ProgrammeLoadEvidence
import com.yocoach.android.domain.training.ProgrammeProgressionEligibility
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.data.local.ExerciseCatalogSeeder
import com.yocoach.android.data.local.ExerciseMediaCatalogSeeder
import com.yocoach.android.data.local.entity.FoodLogEntity
import com.yocoach.android.data.local.entity.HydrationEntryEntity
import com.yocoach.android.data.local.entity.RecoveryCheckInEntity
import com.yocoach.android.data.local.entity.WorkoutSessionExerciseEntity
import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import com.yocoach.android.data.local.entity.WorkoutSetEntity
import com.yocoach.android.data.local.entity.ProgrammeEntity
import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity
import com.yocoach.android.data.repository.ProgrammeRepository
import com.yocoach.android.data.repository.WorkoutExerciseRepository
import com.yocoach.android.data.repository.WorkoutSessionRepository
import com.yocoach.android.data.repository.RecoveryCheckInRepository
import com.yocoach.android.data.repository.TrainingAdjustmentProposalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun TrainingScreen(onOpenFeature: (String) -> Unit = {}, initialProgrammeId: String? = null, initialProgrammeDay: String? = null, initialExerciseId: String? = null, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val programmeRepository = remember { ProgrammeRepository(database.programmeDao(), database.exerciseCatalogDao()) }
    val sessionRepository = remember { WorkoutSessionRepository(database.workoutSessionDao()) }
    val recoveryRepository = remember { RecoveryCheckInRepository(database.recoveryCheckInDao()) }
    val adjustmentProposalRepository = remember { TrainingAdjustmentProposalRepository(database.trainingAdjustmentProposalDao()) }
    val latestRecoveryFlow: Flow<RecoveryCheckInEntity?> = if (under18) flowOf(null) else recoveryRepository.observeLatest()
    val latestRecovery by latestRecoveryFlow.collectAsStateWithLifecycle(initialValue = null)
    val exerciseRepository = remember {
        WorkoutExerciseRepository(database.exerciseCatalogDao(), database.trainingSessionDao())
    }
    val programmes by programmeRepository.observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val selectableProgrammes = programmes.filter { it.completedAtEpochMillis == null }
    var today by remember { mutableStateOf(LocalDate.now().toString()) }
    // Refresh date-scoped data only while the app is visible; resume immediately after backgrounding.
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                today = LocalDate.now().toString()
                delay(60_000L)
            }
        }
    }
    val sessions by sessionRepository.observeForDate(today).collectAsStateWithLifecycle(initialValue = emptyList())
    val allSessions by sessionRepository.observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val inProgressSessions by sessionRepository.observeInProgress().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var routineFeedbackRevision by remember { mutableStateOf(0) }
    // Recalculate the rolling observation window when the local day changes.
    // Otherwise a long-running screen would keep an increasingly stale cutoff.
    val routineWindowStartEpochMillis = remember(today) {
        System.currentTimeMillis() - 30L * 24L * 60L * 60L * 1000L
    }
    val recentFoodLogsFlow: Flow<List<FoodLogEntity>> = if (under18) flowOf(emptyList()) else
        database.foodLogDao().observeSince(routineWindowStartEpochMillis)
    val recentHydrationFlow: Flow<List<HydrationEntryEntity>> = if (under18) flowOf(emptyList()) else
        database.hydrationEntryDao().observeSince(routineWindowStartEpochMillis)
    val recentFoodLogs by recentFoodLogsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val recentHydrationEntries by recentHydrationFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val completedSessionsForPatterns = allSessions.filter { it.status == "COMPLETED" }
    val routineObservations = if (under18) emptyList() else buildList {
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
    val currentRecovery = latestRecovery?.takeIf { it.localDate == today && !under18 }
    val recoveryReadiness = when (currentRecovery?.readiness) {
        "READY" -> RecoveryReadiness.READY
        "NOT_READY" -> RecoveryReadiness.NOT_READY
        else -> RecoveryReadiness.UNKNOWN
    }
    val currentPainReported = currentRecovery?.painReported == true
    val coachingBrief = WorkoutCoachingEngine.buildBrief(
        goalValue = ProfilePreferences.read(context, "goal", ""),
        bodyGoalValue = ProfilePreferences.read(context, "body_goal", ""),
        workContext = workContext,
        recentSessions = emptyList(),
        recoveryReadiness = recoveryReadiness,
        currentPainReported = currentPainReported,
        currentEnergyLevel = currentRecovery?.energyLevel,
        currentSorenessLevel = currentRecovery?.sorenessLevel
    )
    val experienceGuidance = if (under18) {
        "Involve a parent or guardian and use age-appropriate exercises and loads with qualified supervision. Focus on technique, avoid max-effort lifting and stop if anything causes pain."
    } else {
        when (ProfilePreferences.read(context, "training_experience", "NEW")) {
            "SOME" -> "Build consistency with controlled repetitions. Increase difficulty gradually only when technique remains sound."
            "EXPERIENCED" -> "Use established working loads and progress deliberately from repeatable performance and recovery."
            else -> "Prioritise learning each movement and controlled technique. Start with manageable loads and stop if an exercise causes pain."
        }
    }

    var name by rememberSaveable { mutableStateOf("") }
    var goal by rememberSaveable {
        mutableStateOf(
            when (ProfilePreferences.read(context, "goal", "General fitness")) {
                "Build strength" -> "STRENGTH"
                "Build muscle" -> "MUSCLE_BUILDING"
                "Lose weight" -> "FAT_LOSS"
                "Recomposition" -> "MUSCLE_BUILDING"
                "Improve endurance" -> "CARDIO_FITNESS"
                "Build healthy habits" -> "HEALTHY_HABITS"
                else -> "GENERAL_FITNESS"
            }
        )
    }
    var location by rememberSaveable {
        mutableStateOf(TrainingLocationRules.normalise(ProfilePreferences.read(context, "training_location", ProfilePreferences.read(context, "preferred_training_location", "GYM"))))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                location = TrainingLocationRules.normalise(
                    ProfilePreferences.read(
                        context,
                        "training_location",
                        ProfilePreferences.read(context, "preferred_training_location", "GYM")
                    )
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var trainingFrequency by rememberSaveable {
        mutableStateOf(ProfilePreferences.read(context, "target_sessions_per_week", "4").toIntOrNull()?.coerceIn(1, 7) ?: 4)
    }
    var editingProgrammeId by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedProgrammeDetailsId by rememberSaveable { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var programmeFormDirty by rememberSaveable { mutableStateOf(false) }
    var showUnsavedProgrammeExitDialog by rememberSaveable { mutableStateOf(false) }
    var savingProgramme by remember { mutableStateOf(false) }
    var exerciseSearch by rememberSaveable { mutableStateOf("") }
    var exerciseMuscleFilter by rememberSaveable { mutableStateOf("ALL") }
    var expandedExerciseDetailsId by remember { mutableStateOf<String?>(null) }
    var programmeExerciseSearch by rememberSaveable { mutableStateOf("") }
    val selectedProgrammeExercises = remember { mutableStateListOf<ProgrammeExerciseEntity>() }
    val selectedProgrammeExerciseNames = remember { mutableStateMapOf<String, String>() }
    val selectedProgrammeExerciseEquipment = remember { mutableStateMapOf<String, String>() }
    val selectedProgrammeExerciseLoads = remember { mutableStateMapOf<String, String>() }
    val selectedProgrammeExerciseSets = remember { mutableStateMapOf<String, String>() }
    val selectedProgrammeExerciseMinReps = remember { mutableStateMapOf<String, String>() }
    val selectedProgrammeExerciseMaxReps = remember { mutableStateMapOf<String, String>() }
    val selectedProgrammeExerciseRest = remember { mutableStateMapOf<String, String>() }
    val selectedProgrammeExerciseDays = remember { mutableStateMapOf<String, String>() }
    val programmeExerciseOptions by database.exerciseCatalogDao().searchPublished(programmeExerciseSearch)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val publishedProgrammeExerciseOptions by database.exerciseCatalogDao().observePublished()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val approvedYouthExerciseOptions = YouthExerciseSafetyPolicy.filterApproved(publishedProgrammeExerciseOptions)
    val availableProgrammeExerciseOptions = programmeExerciseOptions.filter {
        TrainingLocationRules.allowsExercise(location, it.equipment) &&
            (!under18 || YouthExerciseSafetyPolicy.isApproved(it))
    }
    var selectedSessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAllWorkoutHistory by rememberSaveable { mutableStateOf(false) }
    var pendingProgrammeStart by remember { mutableStateOf<ProgrammeEntity?>(null) }
    var pendingProgrammeDays by remember { mutableStateOf<List<String>>(emptyList()) }
    var unlockedAchievements by remember { mutableStateOf<List<WorkoutAchievement>>(emptyList()) }
    var pendingCancelSessionId by remember { mutableStateOf<String?>(null) }
    var pendingInterruptionSessionId by remember { mutableStateOf<String?>(null) }
    var pendingRecoverySessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var sessionActionMessage by remember { mutableStateOf<String?>(null) }
    var completedSummarySessionId by remember { mutableStateOf<String?>(null) }
    val activeSessions = inProgressSessions
    val selectedSession = activeSessions.firstOrNull { it.id == selectedSessionId && it.status == "IN_PROGRESS" }
        ?: activeSessions.firstOrNull { it.status == "IN_PROGRESS" }
    var processRecoverySessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var reviewedProcessRecoveryIds by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var processRecoveryError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(activeSessions) {
        if (processRecoverySessionId == null) {
            processRecoverySessionId = activeSessions.firstOrNull { session ->
                session.status == "IN_PROGRESS" &&
                    session.startedAtEpochMillis < WorkoutProcessSessionGuard.startedAtEpochMillis &&
                    session.id !in reviewedProcessRecoveryIds
            }?.id
        }
    }
    fun resetProgrammeForm() {
        name = ""
        goal = ProfilePreferences.read(context, "goal", "GENERAL_FITNESS").uppercase().replace(' ', '_')
        location = ProfilePreferences.read(context, "training_location", ProfilePreferences.read(context, "preferred_training_location", "GYM"))
        editingProgrammeId = null
        selectedProgrammeExercises.clear()
        selectedProgrammeExerciseNames.clear()
        selectedProgrammeExerciseEquipment.clear()
        selectedProgrammeExerciseLoads.clear()
        selectedProgrammeExerciseSets.clear()
        selectedProgrammeExerciseMinReps.clear()
        selectedProgrammeExerciseMaxReps.clear()
        selectedProgrammeExerciseRest.clear()
        selectedProgrammeExerciseDays.clear()
        programmeExerciseSearch = ""
        programmeFormDirty = false
        error = null
    }

    fun saveProgramme(exitAfterSave: Boolean = false) {
        if (savingProgramme) return
        if (name.isBlank()) {
            error = "Give your programme a name."
            showUnsavedProgrammeExitDialog = false
            return
        } else if (!ProgrammeGoalRules.isAllowed(goal, under18)) {
            error = "Choose a youth-appropriate programme goal."
            showUnsavedProgrammeExitDialog = false
            return
        } else if (location == TrainingLocationRules.HOME &&
            selectedProgrammeExercises.any {
                !TrainingLocationRules.allowsExercise(location, selectedProgrammeExerciseEquipment[it.exerciseId] ?: "")
            }
        ) {
            error = "Home programmes can only include no-equipment bodyweight exercises. Remove the highlighted exercises or change the location."
            showUnsavedProgrammeExitDialog = false
            return
        }
        savingProgramme = true
        scope.launch {
            runCancellable {
                val editingId = editingProgrammeId
                val configuredPrescriptions = selectedProgrammeExercises.map { prescription ->
                    prescription.copy(
                        targetSets = selectedProgrammeExerciseSets[prescription.exerciseId]?.toIntOrNull() ?: 0,
                        minReps = selectedProgrammeExerciseMinReps[prescription.exerciseId]?.toIntOrNull() ?: 0,
                        maxReps = selectedProgrammeExerciseMaxReps[prescription.exerciseId]?.toIntOrNull() ?: 0,
                        restSeconds = selectedProgrammeExerciseRest[prescription.exerciseId]?.toIntOrNull() ?: -1,
                        dayLabel = selectedProgrammeExerciseDays[prescription.exerciseId]?.trim().orEmpty()
                    )
                }
                if (editingId == null) {
                    programmeRepository.create(
                        name = name,
                        description = null,
                        origin = "USER_CREATED",
                        trainingLocation = location,
                        goal = goal,
                        prescriptions = configuredPrescriptions,
                        nowEpochMillis = System.currentTimeMillis(),
                        under18 = under18
                    )
                } else {
                    programmeRepository.update(
                        programmeId = editingId,
                        name = name,
                        description = null,
                        trainingLocation = location,
                        goal = goal,
                        prescriptions = configuredPrescriptions,
                        nowEpochMillis = System.currentTimeMillis(),
                        under18 = under18
                    )
                }
            }.onSuccess {
                resetProgrammeForm()
                error = null
                if (exitAfterSave) onOpenFeature(AppRoutes.HOME)
            }.onFailure {
                error = it.message ?: "Couldn't create this programme."
                showUnsavedProgrammeExitDialog = false
            }
            savingProgramme = false
        }
    }

    val hasUnsavedProgrammeDraft = programmeFormDirty || editingProgrammeId != null ||
        name.isNotBlank() || selectedProgrammeExercises.isNotEmpty()
    LaunchedEffect(hasUnsavedProgrammeDraft) { onDirtyStateChanged(hasUnsavedProgrammeDraft) }
    BackHandler(enabled = selectedSession != null || (hasUnsavedProgrammeDraft && !showUnsavedProgrammeExitDialog)) {
        if (selectedSession != null) pendingInterruptionSessionId = selectedSession?.id
        else showUnsavedProgrammeExitDialog = true
    }
    val activeWorkoutLocation = TrainingLocationRules.normalise(
        selectedSession?.programmeId
            ?.let { programmeId -> programmes.firstOrNull { it.id == programmeId }?.trainingLocation }
            ?: ProfilePreferences.read(context, "training_location", ProfilePreferences.read(context, "preferred_training_location", "GYM"))
    )
    val homeWorkoutMode = activeWorkoutLocation == TrainingLocationRules.HOME
    val exercises by database.exerciseCatalogDao().searchPublished(exerciseSearch)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val visibleExercises = exercises.filter {
        (!under18 || YouthExerciseSafetyPolicy.isApproved(it)) &&
            (exerciseMuscleFilter == "ALL" || it.primaryMuscleGroup == exerciseMuscleFilter) &&
            (!homeWorkoutMode || TrainingLocationRules.allowsExercise(TrainingLocationRules.HOME, it.equipment))
    }
    LaunchedEffect(initialExerciseId, exercises) {
        val requestedExercise = initialExerciseId?.let { id -> exercises.firstOrNull { it.id == id } }
        if (requestedExercise != null) {
            exerciseSearch = requestedExercise.name
            exerciseMuscleFilter = requestedExercise.primaryMuscleGroup
            expandedExerciseDetailsId = requestedExercise.id
        }
    }

    var exerciseCatalogReady by remember { mutableStateOf(false) }
    var exerciseCatalogError by remember { mutableStateOf<String?>(null) }
    var exerciseCatalogRetryKey by remember { mutableStateOf(0) }
    LaunchedEffect(database, exerciseCatalogRetryKey) {
        exerciseCatalogReady = false
        exerciseCatalogError = null
        try {
            withContext(Dispatchers.IO) {
                ExerciseCatalogSeeder.seedCatalog(database.exerciseCatalogDao())
                ExerciseMediaCatalogSeeder.seed(database.exerciseMediaAssetDao())
            }
            exerciseCatalogReady = true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            exerciseCatalogError = "The exercise library could not be prepared. Your saved programmes and sessions are unchanged. Try again."
        }
    }

    fun startProgrammeSession(programme: ProgrammeEntity, dayLabel: String?) {
        scope.launch {
            runCancellable {
                val allPrescriptions = programmeRepository.getExercises(programme.id)
                val prescriptions = if (dayLabel == null) allPrescriptions
                    else ProgrammeDayRules.exercisesForDay(allPrescriptions, dayLabel) { it.dayLabel }
                check(prescriptions.isNotEmpty()) { "This programme day has no exercises yet." }
                if (under18) {
                    check(prescriptions.all { prescription ->
                        database.exerciseCatalogDao().getPublishedById(prescription.exerciseId)
                            ?.let(YouthExerciseSafetyPolicy::isApproved) == true
                    }) {
                        "This programme includes exercises that have not been professionally approved for under-18 use. It cannot be started in youth mode."
                    }
                    check(ProgrammeGoalRules.isAllowed(programme.goal, under18 = true)) {
                        "This programme has an adult-only goal. Edit it to use a youth-appropriate goal before starting."
                    }
                    check(prescriptions.all { it.targetWeightKilograms == null }) {
                        "This programme day has prescribed starting loads. Edit it before starting in under-18 mode."
                    }
                }
                if (TrainingLocationRules.normalise(programme.trainingLocation) == TrainingLocationRules.HOME) {
                    val incompatible = prescriptions.firstOrNull { prescription ->
                        database.exerciseCatalogDao().getPublishedById(prescription.exerciseId)
                            ?.let { exercise -> !TrainingLocationRules.allowsExercise(programme.trainingLocation, exercise.equipment) } != false
                    }
                    check(incompatible == null) {
                        "This home programme day includes equipment-based exercises. Edit it before starting."
                    }
                }
                val sessionId = sessionRepository.start(
                    programmeId = programme.id,
                    programmeName = programme.name,
                    sessionName = (if (dayLabel.isNullOrBlank()) programme.name else "${programme.name} · $dayLabel").take(100),
                    startedAtEpochMillis = System.currentTimeMillis(),
                    localDate = today
                )
                try {
                    prescriptions.forEach { prescription ->
                        exerciseRepository.addProgrammePrescription(sessionId, prescription, TrainingLocationRules.normalise(programme.trainingLocation), under18)
                    }
                    selectedSessionId = sessionId
                } catch (failure: Throwable) {
                    sessionRepository.cancel(sessionId)
                    throw failure
                }
            }.onFailure { error = it.message ?: "Couldn't start this workout." }
        }
    }

    LaunchedEffect(initialProgrammeId, initialProgrammeDay, programmes) {
        val programmeId = initialProgrammeId ?: return@LaunchedEffect
        val programme = programmes.firstOrNull { it.id == programmeId && it.completedAtEpochMillis == null }
            ?: return@LaunchedEffect
        if (selectedSession == null) {
            val day = initialProgrammeDay ?: programmeRepository.getExercises(programmeId).firstOrNull()?.dayLabel
            if (day != null) startProgrammeSession(programme, day)
        } else {
            error = "Finish or pause your current workout before starting another programme."
        }
    }

    fun finishWorkout(sessionId: String) {
        scope.launch {
            runCancellable {
                val trainingDao = database.trainingSessionDao()
                val previousCount = trainingDao.completedWorkoutCountWithSets()
                val finished = sessionRepository.finish(sessionId, System.currentTimeMillis())
                if (finished) {
                    completedSummarySessionId = sessionId
                    sessionActionMessage = null
                    if (RecoveryCheckInPromptRules.shouldShow(
                            under18 = under18,
                            hasCompletedCheckInToday = currentRecovery != null,
                            dismissedSessionId = ProfilePreferences.read(context, "recovery_dismissed_session"),
                            completedSessionId = sessionId
                        )
                    ) {
                        pendingRecoverySessionId = sessionId
                    }
                    val currentCount = trainingDao.completedWorkoutCountWithSets()
                    unlockedAchievements = WorkoutAchievementRules.newlyUnlocked(previousCount, currentCount)
                }
            }.onFailure { sessionActionMessage = it.message ?: "Couldn't finish this workout." }
        }
    }

    fun requestProgrammeStart(programme: ProgrammeEntity) {
        scope.launch {
            runCancellable { programmeRepository.getExercises(programme.id) }
                .onSuccess { prescriptions ->
                    val days = ProgrammeDayRules.dayLabels(prescriptions.map { it.dayLabel })
                    if (days.size > 1) {
                        pendingProgrammeStart = programme
                        pendingProgrammeDays = days
                    } else {
                        startProgrammeSession(programme, days.firstOrNull())
                    }
                }
                .onFailure { error = it.message ?: "Couldn't load this programme." }
        }
    }

    if (pendingRecoverySessionId != null && !under18) {
        AlertDialog(
            onDismissRequest = {
                ProfilePreferences.save(context, mapOf("recovery_dismissed_session" to pendingRecoverySessionId.orEmpty()), emptyMap())
                pendingRecoverySessionId = null
            },
            title = { Text("Workout complete · recovery check-in") },
            text = {
                RecoveryCheckInCard(
                    repository = recoveryRepository,
                    latest = currentRecovery,
                    localDate = today,
                    onSaved = {
                        ProfilePreferences.save(
                            context,
                            mapOf("recovery_dismissed_session" to pendingRecoverySessionId.orEmpty()),
                            emptyMap()
                        )
                        pendingRecoverySessionId = null
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    ProfilePreferences.save(context, mapOf("recovery_dismissed_session" to pendingRecoverySessionId.orEmpty()), emptyMap())
                    pendingRecoverySessionId = null
                }) { Text("Not now") }
            }
        )
    }
    if (unlockedAchievements.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { unlockedAchievements = emptyList() },
            title = { Text(if (unlockedAchievements.size == 1) "Achievement unlocked" else "Achievements unlocked") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    unlockedAchievements.forEach { achievement ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(achievement.title, style = MaterialTheme.typography.titleMedium)
                            Text(achievement.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { unlockedAchievements = emptyList() }) { Text("Continue") }
            }
        )
    }

    val processRecoverySession = activeSessions.firstOrNull { it.id == processRecoverySessionId }
    if (processRecoverySession != null && processRecoverySession.status == "IN_PROGRESS") {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Unfinished workout found") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("“${processRecoverySession.sessionName}” was active before this app session began. Your completed sets are saved on this device.")
                    Text("Yo! Coach cannot know exactly how long the app was closed. If you continue, the workout duration may include that time. Pause now to stop the timer from this moment, or continue if you were only briefly interrupted.")
                    processRecoveryError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val sessionId = processRecoverySession.id
                    processRecoveryError = null
                    scope.launch {
                        runCancellable { sessionRepository.pause(sessionId) }
                            .onSuccess { paused ->
                                if (paused) {
                                    reviewedProcessRecoveryIds = reviewedProcessRecoveryIds + sessionId
                                    processRecoverySessionId = null
                                    if (selectedSessionId == sessionId) selectedSessionId = null
                                    sessionActionMessage = "Workout paused after app restart. Your saved sets are safe."
                                } else {
                                    processRecoveryError = "The workout changed before it could be paused. Refresh Train and try again."
                                }
                            }
                            .onFailure { processRecoveryError = it.message ?: "Couldn't pause this workout." }
                    }
                }) { Text("Pause now") }
            },
            dismissButton = {
                TextButton(onClick = {
                    reviewedProcessRecoveryIds = reviewedProcessRecoveryIds + processRecoverySession.id
                    selectedSessionId = processRecoverySession.id
                    processRecoverySessionId = null
                    processRecoveryError = null
                }) { Text("Continue workout") }
            }
        )
    }

    val completedSummarySession = allSessions.firstOrNull { it.id == completedSummarySessionId }
    if (completedSummarySession != null && completedSummarySession.status == "COMPLETED") {
        WorkoutCompleteDialog(
            session = completedSummarySession,
            repository = exerciseRepository,
            under18 = under18,
            onDismiss = { completedSummarySessionId = null }
        )
    }

    if (pendingInterruptionSessionId != null) {
        val interruptionSessionId = pendingInterruptionSessionId
        AlertDialog(
            onDismissRequest = { pendingInterruptionSessionId = null },
            title = { Text("Pause this workout?") },
            text = {
                Text("Your in-progress workout is already saved on this device. Leaving now keeps its completed sets and session timer data. You can return to Train and resume it later. Nothing is uploaded or sent to the cloud.")
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingInterruptionSessionId = null
                    if (interruptionSessionId != null) {
                        scope.launch {
                            val paused = sessionRepository.pause(interruptionSessionId)
                            if (selectedSessionId == interruptionSessionId) selectedSessionId = null
                            sessionActionMessage = if (paused) "Workout paused and saved on this device. Resume it any time from Train."
                            else "This workout could not be paused. Reopen it and try again."
                        }
                    }
                }) { Text("Save and leave") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        pendingInterruptionSessionId = null
                        if (interruptionSessionId != null) {
                            pendingCancelSessionId = interruptionSessionId
                        }
                    }) { Text("Cancel workout") }
                    TextButton(onClick = { pendingInterruptionSessionId = null }) { Text("Keep training") }
                }
            }
        )
    }

    if (pendingCancelSessionId != null) {
        AlertDialog(
            onDismissRequest = { pendingCancelSessionId = null },
            title = { Text("Cancel this workout?") },
            text = {
                Text("The session will be marked as cancelled and won't count toward completed workouts or achievements.")
            },
            confirmButton = {
                TextButton(onClick = {
                    val sessionId = pendingCancelSessionId
                    pendingCancelSessionId = null
                    if (sessionId != null) {
                        scope.launch {
                            runCancellable { sessionRepository.cancel(sessionId) }
                                .onSuccess { sessionActionMessage = null }
                                .onFailure { sessionActionMessage = it.message ?: "Couldn't cancel this workout." }
                        }
                    }
                }) { Text("Cancel workout") }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelSessionId = null }) { Text("Keep workout") }
            }
        )
    }

    if (pendingProgrammeStart != null) {
        AlertDialog(
            onDismissRequest = {
                pendingProgrammeStart = null
                pendingProgrammeDays = emptyList()
            },
            title = { Text("Choose programme day") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Choose which part of this programme you want to train now.")
                    pendingProgrammeDays.forEach { day ->
                        TextButton(onClick = {
                            val programme = pendingProgrammeStart
                            pendingProgrammeStart = null
                            pendingProgrammeDays = emptyList()
                            programme?.let { startProgrammeSession(it, day) }
                        }, modifier = Modifier.fillMaxWidth().testTag("programme-day-$day")) {
                            Text(day)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingProgrammeStart = null
                    pendingProgrammeDays = emptyList()
                }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showUnsavedProgrammeExitDialog) {
            UnsavedWorkExitDialog(
                saving = savingProgramme,
                onSave = { saveProgramme(exitAfterSave = true) },
                onDiscard = {
                    resetProgrammeForm()
                    showUnsavedProgrammeExitDialog = false
                    onOpenFeature(AppRoutes.HOME)
                },
                onCancel = { showUnsavedProgrammeExitDialog = false }
            )
        }
        Text("Training", style = MaterialTheme.typography.headlineMedium, color = com.yocoach.android.ui.theme.YoCoachCategoryColors.training)
        TextButton(onClick = { onOpenFeature("programmes") }) { Text("Manage programmes") }
        TextButton(onClick = { onOpenFeature("workout_scheduling") }) { Text("Schedule workouts") }
        if (!exerciseCatalogReady) {
            Text(exerciseCatalogError ?: "Preparing the reviewed exercise library…", style = MaterialTheme.typography.bodySmall,
                color = if (exerciseCatalogError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            if (exerciseCatalogError != null) {
                TextButton(onClick = { exerciseCatalogRetryKey++ }) { Text("Retry exercise library") }
            }
        }
        if (under18) {
            Card(Modifier.fillMaxWidth()) {
                Text(
                    "Recovery check-ins are unavailable in under-18 mode. If you feel pain, dizziness or unusual symptoms, stop exercising and involve a parent or guardian.",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Your schedule context", style = MaterialTheme.typography.titleMedium)
                Text(coachingBrief.scheduleContext.scheduleSummary, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Training goal", style = MaterialTheme.typography.labelLarge)
                Text(coachingBrief.goalGuidance, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Training experience", style = MaterialTheme.typography.labelLarge)
                Text(experienceGuidance, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("How this shapes coaching", style = MaterialTheme.typography.labelLarge)
                Text(coachingBrief.scheduleContext.coachingInstructions, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (under18) {
                        "For users under 18, automatic load-progression proposals are disabled. Involve a parent or guardian and a qualified exercise professional when planning training."
                    } else {
                        "Progression is reviewed separately for each exercise using logged performance and today's recovery check-in. Any programme change needs your approval."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (coachingBrief.scheduleContext.askAboutAvailability) {
                    Text("Some schedule details are missing. Yo! Coach should ask only if they affect the timing of a recommendation.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        if (!under18) {
            LoadAdjustmentApprovalCard(repository = adjustmentProposalRepository)
        }
        Text("Today's workout sessions", style = MaterialTheme.typography.titleLarge)
        sessionActionMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        sessionActionMessage?.let { message ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Text(message, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (sessions.isEmpty() && activeSessions.isEmpty()) {
            Text("No sessions started today.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            (sessions + activeSessions.filterNot { active -> sessions.any { it.id == active.id } })
                .distinctBy { it.id }
                .sortedByDescending { it.startedAtEpochMillis }
                .forEach { session ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(session.sessionName, style = MaterialTheme.typography.titleMedium)
                        Text("${session.programmeName ?: "Standalone session"} · ${session.status.replace('_', ' ')}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (session.status == "IN_PROGRESS" || session.status == "PAUSED") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    scope.launch {
                                        val resumed = sessionRepository.resume(session.id)
                                        if (resumed != null) selectedSessionId = session.id
                                    }
                                }) { Text(if (session.status == "PAUSED") "Resume paused workout" else if (selectedSession?.id == session.id) "Selected" else "Resume") }
                                if (session.status == "IN_PROGRESS") {
                                    TextButton(
                                        onClick = { finishWorkout(session.id) },
                                        modifier = Modifier.testTag("workout-finish-${session.id}")
                                    ) { Text("Finish") }
                                    TextButton(onClick = { pendingInterruptionSessionId = session.id }) {
                                        Text("Pause & leave")
                                    }
                                }
                                TextButton(onClick = { pendingCancelSessionId = session.id }) { Text("Cancel") }
                            }
                        }
                    }
                }
            }
        }

        if (!under18 && routinePatterns.isNotEmpty()) {
            Text("Your emerging routine", style = MaterialTheme.typography.titleLarge)
            routinePatterns.forEach { pattern ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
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

        val completedHistory = allSessions.filter { it.status == "COMPLETED" }
        val visibleCompletedHistory = if (showAllWorkoutHistory) completedHistory else completedHistory.take(10)
        Text("Workout history", style = MaterialTheme.typography.titleLarge)
        if (completedHistory.isEmpty()) {
            Text("Completed workouts will appear here, with their exercises and recorded sets.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            visibleCompletedHistory.forEach { completedSession ->
                WorkoutHistoryCard(session = completedSession, repository = exerciseRepository, under18 = under18)
            }
            if (completedHistory.size > 10) {
                TextButton(onClick = { showAllWorkoutHistory = !showAllWorkoutHistory }) {
                    Text(if (showAllWorkoutHistory) "Show less" else "Show all ${completedHistory.size} workouts")
                }
            }
        }

        if (selectedSession != null) {
            Text("Build your workout", style = MaterialTheme.typography.titleLarge)
            Text("Adding exercises to: ${selectedSession.sessionName}",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            WorkoutDurationCard(startedAtEpochMillis = selectedSession.startedAtEpochMillis, totalPausedDurationMillis = selectedSession.totalPausedDurationMillis, pausedAtEpochMillis = selectedSession.pausedAtEpochMillis)
            if (under18 && approvedYouthExerciseOptions.isEmpty()) {
                Text(
                    "This workout was already in progress before youth safeguards were applied. Set logging is blocked until its exercises have been professionally reviewed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                TextButton(onClick = { pendingInterruptionSessionId = selectedSession.id }) {
                    Text("Pause and leave workout")
                }
            } else {
                WorkoutSessionExerciseList(
                    sessionId = selectedSession.id,
                    repository = exerciseRepository,
                    goalValue = ProfilePreferences.read(context, "goal", ""),
                    workContext = workContext,
                    recoveryReadiness = recoveryReadiness,
                    currentPainReported = currentPainReported,
                    currentEnergyLevel = currentRecovery?.energyLevel,
                    currentSorenessLevel = currentRecovery?.sorenessLevel,
                    proposalRepository = adjustmentProposalRepository,
                    under18 = under18
                )
            }
            Text("Exercise library", style = MaterialTheme.typography.titleMedium)
            if (homeWorkoutMode) {
                Text("Home workout mode: only no-equipment bodyweight exercises are shown.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                Text(
                    if (under18) "No exercises are currently approved for under-18 use. Workout creation is unavailable until a qualified youth-exercise professional reviews the catalogue."
                    else "No matching exercises. Try another search.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                visibleExercises.forEach { exercise ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ExerciseMediaPreview(
                                    exerciseName = exercise.name,
                                    assetId = exercise.demonstrationMediaAssetId,
                                    compact = true
                                )
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                                    Text("${exercise.primaryMuscleGroup} · ${exercise.equipment.lowercase().replace('_', ' ')}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(exercise.description, style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = {
                                expandedExerciseDetailsId =
                                    if (expandedExerciseDetailsId == exercise.id) null else exercise.id
                            }) {
                                Text(if (expandedExerciseDetailsId == exercise.id) "Hide details" else "Exercise details")
                            }
                            if (expandedExerciseDetailsId == exercise.id) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    ExerciseMediaPreview(
                                        exerciseName = exercise.name,
                                        assetId = exercise.demonstrationMediaAssetId
                                    )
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
                            Button(enabled = exerciseCatalogReady, onClick = {
                                scope.launch {
                                    runCancellable {
                                        exerciseRepository.addExercise(
                                            sessionId = selectedSession.id,
                                            exerciseId = exercise.id,
                                            targetSets = 3,
                                            minReps = 8,
                                            maxReps = 12,
                                            restSeconds = 90,
                                            trainingLocation = activeWorkoutLocation,
                                            under18 = under18
                                        )
                                    }.onFailure { error = it.message ?: "Couldn't add this exercise." }
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Add to workout · 3 × 8–12") }
                        }
                    }
                }
            }
            Text("Approved CC0 movement illustrations are shown where available. Other exercises use written instructions until a suitable licensed illustration is reviewed.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text("Start a workout to choose exercises and record your sets.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Text("Your programmes", style = MaterialTheme.typography.titleLarge)
        Text("You can keep more than one programme active. Home and gym plans stay separate.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (selectableProgrammes.isEmpty()) {
            Text("No programmes yet. Create your first plan below.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            selectableProgrammes.forEach { programme ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(programme.name, style = MaterialTheme.typography.titleMedium)
                        Text("${programme.goal.replace('_', ' ')} · ${programme.trainingLocation}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (under18 && !ProgrammeGoalRules.isAllowed(programme.goal, under18 = true)) {
                            Text(
                                "Adult-only goal: edit this programme to use general fitness, strength, endurance or healthy habits before starting.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        if (activeSessions.any { it.programmeId == programme.id }) {
                            Text(
                                "This programme is locked while its workout is in progress. Finish or cancel the workout before editing or deleting it.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = {
                                expandedProgrammeDetailsId =
                                    if (expandedProgrammeDetailsId == programme.id) null else programme.id
                            },
                            modifier = Modifier.fillMaxWidth().testTag("programme-details-${programme.id}")
                        ) {
                            Text(if (expandedProgrammeDetailsId == programme.id) "Hide programme details" else "View programme details")
                        }
                        TextButton(
                            onClick = { onOpenFeature("programme_details/${programme.id}") },
                            modifier = Modifier.fillMaxWidth().testTag("programme-full-details-${programme.id}")
                        ) {
                            Text("Open full programme details")
                        }
                        if (expandedProgrammeDetailsId == programme.id) {
                            ProgrammeDetailsPreview(
                                programmeId = programme.id,
                                repository = programmeRepository,
                                exerciseNames = publishedProgrammeExerciseOptions.associate { it.id to it.name },
                                under18 = under18
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(
                                enabled = exerciseCatalogReady && activeSessions.none { it.programmeId == programme.id },
                                onClick = {
                                scope.launch {
                                    val prescriptions = programmeRepository.getExercises(programme.id)
                                    selectedProgrammeExercises.clear()
                                    selectedProgrammeExerciseNames.clear()
                                    selectedProgrammeExerciseEquipment.clear()
                                    selectedProgrammeExerciseLoads.clear()
                                    selectedProgrammeExerciseSets.clear()
                                    selectedProgrammeExerciseMinReps.clear()
                                    selectedProgrammeExerciseMaxReps.clear()
                                    selectedProgrammeExerciseRest.clear()
                                    selectedProgrammeExerciseDays.clear()
                                    prescriptions.forEach { prescription ->
                                        val editablePrescription = if (under18) {
                                            prescription.copy(targetWeightKilograms = null)
                                        } else {
                                            prescription
                                        }
                                        selectedProgrammeExercises.add(editablePrescription)
                                        selectedProgrammeExerciseLoads[prescription.exerciseId] =
                                            editablePrescription.targetWeightKilograms?.toString() ?: ""
                                        selectedProgrammeExerciseSets[prescription.exerciseId] = prescription.targetSets.toString()
                                        selectedProgrammeExerciseMinReps[prescription.exerciseId] = prescription.minReps.toString()
                                        selectedProgrammeExerciseMaxReps[prescription.exerciseId] = prescription.maxReps.toString()
                                        selectedProgrammeExerciseRest[prescription.exerciseId] = prescription.restSeconds.toString()
                                        selectedProgrammeExerciseDays[prescription.exerciseId] = prescription.dayLabel
                                        database.exerciseCatalogDao().getPublishedById(prescription.exerciseId)
                                            ?.let {
                                                selectedProgrammeExerciseNames[prescription.exerciseId] = it.name
                                                selectedProgrammeExerciseEquipment[prescription.exerciseId] = it.equipment
                                            }
                                    }
                                    name = programme.name
                                    goal = programme.goal
                                    location = TrainingLocationRules.normalise(programme.trainingLocation)
                                    editingProgrammeId = programme.id
                    programmeFormDirty = true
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
                            TextButton(
                                enabled = activeSessions.none { it.programmeId == programme.id },
                                onClick = { scope.launch { programmeRepository.delete(programme.id) } }
                            ) {
                                Text("Delete")
                            }
                        }
                        if (programme.isActive) {
                            Button(
                                enabled = exerciseCatalogReady &&
                                    (!under18 || (approvedYouthExerciseOptions.isNotEmpty() && ProgrammeGoalRules.isAllowed(programme.goal, under18 = true))),
                                onClick = { requestProgrammeStart(programme) },
                                modifier = Modifier.fillMaxWidth().testTag("programme-start-${programme.id}")
                            ) { Text("Start workout") }
                        }
                    }
                }
            }
        }

        if (!under18 || approvedYouthExerciseOptions.isNotEmpty()) {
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
        } else {
            Text(
                "Standalone workouts are unavailable until the youth exercise catalogue has been professionally reviewed.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(if (editingProgrammeId == null) "Create a programme" else "Edit programme", style = MaterialTheme.typography.titleLarge)
        if (!under18) {
        Text("Weekly training frequency", style = MaterialTheme.typography.titleMedium)
        Text("$trainingFrequency training days per week", style = MaterialTheme.typography.bodyMedium)
        if (trainingFrequency == 7) {
            Text(
                "Seven sessions leave no full rest day. The final session is generated at lower volume for technique and recovery; reduce training or rest if soreness, pain or fatigue builds.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = trainingFrequency.toFloat(),
            onValueChange = {
                trainingFrequency = it.toInt().coerceIn(1, 7)
                ProfilePreferences.save(context, mapOf("target_sessions_per_week" to trainingFrequency.toString()), emptyMap())
            },
            valueRange = 1f..7f,
            steps = 5,
            modifier = Modifier.testTag("programme-frequency-slider")
        )
        Button(
            enabled = exerciseCatalogReady && publishedProgrammeExerciseOptions.isNotEmpty(),
            onClick = {
                runCatching {
                    ProgrammeAutoGenerator.generate(
                        catalogue = publishedProgrammeExerciseOptions,
                        daysPerWeek = trainingFrequency,
                        trainingLocation = location,
                        goal = goal,
                        under18 = under18
                    )
                }.onSuccess { generated ->
                    selectedProgrammeExercises.clear()
                    selectedProgrammeExercises.addAll(generated)
                    selectedProgrammeExerciseNames.clear()
                    selectedProgrammeExerciseEquipment.clear()
                    selectedProgrammeExerciseLoads.clear()
                    selectedProgrammeExerciseSets.clear()
                    selectedProgrammeExerciseMinReps.clear()
                    selectedProgrammeExerciseMaxReps.clear()
                    selectedProgrammeExerciseRest.clear()
                    selectedProgrammeExerciseDays.clear()
                    generated.forEach { prescription ->
                        val exercise = publishedProgrammeExerciseOptions.first { it.id == prescription.exerciseId }
                        selectedProgrammeExerciseNames[exercise.id] = exercise.name
                        selectedProgrammeExerciseEquipment[exercise.id] = exercise.equipment
                        selectedProgrammeExerciseLoads[exercise.id] = ""
                        selectedProgrammeExerciseSets[exercise.id] = prescription.targetSets.toString()
                        selectedProgrammeExerciseMinReps[exercise.id] = prescription.minReps.toString()
                        selectedProgrammeExerciseMaxReps[exercise.id] = prescription.maxReps.toString()
                        selectedProgrammeExerciseRest[exercise.id] = prescription.restSeconds.toString()
                        selectedProgrammeExerciseDays[exercise.id] = prescription.dayLabel
                    }
                    if (name.isBlank()) name = "My $trainingFrequency-day programme"
                    error = null
                }.onFailure {
                    error = it.message ?: "Couldn't generate a programme from the exercise library."
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("programme-generate")
        ) { Text("Generate $trainingFrequency-day programme") }
        Text(
            "Yo! Coach builds an editable split from the offline exercise library. Review exercises, days and sets before saving.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        } else {
            Text(
                "No exercise has been professionally approved for under-18 use yet. Exercise selection and workout creation remain unavailable until a qualified youth-exercise professional completes the review.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!under18 || approvedYouthExerciseOptions.isNotEmpty()) {
            Text("Add exercises to your programme", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = programmeExerciseSearch,
                onValueChange = { programmeExerciseSearch = it },
                label = { Text("Search the exercise library") },
                modifier = Modifier.fillMaxWidth().testTag("programme-exercise-search"),
                singleLine = true
            )
            availableProgrammeExerciseOptions.take(6).forEach { exercise ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExerciseMediaPreview(
                    exerciseName = exercise.name,
                    assetId = exercise.demonstrationMediaAssetId,
                    compact = true
                )
                Column(Modifier.weight(1f)) {
                    Text(exercise.name, style = MaterialTheme.typography.bodyMedium)
                    Text(exercise.primaryMuscleGroup, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(
                    modifier = Modifier.testTag("programme-exercise-add-${exercise.id}"),
                    enabled = exerciseCatalogReady && selectedProgrammeExercises.none { it.exerciseId == exercise.id },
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
                    selectedProgrammeExerciseEquipment[exercise.id] = exercise.equipment
                    selectedProgrammeExerciseLoads[exercise.id] = ""
                    selectedProgrammeExerciseSets[exercise.id] = "3"
                    selectedProgrammeExerciseMinReps[exercise.id] = "8"
                    selectedProgrammeExerciseMaxReps[exercise.id] = "12"
                    selectedProgrammeExerciseRest[exercise.id] = "90"
                    selectedProgrammeExerciseDays[exercise.id] = "Day 1"
                }) { Text("Add") }
            }
        }
        }
        if (selectedProgrammeExercises.isNotEmpty()) {
            Text("Selected (${selectedProgrammeExercises.size})", style = MaterialTheme.typography.titleSmall)
            val incompatibleHomeExercises = selectedProgrammeExercises.filter {
                !TrainingLocationRules.allowsExercise(location, selectedProgrammeExerciseEquipment[it.exerciseId] ?: "")
            }
            if (location == "HOME" && incompatibleHomeExercises.isNotEmpty()) {
                Text(
                    "Home programmes use no equipment. Remove: " +
                        incompatibleHomeExercises.joinToString { selectedProgrammeExerciseNames[it.exerciseId] ?: "Unavailable exercise" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            if (under18) {
                Text(
                    "Starting loads are not prescribed in under-18 mode. Choose resistance with qualified supervision.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            selectedProgrammeExercises.forEachIndexed { index, prescription ->
                val selectedName = selectedProgrammeExerciseNames[prescription.exerciseId] ?: "Selected exercise"
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(selectedName, style = MaterialTheme.typography.bodyMedium)
                        OutlinedTextField(
                            value = selectedProgrammeExerciseDays[prescription.exerciseId] ?: prescription.dayLabel,
                            onValueChange = { selectedProgrammeExerciseDays[prescription.exerciseId] = it.take(40) },
                            label = { Text("Programme day") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = selectedProgrammeExerciseSets[prescription.exerciseId] ?: prescription.targetSets.toString(),
                                onValueChange = { selectedProgrammeExerciseSets[prescription.exerciseId] = it.filter(Char::isDigit).take(2) },
                                label = { Text("Sets") },
                                modifier = Modifier.weight(1f).testTag("programme-exercise-sets-${prescription.exerciseId}"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = selectedProgrammeExerciseRest[prescription.exerciseId] ?: prescription.restSeconds.toString(),
                                onValueChange = { selectedProgrammeExerciseRest[prescription.exerciseId] = it.filter(Char::isDigit).take(4) },
                                label = { Text("Rest seconds") },
                                modifier = Modifier.weight(1f).testTag("programme-exercise-rest-${prescription.exerciseId}"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = selectedProgrammeExerciseMinReps[prescription.exerciseId] ?: prescription.minReps.toString(),
                                onValueChange = { selectedProgrammeExerciseMinReps[prescription.exerciseId] = it.filter(Char::isDigit).take(3) },
                                label = { Text("Minimum reps") },
                                modifier = Modifier.weight(1f).testTag("programme-exercise-min-reps-${prescription.exerciseId}"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = selectedProgrammeExerciseMaxReps[prescription.exerciseId] ?: prescription.maxReps.toString(),
                                onValueChange = { selectedProgrammeExerciseMaxReps[prescription.exerciseId] = it.filter(Char::isDigit).take(3) },
                                label = { Text("Maximum reps") },
                                modifier = Modifier.weight(1f).testTag("programme-exercise-max-reps-${prescription.exerciseId}"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                        if (!under18) {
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
                    }
                    TextButton(onClick = {
                        programmeFormDirty = true
                        selectedProgrammeExerciseNames.remove(prescription.exerciseId)
                        selectedProgrammeExerciseEquipment.remove(prescription.exerciseId)
                        selectedProgrammeExerciseLoads.remove(prescription.exerciseId)
                        selectedProgrammeExerciseSets.remove(prescription.exerciseId)
                        selectedProgrammeExerciseMinReps.remove(prescription.exerciseId)
                        selectedProgrammeExerciseMaxReps.remove(prescription.exerciseId)
                        selectedProgrammeExerciseRest.remove(prescription.exerciseId)
                        selectedProgrammeExerciseDays.remove(prescription.exerciseId)
                        selectedProgrammeExercises.removeAt(index)
                    }) { Text("Remove") }
                }
            }
        }
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(80); error = null; programmeFormDirty = true },
            label = { Text("Programme name") },
            modifier = Modifier.fillMaxWidth().testTag("programme-name"),
            singleLine = true
        )
        Text("Training location", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("GYM", "HOME", "OTHER").forEach { option ->
                FilterChip(
                    modifier = Modifier.testTag("programme-location-$option"),
                    selected = location == option,
                    onClick = {
                        location = option
                        ProfilePreferences.save(context, mapOf("training_location" to option), emptyMap())
                    },
                    label = { Text(if (option == "OTHER") "Both / not sure" else option.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        Text("Programme goal", style = MaterialTheme.typography.titleMedium)
        if (under18) {
            val youthGoalOptions = ProgrammeGoalRules.youthOptions()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                youthGoalOptions.chunked(2).forEach { rowOptions ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowOptions.forEach { (value, label) ->
                            FilterChip(
                                selected = goal == value,
                                onClick = { goal = value; error = null; programmeFormDirty = true },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
            if (!ProgrammeGoalRules.isAllowed(goal, under18 = true)) {
                Text(
                    "This saved programme has an adult-only goal. Choose a youth-appropriate goal before saving.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            OutlinedTextField(
                value = goal,
                onValueChange = { goal = it.uppercase().replace(' ', '_'); error = null; programmeFormDirty = true },
                label = { Text("Main goal") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(enabled = exerciseCatalogReady && !savingProgramme, onClick = { saveProgramme() }, modifier = Modifier.fillMaxWidth().testTag("programme-save")) { Text(if (savingProgramme) "Saving…" else if (editingProgrammeId == null) "Create programme" else "Save programme changes") }

        if (editingProgrammeId != null) {
            TextButton(onClick = { resetProgrammeForm() }) { Text("Cancel editing") }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun WorkoutDurationCard(startedAtEpochMillis: Long, totalPausedDurationMillis: Long, pausedAtEpochMillis: Long?) {
    var nowEpochMillis by remember(startedAtEpochMillis) { mutableStateOf(System.currentTimeMillis()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(startedAtEpochMillis, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                nowEpochMillis = System.currentTimeMillis()
                delay(1_000L)
            }
        }
    }
    val elapsed = com.yocoach.android.domain.training.WorkoutDurationRules.elapsedSeconds(
        startedAtEpochMillis, nowEpochMillis, totalPausedDurationMillis, pausedAtEpochMillis
    )
    val hours = elapsed / 3_600L
    val minutes = (elapsed % 3_600L) / 60L
    val seconds = elapsed % 60L
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Workout duration", style = MaterialTheme.typography.labelLarge)
            Text(
                if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
                else "%02d:%02d".format(minutes, seconds),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Active workout time excludes pauses and remains accurate when the app is backgrounded or the phone is locked.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WorkoutHistoryCard(
    session: com.yocoach.android.data.local.entity.WorkoutSessionEntity,
    repository: WorkoutExerciseRepository,
    under18: Boolean
) {
    var expanded by remember(session.id) { mutableStateOf(false) }
    val durationMinutes = session.completedAtEpochMillis
        ?.let { com.yocoach.android.domain.training.WorkoutDurationRules.elapsedSeconds(session.startedAtEpochMillis, it, session.totalPausedDurationMillis) / 60L }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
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
            TextButton(onClick = { expanded = !expanded }, modifier = Modifier.testTag("workout-history-details-${session.id}")) {
                Text(if (expanded) "Hide workout details" else "View workout details")
            }
            if (expanded) {
                WorkoutHistoryDetails(
                    sessionId = session.id,
                    repository = repository,
                    under18 = under18
                )
            }
        }
    }
}

@Composable
private fun WorkoutHistoryDetails(
    sessionId: String,
    repository: WorkoutExerciseRepository,
    under18: Boolean
) {
    val exercises by repository.observeExercises(sessionId).collectAsStateWithLifecycle(initialValue = emptyList())
    if (exercises.isEmpty()) {
        Text("No exercise details were recorded for this session.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall)
    } else {
        exercises.forEach { exercise ->
            WorkoutHistoryExercise(exercise = exercise, repository = repository, under18 = under18)
        }
    }
}

@Composable
private fun WorkoutHistoryExercise(
    exercise: WorkoutSessionExerciseEntity,
    repository: WorkoutExerciseRepository,
    under18: Boolean
) {
    val context = LocalContext.current
    val sets by repository.observeSets(exercise.id).collectAsStateWithLifecycle(initialValue = emptyList())
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(exercise.exerciseNameSnapshot, style = MaterialTheme.typography.titleSmall)
        if (sets.isEmpty()) {
            Text("No sets recorded", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            sets.forEach { set ->
                val result = if (set.isCompleted) {
                    "${set.completedReps ?: 0} reps" +
                        if (under18) {
                            if (set.weightKilograms != null) " · load logged" else ""
                        } else {
                            set.weightKilograms?.let {
                                " × ${"%.1f".format(ProfilePreferences.displayWeight(context, it))} ${ProfilePreferences.weightLabel(context)}"
                            } ?: ""
                        }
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
    proposalRepository: TrainingAdjustmentProposalRepository,
    under18: Boolean
) {
    val items by repository.observeExercises(sessionId).collectAsStateWithLifecycle(initialValue = emptyList())
    if (items.isEmpty()) {
        Text("No exercises added to this workout yet.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        val orderedItems = items.sortedBy { it.sortOrder }
        val setSnapshots = mutableListOf<Pair<WorkoutSessionExerciseEntity, List<WorkoutSetEntity>>>()
        for (item in orderedItems) {
            key(item.id) {
                val sets by repository.observeSets(item.id).collectAsStateWithLifecycle(initialValue = emptyList())
                setSnapshots += item to sets.sortedBy { it.setNumber }
            }
        }
        val activePair = setSnapshots.firstNotNullOfOrNull { (item, sets) ->
            sets.firstOrNull { !it.isCompleted }?.let { item to it }
        }
        val latestCompletedPair = setSnapshots
            .flatMap { (item, sets) -> sets.filter { it.isCompleted && it.completedAtEpochMillis != null }.map { item to it } }
            .maxByOrNull { it.second.completedAtEpochMillis ?: 0L }
        var restCompletedForSetId by remember(sessionId) { mutableStateOf<String?>(null) }
        var editingCompletedSetId by remember(sessionId) { mutableStateOf<String?>(null) }
        val restPending = editingCompletedSetId == null && activePair != null &&
            latestCompletedPair != null && restCompletedForSetId != latestCompletedPair.second.id

        if (restPending && latestCompletedPair != null) {
            RestTimerDialog(
                completedSetId = latestCompletedPair.second.id,
                completedAtEpochMillis = latestCompletedPair.second.completedAtEpochMillis!!,
                restSeconds = latestCompletedPair.first.restSeconds,
                onRestFinished = { restCompletedForSetId = latestCompletedPair.second.id }
            )
        }

        for ((item, sets) in setSnapshots) {
            key(item.id) {
                val activeSetId = activePair
                    ?.takeIf { !restPending && editingCompletedSetId == null && it.first.id == item.id }
                    ?.second?.id
                WorkoutExerciseCard(
                    item = item,
                    sets = sets,
                    activeSetId = activeSetId,
                    editingSetId = editingCompletedSetId,
                    under18 = under18,
                    allowEditCompleted = !restPending && editingCompletedSetId == null,
                    onEditSet = { editingCompletedSetId = it },
                    onEditSaved = { editedId ->
                        restCompletedForSetId = editedId
                        editingCompletedSetId = null
                    },
                    repository = repository,
                    goalValue = goalValue,
                    workContext = workContext,
                    recoveryReadiness = recoveryReadiness,
                    currentPainReported = currentPainReported,
                    currentEnergyLevel = currentEnergyLevel,
                    currentSorenessLevel = currentSorenessLevel,
                    proposalRepository = proposalRepository
                )
            }
        }
    }
}

@Composable
private fun WorkoutExerciseCard(
    item: WorkoutSessionExerciseEntity,
    sets: List<WorkoutSetEntity>,
    activeSetId: String?,
    editingSetId: String?,
    under18: Boolean,
    allowEditCompleted: Boolean,
    onEditSet: (String) -> Unit,
    onEditSaved: (String) -> Unit,
    repository: WorkoutExerciseRepository,
    goalValue: String,
    workContext: WorkContextRules.Context,
    recoveryReadiness: RecoveryReadiness,
    currentPainReported: Boolean,
    currentEnergyLevel: Int?,
    currentSorenessLevel: Int?,
    proposalRepository: TrainingAdjustmentProposalRepository
 ) {
    val context = LocalContext.current
    val safeTargetWeightKilograms = if (under18) null else item.targetWeightKilograms
    val exerciseDetails by repository.observeExerciseDetails(item.exerciseId).collectAsStateWithLifecycle(initialValue = null)
    val programmeRows by repository.observeRecentProgrammePerformance(item.programmeExerciseId ?: "").collectAsStateWithLifecycle(initialValue = emptyList())
    val evidence = programmeRows.map { row ->
        SessionPerformanceEvidence(row.plannedSets, row.completedSets, row.repTargetsMet, currentPainReported)
    }
    var proposedLoad by rememberSaveable(item.id) { mutableStateOf("") }
    var proposalError by remember(item.id) { mutableStateOf<String?>(null) }
    var activeSetDialogVisible by rememberSaveable(item.id) { mutableStateOf(false) }
    LaunchedEffect(activeSetId) {
        activeSetDialogVisible = activeSetId != null
    }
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
    val twoSuccessfulSessions = !under18 && ProgrammeProgressionEligibility.canPrepareProposal(
        currentWeightKilograms = safeTargetWeightKilograms,
        recentSessions = progressionEvidence,
        recoveryReadiness = recoveryReadiness,
        currentPainReported = currentPainReported,
        recoveryConcernReported = RecoveryReadinessRules.hasProgressionConcern(currentEnergyLevel, currentSorenessLevel)
    )
    val exerciseBrief = WorkoutCoachingEngine.buildBrief(
        goalValue = goalValue,
        bodyGoalValue = ProfilePreferences.read(context, "body_goal", ""),
        workContext = workContext,
        recentSessions = evidence,
        recoveryReadiness = recoveryReadiness,
        currentPainReported = currentPainReported,
        currentEnergyLevel = currentEnergyLevel,
        currentSorenessLevel = currentSorenessLevel
    )
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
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
            safeTargetWeightKilograms?.let { load ->
                Text(
                    "Programme working load: ${"%.1f".format(ProfilePreferences.displayWeight(context, load))} ${ProfilePreferences.weightLabel(context)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (item.programmeExerciseId != null) {
                Text(
                    when {
                        under18 -> "Load-progression suggestions are disabled for under-18 accounts pending age-appropriate exercise safeguards."
                        currentPainReported -> "Progression paused because pain has been reported today."
                        RecoveryReadinessRules.hasProgressionConcern(currentEnergyLevel, currentSorenessLevel) -> "Progression held because today's check-in reports low energy or high soreness."
                        recoveryReadiness != RecoveryReadiness.READY -> "Complete a ready check-in before considering progression."
                        safeTargetWeightKilograms == null -> "Add a starting working load to this programme exercise before progression can be reviewed."
                        twoSuccessfulSessions -> "Two successful sessions at this programme load. A load change can be prepared for your approval."
                        else -> "Progression review needs two completed sessions meeting every prescribed set and minimum rep target at the current load."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (safeTargetWeightKilograms != null && twoSuccessfulSessions &&
                    recoveryReadiness == RecoveryReadiness.READY && !currentPainReported &&
                    !RecoveryReadinessRules.hasProgressionConcern(currentEnergyLevel, currentSorenessLevel)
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
                        val currentDisplayedLoad = ProfilePreferences.displayWeight(context, safeTargetWeightKilograms)
                        if (value == null || !value.isFinite() || value <= safeTargetWeightKilograms) {
                            proposalError = "Enter a valid load greater than ${"%.1f".format(currentDisplayedLoad)} ${ProfilePreferences.weightLabel(context)}."
                        } else {
                            scope.launch {
                                runCancellable {
                                    proposalRepository.proposeLoadIncrease(
                                        programmeExerciseId = item.programmeExerciseId,
                                        exerciseName = item.exerciseNameSnapshot,
                                        currentWeightKilograms = safeTargetWeightKilograms,
                                        proposedWeightKilograms = value,
                                        reason = "All prescribed sets and minimum reps were completed in the last two sessions at the current programme load.",
                                        recentSessions = evidence,
                                        recoveryReadiness = recoveryReadiness,
                                        currentPainReported = currentPainReported,
                                        nowEpochMillis = System.currentTimeMillis(),
                                        recoveryConcernReported = RecoveryReadinessRules.hasProgressionConcern(currentEnergyLevel, currentSorenessLevel)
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
            val completedSets = sets.filter { it.isCompleted }
            completedSets.forEach { completed ->
                if (editingSetId == completed.id) {
                    WorkoutSetEditor(
                        set = completed,
                        repository = repository,
                        targetWeightKilograms = safeTargetWeightKilograms,
                        under18 = under18,
                        onSaved = { onEditSaved(completed.id) }
                    )
                } else {
                    val loadLabel = if (under18) {
                        if (completed.weightKilograms != null) "Load logged" else "No load logged"
                    } else {
                        completed.weightKilograms?.let {
                            "${"%.1f".format(ProfilePreferences.displayWeight(context, it))} ${ProfilePreferences.weightLabel(context)}"
                        } ?: "No load logged"
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Set ${completed.setNumber} completed · ${completed.completedReps ?: "—"} reps · $loadLabel",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (allowEditCompleted) {
                            TextButton(onClick = { onEditSet(completed.id) }) { Text("Edit") }
                        }
                    }
                }
            }
            val nextIncompleteSet = sets.firstOrNull { !it.isCompleted }
            if (editingSetId == null && activeSetId != null && nextIncompleteSet?.id == activeSetId) {
                if (activeSetDialogVisible) {
                    WorkoutSetEditor(
                        set = nextIncompleteSet,
                        repository = repository,
                        targetWeightKilograms = safeTargetWeightKilograms,
                        under18 = under18,
                        onSaved = { activeSetDialogVisible = false },
                        onDismiss = { activeSetDialogVisible = false }
                    )
                } else {
                    Button(onClick = { activeSetDialogVisible = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Record set ${nextIncompleteSet.setNumber}")
                    }
                }
            } else if (nextIncompleteSet != null) {
                val waitingMessage = when {
                    editingSetId != null -> "Finish editing the completed set to resume this workout."
                    activeSetId == null -> "Rest in progress. Your next set will unlock when the timer finishes."
                    else -> "Complete the current set in the previous exercise to continue."
                }
                Text(waitingMessage, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (sets.isNotEmpty()) {
                Text("All sets complete. Exercise finished.", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun RestTimerDialog(
    completedSetId: String,
    completedAtEpochMillis: Long,
    restSeconds: Int,
    onRestFinished: () -> Unit
) {
    var nowEpochMillis by remember(completedSetId) {
        mutableStateOf(System.currentTimeMillis())
    }
    var deadlineEpochMillis by remember(completedSetId) {
        mutableStateOf(completedAtEpochMillis + restSeconds.coerceAtLeast(0) * 1_000L)
    }
    var pausedRemainingSeconds by remember(completedSetId) { mutableStateOf<Int?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(completedSetId, deadlineEpochMillis, pausedRemainingSeconds, lifecycleOwner) {
        if (pausedRemainingSeconds == null) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    nowEpochMillis = System.currentTimeMillis()
                    val remaining = ((deadlineEpochMillis - nowEpochMillis + 999L) / 1_000L)
                        .coerceAtLeast(0L).toInt()
                    if (remaining <= 0) {
                        onRestFinished()
                        break
                    }
                    delay(1_000L)
                }
            }
        }
    }

    val remainingSeconds = (pausedRemainingSeconds
        ?: ((deadlineEpochMillis - nowEpochMillis + 999L) / 1_000L).coerceAtLeast(0L).toInt())
        .coerceAtLeast(0)
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60

    AlertDialog(
        onDismissRequest = {},
        title = { Text("Rest timer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "%d:%02d".format(minutes, seconds),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    if (pausedRemainingSeconds != null) "Timer paused. Resume when you're ready."
                    else "Your next set unlocks when rest finishes. The countdown follows elapsed time if you leave the app.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (pausedRemainingSeconds == null) {
                                pausedRemainingSeconds = remainingSeconds
                            } else {
                                deadlineEpochMillis = System.currentTimeMillis() + pausedRemainingSeconds!! * 1_000L
                                pausedRemainingSeconds = null
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text(if (pausedRemainingSeconds == null) "Pause" else "Resume") }
                    OutlinedButton(
                        onClick = {
                            if (pausedRemainingSeconds == null) deadlineEpochMillis -= 15_000L
                            else pausedRemainingSeconds = (pausedRemainingSeconds!! - 15).coerceAtLeast(0)
                            nowEpochMillis = System.currentTimeMillis()
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("−15 sec") }
                    OutlinedButton(
                        onClick = {
                            if (pausedRemainingSeconds == null) deadlineEpochMillis += 15_000L
                            else pausedRemainingSeconds = pausedRemainingSeconds!! + 15
                            nowEpochMillis = System.currentTimeMillis()
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("+15 sec") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onRestFinished, modifier = Modifier.testTag("rest-timer-skip")) {
                Text("Skip rest")
            }
        }
    )
}

@Composable
private fun WorkoutSetEditor(
    set: com.yocoach.android.data.local.entity.WorkoutSetEntity,
    repository: WorkoutExerciseRepository,
    targetWeightKilograms: Double?,
    under18: Boolean = false,
    onSaved: () -> Unit = {},
    onDismiss: () -> Unit = onSaved
) {
    val context = LocalContext.current
    val imperialUnits = ProfilePreferences.usesImperial(context)
    var reps by rememberSaveable(set.id) { mutableStateOf((set.completedReps ?: set.targetReps).toString()) }
    var weight by rememberSaveable(set.id, imperialUnits, under18) {
        mutableStateOf(if (under18) "" else (set.weightKilograms ?: targetWeightKilograms)?.let {
            "%.2f".format(ProfilePreferences.displayWeight(context, it))
        } ?: "")
    }
    var error by remember(set.id) { mutableStateOf<String?>(null) }
    var isSaving by remember(set.id) { mutableStateOf(false) }
    var supervisedLoadConfirmed by rememberSaveable(set.id, under18) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun dismissEditor() {
        reps = (set.completedReps ?: set.targetReps).toString()
        weight = if (under18) "" else (set.weightKilograms ?: targetWeightKilograms)?.let {
            "%.2f".format(ProfilePreferences.displayWeight(context, it))
        } ?: ""
        supervisedLoadConfirmed = false
        error = null
        onDismiss()
    }

    fun saveSet() {
        if (isSaving) return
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
            isSaving = true
            scope.launch {
                runCancellable {
                    repository.recordSet(
                        setId = set.id,
                        completedReps = repsValue,
                        weightKilograms = weightValue,
                        perceivedEffort = set.perceivedEffort,
                        completedAtEpochMillis = System.currentTimeMillis(),
                        under18 = under18,
                        qualifiedSupervisionConfirmed = supervisedLoadConfirmed
                    )
                }.onSuccess {
                    isSaving = false
                    error = null
                    onSaved()
                }.onFailure {
                    isSaving = false
                    error = it.message ?: "Couldn't save this set."
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) dismissEditor() },
        title = { Text(if (set.isCompleted) "Edit completed set" else "Record set ${set.setNumber}") },
        text = {
            Column(
                Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Set ${set.setNumber}${if (set.isCompleted) " · Completed" else ""}", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reps,
                        onValueChange = { reps = it.filter(Char::isDigit).take(3); error = null },
                        label = { Text("Reps") },
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f).testTag("workout-set-reps-${set.id}"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it.filter { ch -> ch.isDigit() || ch == '.' }.take(7); error = null },
                        label = { Text("Weight (${ProfilePreferences.weightLabel(context)})") },
                        supportingText = { if (under18) Text("Only enter a load selected with qualified supervision.") },
                        enabled = !isSaving && (!under18 || supervisedLoadConfirmed),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                if (under18) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("A qualified adult has approved this resistance load.", modifier = Modifier.weight(1f))
                        Switch(checked = supervisedLoadConfirmed, enabled = !isSaving, onCheckedChange = {
                            supervisedLoadConfirmed = it
                            if (!it) weight = ""
                            error = null
                        })
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(enabled = !isSaving, onClick = { saveSet() }, modifier = Modifier.testTag("workout-set-complete-${set.id}")) {
                Text(when {
                    isSaving -> "Saving set…"
                    set.isCompleted -> "Update set"
                    else -> "Complete set"
                })
            }
        },
        dismissButton = { TextButton(enabled = !isSaving, onClick = { dismissEditor() }) { Text("Cancel") } }
    )
}


@Composable
private fun WorkoutCompleteDialog(
    session: WorkoutSessionEntity,
    repository: WorkoutExerciseRepository,
    under18: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val exercises by repository.observeExercises(session.id).collectAsStateWithLifecycle(emptyList())
    val completedSets = exercises.map { exercise ->
        val sets by repository.observeSets(exercise.id).collectAsStateWithLifecycle(emptyList())
        exercise to sets.filter { it.isCompleted }
    }
    val totalSets = completedSets.sumOf { it.second.size }
    val durationMinutes = com.yocoach.android.domain.training.WorkoutDurationRules.elapsedSeconds(session.startedAtEpochMillis, session.completedAtEpochMillis ?: session.startedAtEpochMillis, session.totalPausedDurationMillis) / 60L
    val weightedVolumeKilograms = completedSets.sumOf { (_, sets) ->
        sets.sumOf { set ->
            if (set.weightKilograms != null && set.completedReps != null) {
                set.weightKilograms * set.completedReps
            } else 0.0
        }
    }
    val shareSummary = buildString {
        append("Workout complete: ${session.sessionName}\n")
        append("Duration: $durationMinutes min\n")
        append("Exercises: ${exercises.size}\n")
        append("Completed sets: $totalSets\n")
        if (!under18) {
            append("Logged weighted volume: %.1f %s-reps\n".format(
                ProfilePreferences.displayWeight(context, weightedVolumeKilograms),
                ProfilePreferences.weightLabel(context)
            ))
        }
        completedSets.forEach { (exercise, sets) ->
            append("• ${exercise.exerciseNameSnapshot}: ${sets.size} of ${exercise.targetSets} sets\n")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("🎉", style = MaterialTheme.typography.displaySmall)
                Text("Workout complete", style = MaterialTheme.typography.headlineSmall)
                Text("Your session has been saved on this device.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(session.sessionName, style = MaterialTheme.typography.titleMedium)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Duration", style = MaterialTheme.typography.labelSmall)
                        Text("$durationMinutes min", style = MaterialTheme.typography.titleLarge)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Exercises", style = MaterialTheme.typography.labelSmall)
                        Text(exercises.size.toString(), style = MaterialTheme.typography.titleLarge)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Sets", style = MaterialTheme.typography.labelSmall)
                        Text(totalSets.toString(), style = MaterialTheme.typography.titleLarge)
                    }
                }
                if (!under18) {
                    Text(
                        "Logged weighted volume · %.1f %s".format(
                            ProfilePreferences.displayWeight(context, weightedVolumeKilograms),
                            ProfilePreferences.weightLabel(context)
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                completedSets.forEach { (exercise, sets) ->
                    Text(
                        "\${exercise.exerciseNameSnapshot} · \${sets.size} of \${exercise.targetSets} sets",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (totalSets == 0) {
                    Text("No completed sets were recorded for this session.")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        },
        dismissButton = {
            TextButton(
                enabled = !under18,
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareSummary)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share workout summary"))
                }
            ) { Text(if (under18) "Sharing unavailable" else "Share summary") }
        }
    )
}

private suspend fun <T> runCancellable(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (failure: Exception) {
    Result.failure(failure)
}

@Composable
private fun ProgrammeDetailsPreview(
    programmeId: String,
    repository: ProgrammeRepository,
    exerciseNames: Map<String, String>,
    under18: Boolean
) {
    val prescriptions by repository.observeExercises(programmeId)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    if (prescriptions.isEmpty()) {
        Text(
            "No exercises have been added to this programme yet.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    prescriptions.groupBy { it.dayLabel }.forEach { (dayLabel, dayExercises) ->
        Column(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(dayLabel, style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary)
            dayExercises.sortedBy { it.sortOrder }.forEach { prescription ->
                Column(
                    Modifier.fillMaxWidth().padding(start = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        exerciseNames[prescription.exerciseId] ?: "Saved exercise",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "${prescription.targetSets} sets · ${prescription.minReps}–${prescription.maxReps} reps · ${prescription.restSeconds}s rest",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!under18) {
                        prescription.targetWeightKilograms?.let { load ->
                            Text(
                                "Saved starting load: ${"%.1f".format(load)} kg",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    prescription.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                        Text(notes, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
