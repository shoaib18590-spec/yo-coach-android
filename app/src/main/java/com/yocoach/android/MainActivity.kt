package com.yocoach.android

import android.os.Bundle
import kotlinx.coroutines.launch
import com.yocoach.android.data.healthconnect.SamsungHealthStepsRepository
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.LifecycleEventObserver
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.repository.DashboardRepository
import com.yocoach.android.data.repository.DashboardSummary
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.ui.onboarding.AdultAgeGate
import com.yocoach.android.ui.onboarding.FirstRunOnboarding
import com.yocoach.android.domain.daily.DailyNutritionCalculator
import com.yocoach.android.domain.eligibility.AgeEligibility
import java.time.LocalDate
import kotlinx.coroutines.delay
import com.yocoach.android.ui.coach.CoachScreen
import com.yocoach.android.ui.nutrition.NutritionScreen
import com.yocoach.android.ui.progress.ProgressScreen
import com.yocoach.android.ui.profile.ProfileScreen
import com.yocoach.android.ui.training.TrainingScreen
import com.yocoach.android.ui.theme.YoCoachTheme

private data class AppDestination(val label: String, val icon: ImageVector)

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
        setContent { YoCoachTheme { YoCoachApp() } }
    }
}

@Composable
private fun YoCoachApp() {
    val context = LocalContext.current
    var age by rememberSaveable { mutableStateOf(ProfilePreferences.read(context, "age")) }
    var ageEligibilityConfirmed by rememberSaveable { mutableStateOf(AgeEligibility.isEligible(age)) }
    var onboardingCompleted by rememberSaveable {
        mutableStateOf(ProfilePreferences.read(context, "onboarding_completed") == "true")
    }
    if (!ageEligibilityConfirmed) {
        AdultAgeGate(onAgeConfirmed = { confirmedAge ->
            age = confirmedAge.toString()
            ProfilePreferences.save(context, mapOf("age" to age), emptyMap())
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
            when (selectedDestination) {
                0 -> HomeScreen()
                1 -> TrainingScreen()
                2 -> NutritionScreen()
                3 -> ProgressScreen()
                4 -> ProfileScreen()
                else -> CoachScreen()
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
    LaunchedEffect(Unit) {
        while (true) {
            val currentDate = LocalDate.now().toString()
            if (today != currentDate) today = currentDate
            delay(60_000L)
        }
    }

    val dashboardFlow = remember(database, today) { DashboardRepository(database).observe(today) }
    val dashboard by dashboardFlow.collectAsState(initial = DashboardSummary.empty())
    val nutrition = DailyNutritionCalculator.calculate(dashboard.foodEntries)
    val completedWorkouts = dashboard.workoutSessions.count { it.status == "COMPLETED" }
    val activeWorkouts = dashboard.workoutSessions.count { it.status == "IN_PROGRESS" }
    val mainGoal = ProfilePreferences.read(context, "goal", "General fitness")
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val targetWeight = if (under18) "" else ProfilePreferences.read(context, "target_weight")
    val targetSessions = ProfilePreferences.read(context, "target_sessions_per_week")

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

        if (under18) {
            DashboardCard("Food diary", "${dashboard.foodEntries.size} food entries logged today")
        } else {
            DashboardCard("Today's nutrition", "${nutrition.energyKcal.toInt()} kcal logged · Protein ${nutrition.proteinGrams.toInt()} g · Carbs ${nutrition.carbohydrateGrams.toInt()} g · Fat ${nutrition.fatGrams.toInt()} g")
        }
        DashboardCard("Training today", "${completedWorkouts} completed · ${activeWorkouts} in progress · ${dashboard.workoutSessions.size} sessions total")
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
        DashboardCard("Latest recovery check-in", recoverySummary)
        DashboardCard("Your current targets", buildString { append(mainGoal); if (targetWeight.isNotBlank()) append(" · Target weight " + (targetWeight.toDoubleOrNull()?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it))} ${ProfilePreferences.weightLabel(context)}" } ?: "${targetWeight} kg")); if (targetSessions.isNotBlank()) append(" · ${targetSessions} workouts per week") })

        Text("Your coach", style = MaterialTheme.typography.titleLarge)
        DashboardCard("Built around real life", "Your routines, shift patterns and recovery will help the coach understand the context behind your progress.")
        Text("Your daily logs are stored on this device. AI coaching will be connected only after provider, privacy and safety checks are complete.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
