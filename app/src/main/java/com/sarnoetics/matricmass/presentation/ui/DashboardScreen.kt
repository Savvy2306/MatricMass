package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sarnoetics.matricmass.presentation.viewmodel.DashboardViewModel
import com.sarnoetics.matricmass.ui.theme.*
import java.util.Calendar
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    navController: NavController
) {
    val dataState by viewModel.dashboardData.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val context = LocalContext.current

    val data = dataState

    if (data == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDark),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = Color(0xFF6C4DFF),
                modifier = Modifier.size(36.dp),
                strokeWidth = 3.dp
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .navigationBarsPadding()
            .padding(bottom = 120.dp)
    ) {
        val greetingText = remember {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            when (hour) {
                in 5..11 -> "Good morning,"
                in 12..16 -> "Good afternoon,"
                in 17..21 -> "Good evening,"
                else -> "Welcome,"
            }
        }

        // Top Header matching Reference design
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = greetingText,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (data.profile.name.isNotBlank()) data.profile.name else "Alex",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("👋", fontSize = 20.sp)
                }
                Text(
                    text = "Small steps. Big results.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PrimaryPurple.copy(alpha = 0.15f))
                    .border(2.dp, Color(0xFFE2E8F0), CircleShape)
                    .clickable { navController.navigate("profile") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile Avatar",
                    tint = PrimaryPurple,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Water Tracker Widget integrated on the Dashboard
        DashboardWaterWidget(viewModel = viewModel)

        Spacer(modifier = Modifier.height(16.dp))

        // "See Statistics" Button linking to Performed Workouts history list
        Button(
            onClick = { navController.navigate("performed_workouts") },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("See Statistics", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Hero Profile Weight Card (Dynamic delta based on historical measurements)
        val weightDeltaText = remember(data.weightTrend) {
            if (data.weightTrend.size >= 2) {
                val diff = data.weightTrend.last().value - data.weightTrend.first().value
                if (diff >= 0) "↑ +${String.format(Locale.US, "%.1f", diff)} kg"
                else "↓ ${String.format(Locale.US, "%.1f", diff)} kg"
            } else {
                "Stable"
            }
        }
        val isWeightGain = remember(data.weightTrend) {
            if (data.weightTrend.size >= 2) {
                (data.weightTrend.last().value - data.weightTrend.first().value) >= 0
            } else true
        }

        PremiumCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(Color(0xFF3B82F6), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text("Current Weight", fontSize = 12.sp, color = TextSecondary)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (data.currentWeight == 0f) "--" else String.format(Locale.US, "%.1f", data.currentWeight),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("kg", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = weightDeltaText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isWeightGain) SuccessGreen else PrimaryCyan
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            (if (isWeightGain) SuccessGreen else PrimaryCyan).copy(alpha = 0.12f),
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isWeightGain) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (isWeightGain) SuccessGreen else PrimaryCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4 Modern Activity Tiles (Workouts, Calories, Protein, Streak) - with equal height per row (IntrinsicSize.Max)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Workouts Tile (Soft Lavender / Purple tint)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color(0xFFF3F0FF), RoundedCornerShape(18.dp))
                    .border(1.dp, Color(0xFFDDD6FE), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color(0xFF8B5CF6).copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column {
                        Text("Workouts", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("${data.totalWorkouts}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                        Text("this month", fontSize = 10.sp, color = TextSecondary)
                    }
                }
            }

            // Calories Tile (Soft Peach / Amber tint)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color(0xFFFFF7ED), RoundedCornerShape(18.dp))
                    .border(1.dp, Color(0xFFFED7AA), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color(0xFFEA580C).copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🔥", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column {
                        Text("Calories", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (data.caloriesConsumed == 0) "--" else "${data.caloriesConsumed}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(" / ${data.profile.targetCalories}", fontSize = 11.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val calProgress = (data.caloriesConsumed.toFloat() / data.profile.targetCalories).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { calProgress },
                            color = Color(0xFFEA580C),
                            trackColor = Color(0xFFEA580C).copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Protein Tile (Soft Mint / Teal tint)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color(0xFFF0FDF4), RoundedCornerShape(18.dp))
                    .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(SuccessGreen.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🌱", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column {
                        Text("Protein", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (data.proteinConsumed == 0) "--" else "${data.proteinConsumed}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(" / ${data.profile.targetProtein} g", fontSize = 11.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val proteinProgress = (data.proteinConsumed.toFloat() / data.profile.targetProtein).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { proteinProgress },
                            color = SuccessGreen,
                            trackColor = SuccessGreen.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
            }

            // Streak Tile (Soft Emerald / Green tint)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color(0xFFF0FDFA), RoundedCornerShape(18.dp))
                    .border(1.dp, Color(0xFF99F6E4), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color(0xFF0D9488).copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Column {
                            Text("Streak", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${data.workoutStreak}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                            Text("days", fontSize = 10.sp, color = TextSecondary)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("🔥", fontSize = 22.sp)
                        if (data.workoutStreak > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            IconButton(
                                onClick = {
                                    val shareText = "🔥 ${data.workoutStreak}-Day Workout Streak on MetricMass! Staying consistent and crushing fitness goals! 🚀"
                                    AchievementShareHelper.shareAchievementToInstagram(
                                        context = context,
                                        title = "STREAK ACHIEVEMENT",
                                        subtitle = "Workout Consistency",
                                        metricHighlight = "${data.workoutStreak} DAYS",
                                        secondaryMetric = "Total Workouts: ${data.totalWorkouts}",
                                        captionText = shareText
                                    )
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share Streak to Instagram",
                                    tint = Color(0xFFE1306C),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Progress Overview Section with Pill Filter Switcher (Matching Reference)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Progress Trends",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { navController.navigate("performed_workouts") }
            ) {
                Text(
                    text = "View All",
                    color = PrimaryIndigo,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = PrimaryIndigo,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Segmented Filter Selector Bar (7D, 30D, 90D, 1Y)
        FilterSelector(
            filters = listOf("7D", "30D", "90D", "1Y"),
            selectedFilter = when (selectedFilter) {
                "30 Days" -> "30D"
                "90 Days" -> "90D"
                "1 Year" -> "1Y"
                else -> "7D"
            },
            onFilterSelected = {
                val full = when (it) {
                    "30D" -> "30 Days"
                    "90D" -> "90 Days"
                    "1Y" -> "1 Year"
                    else -> "7 Days"
                }
                viewModel.setFilter(full)
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Sparkline Grid (Dynamic data calculation - no hardcoded -1.2kg)
        val dynamicWeightChange = remember(data.weightTrend) {
            if (data.weightTrend.size >= 2) {
                val diff = data.weightTrend.last().value - data.weightTrend.first().value
                if (diff >= 0f) "+${String.format(Locale.US, "%.1f", diff)} kg"
                else "${String.format(Locale.US, "%.1f", diff)} kg"
            } else {
                "Stable"
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                SparklineCard(
                    title = "Weight (kg)",
                    value = if (data.currentWeight == 0f) "--" else "${String.format(Locale.US, "%.1f", data.currentWeight)} kg",
                    change = dynamicWeightChange,
                    isPositive = dynamicWeightChange.startsWith("+"),
                    points = data.weightTrend.map { it.value },
                    labels = data.weightTrend.map { it.label }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Top Improvements",
            color = TextPrimary,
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
                            Text(imp.exerciseName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(imp.changeText, color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("vs last 30 days", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                    if (index < data.topImprovements.size - 1) {
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))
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
    icon: ImageVector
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
                    Text(value, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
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
    isPositive: Boolean,
    points: List<Float>,
    labels: List<String>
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
            Text(value, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
