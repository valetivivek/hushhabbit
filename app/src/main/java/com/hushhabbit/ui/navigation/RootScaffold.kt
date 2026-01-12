package com.hushhabbit.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hushhabbit.ui.screens.creategoal.CreateGoalScreen
import com.hushhabbit.ui.screens.goaldetail.GoalDetailScreen
import com.hushhabbit.ui.screens.settings.SettingsScreen
import com.hushhabbit.ui.screens.tracking.TrackingScreen

@Composable
fun RootScaffold() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val items = listOf(
        BottomNavItem(
            route = Routes.Tracking,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            label = "Home"
        ),
        BottomNavItem(
            route = Routes.Create,
            selectedIcon = Icons.Filled.Add,
            unselectedIcon = Icons.Outlined.Add,
            label = "Create"
        ),
        BottomNavItem(
            route = Routes.Settings,
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            label = "Settings"
        )
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                items.forEach { item ->
                    val isSelected = when {
                        item.route == Routes.Tracking && (currentRoute == Routes.Tracking || currentRoute?.startsWith("goal/") == true) -> true
                        else -> currentRoute == item.route || currentRoute?.startsWith(item.route) == true
                    }
                    
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            // Clear back stack and navigate to destination
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        },
                        icon = { 
                            Icon(
                                if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = null
                            )
                        },
                        label = { 
                            Text(
                                item.label,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Tracking
        ) {
            composable(Routes.Tracking) { 
                TrackingScreen(
                    padding = padding, 
                    onNavigateToDetail = { goalId -> 
                        navController.navigate("goal/$goalId") 
                    },
                    onNavigateToCreate = {
                        navController.navigate(Routes.Create)
                    }
                ) 
            }
            
            composable(Routes.Settings) {
                SettingsScreen(padding = padding)
            }
            
            composable(
                route = "goal/{goalId}",
                arguments = listOf(navArgument("goalId") { type = NavType.LongType })
            ) { backStackEntry ->
                val goalId = backStackEntry.arguments?.getLong("goalId") ?: 0L
                GoalDetailScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { id ->
                        navController.navigate("${Routes.Edit}/$id")
                    },
                    padding = padding
                )
            }
            
            // Create new goal
            composable(Routes.Create) { 
                CreateGoalScreen(
                    onNavigateBack = { navController.popBackStack() }, 
                    padding = padding
                ) 
            }
            
            // Edit existing goal
            composable(
                route = "${Routes.Edit}/{goalId}",
                arguments = listOf(navArgument("goalId") { type = NavType.LongType })
            ) {
                CreateGoalScreen(
                    onNavigateBack = { navController.popBackStack() },
                    padding = padding
                )
            }
        }
    }
}

private object Routes {
    const val Tracking = "tracking"
    const val Create = "create"
    const val Edit = "edit"
    const val Settings = "settings"
}

private data class BottomNavItem(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String
)
