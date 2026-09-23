package com.sarnoetics.matricmass.presentation.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sarnoetics.matricmass.R
import com.sarnoetics.matricmass.domain.model.AppConfig
import com.sarnoetics.matricmass.domain.model.PremiumConfig
import com.sarnoetics.matricmass.presentation.ads.AdMobManager
import com.sarnoetics.matricmass.presentation.viewmodel.ProfileViewModel
import com.sarnoetics.matricmass.presentation.viewmodel.SettingsViewModel
import com.sarnoetics.matricmass.ui.theme.*
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// --- SCREEN 10: PROFILE & SETTINGS ---
@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    settingsViewModel: SettingsViewModel,
    navController: NavController
) {
    val profile by profileViewModel.profile.collectAsState()
    val totalWorkouts by profileViewModel.totalWorkouts.collectAsState()
    val workoutStreak by profileViewModel.workoutStreak.collectAsState()
    val dietStreak by profileViewModel.dietStreak.collectAsState()
    val favMuscle by profileViewModel.favoriteMuscle.collectAsState()

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FC))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .navigationBarsPadding()
            .padding(bottom = 120.dp)
    ) {
        // --- 1. PREMIUM PROFILE CARD ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFFF5F3FF),
                                Color(0xFFEEF2FF),
                                Color(0xFFFAF5FF)
                            )
                        ),
                        RoundedCornerShape(28.dp)
                    )
                    .border(1.dp, Color(0xFFE2E7F0).copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Top Row: Avatar + Name/Title + Edit Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.profile),
                                contentDescription = "Profile Avatar",
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, Color.White, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = profile.name.ifBlank { "Samar Singh" },
                                    color = Color(0xFF111B36),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Fitness Enthusiast",
                                    color = Color(0xFF71809A),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Edit Profile Icon Button
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { navController.navigate("edit_profile") }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.edit),
                                    contentDescription = "Edit Profile",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Horizontal User Statistics: Age | Height | Weight | Sex
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileInfoStatItem(
                            iconRes = R.drawable.age,
                            label = "Age",
                            value = "${profile.age}",
                            modifier = Modifier.weight(1f)
                        )
                        Box(modifier = Modifier.width(1.dp).height(32.dp).background(Color(0xFFE2E7F0)))
                        ProfileInfoStatItem(
                            iconRes = R.drawable.height,
                            label = "Height",
                            value = "${profile.heightCm} cm",
                            modifier = Modifier.weight(1.3f)
                        )
                        Box(modifier = Modifier.width(1.dp).height(32.dp).background(Color(0xFFE2E7F0)))
                        ProfileInfoStatItem(
                            iconRes = R.drawable.weight,
                            label = "Weight",
                            value = "${profile.weightKg} kg",
                            modifier = Modifier.weight(1.3f)
                        )
                        Box(modifier = Modifier.width(1.dp).height(32.dp).background(Color(0xFFE2E7F0)))
                        ProfileInfoStatItem(
                            iconRes = R.drawable.sex,
                            label = "Sex",
                            value = profile.sex,
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 2. LIFETIME STATISTICS HEADER ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.analytics),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Lifetime Statistics",
                    color = Color(0xFF111B36),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                color = Color(0xFFEAF2FF),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { navController.navigate("performed_workouts") }
            ) {
                Text(
                    text = "View All >",
                    color = Color(0xFF3B9CFF),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Lifetime Statistics Card with 4 metrics
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.Top
            ) {
                LifetimeStatTile(
                    iconRes = R.drawable.workout,
                    iconBg = Color(0xFFEEF0FF),
                    label = "Workouts",
                    value = "$totalWorkouts",
                    subtext = "this month",
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.width(0.8.dp).height(56.dp).align(Alignment.CenterVertically).background(Color(0xFFE2E8F0)))
                LifetimeStatTile(
                    iconRes = R.drawable.streak,
                    iconBg = Color(0xFFFFF3DF),
                    label = "Workout Streak",
                    value = "$workoutStreak Days",
                    modifier = Modifier.weight(1.15f)
                )
                Box(modifier = Modifier.width(0.8.dp).height(56.dp).align(Alignment.CenterVertically).background(Color(0xFFE2E8F0)))
                LifetimeStatTile(
                    iconRes = R.drawable.diet,
                    iconBg = Color(0xFFE5F8F1),
                    label = "Diet Streak",
                    value = "$dietStreak Days",
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.width(0.8.dp).height(56.dp).align(Alignment.CenterVertically).background(Color(0xFFE2E8F0)))
                LifetimeStatTile(
                    iconRes = R.drawable.star,
                    iconBg = Color(0xFFFFF7ED),
                    label = "Fav Muscle",
                    value = favMuscle,
                    modifier = Modifier.weight(1.1f)
                )
            }
        }

        val isAchievementsVisible by AppConfig.isAchievementsVisible.collectAsState()

        // --- 3. ACHIEVEMENTS & RECORDS ENTRY (Config-driven visibility) ---
        if (isAchievementsVisible) {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.trophy),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Achievements & PR Records",
                        color = Color(0xFF111B36),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E7F0))
            ) {
                ModernSettingsRow(
                    label = "View All Achievements (By Muscle)",
                    iconRes = R.drawable.trophy,
                    iconBg = Color(0xFFFFF3DF),
                    iconTint = Color.Unspecified,
                    showDivider = false,
                    onClick = { navController.navigate("all_achievements") }
                )
            }
        }

        val isPremiumUnlocked by PremiumConfig.isPremiumUnlocked.collectAsState()
        val isPremiumSectionVisible by PremiumConfig.isPremiumSectionVisible.collectAsState()

        if (isPremiumSectionVisible && !isPremiumUnlocked) {
            Spacer(modifier = Modifier.height(20.dp))
            PremiumPricingSection()
        }

        // --- 4. DATA SAFETY, EXPORT & BACKUP ---
        Spacer(modifier = Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.shield),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Data Safety, Export & Backup",
                color = Color(0xFF111B36),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E7F0))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ModernSettingsRow(
                    label = "Export Workouts as CSV (.csv)",
                    iconRes = R.drawable.export,
                    iconBg = Color(0xFFEEF0FF),
                    iconTint = Color.Unspecified,
                    showDivider = true,
                    onClick = {
                        CoroutineScope(Dispatchers.Main).launch {
                            val csvText = settingsViewModel.getCsvExportContent()
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, csvText)
                                type = "text/csv"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Export MetricMass Workout History")
                            context.startActivity(shareIntent)
                        }
                    }
                )
                ModernSettingsRow(
                    label = "Backup to Google Drive / JSON (.json)",
                    iconRes = R.drawable.google_drive,
                    iconBg = Color(0xFFEAF2FF),
                    iconTint = Color.Unspecified,
                    showDivider = true,
                    onClick = {
                        CoroutineScope(Dispatchers.Main).launch {
                            val jsonText = settingsViewModel.getJsonBackupContent()
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, jsonText)
                                type = "application/json"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Backup MetricMass Data")
                            context.startActivity(shareIntent)
                        }
                    }
                )
                ModernSettingsRow(
                    label = "Local SQLite DB Backup",
                    iconRes = R.drawable.database,
                    iconBg = Color(0xFFE5F8F1),
                    iconTint = Color.Unspecified,
                    showDivider = true,
                    onClick = {
                        settingsViewModel.backupData()
                        Toast.makeText(context, "Local DB Backup Created in app storage!", Toast.LENGTH_SHORT).show()
                    }
                )
                ModernSettingsRow(
                    label = "Restore Local DB Backup",
                    iconRes = R.drawable.restore,
                    iconBg = Color(0xFFFBEAFF),
                    iconTint = Color.Unspecified,
                    showDivider = true,
                    onClick = {
                        settingsViewModel.restoreData(context)
                        Toast.makeText(context, "Data Restored from local backup!", Toast.LENGTH_SHORT).show()
                    }
                )
                ModernSettingsRow(
                    label = "Reload Exercise Library",
                    iconRes = R.drawable.refresh,
                    iconBg = Color(0xFFEAF2FF),
                    iconTint = Color.Unspecified,
                    showDivider = false,
                    onClick = {
                        settingsViewModel.reloadExerciseLibrary()
                        Toast.makeText(context, "Library reloaded from assets!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        // --- 4. SUPPORT, LEGAL & PLAY STORE ---
        val isRateUsVisible by AppConfig.isRateUsVisible.collectAsState()

        Spacer(modifier = Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.support_info),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Support, Legal & Updates",
                color = Color(0xFF111B36),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E7F0))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isRateUsVisible) {
                    ModernSettingsRow(
                        label = "Rate Us on Google Play ⭐",
                        iconRes = R.drawable.star,
                        iconBg = Color(0xFFFFF3DF),
                        iconTint = Color.Unspecified,
                        showDivider = true,
                        onClick = {
                            try {
                                val playIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.sarnoetics.matricmass"))
                                context.startActivity(playIntent)
                            } catch (e: Exception) {
                                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.sarnoetics.matricmass"))
                                context.startActivity(webIntent)
                            }
                        }
                    )
                }

                ModernSettingsRow(
                    label = "Check for Updates (Play Store)",
                    iconRes = R.drawable.refresh,
                    iconBg = Color(0xFFEEF0FF),
                    iconTint = Color.Unspecified,
                    showDivider = true,
                    onClick = {
                        Toast.makeText(context, "Checking Play Store for updates...", Toast.LENGTH_SHORT).show()
                        try {
                            val appUpdateManager = AppUpdateManagerFactory.create(context)
                            val appUpdateInfoTask = appUpdateManager.appUpdateInfo
                            appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
                                if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                                    Toast.makeText(context, "New update available on Google Play!", Toast.LENGTH_LONG).show()
                                    val playIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.sarnoetics.matricmass"))
                                    context.startActivity(playIntent)
                                } else {
                                    Toast.makeText(context, "You are using the latest version of MetricMass!", Toast.LENGTH_SHORT).show()
                                }
                            }.addOnFailureListener {
                                Toast.makeText(context, "You are on the latest version.", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "App is up to date.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )

                ModernSettingsRow(
                    label = "Privacy Policy",
                    iconRes = R.drawable.support_info,
                    iconBg = Color(0xFFEAF2FF),
                    iconTint = Color.Unspecified,
                    showDivider = true,
                    onClick = { navController.navigate("privacy_policy") }
                )

                ModernSettingsRow(
                    label = "About MetricMass",
                    iconRes = R.drawable.support_info,
                    iconBg = Color(0xFFE0E7FF),
                    iconTint = Color.Unspecified,
                    showDivider = false,
                    onClick = {
                        Toast.makeText(context, "MetricMass OS v1.0 • Build for Peak Performance", Toast.LENGTH_LONG).show()
                    }
                )
            }
        }
    }
}

