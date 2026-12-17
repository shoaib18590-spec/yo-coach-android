package com.yocoach.android

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import com.yocoach.android.domain.progress.WeeklyWorkoutDayStatus
import com.yocoach.android.domain.progress.WeeklyWorkoutStatusRules
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.repository.DashboardRepository
import com.yocoach.android.data.repository.DashboardSummary
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.ui.onboarding.AiConnectionSetupScreen
import com.yocoach.android.ui.onboarding.OnboardingScreen
import com.yocoach.android.domain.daily.DailyNutritionCalculator
import java.time.LocalDate
import kotlinx.coroutines.delay
import com.yocoach.android.ui.coach.CoachScreen
import com.yocoach.android.ui.nutrition.NutritionScreen
import com.yocoach.android.ui.progress.ProgressScreen
import com.yocoach.android.ui.profile.ProfileScreen
import com.yocoach.android.ui.training.TrainingScreen
import com.yocoach.android.ui.health.HealthConnectStepsCard
import com.yocoach.android.ui.theme.YoCoachTheme

private data class AppDestination(val label: String, val icon: ImageVector, val selectedColor: Color)

private val destinations = listOf(
    AppDestination("Home", Icons.Filled.Home, Color(0xFFD8B45A)),
    AppDestination("Train", Icons.Filled.FitnessCenter, Color(0xFF69B982)),
    AppDestination("Nutrition", Icons.Filled.Restaurant, Color(0xFFE6A15A)),
    AppDestination("Progress", Icons.Filled.Assessment, Color(0xFF75A9E8)),
    AppDestination("Profile", Icons.Filled.Person, Color(0xFFB59AE8)),
    AppDestination("Coach", Icons.Filled.Chat, Color(0xFF62C7C0))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { YoCoachTheme { YoCoachApp() } }
    }
}

