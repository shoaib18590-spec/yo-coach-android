package com.yocoach.android

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yocoach.android.ui.theme.YoCoachCategoryColors

internal object AppRoutes {
    const val HOME = "home"
    const val TRAIN = "train"
    const val NUTRITION = "nutrition"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    const val COACH = "coach"
}

private data class AppTab(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val accent: Color
)

private val appTabs = listOf(
    AppTab(AppRoutes.HOME, "Home", Icons.Filled.Home, YoCoachCategoryColors.dashboard),
    AppTab(AppRoutes.TRAIN, "Train", Icons.Filled.FitnessCenter, YoCoachCategoryColors.training),
    AppTab(AppRoutes.NUTRITION, "Nutrition", Icons.Filled.Restaurant, YoCoachCategoryColors.nutrition),
    AppTab(AppRoutes.PROGRESS, "Progress", Icons.Filled.Assessment, YoCoachCategoryColors.dashboard),
    AppTab(AppRoutes.PROFILE, "Profile", Icons.Filled.Person, YoCoachCategoryColors.profile),
    AppTab(AppRoutes.COACH, "Coach", Icons.Filled.Chat, YoCoachCategoryColors.coach)
)

/**
 * Root navigation for the six agreed product areas.
 *
 * Each root is a real Navigation Compose destination. Nested feature routes can
 * be added to this graph without overloading the persistent bottom bar.
 * Tab back stacks and saved destination state are retained when switching tabs.
 */
@Composable
internal fun AppNavigation(
    homeContent: @Composable () -> Unit,
    trainContent: @Composable () -> Unit,
    nutritionContent: @Composable () -> Unit,
    progressContent: @Composable () -> Unit,
    profileContent: @Composable () -> Unit,
    coachContent: @Composable () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 0.dp
            ) {
                appTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = tab.accent,
                            selectedTextColor = tab.accent,
                            indicatorColor = tab.accent.copy(alpha = 0.14f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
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
            NavHost(
                navController = navController,
                startDestination = AppRoutes.HOME,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(AppRoutes.HOME) { homeContent() }
                composable(AppRoutes.TRAIN) { trainContent() }
                composable(AppRoutes.NUTRITION) { nutritionContent() }
                composable(AppRoutes.PROGRESS) { progressContent() }
                composable(AppRoutes.PROFILE) { profileContent() }
                composable(AppRoutes.COACH) { coachContent() }
            }
        }
    }
}
