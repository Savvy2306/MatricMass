package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.sarnoetics.matricmass.R
import com.sarnoetics.matricmass.presentation.viewmodel.ProfileViewModel
import com.sarnoetics.matricmass.ui.theme.*

@Composable
fun OnboardingScreen(
    profileViewModel: ProfileViewModel,
    onComplete: () -> Unit
) {
    // Current step:
    // 0: Welcome splash
    // 1: Name & Gender
    // 2: Age & Body Metrics (Height, Weight)
    // 3: Goal & Nutrition Targets
    // 4: Celebratory Completion Screen
    var currentStep by remember { mutableIntStateOf(0) }

    var nameInput by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Male") }
    var ageInput by remember { mutableStateOf("") }
    var heightInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("") }
    var selectedGoal by remember { mutableStateOf("Muscle Gain") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (currentStep == 0) {
            Image(
                painter = painterResource(id = R.drawable.bg_onboarding),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFF1F5F9),
                                BgDark,
                                Color(0xFFEEF2FF)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (currentStep == 0) Modifier else Modifier.systemBarsPadding())
                .padding(if (currentStep == 0) 0.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Step Progress Indicator (for steps 1..3)
            if (currentStep in 1..3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (step in 1..3) {
                        val isActive = step <= currentStep
                        val animatedWeight by animateFloatAsState(
                            targetValue = if (step == currentStep) 2f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "stepWeight"
                        )
                        Box(
                            modifier = Modifier
                                .weight(animatedWeight)
                                .height(6.dp)
                                .background(
                                    if (isActive) PrimaryPurple else Color(0xFFE2E8F0),
                                    RoundedCornerShape(3.dp)
                                )
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Animated Screen Transition Content
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { it } + fadeIn(tween(400)))
                            .togetherWith(slideOutHorizontally { -it } + fadeOut(tween(300)))
                    } else {
                        (slideInHorizontally { -it } + fadeIn(tween(400)))
                            .togetherWith(slideOutHorizontally { it } + fadeOut(tween(300)))
                    }
                },
                modifier = Modifier.weight(1f),
                label = "onboardingSlide"
            ) { step ->
                when (step) {
                    0 -> WelcomeStepContent(onStart = { currentStep = 1 })
                    1 -> NameAndGenderStep(
                        name = nameInput,
                        onNameChange = { nameInput = it; errorMessage = null },
                        gender = selectedGender,
                        onGenderChange = { selectedGender = it },
                        errorMessage = errorMessage
                    )
                    2 -> MetricsStep(
                        age = ageInput,
                        onAgeChange = { ageInput = it; errorMessage = null },
                        height = heightInput,
                        onHeightChange = { heightInput = it; errorMessage = null },
                        weight = weightInput,
                        onWeightChange = { weightInput = it; errorMessage = null },
                        errorMessage = errorMessage
                    )
                    3 -> GoalStep(
                        selectedGoal = selectedGoal,
                        onGoalChange = { selectedGoal = it }
                    )
                    4 -> CompletionWelcomeStep(
                        name = nameInput.trim(),
                        onFinish = onComplete
                    )
                }
            }

            // Bottom Navigation Actions (Next / Save)
            if (currentStep in 1..3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1) {
                        TextButton(
                            onClick = {
                                errorMessage = null
                                currentStep--
                            }
                        ) {
                            Text("Back", color = TextSecondary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(60.dp))
                    }

                    Button(
                        onClick = {
                            when (currentStep) {
                                1 -> {
                                    if (nameInput.trim().length < 2) {
                                        errorMessage = "Please enter your name to personalize your workouts."
                                    } else {
                                        errorMessage = null
                                        currentStep = 2
                                    }
                                }
                                2 -> {
                                    val a = ageInput.toIntOrNull()
                                    val h = heightInput.toDoubleOrNull()
                                    val w = weightInput.toDoubleOrNull()

                                    if (a == null || a !in 12..100) {
                                        errorMessage = "Please enter a valid age (12 - 100)."
                                    } else if (h == null || h !in 100.0..250.0) {
                                        errorMessage = "Please enter your height in cm (100 - 250)."
                                    } else if (w == null || w !in 30.0..300.0) {
                                        errorMessage = "Please enter your current weight in kg (30 - 300)."
                                    } else {
                                        errorMessage = null
                                        currentStep = 3
                                    }
                                }
                                3 -> {
                                    // Calculate personalized nutrition based on inputs & goal
                                    val w = weightInput.toDoubleOrNull() ?: 75.0
                                    val targetCalories = when (selectedGoal) {
                                        "Fat Loss" -> (w * 26).toInt().coerceIn(1500, 3200)
                                        "Muscle Gain" -> (w * 34).toInt().coerceIn(2000, 3800)
                                        else -> (w * 30).toInt().coerceIn(1800, 3500)
                                    }
                                    val targetProtein = (w * 2.0).toInt().coerceIn(100, 250)
                                    val targetFat = (targetCalories * 0.25 / 9).toInt().coerceIn(40, 100)
                                    val targetCarbs = ((targetCalories - (targetProtein * 4 + targetFat * 9)) / 4).coerceAtLeast(100)

                                    profileViewModel.updateProfile(
                                        name = nameInput.trim(),
                                        age = ageInput.toIntOrNull() ?: 25,
                                        sex = selectedGender,
                                        heightCm = heightInput.toDoubleOrNull() ?: 175.0,
                                        weightKg = w,
                                        targetCalories = targetCalories,
                                        targetProtein = targetProtein,
                                        targetCarbs = targetCarbs,
                                        targetFat = targetFat
                                    )
                                    currentStep = 4
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = if (currentStep == 3) "Save & Continue" else "Continue",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- STEP 0: WELCOME SCREEN (Matching Reference Design) ---
@Composable
private fun WelcomeStepContent(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Prominent large athletic image anchoring the bottom half
        Image(
            painter = painterResource(id = R.drawable.img_man),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth(0.85f)
                .fillMaxHeight(0.55f)
                .offset(x = 20.dp, y = (-10).dp)
        )

        // Foreground content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // Official MetricMass Logo Icon
            Image(
                painter = painterResource(id = R.drawable.matricmass_logo),
                contentDescription = "MetricMass Logo",
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // MetricMass Title (with gradient / dual tone)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Metric",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E2432)
                )
                Text(
                    text = "Mass",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF5B5BF7)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Subtitle
            Text(
                text = "Train   •   Track   •   Transform",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF7E8B9E),
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(52.dp))

            // Hero Headline
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Your",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    lineHeight = 36.sp
                )
                Text(
                    text = "Fitness Journey",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF6C63FF),
                    lineHeight = 36.sp
                )
                Text(
                    text = "Starts Here",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    lineHeight = 36.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Track workouts, analyze\nprogress, monitor biometrics,\nand build lasting fitness streaks \u2014\n100% offline and private.",
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF64748B)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Get Started Button
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF585BF6)
                ),
                shape = RoundedCornerShape(26.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Get Started",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

// --- STEP 1: NAME & GENDER ---
@Composable
private fun NameAndGenderStep(
    name: String,
    onNameChange: (String) -> Unit,
    gender: String,
    onGenderChange: (String) -> Unit,
    errorMessage: String?
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "What's your name?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "We will personalize your daily workouts and streaks.",
            fontSize = 14.sp,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = { Text("Your full name or athlete handle") },
            label = { Text("Athlete Name") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryPurple) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = PrimaryPurple,
                unfocusedBorderColor = Color(0xFFE2E8F0)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Select Gender",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf("Male", "Female", "Other").forEach { g ->
                val isSelected = g == gender
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) PrimaryPurple else CardDark,
                            RoundedCornerShape(16.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) PrimaryPurple else Color(0xFFE2E8F0),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { onGenderChange(g) }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = g,
                        color = if (isSelected) Color.White else TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = errorMessage,
                color = DeclinedRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// --- STEP 2: METRICS (AGE, HEIGHT, WEIGHT) ---
@Composable
private fun MetricsStep(
    age: String,
    onAgeChange: (String) -> Unit,
    height: String,
    onHeightChange: (String) -> Unit,
    weight: String,
    onWeightChange: (String) -> Unit,
    errorMessage: String?
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Tell us about yourself",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "Used to compute your body fat %, baseline calories & strength targets.",
            fontSize = 14.sp,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        OutlinedTextField(
            value = age,
            onValueChange = onAgeChange,
            placeholder = { Text("e.g. 26") },
            label = { Text("Age (Years)") },
            leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = PrimaryPurple) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = PrimaryPurple,
                unfocusedBorderColor = Color(0xFFE2E8F0)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = height,
                onValueChange = onHeightChange,
                placeholder = { Text("178") },
                label = { Text("Height (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryPurple,
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = weight,
                onValueChange = onWeightChange,
                placeholder = { Text("76.5") },
                label = { Text("Weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryPurple,
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = errorMessage,
                color = DeclinedRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// --- STEP 3: GOAL STEP ---
@Composable
private fun GoalStep(
    selectedGoal: String,
    onGoalChange: (String) -> Unit
) {
    val goals = listOf(
        Triple("Muscle Gain", "Hypertrophy & progressive overload focus", Icons.Default.PlayArrow),
        Triple("Fat Loss", "High protein deficit & calorie efficiency", Icons.Default.Favorite),
        Triple("Strength & Maintenance", "Peak 1RM focus & athletic maintenance", Icons.Default.Star)
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "What is your main goal?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "We'll configure your macronutrient balance and dashboard metrics.",
            fontSize = 14.sp,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            goals.forEach { (title, subtitle, icon) ->
                val isSelected = selectedGoal == title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSelected) PrimaryPurple.copy(alpha = 0.08f) else CardDark,
                            RoundedCornerShape(18.dp)
                        )
                        .border(
                            if (isSelected) 2.dp else 1.dp,
                            if (isSelected) PrimaryPurple else Color(0xFFE2E8F0),
                            RoundedCornerShape(18.dp)
                        )
                        .clickable { onGoalChange(title) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                if (isSelected) PrimaryPurple else CardLight,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else PrimaryPurple,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = PrimaryPurple
                        )
                    }
                }
            }
        }
    }
}

// --- STEP 4: CELEBRATION / WELCOME AFTER ONBOARDING ---
@Composable
private fun CompletionWelcomeStep(
    name: String,
    onFinish: () -> Unit
) {
    val scaleAnim = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .scale(scaleAnim.value)
                .size(120.dp)
                .background(SuccessGreen.copy(alpha = 0.15f), CircleShape)
                .border(3.dp, SuccessGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = SuccessGreen,
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Welcome aboard,\n$name! 🎉",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Your personalized training OS is configured and ready. Start logging your first gym session or track today's nutrition!",
            fontSize = 14.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onFinish,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Launch MetricMass", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
        }
    }
}