@Composable
private fun YoCoachApp() {
    val appContext = LocalContext.current.applicationContext
    var onboardingCompleted by rememberSaveable {
        mutableStateOf(
            ProfilePreferences.readFlag(appContext, "onboarding_completed") &&
                ProfilePreferences.read(appContext, "age").toIntOrNull()?.let { it in 18..120 } == true
        )
    }
    if (!onboardingCompleted) {
        OnboardingScreen(
            onComplete = {
                ProfilePreferences.save(appContext, emptyMap(), mapOf("onboarding_completed" to true))
                onboardingCompleted = true
            }
        )
        return
    }

    var aiSetupCompleted by rememberSaveable {
        mutableStateOf(AiConnectionPreferences.isSetupCompleted(appContext))
    }
    if (!aiSetupCompleted) {
        AiConnectionSetupScreen(
            automaticFallbackInitiallyEnabled = AiConnectionPreferences.automaticFallbackEnabled(appContext),
            onContinue = { automaticFallback ->
                AiConnectionPreferences.saveSetup(appContext, automaticFallback)
                aiSetupCompleted = true
            }
        )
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
                        label = { Text(destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = destination.selectedColor,
                            selectedTextColor = destination.selectedColor,
                            indicatorColor = destination.selectedColor.copy(alpha = 0.14f)
                        )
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
    val allWorkoutSessions by database.workoutSessionDao().observeAll().collectAsState(initial = emptyList())
    val nutrition = DailyNutritionCalculator.calculate(dashboard.foodEntries)
    val completedWorkouts = dashboard.workoutSessions.count { it.status == "COMPLETED" }
    val activeWorkouts = dashboard.workoutSessions.count { it.status == "IN_PROGRESS" }
    val mainGoal = ProfilePreferences.read(context, "goal", "General fitness")
    val targetWeight = ProfilePreferences.read(context, "target_weight")
    val targetSessions = ProfilePreferences.read(context, "target_sessions_per_week", "4").toIntOrNull()?.coerceIn(1, 7) ?: 4

    val recoverySummary = dashboard.latestRecovery?.let { checkIn ->
        buildString {
            append(checkIn.readiness.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() })
            checkIn.sleepHours?.let { append(" · ${"%.1f".format(it)} hours sleep") }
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
        WeeklyWorkoutChecklist(allWorkoutSessions, targetSessions, LocalDate.parse(today), context)

        DashboardCard("Today's nutrition", "${nutrition.energyKcal.toInt()} kcal logged · Protein ${nutrition.proteinGrams.toInt()} g · Carbs ${nutrition.carbohydrateGrams.toInt()} g · Fat ${nutrition.fatGrams.toInt()} g")
        DashboardCard("Training today", "${completedWorkouts} completed · ${activeWorkouts} in progress · ${dashboard.workoutSessions.size} sessions total")
        HealthConnectStepsCard(compact = true)
        DashboardCard("Hydration", "${dashboard.waterMillilitres} ml water logged today")
        DashboardCard("Latest body weight", dashboard.latestWeight?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it.weightKilograms))} ${ProfilePreferences.weightLabel(context)} · ${it.localDate}" } ?: "Add your first weigh-in in Progress.")
        DashboardCard("Latest body measurement", measurementSummary)
        DashboardCard("Latest recovery check-in", recoverySummary)
        DashboardCard("Your current targets", buildString { append(mainGoal); if (targetWeight.isNotBlank()) append(" · Target weight " + (targetWeight.toDoubleOrNull()?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it))} ${ProfilePreferences.weightLabel(context)}" } ?: "${targetWeight} kg")); append(" · ${targetSessions} workouts per week") })

        Text("Your coach", style = MaterialTheme.typography.titleLarge)
        DashboardCard("Built around real life", "Your routines, shift patterns and recovery will help the coach understand the context behind your progress.")
        Text("Your daily logs stay on this device. The Coach only receives message context from categories you choose to share with your connected AI provider.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WeeklyWorkoutChecklist(
    sessions: List<WorkoutSessionEntity>,
    targetSessions: Int,
    today: LocalDate,
    context: android.content.Context
) {
    val preferences = remember(context) {
        context.getSharedPreferences("yo_coach_profile", android.content.Context.MODE_PRIVATE)
    }
    var revision by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val days = remember(weekStart) { (0..6).map { weekStart.plusDays(it.toLong()) } }
    val statuses = remember(weekStart, revision, sessions) {
        days.associateWith { date ->
            WeeklyWorkoutStatusRules.resolve(
                sessions.filter { it.localDate == date.toString() },
                preferences.getString("weekly_workout_status_" + date.toString(), null)
            )
        }
    }
    val completedDays = statuses.values.count { it == WeeklyWorkoutDayStatus.COMPLETED }
    val percentage = WeeklyWorkoutStatusRules.completionPercent(completedDays, targetSessions)

    fun saveStatus(date: LocalDate, status: String?) {
        val key = "weekly_workout_status_" + date.toString()
        val editor = preferences.edit()
        if (status == null) editor.remove(key) else editor.putString(key, status)
        editor.apply()
        revision++
        selectedDate = null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Weekly workout checklist", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                days.forEach { date ->
                    val status = statuses[date] ?: WeeklyWorkoutDayStatus.NONE
                    val statusColor = when (status) {
                        WeeklyWorkoutDayStatus.COMPLETED -> Color(0xFF43A047)
                        WeeklyWorkoutDayStatus.IN_PROGRESS, WeeklyWorkoutDayStatus.INCOMPLETE -> Color(0xFFFFA726)
                        WeeklyWorkoutDayStatus.MISSED -> Color(0xFFE53935)
                        WeeklyWorkoutDayStatus.NONE -> MaterialTheme.colorScheme.outline
                    }
                    Surface(
                        modifier = Modifier.weight(1f)
                            .clickable { selectedDate = date }
                            .semantics {
                                contentDescription = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + date.dayOfMonth + ", " + status.name.lowercase().replace('_', ' ') + ". Tap to change workout status."
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            Modifier.padding(vertical = 7.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(1),
                                style = MaterialTheme.typography.labelSmall)
                            Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.labelMedium)
                            Box(Modifier.size(8.dp).background(statusColor, CircleShape))
                        }
                    }
                }
            }
            LinearProgressIndicator(progress = { percentage / 100f }, modifier = Modifier.fillMaxWidth())
            Text("$completedDays of $targetSessions target workout days completed · $percentage%",
                style = MaterialTheme.typography.bodySmall)
            Text("Green: completed · Orange: in progress or incomplete · Red: missed · Grey: no status",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    selectedDate?.let { date ->
        AlertDialog(
            onDismissRequest = { selectedDate = null },
            title = { Text("Workout status · " + date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()) + " " + date.dayOfMonth) },
            text = { Text("Logged workouts update this day automatically. You can also mark a workout completed outside the app, incomplete or missed.") },
            confirmButton = {
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(onClick = { saveStatus(date, "COMPLETED") }) { Text("Mark completed") }
                    TextButton(onClick = { saveStatus(date, "INCOMPLETE") }) { Text("Mark incomplete") }
                    TextButton(onClick = { saveStatus(date, "MISSED") }) { Text("Mark missed") }
                    TextButton(onClick = { saveStatus(date, null) }) { Text("Clear manual status") }
                }
            },
            dismissButton = { TextButton(onClick = { selectedDate = null }) { Text("Cancel") } }
        )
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
