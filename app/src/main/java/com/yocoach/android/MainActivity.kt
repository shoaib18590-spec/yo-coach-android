package com.yocoach.android

import android.os.Bundle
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.domain.daily.DailyNutritionCalculator
import java.time.LocalDate
import com.yocoach.android.ui.coach.CoachScreen
import com.yocoach.android.ui.onboarding.AiConnectionSetupScreen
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
        setContent {
            YoCoachTheme { YoCoachApp() }
        }
    }
}

@Composable
private fun YoCoachApp() {
    val context = LocalContext.current.applicationContext
    var aiSetupCompleted by rememberSaveable {
        mutableStateOf(AiConnectionPreferences.isSetupCompleted(context))
    }
    if (!aiSetupCompleted) {
        AiConnectionSetupScreen(
            automaticFallbackInitiallyEnabled = AiConnectionPreferences.automaticFallbackEnabled(context),
            onContinue = { automaticFallback ->
                AiConnectionPreferences.saveSetup(context, automaticFallback)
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
    val today = remember { LocalDate.now().toString() }
    val foodEntries by database.foodLogDao().observeForDate(today).collectAsState(initial = emptyList())
    val sessions by database.workoutSessionDao().observeForDate(today).collectAsState(initial = emptyList())
    val waterMl by database.hydrationEntryDao().observeWaterMillilitres(today).collectAsState(initial = 0)
    val latestWeight by database.progressDao().observeWeights().collectAsState(initial = emptyList())
    val nutrition = DailyNutritionCalculator.calculate(foodEntries)
    val completedWorkouts = sessions.count { it.status == "COMPLETED" }
    val activeWorkouts = sessions.count { it.status == "IN_PROGRESS" }
    val mainGoal = ProfilePreferences.read(context, "goal", "General fitness")
    val targetWeight = ProfilePreferences.read(context, "target_weight")
    val targetSessions = ProfilePreferences.read(context, "target_sessions_per_week")

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("YO! COACH", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Your day. Your progress.", style = MaterialTheme.typography.headlineMedium)
        Text(today, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        DashboardCard("Today's nutrition", "${nutrition.energyKcal.toInt()} kcal logged · Protein ${nutrition.proteinGrams.toInt()} g · Carbs ${nutrition.carbohydrateGrams.toInt()} g · Fat ${nutrition.fatGrams.toInt()} g")
        DashboardCard("Training today", "${completedWorkouts} completed · ${activeWorkouts} in progress · ${sessions.size} sessions total")
        DashboardCard("Hydration", "${waterMl} ml water logged today")
        DashboardCard("Latest body weight", latestWeight.firstOrNull()?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it.weightKilograms))} ${ProfilePreferences.weightLabel(context)} · ${it.localDate}" } ?: "Add your first weigh-in in Progress.")
        DashboardCard("Your current targets", buildString { append(mainGoal); if (targetWeight.isNotBlank()) append(" · Target weight " + (targetWeight.toDoubleOrNull()?.let { "${"%.1f".format(ProfilePreferences.displayWeight(context, it))} ${ProfilePreferences.weightLabel(context)}" } ?: "${targetWeight} kg")); if (targetSessions.isNotBlank()) append(" · ${targetSessions} workouts per week") })

        Text("Your coach", style = MaterialTheme.typography.titleLarge)
        DashboardCard("Built around real life", "Your routines, shift patterns and recovery will help the coach understand the context behind your progress.")
        Text("Your daily logs are stored on this device. AI coaching will be connected only after provider, privacy and safety checks are complete.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
