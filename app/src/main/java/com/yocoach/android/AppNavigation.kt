package com.yocoach.android

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*
import com.yocoach.android.ui.features.*
import com.yocoach.android.ui.theme.YoCoachCategoryColors

internal object AppRoutes {
    const val HOME = "home"
    const val TRAIN = "train"
    const val NUTRITION = "nutrition"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    const val COACH = "coach"
    const val COACH_WITH_TOPIC = "coach?topic={topic}"
    const val COACH_CHAT = "coach_chat"
    const val COACH_CHAT_WITH_TOPIC = "coach_chat?topic={topic}"
    const val SUGGESTED_TOPICS = "suggested_topics"
    const val HOME_STATS = "home_stats"
    const val RECOVERY_CHECK_IN = "recovery_check_in"
    const val WORKOUT_CALENDAR = "workout_calendar"
    const val WORKOUT_SCHEDULING = "workout_scheduling"
    const val WORKOUT_HISTORY = "workout_history"
    const val EXERCISE_LIBRARY = "exercise_library"
    const val HELP_SUPPORT = "help_support"
    const val PERSONAL_RECORDS = "personal_records"
    const val REWARDS = "rewards"
    const val QUICK_LOG = "quick_log"
    const val HOME_WIDGETS = "home_widgets"
    const val WHATS_NEW = "whats_new"
    const val RATE_APP = "rate_app"
    const val MEAL_PLANNER = "meal_planner"
    const val BODY_COMPOSITION = "body_composition"
    const val TIPS_GUIDANCE = "tips_guidance"
    const val WORK_SCHEDULE = "work_schedule"
    const val MY_TARGETS = "my_targets"
    const val RECOVERY_PREFERENCES = "recovery_preferences"
    const val NOTIFICATIONS = "notifications_settings"
    const val AI_DATA_SHARING = "ai_data_sharing"
    const val HABIT_TRACKER = "habit_tracker"
    const val DATA_BACKUP = "data_backup"
    const val EXPORT_DATA = "export_data"
    const val RESET_OPTIONS = "reset_options"
    const val PLAN_APPROVAL = "plan_approval"
    const val PROGRESSION_ASSISTANT = "progression_assistant"
    const val WEEKLY_COACH_REVIEW = "weekly_coach_review"
    const val PROGRESS_PHOTOS = "progress_photos"
    const val MEASUREMENTS = "measurements"
    const val LOG_WEIGHT = "log_weight"
    const val LOG_MEASUREMENT = "log_measurement"
    const val WEEKLY_PLAN = "weekly_plan"
    const val PERMISSIONS = "permissions"
    const val APP_SETTINGS = "app_settings"
    const val EXPORT_SHARE = "export_share"
    const val ONBOARDING_COMPLETE = "onboarding_complete"
    const val PROGRAMMES = "programmes"
    const val NUTRITION_SUMMARY = "nutrition_summary"
    const val NUTRITION_INSIGHTS = "nutrition_insights"
    const val STRENGTH_PROGRESS = "strength_progress"
    const val TRAINING_ANALYSIS = "training_analysis"
    const val ACHIEVEMENTS = "achievements"
    const val PERSONAL_INFO = "personal_info"
    const val GOAL_SELECTION = "goal_selection"
    const val TRAINING_SETUP = "training_setup"
    const val INTEGRATIONS = "integrations"
    const val PROGRAMME_DETAILS = "programme_details/{programmeId}"
    const val EXERCISE_DETAILS = "exercise_details/{exerciseId}"
    fun programmeDetails(id: String) = "programme_details/${Uri.encode(id)}"
    fun exerciseDetails(id: String) = "exercise_details/${Uri.encode(id)}"
}
private data class AppTab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val accent: Color)
private val appTabs = listOf(
    AppTab(AppRoutes.HOME, "Home", Icons.Filled.Home, YoCoachCategoryColors.dashboard),
    AppTab(AppRoutes.TRAIN, "Train", Icons.Filled.FitnessCenter, YoCoachCategoryColors.training),
    AppTab(AppRoutes.NUTRITION, "Nutrition", Icons.Filled.Restaurant, YoCoachCategoryColors.nutrition),
    AppTab(AppRoutes.PROGRESS, "Progress", Icons.Filled.Assessment, YoCoachCategoryColors.dashboard),
    AppTab(AppRoutes.PROFILE, "Profile", Icons.Filled.Person, YoCoachCategoryColors.profile),
    AppTab(AppRoutes.COACH, "Coach", Icons.Filled.Chat, YoCoachCategoryColors.coach)
)
@Composable
internal fun AppNavigation(
    homeContent: @Composable ((String) -> Unit) -> Unit,
    trainContent: @Composable (String?, String?, String?, (String) -> Unit, (Boolean) -> Unit) -> Unit,
    nutritionContent: @Composable (String?, String?, () -> Unit, (Boolean) -> Unit) -> Unit,
    progressContent: @Composable (() -> Unit, (Boolean) -> Unit) -> Unit,
    profileContent: @Composable ((String) -> Unit, (Boolean) -> Unit) -> Unit,
    coachContent: @Composable (String?, () -> Unit, (String) -> Unit, () -> Unit, () -> Unit) -> Unit,
    onResetComplete: () -> Unit = {}
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val nutritionDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val trainDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val profileDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val progressDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val weightLogDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val measurementLogDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val mealPlannerDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val targetsDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val personalInfoDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val goalSelectionDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val trainingSetupDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val workScheduleDirtyState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val selectedRoot = when (route) {
        AppRoutes.HOME_STATS, AppRoutes.RECOVERY_CHECK_IN -> AppRoutes.HOME
        AppRoutes.PROGRAMMES, AppRoutes.ACHIEVEMENTS, AppRoutes.WORKOUT_CALENDAR, AppRoutes.WORKOUT_SCHEDULING, AppRoutes.WORKOUT_HISTORY, AppRoutes.EXERCISE_LIBRARY, AppRoutes.EXERCISE_DETAILS, AppRoutes.PERSONAL_RECORDS, AppRoutes.REWARDS, AppRoutes.PROGRAMME_DETAILS -> AppRoutes.TRAIN
        AppRoutes.COACH_WITH_TOPIC, AppRoutes.SUGGESTED_TOPICS, AppRoutes.COACH_CHAT_WITH_TOPIC -> AppRoutes.COACH
        AppRoutes.HELP_SUPPORT -> AppRoutes.PROFILE
        AppRoutes.QUICK_LOG, AppRoutes.HOME_WIDGETS, AppRoutes.WHATS_NEW -> AppRoutes.HOME
        AppRoutes.MEAL_PLANNER -> AppRoutes.NUTRITION
        AppRoutes.BODY_COMPOSITION -> AppRoutes.PROGRESS
        AppRoutes.RATE_APP, AppRoutes.TIPS_GUIDANCE, AppRoutes.WORK_SCHEDULE, AppRoutes.MY_TARGETS, AppRoutes.RECOVERY_PREFERENCES, AppRoutes.NOTIFICATIONS, AppRoutes.AI_DATA_SHARING, AppRoutes.HABIT_TRACKER, AppRoutes.DATA_BACKUP, AppRoutes.EXPORT_DATA, AppRoutes.RESET_OPTIONS, AppRoutes.PLAN_APPROVAL, AppRoutes.PROGRESSION_ASSISTANT, AppRoutes.WEEKLY_COACH_REVIEW -> AppRoutes.PROFILE
        AppRoutes.PROGRESS_PHOTOS, AppRoutes.MEASUREMENTS, AppRoutes.LOG_WEIGHT, AppRoutes.LOG_MEASUREMENT, AppRoutes.WEEKLY_PLAN, AppRoutes.STRENGTH_PROGRESS, AppRoutes.TRAINING_ANALYSIS -> AppRoutes.PROGRESS
        AppRoutes.PERMISSIONS, AppRoutes.APP_SETTINGS, AppRoutes.EXPORT_SHARE, AppRoutes.PERSONAL_INFO, AppRoutes.GOAL_SELECTION, AppRoutes.TRAINING_SETUP, AppRoutes.INTEGRATIONS -> AppRoutes.PROFILE
        AppRoutes.NUTRITION_SUMMARY, AppRoutes.NUTRITION_INSIGHTS -> AppRoutes.NUTRITION
        else -> route
    }
    Scaffold(bottomBar = {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 0.dp) {
            appTabs.forEach { tab ->
                NavigationBarItem(modifier = Modifier.testTag("nav-${tab.label.lowercase()}"), selected = selectedRoot == tab.route, onClick = {
                    val hasUnsavedEditorChanges = when (selectedRoot) {
                        AppRoutes.NUTRITION -> nutritionDirtyState.value || mealPlannerDirtyState.value
                        AppRoutes.PROFILE -> profileDirtyState.value || targetsDirtyState.value || personalInfoDirtyState.value || goalSelectionDirtyState.value || trainingSetupDirtyState.value || workScheduleDirtyState.value
                        AppRoutes.PROGRESS -> progressDirtyState.value || weightLogDirtyState.value || measurementLogDirtyState.value
                        AppRoutes.TRAIN -> trainDirtyState.value
                        else -> false
                    }
                    if (hasUnsavedEditorChanges && tab.route != selectedRoot) {
                        Toast.makeText(context, "Save or discard your changes before switching tabs.", Toast.LENGTH_SHORT).show()
                    } else if (tab.route == AppRoutes.HOME && route != AppRoutes.HOME) {
                        // Return to the actual Home entry when it is on the back stack.
                        // If it was removed by a top-level tab switch, rebuild the root entry.
                        val returnedToHome = navController.popBackStack(AppRoutes.HOME, inclusive = false)
                        if (!returnedToHome) {
                            navController.navigate(AppRoutes.HOME) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    } else if (tab.route == selectedRoot && route != tab.route) {
                        val returnedToRoot = navController.popBackStack(tab.route, inclusive = false)
                        if (!returnedToRoot) {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    } else if (tab.route != selectedRoot) {
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }, icon = { Icon(tab.icon, contentDescription = tab.label) }, label = { Text(tab.label) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = tab.accent, selectedTextColor = tab.accent,
                        indicatorColor = tab.accent.copy(alpha = .14f), unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant))
            }
        }
    }) { padding ->
        Surface(Modifier.fillMaxSize().padding(padding), color = MaterialTheme.colorScheme.background) {
            NavHost(navController, startDestination = AppRoutes.HOME, modifier = Modifier.fillMaxSize()) {
                composable(AppRoutes.HOME) { homeContent { navController.navigate(it) } }
                composable(AppRoutes.TRAIN) {
                    val previousState = navController.previousBackStackEntry?.savedStateHandle
                    val startProgrammeId = previousState?.remove<String>("start_programme_id")
                    val startProgrammeDay = previousState?.remove<String>("start_programme_day")
                    val startExerciseId = previousState?.remove<String>("start_exercise_id")
                    trainContent(startProgrammeId, startProgrammeDay, startExerciseId, { navController.navigate(it) }, { trainDirtyState.value = it })
                }
                composable(AppRoutes.NUTRITION) {
                    val previousState = navController.previousBackStackEntry?.savedStateHandle
                    val plannedMealName = previousState?.remove<String>("planned_meal_name")
                    val quickAction = previousState?.remove<String>("nutrition_quick_action")
                    nutritionContent(plannedMealName, quickAction, { navController.navigate(AppRoutes.HOME) { launchSingleTop = true } }, { nutritionDirtyState.value = it })
                }
                composable(AppRoutes.PROGRESS) { progressContent({ navController.navigate(AppRoutes.HOME) { launchSingleTop = true } }, { progressDirtyState.value = it }) }
                composable(AppRoutes.PROFILE) { profileContent({ navController.navigate(it) }, { profileDirtyState.value = it }) }
                composable(AppRoutes.COACH_WITH_TOPIC, arguments = listOf(navArgument("topic") { type = NavType.StringType; nullable = true; defaultValue = null })) { backStackEntry ->
                    coachContent(
                        backStackEntry.arguments?.getString("topic"),
                        { navController.navigate(AppRoutes.SUGGESTED_TOPICS) },
                        { destination -> navController.navigate(destination) },
                        { navController.navigate(AppRoutes.PLAN_APPROVAL) },
                        { navController.navigate(AppRoutes.WEEKLY_COACH_REVIEW) }
                    )
                }
                composable(AppRoutes.COACH_CHAT_WITH_TOPIC, arguments = listOf(navArgument("topic") { type = NavType.StringType; nullable = true; defaultValue = null })) { backStackEntry ->
                    com.yocoach.android.ui.coach.CoachScreen(
                        initialTopic = backStackEntry.arguments?.getString("topic"),
                        showConnections = false,
                        showConversation = true,
                        onOpenSuggestedTopics = { navController.navigate(AppRoutes.SUGGESTED_TOPICS) },
                        onOpenConnections = { navController.navigate(AppRoutes.COACH_WITH_TOPIC) }
                    )
                }
                composable(AppRoutes.SUGGESTED_TOPICS) {
                    SuggestedTopicsScreen { topic -> navController.navigate("${AppRoutes.COACH_CHAT}?topic=${Uri.encode(topic)}") }
                }
                composable(AppRoutes.HOME_STATS) { HomeStatsScreen() }
                composable(AppRoutes.RECOVERY_CHECK_IN) { RecoveryCheckInScreen() }
                composable(AppRoutes.WORKOUT_CALENDAR) { WorkoutCalendarScreen() }
                composable(AppRoutes.WORKOUT_SCHEDULING) { WorkoutSchedulingScreen() }
                composable(AppRoutes.WORKOUT_HISTORY) { WorkoutHistoryScreen() }
                composable(AppRoutes.EXERCISE_LIBRARY) { ExerciseLibraryScreen { navController.navigate(AppRoutes.exerciseDetails(it)) } }
                composable(AppRoutes.HELP_SUPPORT) { HelpAndSupportScreen() }
                composable(AppRoutes.PERSONAL_RECORDS) { PersonalRecordsScreen() }
                composable(AppRoutes.PROGRAMMES) { ProgrammesScreen(onOpenProgramme = { navController.navigate(AppRoutes.programmeDetails(it)) }, onManageInTrain = { navController.navigate(AppRoutes.TRAIN) }) }
                composable(AppRoutes.NUTRITION_SUMMARY) { NutritionSummaryScreen() }
                composable(AppRoutes.NUTRITION_INSIGHTS) { NutritionInsightsScreen() }
                composable(AppRoutes.STRENGTH_PROGRESS) { StrengthProgressScreen() }
                composable(AppRoutes.TRAINING_ANALYSIS) { TrainingAnalysisScreen() }
                composable(AppRoutes.ACHIEVEMENTS) { AchievementsScreen() }
                composable(AppRoutes.REWARDS) { RewardsScreen() }
                composable(AppRoutes.HOME_WIDGETS) { HomeWidgetsScreen() }
                composable(AppRoutes.WHATS_NEW) { WhatsNewScreen() }
                composable(AppRoutes.RATE_APP) { RateAppScreen() }
                composable(AppRoutes.MEAL_PLANNER) { MealPlannerScreen(onLoadToDiary = { mealName ->
                    navController.currentBackStackEntry?.savedStateHandle?.set("planned_meal_name", mealName)
                    navController.navigate(AppRoutes.NUTRITION)
                }, onDirtyStateChanged = { mealPlannerDirtyState.value = it }) }
                composable(AppRoutes.BODY_COMPOSITION) { BodyCompositionScreen(onExit = { navController.popBackStack() }, onDirtyStateChanged = { progressDirtyState.value = it }) }
                composable(AppRoutes.TIPS_GUIDANCE) { TipsGuidanceScreen() }
                composable(AppRoutes.WORK_SCHEDULE) { WorkScheduleScreen(onExit = { navController.popBackStack() }, onDirtyStateChanged = { workScheduleDirtyState.value = it }) }
                composable(AppRoutes.MY_TARGETS) { MyTargetsScreen(onExit = { navController.popBackStack() }, onDirtyStateChanged = { targetsDirtyState.value = it }) }
                composable(AppRoutes.RECOVERY_PREFERENCES) { RecoveryPreferencesScreen() }
                composable(AppRoutes.NOTIFICATIONS) { NotificationsSettingsScreen() }
                composable(AppRoutes.AI_DATA_SHARING) { AiDataSharingScreen() }
                composable(AppRoutes.HABIT_TRACKER) { HabitTrackerScreen() }
                composable(AppRoutes.DATA_BACKUP) { DataBackupScreen() }
                composable(AppRoutes.EXPORT_DATA) { ExportDataScreen() }
                composable(AppRoutes.RESET_OPTIONS) { ResetOptionsScreen(onResetComplete = onResetComplete) }
                composable(AppRoutes.PLAN_APPROVAL) { CoachPlanApprovalScreen() }
                composable(AppRoutes.PROGRESSION_ASSISTANT) { ProgressionAssistantScreen(onOpenTraining = { navController.navigate(AppRoutes.TRAIN) }, onOpenApproval = { navController.navigate(AppRoutes.PLAN_APPROVAL) }) }
                composable(AppRoutes.WEEKLY_COACH_REVIEW) { WeeklyCoachReviewScreen(onAskCoach = { navController.navigate("${AppRoutes.COACH_CHAT}?topic=${Uri.encode("weekly review")}") }) }
                composable(AppRoutes.PROGRESS_PHOTOS) { ProgressPhotosScreen() }
                composable(AppRoutes.MEASUREMENTS) {
                    MeasurementsScreen(onAddMeasurement = { measurementType ->
                        navController.currentBackStackEntry?.savedStateHandle?.set("measurement_type", measurementType)
                        navController.navigate(AppRoutes.LOG_MEASUREMENT)
                    })
                }
                composable(AppRoutes.LOG_WEIGHT) { LogWeightScreen(onExit = { navController.popBackStack() }, onDirtyStateChanged = { weightLogDirtyState.value = it }) }
                composable(AppRoutes.LOG_MEASUREMENT) {
                    val initialType = navController.previousBackStackEntry?.savedStateHandle?.remove<String>("measurement_type")
                    LogMeasurementScreen(initialType = initialType, onExit = { navController.popBackStack() }, onDirtyStateChanged = { measurementLogDirtyState.value = it })
                }
                composable(AppRoutes.WEEKLY_PLAN) { WeeklyPlanScreen() }
                composable(AppRoutes.PERMISSIONS) { PermissionsScreen() }
                composable(AppRoutes.APP_SETTINGS) { AppSettingsScreen() }
                composable(AppRoutes.EXPORT_SHARE) { ExportAndShareScreen() }
                composable(AppRoutes.PERSONAL_INFO) { PersonalInfoScreen(onExit = { navController.popBackStack() }, onDirtyStateChanged = { personalInfoDirtyState.value = it }) }
                composable(AppRoutes.GOAL_SELECTION) { GoalSelectionScreen(onExit = { navController.popBackStack() }, onDirtyStateChanged = { goalSelectionDirtyState.value = it }) }
                composable(AppRoutes.TRAINING_SETUP) { TrainingSetupScreen(onExit = { navController.popBackStack() }, onDirtyStateChanged = { trainingSetupDirtyState.value = it }) }
                composable(AppRoutes.INTEGRATIONS) { IntegrationsScreen(onOpenSharing = { navController.navigate(AppRoutes.AI_DATA_SHARING) }) }
                composable(AppRoutes.ONBOARDING_COMPLETE) { OnboardingCompleteScreen(onStartJourney = { navController.navigate(AppRoutes.HOME) { popUpTo(AppRoutes.ONBOARDING_COMPLETE) { inclusive = true } } }) }
                composable(AppRoutes.QUICK_LOG) {
                    QuickLogScreen(
                        onOpenWorkout = { navController.navigate(AppRoutes.TRAIN) },
                        onOpenNutrition = { navController.navigate(AppRoutes.NUTRITION) },
                        onOpenProgress = { navController.navigate(AppRoutes.PROGRESS) },
                        onOpenWeight = { navController.navigate(AppRoutes.LOG_WEIGHT) },
                        onOpenMeasurement = { navController.navigate(AppRoutes.LOG_MEASUREMENT) },
                        onOpenFood = {
                            navController.currentBackStackEntry?.savedStateHandle?.set("nutrition_quick_action", "FOOD")
                            navController.navigate(AppRoutes.NUTRITION)
                        },
                        onOpenWater = {
                            navController.currentBackStackEntry?.savedStateHandle?.set("nutrition_quick_action", "WATER")
                            navController.navigate(AppRoutes.NUTRITION)
                        }
                    )
                }
                composable(
                    AppRoutes.PROGRAMME_DETAILS,
                    arguments = listOf(navArgument("programmeId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val programmeId = backStackEntry.arguments?.getString("programmeId").orEmpty()
                    ProgrammeDetailsScreen(
                        programmeId = programmeId,
                        onBackToTrain = { navController.navigate(AppRoutes.TRAIN) { launchSingleTop = true } },
                        onOpenExercise = { exerciseId ->
                            navController.navigate(AppRoutes.exerciseDetails(exerciseId))
                        },
                        onStartProgramme = { id, day ->
                            navController.currentBackStackEntry?.savedStateHandle?.set("start_programme_id", id)
                            navController.currentBackStackEntry?.savedStateHandle?.set("start_programme_day", day)
                            navController.navigate(AppRoutes.TRAIN)
                        }
                    )
                }
                composable(AppRoutes.EXERCISE_DETAILS, arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })) {
                    ExerciseDetailsScreen(
                        exerciseId = it.arguments?.getString("exerciseId").orEmpty(),
                        onAddToWorkout = { exerciseId ->
                            navController.currentBackStackEntry?.savedStateHandle?.set("start_exercise_id", exerciseId)
                            navController.navigate(AppRoutes.TRAIN)
                        }
                    )
                }
            }
        }
    }
}
