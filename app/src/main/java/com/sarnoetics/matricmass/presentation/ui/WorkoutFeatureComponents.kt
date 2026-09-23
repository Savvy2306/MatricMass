package com.sarnoetics.matricmass.presentation.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarnoetics.matricmass.domain.model.WorkoutSessionExercise
import com.sarnoetics.matricmass.presentation.viewmodel.DashboardViewModel
import com.sarnoetics.matricmass.ui.theme.*
import java.util.Locale

// --- 1. WATER TRACKER WIDGET ON DASHBOARD (Interactive with Goal and Custom Amount dialog) ---
@Composable
fun DashboardWaterWidget(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val waterMl by viewModel.waterIntakeMl.collectAsState()
    val dailyTargetMl by viewModel.waterGoalMl.collectAsState()
    val progress = if (dailyTargetMl > 0) (waterMl.toFloat() / dailyTargetMl).coerceIn(0f, 1f) else 0f

    var showAddWaterDialog by remember { mutableStateOf(false) }
    var isDeductingWater by remember { mutableStateOf(false) }
    var showSetGoalDialog by remember { mutableStateOf(false) }

    PremiumCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(PrimaryCyan.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("💧", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Hydration Tracker",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    // Goal adjustment icon
                    IconButton(
                        onClick = { showSetGoalDialog = true },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Goal",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$waterMl / $dailyTargetMl ml (${(progress * 100).toInt()}%)",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            // Interactive - and + buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // Minus (-) button
                Button(
                    onClick = {
                        isDeductingWater = true
                        showAddWaterDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan.copy(alpha = 0.12f)),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Text("—", color = PrimaryCyan, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }

                // Plus (+) button
                Button(
                    onClick = {
                        isDeductingWater = false
                        showAddWaterDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Log Water Intake",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { progress },
            color = PrimaryCyan,
            trackColor = PrimaryCyan.copy(alpha = 0.12f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }

    // Quick Add/Remove Water Popup Dialog
    if (showAddWaterDialog) {
        var customAmountInput by remember { mutableStateOf("") }
        val presets = listOf(100, 150, 200, 500, 1000)
        val signMultiplier = if (isDeductingWater) -1 else 1

        AlertDialog(
            onDismissRequest = { showAddWaterDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isDeductingWater) "💧 Remove Water Intake" else "💧 Add Water Intake",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = if (isDeductingWater) "Choose amount to remove:" else "Choose amount to add:",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    // Presets Grid / Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.take(3).forEach { ml ->
                            Button(
                                onClick = {
                                    viewModel.addWater(signMultiplier * ml)
                                    showAddWaterDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDeductingWater) DeclinedRed.copy(alpha = 0.12f) else PrimaryCyan.copy(alpha = 0.12f)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${if (isDeductingWater) "-" else "+"}${ml}ml",
                                    color = if (isDeductingWater) DeclinedRed else PrimaryCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.drop(3).forEach { ml ->
                            Button(
                                onClick = {
                                    viewModel.addWater(signMultiplier * ml)
                                    showAddWaterDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDeductingWater) DeclinedRed.copy(alpha = 0.12f) else PrimaryCyan.copy(alpha = 0.12f)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${if (isDeductingWater) "-" else "+"}${ml}ml",
                                    color = if (isDeductingWater) DeclinedRed else PrimaryCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    Text("Or enter custom amount:", color = TextSecondary, fontSize = 13.sp)

                    // Distinct, modern bordered input box with background fill & unit suffix
                    OutlinedTextField(
                        value = customAmountInput,
                        onValueChange = { customAmountInput = it.filter { ch -> ch.isDigit() } },
                        placeholder = { Text("e.g. 350", color = TextSecondary.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            Text("ml", color = TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp))
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = if (isDeductingWater) DeclinedRed else PrimaryCyan,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color(0xFFF8FAFC)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val enteredVal = customAmountInput.toIntOrNull()
                        if (enteredVal != null && enteredVal > 0) {
                            viewModel.addWater(signMultiplier * enteredVal)
                        }
                        showAddWaterDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDeductingWater) DeclinedRed else PrimaryCyan
                    )
                ) {
                    Text(
                        text = if (isDeductingWater) "Remove" else "Add",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddWaterDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Set Hydration Goal Dialog
    if (showSetGoalDialog) {
        var newGoalInput by remember { mutableStateOf(dailyTargetMl.toString()) }

        AlertDialog(
            onDismissRequest = { showSetGoalDialog = false },
            title = {
                Text("🎯 Set Daily Hydration Goal", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Configure your daily hydration target based on your body weight and training intensity.", color = TextSecondary, fontSize = 13.sp)

                    OutlinedTextField(
                        value = newGoalInput,
                        onValueChange = { newGoalInput = it.filter { ch -> ch.isDigit() } },
                        placeholder = { Text("3000", color = TextSecondary.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            Text("ml", color = TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp))
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = PrimaryCyan,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color(0xFFF8FAFC)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val g = newGoalInput.toIntOrNull()
                        if (g != null && g > 0) {
                            viewModel.setWaterGoal(g)
                        }
                        showSetGoalDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan)
                ) {
                    Text("Save Goal", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSetGoalDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

// --- 2. 1RM CALCULATOR HELPER ---
fun calculate1RM(weightKg: Float, reps: Int): Float {
    if (reps <= 0 || weightKg <= 0f) return 0f
    if (reps == 1) return weightKg
    // Brzycki Formula: 1RM = Weight / (1.0278 - 0.0278 * Reps)
    val factor = 1.0278f - (0.0278f * reps.coerceAtMost(30))
    return if (factor > 0f) weightKg / factor else weightKg
}

// --- 3. FLOATING REST TIMER OVERLAY ---
@Composable
fun FloatingRestTimerBar(
    modifier: Modifier = Modifier
) {
    val remaining by RestTimerManager.remainingSeconds.collectAsState()
    val isRunning by RestTimerManager.isRunning.collectAsState()
    val total by RestTimerManager.totalDuration.collectAsState()

    AnimatedVisibility(
        visible = isRunning && remaining > 0,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut()
    ) {
        val progress = if (total > 0) remaining.toFloat() / total else 0f
        val minutes = remaining / 60
        val seconds = remaining % 60
        val timeString = String.format(Locale.US, "%02d:%02d", minutes, seconds)

        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .background(CardDark, RoundedCornerShape(20.dp))
                .border(1.5.dp, PrimaryPurple.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(PrimaryPurple.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Rest Timer Active", fontSize = 11.sp, color = TextSecondary)
                        Text(timeString, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { RestTimerManager.addTime(30) },
                        colors = ButtonDefaults.buttonColors(containerColor = CardLight),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("+30s", color = PrimaryPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = { RestTimerManager.stopTimer() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel Timer", tint = DeclinedRed)
                    }
                }
            }
        }
    }
}

// --- 4. SHAREABLE WORKOUT COMPLETION CARD DIALOG ---
@Composable
fun ShareableWorkoutDialog(
    sessionExercises: List<WorkoutSessionExercise>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val totalVolume = sessionExercises.sumOf { (it.weightKg * it.sets * it.reps).toDouble() }.toFloat()
    val totalSets = sessionExercises.sumOf { it.sets }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Share to Instagram Story / Feed
                Button(
                    onClick = {
                        val shareText = buildString {
                            append("💪 Workout Completed on MetricMass!\n")
                            append("Total Volume: ${String.format(Locale.US, "%.0f", totalVolume)} kg | Sets: $totalSets\n")
                            append("Exercises: ")
                            append(sessionExercises.distinctBy { it.exerciseName }.joinToString(", ") { it.exerciseName })
                            append("\n\nTracked with MetricMass Fitness OS 🚀")
                        }
                        AchievementShareHelper.shareAchievementToInstagram(
                            context = context,
                            title = "WORKOUT COMPLETE",
                            subtitle = "${sessionExercises.distinctBy { it.exerciseName }.size} Exercises Crushed",
                            metricHighlight = "${String.format(Locale.US, "%.0f", totalVolume)} kg",
                            secondaryMetric = "$totalSets Sets Logged",
                            captionText = shareText
                        )
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE1306C) // Instagram gradient brand pink/crimson
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("📸", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share to Instagram Story", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                // Standard Share
                OutlinedButton(
                    onClick = {
                        val shareText = buildString {
                            append("💪 Workout Completed on MetricMass!\n")
                            append("Total Volume Lifted: ${String.format(Locale.US, "%.0f", totalVolume)} kg\n")
                            append("Total Sets: $totalSets\n")
                            append("Exercises:\n")
                            sessionExercises.groupBy { it.exerciseName }.forEach { (name, exList) ->
                                append("• $name (${exList.size} sets)\n")
                            }
                            append("\nTracked with precision on MetricMass Fitness OS 🚀")
                        }
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Share Workout Summary")
                        context.startActivity(shareIntent)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Other Share Options", color = PrimaryPurple, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Close", color = TextSecondary)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🏆 Workout Complete!", fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(PrimaryPurple.copy(alpha = 0.08f), BgDark)),
                        RoundedCornerShape(16.dp)
                    )
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("SESSION SUMMARY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${String.format(Locale.US, "%.0f", totalVolume)} kg",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text("Total Weight Moved", fontSize = 12.sp, color = TextSecondary)

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFE2E8F0))
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Sets Logged", fontSize = 11.sp, color = TextSecondary)
                        Text("$totalSets", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Exercises", fontSize = 11.sp, color = TextSecondary)
                        Text("${sessionExercises.distinctBy { it.exerciseName }.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }
            }
        }
    )
}
