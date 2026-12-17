package com.yocoach.android

import android.os.Bundle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.yocoach.android.data.healthconnect.SamsungHealthStepsRepository
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.DisposableEffect
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.HealthConnectClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.repository.DashboardRepository
import com.yocoach.android.data.repository.DashboardSummary
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.data.settings.Under18PrivacyGuard
import com.yocoach.android.ui.onboarding.AdultAgeGate
import com.yocoach.android.ui.onboarding.FirstRunOnboarding
import com.yocoach.android.domain.daily.DailyNutritionCalculator
import com.yocoach.android.domain.eligibility.AgeEligibility
import java.time.LocalDate
import java.time.DayOfWeek
import kotlinx.coroutines.delay
import com.yocoach.android.ui.coach.CoachScreen
import com.yocoach.android.ui.nutrition.NutritionScreen
import com.yocoach.android.ui.progress.ProgressScreen
import com.yocoach.android.ui.profile.ProfileScreen
import com.yocoach.android.ui.training.TrainingScreen
import com.yocoach.android.ui.theme.YoCoachTheme

private data class AppDestination(val label: String, val icon: ImageVector)
private data class WeeklyWorkoutDay(val label: String, val status: String)

private val destinations = listOf(
    AppDestination("Home", Icons.Filled.Home),
    AppDestination("Train", Icons.Filled.FitnessCenter),
    AppDestination("Nutrition", Icons.Filled.Restaurant),
    AppDestination("Progress", Icons.Filled.Assessment),
    AppDestination("Profile", Icons.Filled.Person),
    AppDestination("Coach", Icons.Filled.Chat)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (AgeEligibility.isUnder18(ProfilePreferences.read(applicationContext, "age"))) {
            Under18PrivacyGuard.enforce(applicationContext)
        }
        setContent { YoCoachTheme { YoCoachApp() } }
    }
}

@Composable
private fun YoCoachApp() {
    val context = LocalContext.current
    var age by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "age")) }
    var ageEligibilityConfirmed by rememberSaveable {
        mutableStateOf(
            AgeEligibility.canEnterApp(age, ProfilePreferences.readFlag(context, "guardian_review_acknowledged"))
        )
    }
    var onboardingCompleted by rememberSaveable {
        mutableStateOf(ProfilePreferences.read(context, "onboarding_completed") == "true")
    }
    if (!ageEligibilityConfirmed) {
        AdultAgeGate(onAgeConfirmed = { confirmedAge, guardianReviewConfirmed ->
            age = confirmedAge.toString()
            ProfilePreferences.save(
                context,
                mapOf("age" to age),
                mapOf("guardian_review_acknowledged" to guardianReviewConfirmed)
            )
            if (AgeEligibility.isUnder18(age)) Under18PrivacyGuard.enforce(context)
            ageEligibilityConfirmed = true
        })
        return
    }
    if (!onboardingCompleted) {
        FirstRunOnboarding(age = age.toIntOrNull() ?: AgeEligibility.MINIMUM_AGE) {
            onboardingCompleted = true
        }
        return
    }

    var selectedDestination by rememberSaveable { mutableIntStateOf(0) }
    val destinationStateHolder = rememberSaveableStateHolder()
    Scaffold(
        bottomBar = {
            NavigationBar {
                destinations.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selectedDestination == index,
                        onClick = { selectedDestination = index },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            destinationStateHolder.SaveableStateProvider("$age:$selectedDestination") {
                when (selectedDestination) {
                    0 -> HomeScreen()
                    1 -> TrainingScreen()
                    2 -> NutritionScreen()
                    3 -> ProgressScreen()
                    4 -> ProfileScreen(
                        onAgeSaved = { updatedAge -> age = updatedAge },
                        onDataReset = {
                            listOf(0, 1, 2, 3, 4, 5).forEach { index ->
                                destinationStateHolder.removeState("$age:$index")
                            }
                            age = ""
                            ageEligibilityConfirmed = false
                            onboardingCompleted = false
                            selectedDestination = 0
                        }
                    )
                    else -> CoachScreen()
                }
            }
        }
    }
}

