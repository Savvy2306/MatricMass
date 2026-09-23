package com.sarnoetics.matricmass

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.sarnoetics.matricmass.presentation.ui.*
import com.sarnoetics.matricmass.presentation.ui.EditProfileScreen // Explicit import to resolve compilation issue
import com.sarnoetics.matricmass.presentation.viewmodel.*
import com.sarnoetics.matricmass.ui.theme.BgDark
import com.sarnoetics.matricmass.ui.theme.CardDark
import com.sarnoetics.matricmass.ui.theme.MetricMassTheme
import com.sarnoetics.matricmass.ui.theme.PrimaryPurple
import com.sarnoetics.matricmass.ui.theme.TextPrimary
import com.sarnoetics.matricmass.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context?) {
        if (newBase != null) {
            val config = Configuration(newBase.resources.configuration).apply {
                // Lock system font scaling to 1.0f (prevent system font enlargement/shrinkage from breaking layouts)
                fontScale = 1.0f
                // Lock night mode to NO (prevent system dark mode at base context level)
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_NO
            }
            val context = newBase.createConfigurationContext(config)
            super.attachBaseContext(context)
        } else {
            super.attachBaseContext(null)
        }
    }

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

                val userProfile by profileViewModel.profile.collectAsState()
                // If profile is empty/unconfigured (name is blank or weight/age is 0), unskippable onboarding is enforced!
                val isOnboardingNeeded = userProfile.name.isBlank() || userProfile.age == 0 || userProfile.heightCm == 0.0

                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    SplashScreen(
                        onSplashFinished = {
                            showSplash = false
                        }
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = BgDark,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0)
                    ) { innerPadding ->
                        if (isOnboardingNeeded) {
                            OnboardingScreen(
                                profileViewModel = profileViewModel,
                                onComplete = {
                                    navController.navigate("dashboard") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                            NavHost(
                                navController = navController,
                                startDestination = "dashboard",
                                modifier = Modifier.fillMaxSize()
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
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xFFF7F8FC))
                                            .statusBarsPadding()
                                    ) {
                                        TabRow(
                                            selectedTabIndex = 0,
                                            containerColor = Color.White,
                                            contentColor = Color(0xFF6C4DFF),
                                            indicator = { tabPositions ->
                                                TabRowDefaults.SecondaryIndicator(
                                                    modifier = Modifier.tabIndicatorOffset(tabPositions[0]),
                                                    height = 3.dp,
                                                    color = Color(0xFF6C4DFF)
                                                )
                                            },
                                            divider = {
                                                HorizontalDivider(color = Color(0xFFE2E7F0), thickness = 0.5.dp)
                                            }
                                        ) {
                                            Tab(
                                                selected = true,
                                                onClick = {},
                                                text = {
                                                    Text(
                                                        "Settings &\nProfile",
                                                        color = Color(0xFF111B36),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        textAlign = TextAlign.Center,
                                                        lineHeight = 16.sp
                                                    )
                                                }
                                            )
                                            Tab(
                                                selected = false,
                                                onClick = { navController.navigate("exercise_library") },
                                                text = {
                                                    Text(
                                                        "Library",
                                                        color = Color(0xFF71809A),
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                            )
                                            Tab(
                                                selected = false,
                                                onClick = { navController.navigate("planner") },
                                                text = {
                                                    Text(
                                                        "Planner",
                                                        color = Color(0xFF71809A),
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                            )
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
                                composable("all_achievements") {
                                    AchievementsScreen(
                                        profileViewModel = profileViewModel,
                                        navController = navController
                                    )
                                }
                                composable("privacy_policy") {
                                    PrivacyPolicyScreen(
                                        navController = navController
                                    )
                                }
                            }

                            // Floating Bottom Navigation Overlay with Transparent Backdrop
                            val showBottomBar = currentRoute in listOf(
                                "dashboard",
                                "workout_log",
                                "nutrition",
                                "measurements",
                                "profile"
                            )
                            if (showBottomBar) {
                                PremiumBottomNavigation(
                                    currentRoute = currentRoute,
                                    onNavigate = { route ->
                                        navController.navigate(route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
}
