package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sarnoetics.matricmass.domain.model.PersonalRecordAchievement
import com.sarnoetics.matricmass.presentation.viewmodel.ProfileViewModel
import com.sarnoetics.matricmass.ui.theme.*
import java.util.Locale

@Composable
fun AchievementsScreen(
    profileViewModel: ProfileViewModel,
    navController: NavController
) {
    val achievementsByMuscle by profileViewModel.achievementsByMuscle.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Personal Records",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "All-time best achievements by muscle group",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        if (achievementsByMuscle.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(WarningOrange.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🏆", fontSize = 36.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Achievements Yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Log workout sessions to unlock and record your personal bests!",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                achievementsByMuscle.forEach { (muscle, records) ->
                    item {
                        // Section Header per muscle group
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(PrimaryPurple, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = muscle.uppercase(Locale.US),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryPurple,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "(${records.size})",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    items(records) { record ->
                        AchievementRecordCard(
                            achievement = record,
                            onShareToInstagram = {
                                val shareText = "🏆 New PR on MetricMass!\nCrushed ${String.format(Locale.US, "%.1f", record.bestWeightKg)} kg on ${record.exerciseName}! 🔥\n\nTracked with precision on MetricMass OS 🚀"
                                AchievementShareHelper.shareAchievementToInstagram(
                                    context = context,
                                    title = "NEW PR ACHIEVEMENT",
                                    subtitle = record.exerciseName,
                                    metricHighlight = "${String.format(Locale.US, "%.1f", record.bestWeightKg)} kg",
                                    secondaryMetric = "${record.bestSets} sets • ${record.bestReps} reps",
                                    captionText = shareText
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
fun AchievementRecordCard(
    achievement: PersonalRecordAchievement,
    onShareToInstagram: () -> Unit
) {
    PremiumCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = CardDark,
        borderColor = WarningOrange.copy(alpha = 0.5f), // Golden/yellow glow border
        borderWidth = 1.5.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(WarningOrange.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🏆", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "PERSONAL RECORD ACHIEVEMENT",
                            color = WarningOrange,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = achievement.exerciseName,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Target: ${achievement.targetMuscle} • ${achievement.date.replace("Today, ", "")}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // Displays "XX.X kg"
                Text(
                    text = "${String.format(Locale.US, "%.1f", achievement.bestWeightKg)} kg",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.wrapContentWidth()
                )
            }

            // Share to Instagram Button for PR Achievement
            Button(
                onClick = onShareToInstagram,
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
                Text(
                    text = "Share Achievement to Instagram",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