@Composable
private fun HomeScreen() {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }

    // Refresh the local date periodically so an app left open across midnight or a
    // device time-zone change stops observing yesterday's daily records.
    var today by remember { mutableStateOf(LocalDate.now().toString()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val currentDate = LocalDate.now().toString()
                if (today != currentDate) today = currentDate
                delay(60_000L)
            }
        }
    }

    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val todayDate = LocalDate.parse(today)
    val weekStart = todayDate.with(DayOfWeek.MONDAY)
    val dashboardFlow = remember(database, today, under18) {
        DashboardRepository(database).observe(today, includePersonalMetrics = !under18)
    }
    val dashboard by dashboardFlow.collectAsStateWithLifecycle(initialValue = DashboardSummary.empty())
    val workoutDayStatuses by remember(database, weekStart) {
        database.workoutSessionDao().observeDayStatuses(weekStart.toString(), weekStart.plusDays(6).toString())
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val nutrition = DailyNutritionCalculator.calculate(if (under18) emptyList() else dashboard.foodEntries)
    val completedWorkouts = dashboard.workoutSessions.count { it.status == "COMPLETED" }
    val activeWorkouts = dashboard.workoutSessions.count { it.status == "IN_PROGRESS" }
    val countedSessions = dashboard.workoutSessions.count { it.status != "CANCELLED" }
    val mainGoal = ProfilePreferences.read(context, "goal", "General fitness")
    val targetWeight = if (under18) "" else ProfilePreferences.read(context, "target_weight")
    val targetSessions = if (under18) "" else ProfilePreferences.read(context, "target_sessions_per_week")
    val plannedWorkoutDays = ProfilePreferences.read(context, "workout_days")
        .split(",").map { it.trim() }.filter { it in setOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN") }.toSet()
    val weeklyWorkoutDays = (0..6).map { offset ->
        val date = weekStart.plusDays(offset.toLong())
        val dayKey = when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> "MON"
            DayOfWeek.TUESDAY -> "TUE"
            DayOfWeek.WEDNESDAY -> "WED"
            DayOfWeek.THURSDAY -> "THU"
            DayOfWeek.FRIDAY -> "FRI"
            DayOfWeek.SATURDAY -> "SAT"
            DayOfWeek.SUNDAY -> "SUN"
        }
        val daySessions = workoutDayStatuses.filter { it.localDate == date.toString() }
        val status = when {
            daySessions.any { it.status == "COMPLETED" } -> "DONE"
            daySessions.any { it.status == "IN_PROGRESS" } -> "ACTIVE"
            dayKey in plannedWorkoutDays && date.isBefore(todayDate) -> "MISSED"
            dayKey in plannedWorkoutDays && date.isAfter(todayDate) -> "PLANNED"
            dayKey in plannedWorkoutDays -> "DUE"
            else -> "REST"
        }
        WeeklyWorkoutDay(date.dayOfWeek.name.take(3), status)
    }
    val dueWorkoutDays = weeklyWorkoutDays.filterIndexed { index, _ ->
        val date = weekStart.plusDays(index.toLong())
        weeklyWorkoutDays.isNotEmpty() && plannedWorkoutDays.isNotEmpty() && !date.isAfter(todayDate) &&
            (when (date.dayOfWeek) {
                DayOfWeek.MONDAY -> "MON"
                DayOfWeek.TUESDAY -> "TUE"
                DayOfWeek.WEDNESDAY -> "WED"
                DayOfWeek.THURSDAY -> "THU"
                DayOfWeek.FRIDAY -> "FRI"
                DayOfWeek.SATURDAY -> "SAT"
                DayOfWeek.SUNDAY -> "SUN"
            }) in plannedWorkoutDays
    }
    val completedPlannedDays = dueWorkoutDays.count { it.status == "DONE" }
    val weeklyCompletion = if (dueWorkoutDays.isEmpty()) 0f else completedPlannedDays.toFloat() / dueWorkoutDays.size.toFloat()

    val recoverySummary = dashboard.latestRecovery?.let { checkIn ->
        buildString {
            append(checkIn.readiness.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() })
            checkIn.energyLevel?.let { append(" · Energy $it/5") }
            checkIn.sorenessLevel?.let { append(" · Soreness $it/5") }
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
        WeeklyWorkoutTracker(days = weeklyWorkoutDays, plannedDayCount = plannedWorkoutDays.size, dueDayCount = dueWorkoutDays.size, completedDayCount = completedPlannedDays, completion = weeklyCompletion)

        if (under18) {
            DashboardCard("Food diary", "${dashboard.foodEntryCount} food entries logged today")
        } else {
            DashboardCard("Today's nutrition", "${nutrition.energyKcal.toInt()} kcal logged · Protein ${nutrition.proteinGrams.toInt()} g · Carbs ${nutrition.carbohydrateGrams.toInt()} g · Fat ${nutrition.fatGrams.toInt()} g")
        }
        DashboardCard("Training today", "${completedWorkouts} completed · ${activeWorkouts} in progress · ${countedSessions} sessions")
        if (AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))) {
            DashboardCard("Steps", "Step syncing is not available for under-18 accounts until the privacy and consent safeguards are complete.")
        } else {
            SamsungHealthStepsCard()
        }
        DashboardCard("Hydration", "${dashboard.waterMillilitres} ml water logged today")
        if (!under18) {
            DashboardCard("Latest body weight", dashboard.latestWeight?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it.weightKilograms))} ${ProfilePreferences.weightLabel(context)} · ${it.localDate}" } ?: "Add your first weigh-in in Progress.")
            DashboardCard("Latest body measurement", measurementSummary)
        }
        if (!under18) DashboardCard("Latest recovery check-in", recoverySummary)
        DashboardCard("Your current targets", buildString { append(mainGoal); if (targetWeight.isNotBlank()) append(" · Target weight " + (targetWeight.toDoubleOrNull()?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it))} ${ProfilePreferences.weightLabel(context)}" } ?: "${targetWeight} kg")); if (targetSessions.isNotBlank()) append(" · ${targetSessions} workouts per week") })

        Text("Your coach", style = MaterialTheme.typography.titleLarge)
        if (under18) {
            DashboardCard("A safe start", "Focus on enjoyable activity, learning skills and building confidence. Involve a parent or guardian in exercise and wellbeing decisions.")
            Text("Your coach notes stay on this device. AI coaching and personal-data sharing are unavailable in under-18 mode.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            DashboardCard("Built around real life", "Your training preferences and routines can help you reflect on your progress.")
            Text("Your daily logs are stored on this device. AI coaching will be connected only after provider, privacy and safety checks are complete.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}


@Composable
private fun WeeklyWorkoutTracker(
    days: List<WeeklyWorkoutDay>,
    plannedDayCount: Int,
    dueDayCount: Int,
    completedDayCount: Int,
    completion: Float
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("This week's workouts", style = MaterialTheme.typography.titleMedium)
            when {
                plannedDayCount == 0 -> {
                    Text("Choose your usual workout days in Profile to track completed and missed sessions.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                dueDayCount == 0 -> {
                    Text("Your planned workout days are later this week.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> {
                    Text("$completedDayCount of $dueDayCount planned days completed · ${(completion * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium)
                    Box(Modifier.fillMaxWidth().height(8.dp).background(MaterialTheme.colorScheme.surface, CircleShape)) {
                        Box(Modifier.fillMaxWidth(completion.coerceIn(0f, 1f)).height(8.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape))
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                days.forEach { day ->
                    val background = when (day.status) {
                        "DONE" -> Color(0xFF1B5E20)
                        "ACTIVE" -> Color(0xFFE65100)
                        "MISSED" -> Color(0xFFB71C1C)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val symbol = when (day.status) {
                        "DONE" -> "✓"
                        "ACTIVE" -> "…"
                        "MISSED" -> "×"
                        "PLANNED", "DUE" -> "○"
                        else -> "·"
                    }
                    val spokenDay = when (day.label) {
                        "MON" -> "Monday"
                        "TUE" -> "Tuesday"
                        "WED" -> "Wednesday"
                        "THU" -> "Thursday"
                        "FRI" -> "Friday"
                        "SAT" -> "Saturday"
                        "SUN" -> "Sunday"
                        else -> day.label
                    }
                    val spokenStatus = when (day.status) {
                        "DONE" -> "completed workout"
                        "ACTIVE" -> "workout in progress"
                        "MISSED" -> "missed planned workout"
                        "PLANNED" -> "planned workout day, upcoming"
                        "DUE" -> "planned workout day, due today"
                        else -> "rest day"
                    }
                    Card(
                        modifier = Modifier.weight(1f).semantics {
                            contentDescription = "$spokenDay, $spokenStatus"
                        },
                        colors = CardDefaults.cardColors(containerColor = background)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(day.label, style = MaterialTheme.typography.labelSmall)
                            Text(symbol, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
            Text("Green = completed · Orange = incomplete or in progress · Red = missed · Grey = rest or upcoming",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SamsungHealthStepsCard() {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val sdkStatus = remember(context) { SamsungHealthStepsRepository.sdkStatus(context) }
    val client = remember(context, sdkStatus) { SamsungHealthStepsRepository.client(context) }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    var permissionGranted by remember { mutableStateOf(false) }
    var stepCount by remember { mutableStateOf<Long?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    suspend fun refreshSteps() {
        if (client == null) return
        try {
            permissionGranted = SamsungHealthStepsRepository.hasPermission(client)
            if (permissionGranted) {
                stepCount = SamsungHealthStepsRepository.readTodaySteps(client)
                errorMessage = null
            } else {
                stepCount = null
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SecurityException) {
            permissionGranted = false
            stepCount = null
            errorMessage = "Health Connect access was revoked. Reconnect to read steps."
        } catch (_: Exception) {
            stepCount = null
            errorMessage = "Couldn't read Samsung Health steps. Check Health Connect and try again."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { grantedPermissions ->
        scope.launch {
            permissionGranted = SamsungHealthStepsRepository.readStepsPermission in grantedPermissions
            if (permissionGranted) refreshSteps() else {
                stepCount = null
                errorMessage = "Step access wasn't granted. You can connect later in Yo! Coach."
            }
        }
    }

    DisposableEffect(lifecycleOwner, client) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                scope.launch { refreshSteps() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Samsung Health steps", style = MaterialTheme.typography.titleMedium)
            when {
                sdkStatus == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> {
                    Text("Health Connect needs to be installed or updated on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    androidx.compose.material3.Button(onClick = {
                        uriHandler.openUri("https://play.google.com/store/apps/details?id=com.google.android.apps.healthdata")
                    }) { Text("Get Health Connect") }
                }
                sdkStatus != HealthConnectClient.SDK_AVAILABLE || client == null -> {
                    Text("Health Connect isn't available on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                !permissionGranted -> {
                    Text("Yo! Coach reads only your daily step total from Samsung Health through Health Connect. It does not read sleep data or write health records.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    androidx.compose.material3.Button(onClick = {
                        permissionLauncher.launch(setOf(SamsungHealthStepsRepository.readStepsPermission))
                    }) { Text("Connect Samsung Health") }
                }
                else -> {
                    Text(
                        stepCount?.let { if (it == 0L) "No Samsung Health steps synced today" else "${it} steps today" } ?: "Reading today's steps…",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    androidx.compose.material3.TextButton(onClick = { scope.launch { refreshSteps() } }) { Text("Refresh steps") }
                }
            }
            errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Text("Only Samsung Health-origin step records are included. If today's total is missing, check that Samsung Health is syncing steps to Health Connect.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DashboardCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
