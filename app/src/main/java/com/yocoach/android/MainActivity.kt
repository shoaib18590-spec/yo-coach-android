package com.yocoach.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.repository.DashboardRepository
import com.yocoach.android.data.repository.DashboardSummary
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.data.auth.GoogleSignInManager
import com.yocoach.android.data.settings.Under18PrivacyGuard
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.ui.onboarding.AdultAgeGate
import com.yocoach.android.data.settings.WeeklyWorkoutPlanPreferences
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.ui.onboarding.AiConnectionSetupScreen
import com.yocoach.android.ui.onboarding.OnboardingScreen
import com.yocoach.android.domain.daily.DailyNutritionCalculator
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.delay
import com.yocoach.android.ui.coach.CoachScreen
import com.yocoach.android.ui.features.OnboardingCompleteScreen
import com.yocoach.android.ui.nutrition.NutritionScreen
import com.yocoach.android.ui.progress.ProgressScreen
import com.yocoach.android.ui.profile.ProfileScreen
import com.yocoach.android.ui.training.TrainingScreen
import com.yocoach.android.ui.health.HealthConnectStepsCard
import com.yocoach.android.ui.home.WeeklyWorkoutTrackerCard
import com.yocoach.android.ui.theme.YoCoachTheme
import com.yocoach.android.ui.theme.YoCoachCategoryColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { YoCoachTheme { YoCoachStartup() } }
    }
}

@Composable
private fun YoCoachStartup() {
    var showSplash by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1_250L)
        showSplash = false
    }
    if (showSplash) {
        Box(
            modifier = Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("startup-splash"),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.yo_coach_splash),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    } else {
        YoCoachApp()
    }
}

@Composable
private fun YoCoachApp() {
    val appContext = LocalContext.current.applicationContext
    var age by rememberSaveable { mutableStateOf(ProfilePreferences.read(appContext, "age")) }
    var guardianReviewAcknowledged by rememberSaveable {
        mutableStateOf(ProfilePreferences.readFlag(appContext, "guardian_review_acknowledged"))
    }
    var onboardingCompleted by rememberSaveable {
        mutableStateOf(ProfilePreferences.readFlag(appContext, "onboarding_completed"))
    }
    var showOnboardingComplete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(age) {
        if (AgeEligibility.isUnder18(age)) {
            Under18PrivacyGuard.enforce(appContext)
            GoogleSignInManager.signOut(appContext)
        }
    }
    if (!onboardingCompleted) {
        OnboardingScreen(
            onComplete = {
                ProfilePreferences.save(appContext, emptyMap(), mapOf("onboarding_completed" to true))
                age = ProfilePreferences.read(appContext, "age")
                guardianReviewAcknowledged = ProfilePreferences.readFlag(appContext, "guardian_review_acknowledged")
                if (AgeEligibility.isUnder18(age)) Under18PrivacyGuard.enforce(appContext)
                onboardingCompleted = true
                showOnboardingComplete = true
            }
        )
        return
    }

    if (showOnboardingComplete) {
        OnboardingCompleteScreen(onStartJourney = { showOnboardingComplete = false })
        return
    }

    if (!AgeEligibility.canEnterApp(age, guardianReviewAcknowledged)) {
        AdultAgeGate(initialAge = age) { confirmedAge, guardianConfirmed ->
            age = confirmedAge.toString()
            guardianReviewAcknowledged = guardianConfirmed
            ProfilePreferences.save(
                appContext,
                mapOf("age" to age),
                mapOf("guardian_review_acknowledged" to guardianConfirmed)
            )
            if (AgeEligibility.isUnder18(age)) Under18PrivacyGuard.enforce(appContext)
        }
        return
    }

    var aiSetupCompleted by rememberSaveable {
        mutableStateOf(AiConnectionPreferences.isSetupCompleted(appContext))
    }
    if (!aiSetupCompleted && !AgeEligibility.isUnder18(age)) {
        AiConnectionSetupScreen(
            automaticFallbackInitiallyEnabled = AiConnectionPreferences.automaticFallbackEnabled(appContext),
            onContinue = { automaticFallback ->
                AiConnectionPreferences.saveSetup(appContext, automaticFallback)
                aiSetupCompleted = true
            }
        )
        return
    }

    AppNavigation(
        homeContent = { openFeature -> HomeScreen(onOpenFeature = openFeature) },
        trainContent = { programmeId, programmeDay, exerciseId, openFeature, onDirtyStateChanged -> TrainingScreen(onOpenFeature = openFeature, initialProgrammeId = programmeId, initialProgrammeDay = programmeDay, initialExerciseId = exerciseId, onDirtyStateChanged = onDirtyStateChanged) },
        nutritionContent = { initialMealName, quickAction, onExit, onDirtyStateChanged -> NutritionScreen(initialFoodName = initialMealName, initialQuickAction = quickAction, onExit = onExit, onDirtyStateChanged = onDirtyStateChanged) },
        progressContent = { onExit, onDirtyStateChanged -> ProgressScreen(onExit = onExit, onDirtyStateChanged = onDirtyStateChanged) },
        profileContent = { openFeature, onDirtyStateChanged ->
            ProfileScreen(onOpenFeature = openFeature, onAgeSaved = { updatedAge ->
                if (updatedAge != age) {
                    guardianReviewAcknowledged = false
                    ProfilePreferences.save(
                        appContext,
                        emptyMap(),
                        mapOf("guardian_review_acknowledged" to false)
                    )
                }
                age = updatedAge
            }, onDirtyStateChanged = onDirtyStateChanged)
        },
        coachContent = { topic, openSuggestedTopics, openFeature, openPlanApprovals, openWeeklyReview ->
            CoachScreen(
                initialTopic = topic,
                onOpenSuggestedTopics = openSuggestedTopics,
                showConnections = true,
                showConversation = false,
                onOpenChat = { openFeature(AppRoutes.COACH_CHAT) },
                onOpenPlanApprovals = openPlanApprovals,
                onOpenWeeklyReview = openWeeklyReview
            )
        },
        onResetComplete = {
            age = ""
            guardianReviewAcknowledged = false
            onboardingCompleted = false
            aiSetupCompleted = false
        }
    )
}

