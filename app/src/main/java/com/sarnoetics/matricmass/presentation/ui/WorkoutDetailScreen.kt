package com.sarnoetics.matricmass.presentation.ui

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sarnoetics.matricmass.domain.model.AppConfig
import com.sarnoetics.matricmass.domain.model.PremiumConfig
import com.sarnoetics.matricmass.domain.model.WorkoutSessionExercise
import com.sarnoetics.matricmass.presentation.ads.AdMobManager
import com.sarnoetics.matricmass.presentation.viewmodel.WorkoutViewModel
import com.sarnoetics.matricmass.ui.theme.*
import java.util.Locale

// --- SCREEN 3: WORKOUT SESSION DETAIL (With Refined Hint & Focus Log Inputs!) ---
@Composable
fun WorkoutDetailScreen(
    viewModel: WorkoutViewModel,
    navController: NavController
) {
    val exercises by viewModel.activeSessionExercises.collectAsState()
    var currentExerciseIndex by remember { mutableStateOf(0) }
    val context = LocalContext.current

    LaunchedEffect(exercises) {
        if (exercises.isEmpty()) {
            navController.popBackStack()
        }
    }

    if (exercises.isEmpty()) {
        return
    }

    val currentEx = exercises[currentExerciseIndex]

    // Maintain Set items with weight, reps and setType tag (Normal, Warm-up, Drop Set, Failure)
    data class SetRowState(
        var weight: String,
        var reps: String,
        var setType: String = "Normal"
    )

    val setsList = remember(currentExerciseIndex) {
        mutableStateListOf(
            SetRowState("", "", "Normal"),
            SetRowState("", "", "Normal"),
            SetRowState("", "", "Normal")
        )
    }

    var notesInput by remember { mutableStateOf("") }
    var restTimerEnabled by remember { mutableStateOf(true) }
    var showShareDialog by remember { mutableStateOf(false) }
    var completedExercisesForShare by remember { mutableStateOf<List<WorkoutSessionExercise>>(emptyList()) }

    Box(modifier = Modifier.fillMaxSize()) {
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
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text("Session Log", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { /* Menu */ }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(currentEx.exerciseName, color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(currentEx.equipment, color = TextSecondary, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(20.dp))

            Text("Performance", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            val prevExerciseRecord by viewModel.previousExerciseRecord.collectAsState()

            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(CardDark, RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text("Current", color = TextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))

                        val displayWeight = setsList.firstOrNull()?.weight?.takeIf { it.isNotBlank() } ?: "80.0"
                        val displaySets = setsList.size
                        Text("$displayWeight kg x $displaySets sets", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(CardDark, RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text("Previous", color = TextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        val prevText = if (prevExerciseRecord != null) {
                            "${String.format(Locale.US, "%.1f", prevExerciseRecord!!.weightKg)} kg x ${prevExerciseRecord!!.reps} x ${prevExerciseRecord!!.sets}"
                        } else {
                            "First time"
                        }
                        Text(prevText, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val currentWeightVal = setsList.firstOrNull()?.weight?.toFloatOrNull() ?: 0f
            val diffWeight: Float? = if (prevExerciseRecord != null && currentWeightVal > 0f) {
                currentWeightVal - prevExerciseRecord!!.weightKg
            } else {
                null
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardDark, RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Progress", color = TextSecondary, fontSize = 14.sp)
                val progressText = when {
                    diffWeight == null -> "New Log"
                    diffWeight > 0f -> "+${String.format(Locale.US, "%.1f", diffWeight)} kg"
                    diffWeight < 0f -> "${String.format(Locale.US, "%.1f", diffWeight)} kg"
                    else -> "Equal to last PR"
                }
                val progressColor = when {
                    diffWeight == null -> PrimaryPurple
                    diffWeight >= 0f -> SuccessGreen
                    else -> WarningOrange
                }
                Text(progressText, color = progressColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Configure Sets & 1RM", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Rest Timer (90s)", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(checked = restTimerEnabled, onCheckedChange = { restTimerEnabled = it })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dynamic Sets Input Table with 1RM Calculation & Set Type Tagging
            val isPremiumUnlockedDetail by PremiumConfig.isPremiumUnlocked.collectAsState()
            val isRolledOutDetail by PremiumConfig.isPremiumFeatureRolledOut.collectAsState()
            val isOneRmGatedDetail = isRolledOutDetail && !isPremiumUnlockedDetail && PremiumConfig.showOneRmGating

            setsList.forEachIndexed { index, rowState ->
                val wVal = rowState.weight.toFloatOrNull() ?: 0f
                val rVal = rowState.reps.toIntOrNull() ?: 0
                val oneRmEst = calculate1RM(wVal, rVal)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(CardDark, RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Set ${index + 1}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))

                            // Set Type Tag Dropdown / Switcher
                            val tagColors = when (rowState.setType) {
                                "Warm-up" -> WarningOrange
                                "Drop Set" -> PrimaryCyan
                                "Failure" -> DeclinedRed
                                else -> PrimaryPurple
                            }
                            Box(
                                modifier = Modifier
                                    .background(tagColors.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                    .clickable {
                                        val nextType = when (rowState.setType) {
                                            "Normal" -> "Warm-up"
                                            "Warm-up" -> "Drop Set"
                                            "Drop Set" -> "Failure"
                                            else -> "Normal"
                                        }
                                        setsList[index] = rowState.copy(setType = nextType)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(rowState.setType, color = tagColors, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (!isOneRmGatedDetail && oneRmEst > 0f) {
                            Text("Est. 1RM: ${String.format(Locale.US, "%.1f", oneRmEst)} kg", fontSize = 11.sp, color = PrimaryIndigo, fontWeight = FontWeight.Bold)
                        } else if (isOneRmGatedDetail && (wVal > 0f || rVal > 0)) {
                            ProFeatureBadge(text = "1RM PRO")
                        }

                        IconButton(
                            onClick = { if (setsList.size > 1) setsList.removeAt(index) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Set", tint = DeclinedRed, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = rowState.weight,
                            onValueChange = { setsList[index] = rowState.copy(weight = it) },
                            placeholder = { Text("Weight (kg)", color = TextSecondary, fontSize = 12.sp) },
                            label = { Text("Weight (kg)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { focusState ->
                                    if (!focusState.isFocused) {
                                        val text = setsList[index].weight
                                        if (text.isNotBlank()) {
                                            val floatVal = text.toFloatOrNull()
                                            if (floatVal != null) {
                                                setsList[index] = rowState.copy(
                                                    weight = String.format(Locale.US, "%.1f", floatVal)
                                                )
                                            }
                                        }
                                    }
                                }
                        )

                        OutlinedTextField(
                            value = rowState.reps,
                            onValueChange = { setsList[index] = rowState.copy(reps = it) },
                            placeholder = { Text("Reps", color = TextSecondary, fontSize = 12.sp) },
                            label = { Text("Reps") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dynamic Add Set Button (triggers Rest Timer if enabled)
            Button(
                onClick = {
                    setsList.add(SetRowState("", "", "Normal"))
                    if (restTimerEnabled) {
                        RestTimerManager.startTimer(90, context)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CardLight),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryPurple)
                Spacer(modifier = Modifier.width(8.dp))
                Text("+ Add Set & Rest 90s", color = PrimaryPurple, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = notesInput,
                onValueChange = { notesInput = it },
                label = { Text("Exercise Notes") },
                placeholder = { Text("How did it feel?") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryPurple,
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Log / Complete Exercise button
            Button(
                onClick = {
                    val detailedSets = setsList.map { item ->
                        val w = item.weight.toFloatOrNull() ?: 80f
                        val r = item.reps.toIntOrNull() ?: 8
                        WorkoutViewModel.ActiveSetInput(w, r, item.setType)
                    }

                    viewModel.saveActiveExerciseDetailedSets(currentExerciseIndex, detailedSets, notesInput)
                    val snapshotExercises = viewModel.activeSessionExercises.value
                    completedExercisesForShare = snapshotExercises

                    val shouldShowAd = AppConfig.onExerciseLogged()

                    viewModel.completeWorkoutSession {
                        Toast.makeText(context, "Exercise Logged Successfully!", Toast.LENGTH_SHORT).show()
                        val act = context as? Activity
                        if (shouldShowAd && act != null) {
                            AdMobManager.showInterstitial(act) {
                                showShareDialog = true
                            }
                        } else {
                            showShareDialog = true
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log & Complete Exercise", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // Floating Rest Timer Bar overlay
        FloatingRestTimerBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )

        // Shareable Workout Completion Dialog
        if (showShareDialog) {
            ShareableWorkoutDialog(
                sessionExercises = completedExercisesForShare,
                onDismiss = {
                    showShareDialog = false
                    navController.popBackStack()
                }
            )
        }
    }
}
