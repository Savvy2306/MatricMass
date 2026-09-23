package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sarnoetics.matricmass.domain.model.PremiumConfig
import com.sarnoetics.matricmass.domain.model.WorkoutSessionExercise
import com.sarnoetics.matricmass.presentation.viewmodel.ExerciseViewModel
import com.sarnoetics.matricmass.presentation.viewmodel.WorkoutViewModel
import com.sarnoetics.matricmass.ui.theme.*
import java.util.Locale

// --- SCREEN 2: WORKOUT LOG (With Refined Spacious layout to avoid distortions!) ---
@Composable
fun WorkoutLogScreen(
    viewModel: WorkoutViewModel,
    exerciseViewModel: ExerciseViewModel,
    navController: NavController
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val state by viewModel.workoutLogState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .navigationBarsPadding()
            .padding(bottom = 120.dp)
    ) {
        Text(
            text = "Workout Log",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Date Navigation Control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.adjustDate(-1) }) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Previous Day", tint = TextPrimary)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(selectedDate, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(16.dp))
            IconButton(onClick = { viewModel.adjustDate(1) }) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next Day", tint = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Session Card List (Grouped by Exercise name within the session so multiple sets are displayed cleanly!)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            val sessions = state?.filteredSessions ?: emptyList()
            
            // Group exercises by (sessionId, exerciseName) to display all configured sets together
            data class GroupedExerciseItem(
                val sessionId: Long,
                val exerciseName: String,
                val targetMuscle: String,
                val equipment: String,
                val sets: List<WorkoutSessionExercise>
            )

            val groupedItems = sessions.flatMap { session ->
                session.exercises
                    .groupBy { it.exerciseName }
                    .map { (name, exList) ->
                        val first = exList.first()
                        GroupedExerciseItem(
                            sessionId = session.id,
                            exerciseName = name,
                            targetMuscle = first.targetMuscle,
                            equipment = first.equipment,
                            sets = exList
                        )
                    }
            }

            if (groupedItems.isEmpty()) {
                item {
                    WorkoutEmptyState {
                        viewModel.isAddMode = true
                        navController.navigate("exercise_library")
                    }
                }
            } else {
                items(groupedItems) { group ->
                    val firstEx = group.sets.first()
                    PremiumCard(
                        modifier = Modifier.clickable {
                            exerciseViewModel.selectExerciseForAnalytics(group.exerciseName)
                            navController.navigate("exercise_analytics")
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(PrimaryPurple.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = group.exerciseName.take(1).uppercase(),
                                        color = PrimaryPurple,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = group.exerciseName, 
                                        color = TextPrimary, 
                                        fontWeight = FontWeight.Bold, 
                                        fontSize = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${group.targetMuscle} • ${group.equipment} • ${group.sets.size} ${if (group.sets.size > 1) "sets" else "set"}", 
                                        color = TextSecondary, 
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.wrapContentWidth()
                            ) {
                                var isEditingAllSets by remember { mutableStateOf(false) }
                                
                                IconButton(onClick = { isEditingAllSets = true }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit, 
                                        contentDescription = "Edit All Sets", 
                                        tint = PrimaryPurple, 
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(onClick = { viewModel.deleteSession(group.sessionId) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete, 
                                        contentDescription = "Delete Log", 
                                        tint = DeclinedRed, 
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowRight, 
                                    contentDescription = "View Statistics", 
                                    tint = TextSecondary
                                )
                                
                                if (isEditingAllSets) {
                                    data class EditableSet(
                                        val id: Long,
                                        var weight: String,
                                        var reps: String,
                                        var setType: String
                                    )

                                    val editableSets = remember(group.sets) {
                                        mutableStateListOf<EditableSet>().apply {
                                            addAll(
                                                group.sets.map { s ->
                                                    EditableSet(
                                                        id = s.id,
                                                        weight = s.weightKg.toString(),
                                                        reps = s.reps.toString(),
                                                        setType = s.setType
                                                    )
                                                }
                                            )
                                        }
                                    }

                                    AlertDialog(
                                        onDismissRequest = { isEditingAllSets = false },
                                        title = {
                                            Column {
                                                Text("Edit Sets", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                                Text(firstEx.exerciseName, color = PrimaryPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            }
                                        },
                                        text = {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .verticalScroll(rememberScrollState()),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                editableSets.forEachIndexed { setIdx, editItem ->
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                                                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                                            .padding(10.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text("Set ${setIdx + 1}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                            
                                                            // Set Type Chip
                                                            val tagColors = when (editItem.setType) {
                                                                "Warm-up" -> WarningOrange
                                                                "Drop Set" -> PrimaryCyan
                                                                "Failure" -> DeclinedRed
                                                                else -> PrimaryPurple
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(tagColors.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                                                    .clickable {
                                                                        val nextType = when (editItem.setType) {
                                                                            "Normal" -> "Warm-up"
                                                                            "Warm-up" -> "Drop Set"
                                                                            "Drop Set" -> "Failure"
                                                                            else -> "Normal"
                                                                        }
                                                                        editableSets[setIdx] = editItem.copy(setType = nextType)
                                                                    }
                                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(editItem.setType, color = tagColors, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(8.dp))

                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            OutlinedTextField(
                                                                value = editItem.weight,
                                                                onValueChange = { editableSets[setIdx] = editItem.copy(weight = it) },
                                                                label = { Text("Weight (kg)") },
                                                                singleLine = true,
                                                                colors = OutlinedTextFieldDefaults.colors(
                                                                    focusedTextColor = TextPrimary,
                                                                    unfocusedTextColor = TextPrimary,
                                                                    focusedBorderColor = PrimaryPurple,
                                                                    unfocusedBorderColor = Color(0xFFCBD5E1)
                                                                ),
                                                                modifier = Modifier.weight(1f)
                                                            )

                                                            OutlinedTextField(
                                                                value = editItem.reps,
                                                                onValueChange = { editableSets[setIdx] = editItem.copy(reps = it) },
                                                                label = { Text("Reps") },
                                                                singleLine = true,
                                                                colors = OutlinedTextFieldDefaults.colors(
                                                                    focusedTextColor = TextPrimary,
                                                                    unfocusedTextColor = TextPrimary,
                                                                    focusedBorderColor = PrimaryPurple,
                                                                    unfocusedBorderColor = Color(0xFFCBD5E1)
                                                                ),
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        confirmButton = {
                                            Button(
                                                onClick = {
                                                    editableSets.forEach { editItem ->
                                                        val w = editItem.weight.toFloatOrNull() ?: 60f
                                                        val r = editItem.reps.toIntOrNull() ?: 8
                                                        viewModel.updateLoggedExercise(editItem.id, w, 1, r)
                                                    }
                                                    isEditingAllSets = false
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                                            ) {
                                                Text("Save All Sets", color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        },
                                        dismissButton = {
                                            TextButton(onClick = { isEditingAllSets = false }) {
                                                Text("Cancel", color = TextSecondary)
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))
                        Spacer(modifier = Modifier.height(10.dp))

                        // Render each set with its individual weight, reps and set tag
                        val isPremiumUnlocked by PremiumConfig.isPremiumUnlocked.collectAsState()
                        val isRolledOut by PremiumConfig.isPremiumFeatureRolledOut.collectAsState()
                        val isOneRmGated = isRolledOut && !isPremiumUnlocked && PremiumConfig.showOneRmGating

                        group.sets.forEachIndexed { setIdx, itemEx ->
                            val oneRm = calculate1RM(itemEx.weightKg, itemEx.reps)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Set ${setIdx + 1}", color = TextSecondary, fontSize = 13.sp)
                                    if (itemEx.setType != "Normal") {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        val tagColor = when (itemEx.setType) {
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
                                            Text(itemEx.setType, color = tagColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!isOneRmGated && oneRm > 0f) {
                                        Text(
                                            text = "1RM ~${String.format(Locale.US, "%.0f", oneRm)}kg",
                                            color = PrimaryPurple.copy(alpha = 0.7f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    } else if (isOneRmGated) {
                                        ProFeatureBadge(text = "1RM")
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = "${itemEx.reps} reps  -  ${String.format(Locale.US, "%.1f", itemEx.weightKg)} kg",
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
            Text("Ready to start?", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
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
