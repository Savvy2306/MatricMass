package com.example.metricmass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.metricmass.presentation.ui.*
import com.example.metricmass.presentation.ui.EditProfileScreen // Explicit import to resolve compilation issue
import com.example.metricmass.presentation.viewmodel.*
import com.example.metricmass.ui.theme.BgDark
import com.example.metricmass.ui.theme.CardDark
import com.example.metricmass.ui.theme.MetricMassTheme
import com.example.metricmass.ui.theme.PrimaryPurple

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val container = (application as MetricMassApplication).container
        val factory = ViewModelFactory(
            container.repository,
            container.getDashboardDataUseCase,
            container.getWorkoutLogUseCase,
            container.getExerciseLibraryUseCase,
            container.getNutritionStatsUseCase,
            container.getPlannerUseCase
        )

        setContent {
            MetricMassTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Shared ViewModels scoped to MainActivity to maintain identical state across all screens
                val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
                val workoutViewModel: WorkoutViewModel = viewModel(factory = factory)
                val exerciseViewModel: ExerciseViewModel = viewModel(factory = factory)
                val nutritionViewModel: NutritionViewModel = viewModel(factory = factory)
                val measurementViewModel: MeasurementViewModel = viewModel(factory = factory)
                val plannerViewModel: PlannerViewModel = viewModel(factory = factory)
                val profileViewModel: ProfileViewModel = viewModel(factory = factory)
                val settingsViewModel: SettingsViewModel = viewModel(factory = factory)

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = BgDark,
                    bottomBar = {
                        val showBottomBar = currentRoute in listOf(
                            "dashboard",
                            "workout_log",
                            "nutrition",
                            "measurements",
                            "profile"
                        )
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = CardDark,
                                tonalElevation = 8.dp,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .background(BgDark)
                                    .navigationBarsPadding(),
                                windowInsets = NavigationBarDefaults.windowInsets
                            ) {
                                NavigationBarItem(
                                    selected = currentRoute == "dashboard",
                                    onClick = {
                                        navController.navigate("dashboard") {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                                    label = { Text("Dashboard", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PrimaryPurple,
                                        selectedTextColor = PrimaryPurple,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "workout_log",
                                    onClick = {
                                        navController.navigate("workout_log") {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Workout") },
                                    label = { Text("Workout", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PrimaryPurple,
                                        selectedTextColor = PrimaryPurple,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "nutrition",
                                    onClick = {
                                        navController.navigate("nutrition") {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.FavoriteBorder, contentDescription = "Nutrition") },
                                    label = { Text("Nutrition", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PrimaryPurple,
                                        selectedTextColor = PrimaryPurple,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "measurements",
                                    onClick = {
                                        navController.navigate("measurements") {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Check, contentDescription = "Progress") },
                                    label = { Text("Progress", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PrimaryPurple,
                                        selectedTextColor = PrimaryPurple,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "profile",
                                    onClick = {
                                        navController.navigate("profile") {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Menu, contentDescription = "More") },
                                    label = { Text("More", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PrimaryPurple,
                                        selectedTextColor = PrimaryPurple,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("dashboard") {
                            DashboardScreen(
                                viewModel = dashboardViewModel,
                                navController = navController
                            )
                        }
                        composable("workout_log") {
                            WorkoutLogScreen(
                                viewModel = workoutViewModel,
                                exerciseViewModel = exerciseViewModel,
                                navController = navController
                            )
                        }
                        composable("workout_detail") {
                            WorkoutDetailScreen(
                                viewModel = workoutViewModel,
                                navController = navController
                            )
                        }
                        composable("exercise_library") {
                            ExerciseLibraryScreen(
                                viewModel = exerciseViewModel,
                                workoutViewModel = workoutViewModel,
                                navController = navController
                            )
                        }
                        composable("exercise_analytics") {
                            ExerciseAnalyticsScreen(
                                viewModel = exerciseViewModel,
                                navController = navController
                            )
                        }
                        composable("nutrition") {
                            NutritionScreen(
                                viewModel = nutritionViewModel,
                                navController = navController
                            )
                        }
                        composable("measurements") {
                            MeasurementsScreen(
                                viewModel = measurementViewModel,
                                profileViewModel = profileViewModel
                            )
                        }
                        composable("profile") {
                            Column(modifier = Modifier.fillMaxSize()) {
                                TabRow(
                                    selectedTabIndex = 0,
                                    containerColor = CardDark,
                                    contentColor = Color.White
                                ) {
                                    Tab(selected = true, onClick = {}, text = { Text("Settings & Profile") })
                                    Tab(selected = false, onClick = { navController.navigate("exercise_library") }, text = { Text("Library") })
                                    Tab(selected = false, onClick = { navController.navigate("planner") }, text = { Text("Planner") })
                                }
                                ProfileScreen(
                                    profileViewModel = profileViewModel,
                                    settingsViewModel = settingsViewModel,
                                    navController = navController
                                )
                            }
                        }
                        composable("edit_profile") {
                            EditProfileScreen(
                                profileViewModel = profileViewModel,
                                settingsViewModel = settingsViewModel,
                                navController = navController
                            )
                        }
                        composable("planner") {
                            WeeklyPlannerScreen(
                                viewModel = plannerViewModel,
                                exerciseViewModel = exerciseViewModel
                            )
                        }
                        composable("performed_workouts") {
                            PerformedWorkoutsScreen(
                                viewModel = workoutViewModel,
                                exerciseViewModel = exerciseViewModel,
                                navController = navController
                            )
                        }
                    }
                }
            }
        }
    }
}
