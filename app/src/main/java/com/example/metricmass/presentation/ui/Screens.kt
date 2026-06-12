package com.example.metricmass.presentation.ui

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.metricmass.domain.model.*
import com.example.metricmass.presentation.viewmodel.*
import com.example.metricmass.ui.theme.*
import java.util.Locale

// --- BODY FAT AUTOMATIC CALCULATOR ---
fun calculateBodyFat(
    weightKg: Float,
    heightCm: Float,
    waistCm: Float,
    neckCm: Float,
    age: Int,
    sex: String
): Float {
    val isMale = sex.equals("Male", ignoreCase = true)
    return if (waistCm > 0f && neckCm > 0f && waistCm > neckCm && heightCm > 0f) {
        try {
            if (isMale) {
                val density = 1.0324 - 0.19077 * Math.log10((waistCm - neckCm).toDouble()) + 0.15456 * Math.log10(heightCm.toDouble())
                val bf = (495 / density) - 450
                if (bf.isNaN() || bf.isInfinite()) 15f else bf.toFloat().coerceIn(3f, 50f)
            } else {
                val hipCm = waistCm + 5f
                val density = 1.29579 - 0.35004 * Math.log10((waistCm + hipCm - neckCm).toDouble()) + 0.22100 * Math.log10(heightCm.toDouble())
                val bf = (495 / density) - 450
                if (bf.isNaN() || bf.isInfinite()) 22f else bf.toFloat().coerceIn(3f, 50f)
            }
        } catch (_: Exception) {
            calculateBmiBodyFat(weightKg, heightCm, age, isMale)
        }
    } else {
        calculateBmiBodyFat(weightKg, heightCm, age, isMale)
    }
}

private fun calculateBmiBodyFat(weightKg: Float, heightCm: Float, age: Int, isMale: Boolean): Float {
    if (heightCm <= 0f || weightKg <= 0f) return 15f
    val heightM = heightCm / 100f
    val bmi = weightKg / (heightM * heightM)
    val genderFactor = if (isMale) 1 else 0
    val bf = (1.20 * bmi) + (0.23 * age) - (10.8 * genderFactor) - 5.4
    return bf.toFloat().coerceIn(3f, 50f)
}

