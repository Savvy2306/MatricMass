package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sarnoetics.matricmass.presentation.viewmodel.ExerciseViewModel
import com.sarnoetics.matricmass.presentation.viewmodel.WorkoutViewModel
import com.sarnoetics.matricmass.ui.theme.*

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
            .padding(bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Exercise Library", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Custom", tint = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
            placeholder = { Text("Search exercises...") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = PrimaryPurple,
                unfocusedBorderColor = Color(0xFFE2E8F0)
            ),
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
                            if (isSelected) PrimaryPurple else CardLight,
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
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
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
                                .background(PrimaryPurple.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ex.name.take(1).uppercase(),
                                color = PrimaryPurple,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(ex.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${ex.targetMuscle} • ${ex.equipment}", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                    IconButton(onClick = { viewModel.toggleFavorite(ex) }) {
                        Icon(
                            imageVector = if (ex.isFavorite) Icons.Default.Star else Icons.Outlined.Star,
                            contentDescription = "Favorite",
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