@Composable
private fun HomeScreen(onOpenFeature: (String) -> Unit) {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val dashboardWidgetPreferences = remember(context) {
        context.getSharedPreferences("yo_coach_dashboard", android.content.Context.MODE_PRIVATE)
    }
    val dashboardWidgetKeys = listOf("training", "nutrition", "hydration", "steps", "progress")
    var dashboardWidgetVisibility by remember {
        mutableStateOf(dashboardWidgetKeys.associateWith { dashboardWidgetPreferences.getBoolean("show_" + it, true) })
    }
    androidx.compose.runtime.DisposableEffect(dashboardWidgetPreferences) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key != null && key.startsWith("show_")) {
                dashboardWidgetVisibility = dashboardWidgetKeys.associateWith {
                    dashboardWidgetPreferences.getBoolean("show_" + it, true)
                }
            }
        }
        dashboardWidgetPreferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { dashboardWidgetPreferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    // Refresh the local date periodically so an app left open across midnight or a
    // device time-zone change stops observing yesterday's daily records.
    var today by remember { mutableStateOf(LocalDate.now().toString()) }
    LaunchedEffect(Unit) {
        while (true) {
            val currentDate = LocalDate.now().toString()
            if (today != currentDate) today = currentDate
            delay(60_000L)
        }
    }

    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val dashboardFlow = remember(database, today, under18) {
        DashboardRepository(database).observe(today, includePersonalMetrics = !under18)
    }
    val dashboard by dashboardFlow.collectAsState(initial = DashboardSummary.empty())
    val currentDate = remember(today) { LocalDate.parse(today) }
    val weekStart = remember(currentDate) {
        currentDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
    val weekEnd = weekStart.plusDays(6)
    val weeklySessionsFlow = remember(database, weekStart) {
        database.workoutSessionDao().observeBetweenDates(weekStart.toString(), weekEnd.toString())
    }
    val weeklySessions by weeklySessionsFlow.collectAsState(initial = emptyList())
    var plannedWorkoutDates by remember(context) {
        mutableStateOf(WeeklyWorkoutPlanPreferences.plannedDates(context))
    }
    val nutrition = DailyNutritionCalculator.calculate(if (under18) emptyList() else dashboard.foodEntries)
    val completedWorkouts = dashboard.workoutSessions.count { it.status == "COMPLETED" }
    val activeWorkouts = dashboard.workoutSessions.count { it.status == "IN_PROGRESS" }
    val mainGoal = ProfilePreferences.read(context, "goal", "General fitness")
    val targetWeight = if (under18) "" else ProfilePreferences.read(context, "target_weight")
    val targetSessions = if (under18) "" else ProfilePreferences.read(context, "target_sessions_per_week")

    val recoverySummary = dashboard.latestRecovery?.let { checkIn ->
        buildString {
            append(checkIn.readiness.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() })
            checkIn.energyLevel?.let { append(" · Energy $it/5") }
            checkIn.sorenessLevel?.let { append(" · Soreness $it/5") }
            checkIn.stressLevel?.let { append(" · Stress $it/5") }
            if (checkIn.painReported) append(" · Pain reported")
            append(" · ${checkIn.localDate}")
        }
    } ?: "No recovery check-in yet. Add one to help your coach understand how you're feeling."

    val measurementSummary = dashboard.latestMeasurement?.let {
        val label = it.measurementType.replace('_', ' ').lowercase().replaceFirstChar { char -> char.uppercase() }
        "$label · ${"%.1f".format(it.valueCentimetres)} cm · ${it.localDate}"
    } ?: "No body measurements recorded yet."

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("YO! COACH", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Your day. Your progress.", style = MaterialTheme.typography.headlineMedium)
        Text(today, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.OutlinedButton(
                onClick = { onOpenFeature(AppRoutes.HOME_STATS) },
                modifier = Modifier.weight(1f).testTag("home-open-stats")
            ) { Text("Home stats") }
            androidx.compose.material3.OutlinedButton(
                onClick = { onOpenFeature(AppRoutes.RECOVERY_CHECK_IN) },
                modifier = Modifier.weight(1f).testTag("home-open-recovery")
            ) { Text("Recovery") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            androidx.compose.material3.TextButton(
                onClick = { onOpenFeature(AppRoutes.WORKOUT_CALENDAR) },
                modifier = Modifier.weight(1f).testTag("home-open-calendar")
            ) { Text("Calendar") }
            androidx.compose.material3.TextButton(
                onClick = { onOpenFeature(AppRoutes.WORKOUT_HISTORY) },
                modifier = Modifier.weight(1f).testTag("home-open-history")
            ) { Text("History") }
            androidx.compose.material3.TextButton(
                onClick = { onOpenFeature(AppRoutes.EXERCISE_LIBRARY) },
                modifier = Modifier.weight(1f).testTag("home-open-exercises")
            ) { Text("Exercises") }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Ready when you are", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Pick up your current programme or start a session. Your sets are saved on this device as you train.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.material3.Button(
                    onClick = { onOpenFeature(AppRoutes.TRAIN) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) { Text("Open Train") }
            }
        }

        WeeklyWorkoutTrackerCard(
            today = currentDate,
            weekStart = weekStart,
            sessions = weeklySessions,
            plannedDates = plannedWorkoutDates,
            targetSessions = targetSessions.toIntOrNull(),
            onTogglePlan = { date ->
                plannedWorkoutDates = WeeklyWorkoutPlanPreferences.toggle(context, date)
            }
        )

        if (dashboardWidgetVisibility["nutrition"] != false) {
            if (under18) {
                DashboardCard("Food diary", "Meal journaling is available in Nutrition. Calorie and macro totals are not displayed in under-18 mode.")
            } else {
                DashboardCard("Today's nutrition", "${nutrition.energyKcal.toInt()} kcal logged · Protein ${nutrition.proteinGrams.toInt()} g · Carbs ${nutrition.carbohydrateGrams.toInt()} g · Fat ${nutrition.fatGrams.toInt()} g")
            }
        }
        if (dashboardWidgetVisibility["training"] != false) {
            DashboardCard("Training today", "${completedWorkouts} completed · ${activeWorkouts} in progress · ${dashboard.workoutSessions.size} sessions total")
        }
        if (dashboardWidgetVisibility["steps"] != false) {
            if (under18) {
                DashboardCard("Steps", "Samsung Health step syncing is unavailable in under-18 mode.")
            } else {
                HealthConnectStepsCard(compact = true)
            }
        }
        if (dashboardWidgetVisibility["hydration"] != false) {
            DashboardCard("Hydration", "${dashboard.waterMillilitres} ml water logged today")
        }
        if (!under18 && dashboardWidgetVisibility["progress"] != false) {
            DashboardCard("Latest body weight", dashboard.latestWeight?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it.weightKilograms))} ${ProfilePreferences.weightLabel(context)} · ${it.localDate}" } ?: "Add your first weigh-in in Progress.")
            DashboardCard("Latest body measurement", measurementSummary)
            DashboardCard("Latest recovery check-in", recoverySummary)
        }

        DashboardCard("Your current targets", if (under18) mainGoal else buildString { append(mainGoal); if (targetWeight.isNotBlank()) append(" · Target weight " + (targetWeight.toDoubleOrNull()?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it))} ${ProfilePreferences.weightLabel(context)}" } ?: "${targetWeight} kg")); if (targetSessions.isNotBlank()) append(" · ${targetSessions} workouts per week") })

        Text("Your coach", style = MaterialTheme.typography.titleLarge)
        if (under18) {
            DashboardCard("A safe start", "Focus on enjoyable activity, learning skills and building confidence. Involve a parent or guardian in exercise and wellbeing decisions.")
            Text("Your coach notes stay on this device. External AI providers and personal-data sharing are unavailable in under-18 mode.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            DashboardCard("Built around real life", "Your routines, shift patterns and recovery will help the coach understand the context behind your progress.")
            Text("Your daily logs are stored on this device. AI coaching will be connected only after provider, privacy and safety checks are complete.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("Explore features", style = MaterialTheme.typography.titleLarge)
        val dashboardShortcuts = listOf(
            "Quick log" to AppRoutes.QUICK_LOG,
            "Personal records" to AppRoutes.PERSONAL_RECORDS,
            "Help & support" to AppRoutes.HELP_SUPPORT,
            "Programmes" to AppRoutes.PROGRAMMES,
            "Meal planner" to AppRoutes.MEAL_PLANNER,
            "Nutrition summary" to AppRoutes.NUTRITION_SUMMARY,
            "Nutrition insights" to AppRoutes.NUTRITION_INSIGHTS,
            "Strength progress" to AppRoutes.STRENGTH_PROGRESS,
            "Training analysis" to AppRoutes.TRAINING_ANALYSIS,
            "Measurements" to AppRoutes.MEASUREMENTS,
            "Progress photos" to AppRoutes.PROGRESS_PHOTOS,
            "Body composition" to AppRoutes.BODY_COMPOSITION,
            "Plan approvals" to AppRoutes.PLAN_APPROVAL,
            "Progression assistant" to AppRoutes.PROGRESSION_ASSISTANT,
            "Weekly coach review" to AppRoutes.WEEKLY_COACH_REVIEW,
            "Home widgets" to AppRoutes.HOME_WIDGETS,
            "Tips & guidance" to AppRoutes.TIPS_GUIDANCE,
            "Achievements" to AppRoutes.ACHIEVEMENTS,
            "Rewards" to AppRoutes.REWARDS,
            "What's new" to AppRoutes.WHATS_NEW,
            "Rate the app" to AppRoutes.RATE_APP
        )
        dashboardShortcuts.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { (label, destination) ->
                    androidx.compose.material3.OutlinedButton(
                        onClick = { onOpenFeature(destination) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 2)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

    }
}

@Composable
private fun DashboardCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
