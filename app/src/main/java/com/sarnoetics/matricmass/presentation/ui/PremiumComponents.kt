package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarnoetics.matricmass.domain.model.PremiumConfig
import com.sarnoetics.matricmass.ui.theme.*

// --- 1. PRO FEATURE BADGE (👑 PRO) ---
@Composable
fun ProFeatureBadge(
    modifier: Modifier = Modifier,
    text: String = "PRO"
) {
    Box(
        modifier = modifier
            .background(
                Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706))),
                RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("👑", fontSize = 10.sp)
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = text,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

// --- 2. PREMIUM BLURRED GATING OVERLAY ---
@Composable
fun PremiumGatedContainer(
    isGated: Boolean,
    featureTitle: String,
    featureDescription: String,
    onUnlockClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        // Content (blurred if gated)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isGated) Modifier.blur(10.dp) else Modifier)
        ) {
            content()
        }

        // Overlay when gated
        if (isGated) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.White.copy(alpha = 0.75f))
                    .clickable { onUnlockClick() },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(24.dp)
                        .background(CardDark, RoundedCornerShape(20.dp))
                        .border(1.5.dp, Color(0xFFF59E0B).copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👑", fontSize = 24.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "$featureTitle is a PRO Feature",
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = featureDescription,
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onUnlockClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF59E0B)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text("Upgrade to MetricMass PRO", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// --- 3. PREMIUM PRICING & FEATURE SECTION ---
@Composable
fun PremiumPricingSection(
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    PremiumCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👑", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MetricMass PRO",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                }
                ProFeatureBadge(text = "UNLIMITED")
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Unleash your ultimate physique with advanced strength intelligence, custom nutrition, and full data sovereignty.",
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Feature List
            val proFeatures = listOf(
                "Complete Macro & Calorie Nutrition Tracker",
                "Progress Trends, Sparklines & Body Fat Analytics",
                "Instant CSV & JSON Export to Excel & Google Drive",
                "Live 1RM Strength Estimator & PR Badges",
                "Advanced Set Tagging (Drop Sets, Warm-ups, Failure)",
                "Custom Daily Hydration Targets & Quick Pickers"
            )

            proFeatures.forEach { feat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(Color(0xFFFEF3C7), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(12.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = feat, fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Interactive Pricing Tier Selector (Monthly vs Annual)
            var selectedTier by remember { mutableStateOf("Annual") } // "Monthly" or "Annual"

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Monthly Card
                val isMonthlySelected = selectedTier == "Monthly"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isMonthlySelected) Color(0xFFFEF3C7).copy(alpha = 0.5f) else Color(0xFFF8FAFC),
                            RoundedCornerShape(16.dp)
                        )
                        .border(
                            if (isMonthlySelected) 2.dp else 1.dp,
                            if (isMonthlySelected) Color(0xFFF59E0B) else Color(0xFFE2E8F0),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedTier = "Monthly" }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Monthly", fontSize = 12.sp, color = if (isMonthlySelected) Color(0xFFD97706) else TextSecondary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$2.99", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                        Text("/ month", fontSize = 11.sp, color = TextSecondary)
                    }
                }

                // Annual Card (Best Value)
                val isAnnualSelected = selectedTier == "Annual"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isAnnualSelected) Color(0xFFFEF3C7).copy(alpha = 0.5f) else Color(0xFFF8FAFC),
                            RoundedCornerShape(16.dp)
                        )
                        .border(
                            if (isAnnualSelected) 2.dp else 1.dp,
                            if (isAnnualSelected) Color(0xFFF59E0B) else Color(0xFFE2E8F0),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedTier = "Annual" }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Annual (Save 45%)", fontSize = 11.sp, color = Color(0xFFD97706), fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$19.99", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                        Text("/ year", fontSize = 11.sp, color = TextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = { /* Handle In-App Purchase for selectedTier */ },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF59E0B)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (selectedTier == "Annual") "Start Annual Pro ($19.99/yr)" else "Start Monthly Pro ($2.99/mo)",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
