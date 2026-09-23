package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarnoetics.matricmass.domain.model.WorkoutPlanDay
import com.sarnoetics.matricmass.presentation.viewmodel.ExerciseViewModel
import com.sarnoetics.matricmass.presentation.viewmodel.PlannerViewModel
import com.sarnoetics.matricmass.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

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
            .padding(bottom = 16.dp)
    ) {
        val currentWeekRange = remember {
            val cal = Calendar.getInstance()
            cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
            val format = SimpleDateFormat("d MMM", Locale.US)
            val start = format.format(cal.time)
            cal.add(Calendar.DAY_OF_WEEK, 6)
            val end = SimpleDateFormat("d MMM yyyy", Locale.US).format(cal.time)
            "$start - $end"
        }

        Text("Weekly Planner", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(currentWeekRange, color = TextSecondary, fontSize = 13.sp)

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
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                        .clickable { editingDay = day }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Day ${day.day} - ${day.bodyPart}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                    Text("Exercises in this routine:", fontWeight = FontWeight.Bold, color = TextPrimary)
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
                                    Text(ex, color = TextPrimary)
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
                                Text(ex.name, color = TextPrimary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
