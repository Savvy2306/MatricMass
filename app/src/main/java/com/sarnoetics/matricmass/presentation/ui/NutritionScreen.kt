package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sarnoetics.matricmass.domain.model.PremiumConfig
import com.sarnoetics.matricmass.presentation.viewmodel.NutritionViewModel
import com.sarnoetics.matricmass.ui.theme.*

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

    val isPremium by PremiumConfig.isPremiumUnlocked.collectAsState()
    val isRolledOut by PremiumConfig.isPremiumFeatureRolledOut.collectAsState()
    val isGated = isRolledOut && !isPremium && PremiumConfig.showNutritionGating

    PremiumGatedContainer(
        isGated = isGated,
        featureTitle = "Nutrition & Macro Tracker",
        featureDescription = "Log daily calories, protein, carbs, and fat breakdown with intelligent goal rings."
    ) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Nutrition", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                if (isGated) {
                    ProFeatureBadge()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null, tint = TextPrimary, modifier = Modifier.clickable { viewModel.adjustDate(-1) })
                Spacer(modifier = Modifier.width(16.dp))
                Text(date, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(16.dp))
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = TextPrimary, modifier = Modifier.clickable { viewModel.adjustDate(1) })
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

            // Action Buttons: Hidden if user is in free gated mode
            if (!isGated) {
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
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Today's Foods", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
                                    Text(entry.foodName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("P: ${entry.protein}g • C: ${entry.carbs}g • F: ${entry.fat}g", color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${entry.calories} kcal", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { viewModel.deleteFood(entry.id) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DeclinedRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        if (index < stats.entries.size - 1) {
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddFoodSheet(
            onDismiss = { showAddSheet = false },
            onAdd = { name: String, cal: Int, p: Int, c: Int, f: Int ->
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

// --- ADD FOOD SHEET DIALOG ---
@Composable
fun AddFoodSheet(
    onDismiss: () -> Unit,
    onAdd: (name: String, cal: Int, p: Int, c: Int, f: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Food Item",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food Name") },
                    placeholder = { Text("e.g. Chicken Breast") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it },
                    label = { Text("Calories (kcal)") },
                    placeholder = { Text("0") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("Protein (g)") },
                        placeholder = { Text("0") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("Carbs (g)") },
                        placeholder = { Text("0") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text("Fat (g)") },
                        placeholder = { Text("0") },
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
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val calVal = calories.toIntOrNull() ?: 0
                        val pVal = protein.toIntOrNull() ?: 0
                        val cVal = carbs.toIntOrNull() ?: 0
                        val fVal = fat.toIntOrNull() ?: 0
                        onAdd(name, calVal, pVal, cVal, fVal)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text("Add Food", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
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
            Text("$consumed / $target $unit", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