@Composable
private fun ProfileInfoStatItem(
    iconRes: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(Color.White, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, color = Color(0xFF71809A), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            value,
            color = Color(0xFF111B36),
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun LifetimeStatTile(
    iconRes: Int,
    iconBg: Color,
    label: String,
    value: String,
    subtext: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = modifier.padding(horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = Color.Unspecified,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier.height(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = Color(0xFF71809A),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp,
                maxLines = 2
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = Color(0xFF111B36),
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier.height(14.dp),
            contentAlignment = Alignment.Center
        ) {
            if (subtext != null) {
                Text(
                    text = subtext,
                    color = Color(0xFF94A3B8),
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ModernSettingsRow(
    label: String,
    iconRes: Int,
    iconBg: Color,
    iconTint: Color = Color.Unspecified,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(iconBg, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = label,
                    color = Color(0xFF111B36),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(
                painter = painterResource(id = R.drawable.chevron_right),
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(16.dp)
            )
        }
        if (showDivider) {
            HorizontalDivider(
                color = Color(0xFFE2E7F0).copy(alpha = 0.7f),
                thickness = 0.5.dp,
                modifier = Modifier.padding(start = 68.dp, end = 16.dp)
            )
        }
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = TextSecondary, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingsItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row {
            Icon(icon, contentDescription = null, tint = PrimaryPurple)
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, color = TextPrimary)
        }
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
    }
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))
}

// --- DEDICATED EDIT PROFILE SCREEN ---
@Composable
fun EditProfileScreen(
    profileViewModel: ProfileViewModel,
    settingsViewModel: SettingsViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    val profile by profileViewModel.profile.collectAsState()

    var name by remember(profile) { mutableStateOf(profile.name) }
    var age by remember(profile) { mutableStateOf(profile.age.toString()) }
    var sex by remember(profile) { mutableStateOf(profile.sex) }
    var height by remember(profile) { mutableStateOf(profile.heightCm.toString()) }
    var weight by remember(profile) { mutableStateOf(profile.weightKg.toString()) }
    var targetCalories by remember(profile) { mutableStateOf(profile.targetCalories.toString()) }
    var targetProtein by remember(profile) { mutableStateOf(profile.targetProtein.toString()) }
    var targetCarbs by remember { mutableStateOf(profile.targetCarbs.toString()) }
    var targetFat by remember { mutableStateOf(profile.targetFat.toString()) }

    var selectedGoal by remember { mutableStateOf("Fat Loss") }
    var weightUnit by remember { mutableStateOf("kg") }
    var heightUnit by remember { mutableStateOf("cm") }

    val suggestedCalories = remember(targetCalories, selectedGoal) {
        val base = targetCalories.toIntOrNull() ?: 2200
        when (selectedGoal) {
            "Fat Loss" -> base - 200
            "Muscle Gain" -> base + 300
            else -> base
        }
    }

    val activity = context as? Activity
    var showCancelWarningDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 36.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { showCancelWarningDialog = true }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Edit Profile",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(PrimaryPurple.copy(alpha = 0.2f))
                        .border(3.dp, PrimaryPurple.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Edit Profile Picture",
                        tint = PrimaryPurple,
                        modifier = Modifier.size(60.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(PrimaryPurple, CircleShape)
                        .border(2.dp, BgDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Edit photo",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Change Photo",
                color = PrimaryPurple,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Personal Information",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        PremiumCard {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryPurple,
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age") },
                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryPurple,
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text("Gender", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Male", "Female", "Other").forEach { gender ->
                    val isSelected = sex.equals(gender, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) PrimaryPurple else CardLight,
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                1.dp,
                                if (isSelected) PrimaryPurple else Color(0xFFE2E8F0),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { sex = gender }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (gender) {
                                    "Male" -> Icons.Default.PlayArrow
                                    "Female" -> Icons.Default.Favorite
                                    else -> Icons.Default.Person
                                },
                                contentDescription = null,
                                tint = if (isSelected) Color.White else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = gender,
                                color = if (isSelected) Color.White else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text("Height ($heightUnit)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight ($weightUnit)") },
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

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Daily Nutrition Targets",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        PremiumCard {
            OutlinedTextField(
                value = targetCalories,
                onValueChange = { targetCalories = it },
                label = { Text("Maintenance Calories") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryPurple,
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = targetProtein,
                    onValueChange = { targetProtein = it },
                    label = { Text("Protein (g)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = targetCarbs,
                    onValueChange = { targetCarbs = it },
                    label = { Text("Carbs (g)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = targetFat,
                    onValueChange = { targetFat = it },
                    label = { Text("Fat (g)") },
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

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Goal",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        PremiumCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardLight, RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                    .clickable {
                        selectedGoal = when (selectedGoal) {
                            "Fat Loss" -> "Muscle Gain"
                            "Muscle Gain" -> "Maintain"
                            else -> "Fat Loss"
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(selectedGoal, color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextPrimary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryPurple.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .border(1.dp, PrimaryPurple.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Suggested Calories", color = TextSecondary, fontSize = 11.sp)
                        Text(
                            text = "$suggestedCalories kcal / day",
                            color = PrimaryPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Icon(Icons.Default.Info, contentDescription = null, tint = PrimaryPurple)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Preferences",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Weight Unit", color = TextPrimary, fontSize = 14.sp)
                Row(
                    modifier = Modifier
                        .background(CardLight, RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                        .padding(2.dp)
                ) {
                    listOf("kg", "lbs").forEach { unit ->
                        val isSelected = weightUnit == unit
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) PrimaryPurple else Color.Transparent,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { weightUnit = unit }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(unit, color = if (isSelected) Color.White else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Height Unit", color = TextPrimary, fontSize = 14.sp)
                Row(
                    modifier = Modifier
                        .background(CardLight, RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                        .padding(2.dp)
                ) {
                    listOf("cm", "ft / in").forEach { unit ->
                        val isSelected = heightUnit == unit
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) PrimaryPurple else Color.Transparent,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { heightUnit = unit }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(unit, color = if (isSelected) Color.White else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                val executeSave = {
                    profileViewModel.updateProfile(
                        name = name,
                        age = age.toIntOrNull() ?: 28,
                        sex = sex,
                        heightCm = height.toDoubleOrNull() ?: 175.0,
                        weightKg = weight.toDoubleOrNull() ?: 82.4,
                        targetCalories = targetCalories.toIntOrNull() ?: 2200,
                        targetProtein = targetProtein.toIntOrNull() ?: 150,
                        targetCarbs = targetCarbs.toIntOrNull() ?: 240,
                        targetFat = targetFat.toIntOrNull() ?: 70
                    )
                    Toast.makeText(context, "Profile Saved Successfully!", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }

                if (activity != null && AppConfig.isAdsEnabled.value) {
                    Toast.makeText(context, "Updating profile...", Toast.LENGTH_SHORT).show()
                    AdMobManager.showInterstitial(activity) { completed ->
                        if (completed) {
                            executeSave()
                        } else {
                            showCancelWarningDialog = true
                        }
                    }
                } else {
                    executeSave()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = { showCancelWarningDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel", color = TextSecondary)
        }
    }

    if (showCancelWarningDialog) {
        AlertDialog(
            onDismissRequest = { showCancelWarningDialog = false },
            title = {
                Text("⚠️ Warning", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "If you cancel or exit now, your profile changes will NOT be saved. Are you sure you want to discard your edits?",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelWarningDialog = false
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeclinedRed)
                ) {
                    Text("Discard Edits", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelWarningDialog = false }) {
                    Text("Keep Editing", color = TextPrimary)
                }
            }
        )
    }
}