// --- SCREEN 1: DASHBOARD ---
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    navController: NavController
) {
    val dataState by viewModel.dashboardData.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()

    val data = dataState ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Good morning,",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Text(
                    text = "${data.profile.name} 👋",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { /* Handle Notifications */ },
                    modifier = Modifier
                        .background(CardDark, CircleShape)
                        .size(40.dp)
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = "Alerts", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            Brush.linearGradient(listOf(PrimaryPurple, PrimaryBlue)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = data.profile.name.take(1),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // "See Statistics" Button linking to Performed Workouts history list
        Button(
            onClick = { navController.navigate("performed_workouts") },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("See Statistics", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Today's Summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Summary",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "View all",
                color = PrimaryCyan,
                fontSize = 12.sp,
                modifier = Modifier.clickable { navController.navigate("workout_log") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Summary Cards
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                SummaryMiniCard(
                    title = "Workout Streak",
                    value = "${data.workoutStreak}",
                    subValue = "days",
                    color = PrimaryPurple,
                    icon = Icons.Default.PlayArrow
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                SummaryMiniCard(
                    title = "Calories",
                    value = if (data.caloriesConsumed == 0) "--" else "${data.caloriesConsumed}",
                    subValue = "/ ${data.profile.targetCalories} kcal",
                    color = PrimaryBlue,
                    icon = Icons.Default.Favorite
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                SummaryMiniCard(
                    title = "Protein",
                    value = if (data.proteinConsumed == 0) "--" else "${data.proteinConsumed}g",
                    subValue = "/ ${data.profile.targetProtein}g",
                    color = SuccessGreen,
                    icon = Icons.Default.Check
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                SummaryMiniCard(
                    title = "Diet Streak",
                    value = "${data.dietStreak}",
                    subValue = "days",
                    color = PrimaryCyan,
                    icon = Icons.Default.Info
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Progress Overview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Progress Overview",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .background(CardDark, RoundedCornerShape(12.dp))
                    .clickable {
                        val next = when (selectedFilter) {
                            "7 Days" -> "30 Days"
                            "30 Days" -> "90 Days"
                            else -> "7 Days"
                        }
                        viewModel.setFilter(next)
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(selectedFilter, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Sparkline Grid
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                SparklineCard(
                    title = "Weight",
                    value = if (data.currentWeight == 0f) "--" else "${data.currentWeight} kg",
                    change = "-1.2 kg",
                    points = data.weightTrend.map { it.value }
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                SparklineCard(
                    title = "Muscle Mass",
                    value = "--",
                    change = "+1.0 kg",
                    points = emptyList()
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                SparklineCard(
                    title = "Body Fat",
                    value = "--",
                    change = "-1.1%",
                    points = data.bodyFatTrend.map { it.value }
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                SparklineCard(
                    title = "Waist",
                    value = "--",
                    change = "-2.0 cm",
                    points = data.waistTrend.map { it.value }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Top Improvements",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (data.topImprovements.isEmpty()) {
            PremiumCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Log your first workout session to track improvements!",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            PremiumCard {
                data.topImprovements.forEachIndexed { index, imp ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(PrimaryPurple.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(imp.exerciseName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(imp.changeText, color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("vs last 30 days", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                    if (index < data.topImprovements.size - 1) {
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryMiniCard(
    title: String,
    value: String,
    subValue: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    PremiumCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(title.uppercase(), color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Text(subValue, color = TextSecondary, fontSize = 11.sp)
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun SparklineCard(
    title: String,
    value: String,
    change: String,
    points: List<Float>
) {
    PremiumCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                if (points.isNotEmpty()) {
                    Text(
                        text = change,
                        color = SuccessGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)) {
                if (points.isNotEmpty()) {
                    GlowingLineChart(
                        points = points,
                        labels = emptyList(),
                        glowColor = PrimaryPurple
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No entries recorded", color = Color.DarkGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

// --- SCREEN 2: WORKOUT LOG ---
@Composable
fun WorkoutLogScreen(
    viewModel: WorkoutViewModel,
    exerciseViewModel: ExerciseViewModel,
    navController: NavController
) {
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val state by viewModel.workoutLogState.collectAsState()
    val categories = listOf("Push", "Pull", "Legs", "Upper", "Lower")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Text(
            text = "Workout Log",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Horizontal Category Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = cat == selectedCategory
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) PrimaryPurple else CardDark,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { viewModel.selectCategory(cat) }
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.White else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Today Header
        Text(
            text = "Today, 23 Apr 2025",
            color = TextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Session Card List (Fresh Launch Responsive with Dynamic Actions)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            val list = state?.filteredSessions ?: emptyList()
            if (list.isEmpty()) {
                item {
                    WorkoutEmptyState {
                        viewModel.isAddMode = true
                        navController.navigate("exercise_library")
                    }
                }
            } else {
                items(list) { session ->
                    PremiumCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(PrimaryPurple.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PrimaryPurple)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text("${session.category} Workout", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("${session.exercises.size} Exercises  |  01:15:34", color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { viewModel.deleteSession(session.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Log", tint = DeclinedRed, modifier = Modifier.size(20.dp))
                                }
                                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Edit Log", tint = TextSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        session.exercises.forEach { ex ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        exerciseViewModel.selectExerciseForAnalytics(ex.exerciseName)
                                        navController.navigate("exercise_analytics")
                                    }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ex.exerciseName, color = Color.White, fontSize = 14.sp)
                                Text("${ex.sets} Sets", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.isAddMode = true
                navController.navigate("exercise_library")
            },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Exercise", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun WorkoutEmptyState(onStartSession: () -> Unit) {
    PremiumCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onStartSession() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(PrimaryPurple.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Ready to start?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "You haven't performed any workouts yet. Tap below to launch your first training session!",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// --- SCREEN 3: WORKOUT SESSION DETAIL ---
@Composable
fun WorkoutDetailScreen(
    viewModel: WorkoutViewModel,
    navController: NavController
) {
    val exercises by viewModel.activeSessionExercises.collectAsState()
    var currentExerciseIndex by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    if (exercises.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().background(BgDark), contentAlignment = Alignment.Center) {
            Text("No active session", color = Color.White)
        }
        return
    }

    val currentEx = exercises[currentExerciseIndex]

    val setsList = remember { mutableStateListOf(
        Pair(currentEx.weightKg, currentEx.reps),
        Pair(currentEx.weightKg, currentEx.reps),
        Pair(currentEx.weightKg, currentEx.reps)
    ) }

    var notesInput by remember { mutableStateOf("") }
    var restTimerEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("Session Log", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { /* Menu */ }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(currentEx.exerciseName, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(currentEx.equipment, color = TextSecondary, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(20.dp))

        Text("Performance", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(CardDark, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text("Current", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${setsList.firstOrNull()?.first ?: 80f} kg x ${setsList.size} sets", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(CardDark, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text("Previous", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("75.0 kg x 8 x 3", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardDark, RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Change", color = TextSecondary, fontSize = 14.sp)
            Text("+5.0 kg", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Configure Sets", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Rest Timer", color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Switch(checked = restTimerEnabled, onCheckedChange = { restTimerEnabled = it })
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        setsList.forEachIndexed { index, pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Set ${index + 1}", color = Color.White, modifier = Modifier.width(60.dp), fontWeight = FontWeight.Bold)
                
                OutlinedTextField(
                    value = pair.first.toString(),
                    onValueChange = {
                        val w = it.toFloatOrNull() ?: pair.first
                        setsList[index] = Pair(w, pair.second)
                    },
                    label = { Text("Weight") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                OutlinedTextField(
                    value = pair.second.toString(),
                    onValueChange = {
                        val r = it.toIntOrNull() ?: pair.second
                        setsList[index] = Pair(pair.first, r)
                    },
                    label = { Text("Reps") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(onClick = { if (setsList.size > 1) setsList.removeAt(index) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Set", tint = DeclinedRed)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { setsList.add(Pair(80f, 8)) },
            colors = ButtonDefaults.buttonColors(containerColor = CardLight),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("+ Add Set", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = notesInput,
            onValueChange = { notesInput = it },
            label = { Text("Exercise Notes") },
            placeholder = { Text("How did it feel?") },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.updateActiveExercise(
                    currentExerciseIndex,
                    setsList.firstOrNull()?.first ?: 80f,
                    setsList.size,
                    setsList.firstOrNull()?.second ?: 8,
                    notesInput
                )
                viewModel.completeWorkoutSession {
                    Toast.makeText(context, "Workout Completed!", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Complete Exercise", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// --- SCREEN 4: EXERCISE LIBRARY ---
@Composable
fun ExerciseLibraryScreen(
    viewModel: ExerciseViewModel,
    workoutViewModel: WorkoutViewModel,
    navController: NavController
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedMuscle by viewModel.selectedMuscle.collectAsState()
    val exercises by viewModel.exerciseList.collectAsState()

    val muscles = listOf("All", "Chest", "Back", "Legs", "Shoulders", "Biceps", "Triceps")

    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Exercise Library", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Custom", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
            placeholder = { Text("Search exercises...") },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            muscles.forEach { muscle ->
                val isSelected = muscle == selectedMuscle
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) PrimaryPurple else CardDark,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { viewModel.setSelectedMuscle(muscle) }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(muscle, color = if (isSelected) Color.White else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(exercises) { ex ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardDark, RoundedCornerShape(16.dp))
                        .clickable {
                            if (workoutViewModel.isAddMode) {
                                workoutViewModel.isAddMode = false
                                workoutViewModel.prepareExerciseLog(ex.name, ex.targetMuscle, ex.equipment, ex.category)
                                navController.navigate("workout_detail")
                            } else {
                                viewModel.selectExerciseForAnalytics(ex.name)
                                navController.navigate("exercise_analytics")
                            }
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(PrimaryPurple.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(ex.name.take(2).uppercase(), color = PrimaryPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(ex.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${ex.targetMuscle} • ${ex.equipment}", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                    IconButton(onClick = { viewModel.toggleFavorite(ex) }) {
                        Icon(
                            imageVector = if (ex.isFavorite) Icons.Default.Star else Icons.Outlined.Star,
                            contentDescription = "Fav",
                            tint = if (ex.isFavorite) WarningOrange else TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var newName by remember { mutableStateOf("") }
        var newMuscle by remember { mutableStateOf("Chest") }
        var newEquipment by remember { mutableStateOf("Barbell") }
        var newCategory by remember { mutableStateOf("Push") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Custom Exercise") },
            text = {
                Column {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Exercise Name") })
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(value = newMuscle, onValueChange = { newMuscle = it }, label = { Text("Target Muscle") })
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(value = newEquipment, onValueChange = { newEquipment = it }, label = { Text("Equipment") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newName.isNotBlank()) {
                        viewModel.addCustomExercise(newName, newMuscle, newEquipment, newCategory)
                        showAddDialog = false
                    }
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// --- SCREEN 5: EXERCISE ANALYTICS ---
@Composable
fun ExerciseAnalyticsScreen(
    viewModel: ExerciseViewModel,
    navController: NavController
) {
    val exerciseName by viewModel.selectedExerciseForAnalytics.collectAsState()

    val filters = listOf("7D", "30D", "90D", "1Y", "All")
    var selectedFilter by remember { mutableStateOf("30D") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(exerciseName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Barbell", color = TextSecondary, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        FilterSelector(
            filters = filters,
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Weight Progress
        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Weight Progress", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("vs 30 days ago", color = TextSecondary, fontSize = 11.sp)
                }
                Text("+15.0 kg", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)) {
                GlowingLineChart(
                    points = listOf(60f, 65f, 70f, 75f, 80f),
                    labels = listOf("24 Mar", "31 Mar", "7 Apr", "14 Apr", "21 Apr")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Volume Progress
        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Volume Progress", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("vs 30 days ago", color = TextSecondary, fontSize = 11.sp)
                }
                Text("+3,200 kg", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)) {
                GlowingBarChart(
                    values = listOf(1440f, 1560f, 1800f, 2100f, 2400f),
                    labels = listOf("24 Mar", "31 Mar", "7 Apr", "14 Apr", "21 Apr")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reps Progress
        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Reps Progress", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("vs 30 days ago", color = TextSecondary, fontSize = 11.sp)
                }
                Text("+12 reps", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)) {
                GlowingBarChart(
                    values = listOf(24f, 24f, 26f, 28f, 30f),
                    labels = listOf("24 Mar", "31 Mar", "7 Apr", "14 Apr", "21 Apr")
                )
            }
        }
    }
}

// --- SCREEN 6: NUTRITION TRACKER ---
@Composable
fun NutritionScreen(
    viewModel: NutritionViewModel,
    navController: NavController
) {
    val date by viewModel.todayDate.collectAsState()
    val statsState by viewModel.nutritionStats.collectAsState()

    var showAddSheet by remember { mutableStateOf(false) }
    var showQuickCompleteDialog by remember { mutableStateOf(false) }

    val stats = statsState ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Text("Nutrition", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null, tint = Color.White, modifier = Modifier.clickable { viewModel.adjustDate(-1) })
            Spacer(modifier = Modifier.width(16.dp))
            Text(date, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(16.dp))
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.White, modifier = Modifier.clickable { viewModel.adjustDate(1) })
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            val progress = if (stats.targetCalories == 0) 0f else stats.consumedCalories.toFloat() / stats.targetCalories.toFloat()
            PremiumProgressRing(
                progress = progress,
                targetText = "${stats.targetCalories} kcal",
                consumedText = "${stats.consumedCalories}",
                ringColor = if (stats.consumedCalories in (stats.targetCalories-200)..(stats.targetCalories+200)) SuccessGreen else DeclinedRed
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.width(160.dp)
            ) {
                NutritionProgressBar(
                    label = "Protein",
                    consumed = stats.consumedProtein,
                    target = stats.targetProtein,
                    unit = "g",
                    color = PrimaryPurple
                )
                NutritionProgressBar(
                    label = "Carbs",
                    consumed = stats.consumedCarbs,
                    target = stats.targetCarbs,
                    unit = "g",
                    color = PrimaryBlue
                )
                NutritionProgressBar(
                    label = "Fat",
                    consumed = stats.consumedFat,
                    target = stats.targetFat,
                    unit = "g",
                    color = WarningOrange
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { showAddSheet = true },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Food", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = { showQuickCompleteDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("+ Complete Calorie", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Today's Foods", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        PremiumCard {
            if (stats.entries.isEmpty()) {
                Text("No food logged today", color = TextSecondary, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            } else {
                stats.entries.forEachIndexed { index, entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(PrimaryBlue.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(entry.foodName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("P: ${entry.protein}g • C: ${entry.carbs}g • F: ${entry.fat}g", color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${entry.calories} kcal", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { viewModel.deleteFood(entry.id) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DeclinedRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (index < stats.entries.size - 1) {
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddFoodSheet(
            onDismiss = { showAddSheet = false },
            onAdd = { name, cal, p, c, f ->
                viewModel.addFood(name, cal, p, c, f)
                showAddSheet = false
            }
        )
    }

    if (showQuickCompleteDialog) {
        var quickCalories by remember { mutableStateOf(stats.targetCalories.toString()) }
        var quickProtein by remember { mutableStateOf(stats.targetProtein.toString()) }
        var quickCarbs by remember { mutableStateOf(stats.targetCarbs.toString()) }
        var quickFat by remember { mutableStateOf(stats.targetFat.toString()) }

        AlertDialog(
            onDismissRequest = { showQuickCompleteDialog = false },
            title = { Text("Complete Calorie & Nutrition targets") },
            text = {
                Column {
                    Text("Add entire day's target at once as a quick entry:", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(value = quickCalories, onValueChange = { quickCalories = it }, label = { Text("Calories (kcal)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        OutlinedTextField(value = quickProtein, onValueChange = { quickProtein = it }, label = { Text("Protein (g)") }, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(value = quickCarbs, onValueChange = { quickCarbs = it }, label = { Text("Carbs (g)") }, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(value = quickFat, onValueChange = { quickFat = it }, label = { Text("Fat (g)") }, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addFood(
                        name = "Quick Complete Calorie",
                        calories = quickCalories.toIntOrNull() ?: stats.targetCalories,
                        protein = quickProtein.toIntOrNull() ?: stats.targetProtein,
                        carbs = quickCarbs.toIntOrNull() ?: stats.targetCarbs,
                        fat = quickFat.toIntOrNull() ?: stats.targetFat
                    )
                    showQuickCompleteDialog = false
                }) {
                    Text("Complete Day")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuickCompleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun NutritionProgressBar(
    label: String,
    consumed: Int,
    target: Int,
    unit: String,
    color: Color
) {
    val fraction = if (target == 0) 0f else consumed.toFloat() / target.toFloat()
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = TextSecondary, fontSize = 11.sp)
            Text("$consumed / $target $unit", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            color = color,
            trackColor = color.copy(alpha = 0.15f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

// --- SCREEN 8: BODY MEASUREMENTS ---
@Composable
fun MeasurementsScreen(
    viewModel: MeasurementViewModel,
    profileViewModel: ProfileViewModel
) {
    val measurements by viewModel.measurements.collectAsState()
    val profile by profileViewModel.profile.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Measurements", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (measurements.isEmpty()) {
                item {
                    Text("No measurements recorded", color = TextSecondary, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            } else {
                items(measurements) { m ->
                    PremiumCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(m.date, color = TextSecondary, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Weight: ", color = TextSecondary, fontSize = 13.sp)
                                    Text("${m.weight} kg", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Waist: ", color = TextSecondary, fontSize = 13.sp)
                                    Text("${m.waist} cm", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Biceps: ", color = TextSecondary, fontSize = 13.sp)
                                    Text("${m.biceps} cm", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Body Fat: ", color = TextSecondary, fontSize = 13.sp)
                                    Text("${String.format(Locale.US, "%.1f", m.bodyFat)} %", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                            IconButton(onClick = { viewModel.deleteMeasurement(m.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DeclinedRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var weight by remember { mutableStateOf("") }
        var waist by remember { mutableStateOf("") }
        var biceps by remember { mutableStateOf("") }
        var neck by remember { mutableStateOf("39") }

        val calculatedBodyFat = remember(weight, waist, neck) {
            val w = weight.toFloatOrNull() ?: 0f
            val ws = waist.toFloatOrNull() ?: 0f
            val n = neck.toFloatOrNull() ?: 0f
            val h = profile.heightCm.toFloat()
            val a = profile.age
            val s = profile.sex
            calculateBodyFat(w, h, ws, n, a, s)
        }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Log New Entry") },
            text = {
                Column {
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = waist, onValueChange = { waist = it }, label = { Text("Waist Circumference (cm)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = neck, onValueChange = { neck = it }, label = { Text("Neck Circumference (cm)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = biceps, onValueChange = { biceps = it }, label = { Text("Biceps (cm)") })
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardLight, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Auto-Calculated Body Fat", color = TextSecondary, fontSize = 12.sp)
                        Text(
                            text = "${String.format(Locale.US, "%.1f", calculatedBodyFat)}%",
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Text(
                        text = "Calculated using US Navy Circumference formula.",
                        color = Color.Gray,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addMeasurement(
                        weight = weight.toFloatOrNull() ?: 80f,
                        waist = waist.toFloatOrNull() ?: 85f,
                        biceps = biceps.toFloatOrNull() ?: 38f,
                        bodyFat = calculatedBodyFat,
                        chest = 100f,
                        neck = neck.toFloatOrNull() ?: 39f,
                        height = profile.heightCm.toFloat(),
                        age = profile.age,
                        sex = profile.sex
                    )
                    showAddDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// --- SCREEN 9: WORKOUT PLANNER ---
@Composable
fun WeeklyPlannerScreen(
    viewModel: PlannerViewModel,
    exerciseViewModel: ExerciseViewModel
) {
    val days by viewModel.plannerDays.collectAsState()
    val allExercises by exerciseViewModel.exerciseList.collectAsState()

    var editingDay by remember { mutableStateOf<WorkoutPlanDay?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Text("Weekly Planner", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("21 - 27 Apr 2025", color = TextSecondary, fontSize = 13.sp)

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(days) { day ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardDark, RoundedCornerShape(16.dp))
                        .clickable { editingDay = day }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Day ${day.day} - ${day.bodyPart}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (day.exercises.isEmpty()) "Rest Day" else day.exercises.joinToString(", "),
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
                }
            }
        }
    }

    if (editingDay != null) {
        val currentDay = editingDay!!
        AlertDialog(
            onDismissRequest = { editingDay = null },
            title = { Text("Day ${currentDay.day} - ${currentDay.bodyPart}") },
            text = {
                Column(modifier = Modifier.height(300.dp)) {
                    Text("Exercises in this routine:", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        itemsIndexed(currentDay.exercises) { index, ex ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { viewModel.moveExercise(currentDay.day, index, (index - 1).coerceAtLeast(0)) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = null)
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(ex, color = Color.White)
                                }
                                IconButton(onClick = { viewModel.removeExerciseFromDay(currentDay.day, ex); editingDay = currentDay.copy(exercises = currentDay.exercises.filter { it != ex }) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DeclinedRed)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { showAddDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Add Exercise")
                    }
                }
            },
            confirmButton = {
                Button(onClick = { editingDay = null }) { Text("Done") }
            }
        )
    }

    if (showAddDialog && editingDay != null) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Exercise to Planner") },
            text = {
                Column(modifier = Modifier.height(300.dp)) {
                    LazyColumn {
                        items(allExercises) { ex ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.addExerciseToDay(editingDay!!.day, ex.name)
                                        showAddDialog = false
                                        editingDay = editingDay!!.copy(exercises = editingDay!!.exercises + ex.name)
                                    }
                                    .padding(12.dp)
                            ) {
                                Text(ex.name, color = Color.White)
                            }
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}

// --- SCREEN 10: PROFILE & SETTINGS ---
@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    settingsViewModel: SettingsViewModel,
    navController: NavController
) {
    val profile by profileViewModel.profile.collectAsState()
    val totalWorkouts by profileViewModel.totalWorkouts.collectAsState()
    val workoutStreak by profileViewModel.workoutStreak.collectAsState()
    val dietStreak by profileViewModel.dietStreak.collectAsState()
    val favMuscle by profileViewModel.favoriteMuscle.collectAsState()

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(PrimaryPurple.copy(alpha = 0.4f), PrimaryBlue.copy(alpha = 0.4f))),
                    RoundedCornerShape(24.dp)
                )
                .padding(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(profile.name.take(1), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(profile.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Fitness Enthusiast", color = TextSecondary, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { navController.navigate("edit_profile") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f))
                ) {
                    Text("Edit Profile", color = Color.White)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    ProfileStatItem("Age", "${profile.age}")
                    ProfileStatItem("Height", "${profile.heightCm} cm")
                    ProfileStatItem("Weight", "${profile.weightKg} kg")
                    ProfileStatItem("Sex", profile.sex)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Lifetime Statistics", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        PremiumCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Workouts", color = TextSecondary, fontSize = 11.sp)
                    Text("$totalWorkouts", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Workout Streak", color = TextSecondary, fontSize = 11.sp)
                    Text("$workoutStreak Days", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Diet Streak", color = TextSecondary, fontSize = 11.sp)
                    Text("$dietStreak Days", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Fav Muscle", color = TextSecondary, fontSize = 11.sp)
                    Text(favMuscle, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Settings", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        PremiumCard {
            SettingsItem("Backup Data", Icons.Default.Add, onClick = {
                settingsViewModel.backupData()
                Toast.makeText(context, "Backup Created Locally!", Toast.LENGTH_SHORT).show()
            })
            SettingsItem("Restore Data", Icons.Outlined.CheckCircle, onClick = {
                settingsViewModel.restoreData(context)
                Toast.makeText(context, "Data Restored!", Toast.LENGTH_SHORT).show()
            })
            SettingsItem("Reload Exercise Library", Icons.Outlined.Refresh, onClick = {
                settingsViewModel.reloadExerciseLibrary()
                Toast.makeText(context, "Library reloaded!", Toast.LENGTH_SHORT).show()
            })
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Dark Mode", color = Color.White)
                }
                Switch(checked = true, onCheckedChange = {})
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))
            SettingsItem("About App", Icons.Outlined.Info, onClick = {
                Toast.makeText(context, "MetricMass v1.0.0", Toast.LENGTH_SHORT).show()
            })
        }
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = TextSecondary, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingsItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row {
            Icon(icon, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, color = Color.White)
        }
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
    }
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))
}

// --- SCREEN 7: ADD FOOD DIALOG/SHEET ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodSheet(
    onDismiss: () -> Unit,
    onAdd: (String, Int, Int, Int, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.Gray) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 36.dp)
        ) {
            Text("Add Food Item", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Food Name", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = calories,
                onValueChange = { calories = it },
                label = { Text("Calories (kcal)", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it },
                    label = { Text("Protein (g)", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it },
                    label = { Text("Carbs (g)", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it },
                    label = { Text("Fat (g)", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel", color = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAdd(
                                name,
                                calories.toIntOrNull() ?: 0,
                                protein.toIntOrNull() ?: 0,
                                carbs.toIntOrNull() ?: 0,
                                fat.toIntOrNull() ?: 0
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Add Food", color = Color.White)
                }
            }
        }
    }
}

// --- DEDICATED EDIT PROFILE SCREEN ---
@Composable
fun EditProfileScreen(
    profileViewModel: ProfileViewModel,
    settingsViewModel: SettingsViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    val profile by profileViewModel.profile.collectAsState()

    var name by remember(profile) { mutableStateOf(profile.name) }
    var age by remember(profile) { mutableStateOf(profile.age.toString()) }
    var sex by remember(profile) { mutableStateOf(profile.sex) }
    var height by remember(profile) { mutableStateOf(profile.heightCm.toString()) }
    var weight by remember(profile) { mutableStateOf(profile.weightKg.toString()) }
    var targetCalories by remember(profile) { mutableStateOf(profile.targetCalories.toString()) }
    var targetProtein by remember(profile) { mutableStateOf(profile.targetProtein.toString()) }
    var targetCarbs by remember(profile) { mutableStateOf(profile.targetCarbs.toString()) }
    var targetFat by remember(profile) { mutableStateOf(profile.targetFat.toString()) }

    var selectedGoal by remember { mutableStateOf("Fat Loss") }
    var weightUnit by remember { mutableStateOf("kg") }
    var heightUnit by remember { mutableStateOf("cm") }

    // Dynamic suggested calories relative to goal & target maintenance calories!
    val suggestedCalories = remember(targetCalories, selectedGoal) {
        val base = targetCalories.toIntOrNull() ?: 2200
        when (selectedGoal) {
            "Fat Loss" -> base - 200
            "Muscle Gain" -> base + 300
            else -> base
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 36.dp)
    ) {
        // Custom Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Edit Profile",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Profile Photo Segment
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            Brush.linearGradient(listOf(PrimaryPurple, PrimaryBlue)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(PrimaryPurple, CircleShape)
                        .border(2.dp, BgDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Edit photo",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Change Photo",
                color = PrimaryPurple,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { /* Photo Picker */ }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 1. Personal Information Card
        Text(
            text = "Personal Information",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        PremiumCard {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age") },
                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Gender Selector Row
            Text("Gender", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Male", "Female", "Other").forEach { gender ->
                    val isSelected = sex.equals(gender, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) PrimaryPurple else CardLight,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { sex = gender }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (gender) {
                                    "Male" -> Icons.Default.PlayArrow
                                    "Female" -> Icons.Default.Favorite
                                    else -> Icons.Default.Person
                                },
                                contentDescription = null,
                                tint = if (isSelected) Color.White else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = gender,
                                color = if (isSelected) Color.White else TextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Height and Weight Row
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text("Height ($heightUnit)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight ($weightUnit)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Daily Nutrition Targets Card
        Text(
            text = "Daily Nutrition Targets",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        PremiumCard {
            OutlinedTextField(
                value = targetCalories,
                onValueChange = { targetCalories = it },
                label = { Text("Maintenance Calories") },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = targetProtein,
                    onValueChange = { targetProtein = it },
                    label = { Text("Protein (g)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = targetCarbs,
                    onValueChange = { targetCarbs = it },
                    label = { Text("Carbs (g)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = targetFat,
                    onValueChange = { targetFat = it },
                    label = { Text("Fat (g)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Goal Section Card
        Text(
            text = "Goal",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        PremiumCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardLight, RoundedCornerShape(12.dp))
                    .clickable {
                        selectedGoal = when (selectedGoal) {
                            "Fat Loss" -> "Muscle Gain"
                            "Muscle Gain" -> "Maintain"
                            else -> "Fat Loss"
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(selectedGoal, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Suggested Calories display card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryPurple.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .border(1.dp, PrimaryPurple.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Suggested Calories", color = TextSecondary, fontSize = 11.sp)
                        Text(
                            text = "$suggestedCalories kcal / day",
                            color = PrimaryPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Icon(Icons.Default.Info, contentDescription = null, tint = PrimaryPurple)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Preferences Card
        Text(
            text = "Preferences",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Weight Unit", color = Color.White, fontSize = 14.sp)
                Row(
                    modifier = Modifier
                        .background(CardLight, RoundedCornerShape(8.dp))
                        .padding(2.dp)
                ) {
                    listOf("kg", "lbs").forEach { unit ->
                        val isSelected = weightUnit == unit
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) PrimaryPurple else Color.Transparent,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { weightUnit = unit }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(unit, color = if (isSelected) Color.White else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Height Unit", color = Color.White, fontSize = 14.sp)
                Row(
                    modifier = Modifier
                        .background(CardLight, RoundedCornerShape(8.dp))
                        .padding(2.dp)
                ) {
                    listOf("cm", "ft / in").forEach { unit ->
                        val isSelected = heightUnit == unit
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) PrimaryPurple else Color.Transparent,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { heightUnit = unit }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(unit, color = if (isSelected) Color.White else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 5. Action Buttons
        Button(
            onClick = {
                profileViewModel.updateProfile(
                    name = name,
                    age = age.toIntOrNull() ?: 28,
                    sex = sex,
                    heightCm = height.toDoubleOrNull() ?: 175.0,
                    weightKg = weight.toDoubleOrNull() ?: 82.4,
                    targetCalories = targetCalories.toIntOrNull() ?: 2200,
                    targetProtein = targetProtein.toIntOrNull() ?: 150,
                    targetCarbs = targetCarbs.toIntOrNull() ?: 240,
                    targetFat = targetFat.toIntOrNull() ?: 70
                )
                Toast.makeText(context, "Profile Saved Successfully!", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = { navController.popBackStack() },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFF1F2937)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel", color = Color.White)
        }
    }
}

// --- DEDICATED PERFORMED WORKOUTS LIST SCREEN ---
@Composable
fun PerformedWorkoutsScreen(
    viewModel: WorkoutViewModel,
    exerciseViewModel: ExerciseViewModel,
    navController: NavController
) {
    val state by viewModel.workoutLogState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Performed Workouts", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        val list = state?.sessions ?: emptyList()
        if (list.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No performed workouts logged yet. Start logging to track your stats!",
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(list) { session ->
                    PremiumCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(PrimaryPurple.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PrimaryPurple)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("${session.category} Workout", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(session.date, color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))
                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Select exercise below to view its statistics:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))

                        session.exercises.forEach { ex ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        exerciseViewModel.selectExerciseForAnalytics(ex.exerciseName)
                                        navController.navigate("exercise_analytics")
                                    }
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ex.exerciseName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("View Statistics", color = PrimaryPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
