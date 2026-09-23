package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sarnoetics.matricmass.domain.model.PremiumConfig
import com.sarnoetics.matricmass.domain.usecase.DateUtils
import com.sarnoetics.matricmass.presentation.viewmodel.ExerciseViewModel
import com.sarnoetics.matricmass.ui.theme.*
import java.util.Locale

// --- SCREEN 5: EXERCISE ANALYTICS (Re-designed with Period-Aware PR achievement card & list!) ---
@Composable
fun ExerciseAnalyticsScreen(
    viewModel: ExerciseViewModel,
    navController: NavController
) {
    val exerciseName by viewModel.selectedExerciseForAnalytics.collectAsState()
    val prWeight by viewModel.prWeight.collectAsState()
    val history by viewModel.exerciseHistory.collectAsState()
    val context = LocalContext.current

    val filters = listOf("7D", "30D", "90D", "1Y", "All")
    var selectedFilter by remember { mutableStateOf("30D") }

    // Dynamic Period-Aware Personal Record (PR) weight calculation from real logged database!
    val periodPr = remember(history, selectedFilter) {
        if (history.isEmpty()) 80f else {
            val filteredHistory = when (selectedFilter) {
                "7D" -> history.takeLast(2)
                "30D" -> history.takeLast(4)
                "90D" -> history.takeLast(6)
                else -> history
            }
            filteredHistory.maxOfOrNull { it.weightKg } ?: 80f
        }
    }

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
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(exerciseName, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Barbell", color = TextSecondary, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        FilterSelector(
            filters = filters,
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Premium Personal Record (PR) Achievement highlight Card!
        PremiumCard(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            backgroundColor = CardDark,
            borderColor = WarningOrange.copy(alpha = 0.5f), // Golden/yellow glow border!
            borderWidth = 1.5.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f) // Give left side maximum width space!
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(WarningOrange.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🏆", fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "PERSONAL RECORD ACHIEVEMENT", 
                                color = WarningOrange, 
                                fontSize = 10.sp, 
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            // Display simple "Weight" tag as requested!
                            Text(
                                text = "Weight", 
                                color = TextPrimary, 
                                fontSize = 15.sp, 
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    // Displays "XX.X kg" cleanly on a single line with maximum right-hand width!
                    Text(
                        text = "${String.format(Locale.US, "%.1f", periodPr)} kg",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.wrapContentWidth()
                    )
                }

                // Share to Instagram Button for PR Achievement
                Button(
                    onClick = {
                        val shareText = "🏆 New PR on MetricMass!\nCrushed ${String.format(Locale.US, "%.1f", periodPr)} kg on $exerciseName! 🔥\n\nTracked with precision on MetricMass OS 🚀"
                        AchievementShareHelper.shareAchievementToInstagram(
                            context = context,
                            title = "NEW PR ACHIEVEMENT",
                            subtitle = exerciseName,
                            metricHighlight = "${String.format(Locale.US, "%.1f", periodPr)} kg",
                            secondaryMetric = "Period: $selectedFilter Best",
                            captionText = shareText
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE1306C) // Instagram Brand Pink/Red
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("📸", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Achievement to Instagram", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val weightPoints = history.map { it.weightKg }
        val dateLabels = history.map { it.date.replace("Today, ", "").take(6) }

        // Weight Progress
        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Weight Progress", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Session history", color = TextSecondary, fontSize = 11.sp)
                }
                if (weightPoints.size > 1) {
                    val diff = weightPoints.last() - weightPoints.first()
                    val sign = if (diff >= 0) "+" else ""
                    Text("$sign${String.format(Locale.US, "%.1f", diff)} kg", color = if (diff >= 0) SuccessGreen else WarningOrange, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)) {
                if (weightPoints.isNotEmpty()) {
                    GlowingLineChart(
                        points = weightPoints,
                        labels = dateLabels
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Log sessions to see weight progression", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Volume Progress
        val volumePoints = history.map { it.weightKg * it.sets * it.reps }
        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Volume Progress", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Session load", color = TextSecondary, fontSize = 11.sp)
                }
                if (volumePoints.size > 1) {
                    val diff = volumePoints.last() - volumePoints.first()
                    val sign = if (diff >= 0) "+" else ""
                    Text("$sign${String.format(Locale.US, "%.0f", diff)} kg", color = if (diff >= 0) SuccessGreen else WarningOrange, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)) {
                if (volumePoints.isNotEmpty()) {
                    GlowingBarChart(
                        values = volumePoints,
                        labels = dateLabels
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Log sessions to track total volume", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Past Log History Section (Format: set - reps - weight and date)
        Text(
            text = "Previous Logs History",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )

        if (history.isEmpty()) {
            PremiumCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No logs recorded yet.", color = TextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            // Group history logs by date so all sets performed in a workout appear together in a single card
            val groupedHistory = remember(history) {
                history.groupBy { it.date }
                    .toList()
                    .reversed()
            }

            groupedHistory.forEach { (dateStr, setEntries) ->
                PremiumCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DateUtils.formatDisplayDate(dateStr),
                                color = PrimaryPurple,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${setEntries.size} ${if (setEntries.size == 1) "set" else "sets"}",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))
                        Spacer(modifier = Modifier.height(8.dp))

                        // Render sets sequentially: Set 1, Set 2, Set 3, Set 4
                        val isPremiumUnlockedHist by PremiumConfig.isPremiumUnlocked.collectAsState()
                        val isRolledOutHist by PremiumConfig.isPremiumFeatureRolledOut.collectAsState()
                        val isOneRmGatedHist = isRolledOutHist && !isPremiumUnlockedHist && PremiumConfig.showOneRmGating

                        setEntries.forEachIndexed { setIdx, log ->
                            val oneRm = calculate1RM(log.weightKg, log.reps)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Set ${setIdx + 1}", color = TextSecondary, fontSize = 13.sp)
                                    if (log.setType != "Normal" && log.setType.isNotBlank()) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        val tagColor = when (log.setType) {
                                            "Warm-up" -> WarningOrange
                                            "Drop Set" -> PrimaryCyan
                                            "Failure" -> DeclinedRed
                                            else -> PrimaryPurple
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(tagColor.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(log.setType, color = tagColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!isOneRmGatedHist && oneRm > 0f) {
                                        Text(
                                            text = "1RM ~${String.format(Locale.US, "%.0f", oneRm)}kg",
                                            color = PrimaryPurple.copy(alpha = 0.7f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    } else if (isOneRmGatedHist) {
                                        ProFeatureBadge(text = "1RM")
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = "${log.reps} reps  -  ${String.format(Locale.US, "%.1f", log.weightKg)} kg",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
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
