package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarnoetics.matricmass.domain.model.PremiumConfig
import com.sarnoetics.matricmass.domain.usecase.DateUtils
import com.sarnoetics.matricmass.presentation.viewmodel.MeasurementViewModel
import com.sarnoetics.matricmass.presentation.viewmodel.ProfileViewModel
import com.sarnoetics.matricmass.ui.theme.*
import java.util.Locale

// --- SCREEN 8: BODY MEASUREMENTS ---
@Composable
fun MeasurementsScreen(
    viewModel: MeasurementViewModel,
    profileViewModel: ProfileViewModel
) {
    val measurements by viewModel.measurements.collectAsState()
    val profile by profileViewModel.profile.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    val isPremium by PremiumConfig.isPremiumUnlocked.collectAsState()
    val isRolledOut by PremiumConfig.isPremiumFeatureRolledOut.collectAsState()
    val isGated = isRolledOut && !isPremium && PremiumConfig.showProgressGating

    PremiumGatedContainer(
        isGated = isGated,
        featureTitle = "Progress & Body Measurements",
        featureDescription = "Track body measurements, automatic U.S. Navy body fat calculations, and muscle progress trends."
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDark)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 120.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Measurements", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isGated) {
                        ProFeatureBadge()
                    } else {
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add", tint = TextPrimary)
                        }
                    }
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
                                    Text(DateUtils.formatDisplayDate(m.date), color = TextSecondary, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Weight: ", color = TextSecondary, fontSize = 13.sp)
                                        Text("${m.weight} kg", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("Waist: ", color = TextSecondary, fontSize = 13.sp)
                                        Text("${m.waist} cm", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Biceps: ", color = TextSecondary, fontSize = 13.sp)
                                        Text("${m.biceps} cm", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("Body Fat: ", color = TextSecondary, fontSize = 13.sp)
                                        Text("${String.format(Locale.US, "%.1f", m.bodyFat)} %", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
                    val w = weight.toFloatOrNull() ?: profile.weightKg.toFloat().coerceAtLeast(60f)
                    val ws = waist.toFloatOrNull() ?: 80f
                    val b = biceps.toFloatOrNull() ?: 35f
                    val n = neck.toFloatOrNull() ?: 38f
                    viewModel.addMeasurement(
                        weight = w,
                        waist = ws,
                        biceps = b,
                        bodyFat = calculatedBodyFat,
                        chest = 95f,
                        neck = n,
                        height = profile.heightCm.toFloat().coerceAtLeast(160f),
                        age = if (profile.age > 0) profile.age else 25,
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
