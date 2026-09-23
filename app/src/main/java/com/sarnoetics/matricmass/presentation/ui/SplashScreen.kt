package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarnoetics.matricmass.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    var startLogoAnimation by remember { mutableStateOf(false) }
    var startSubheadingAnimation by remember { mutableStateOf(false) }

    // 1. Logo & Name Animation (Smooth Scale & Fade)
    val scale by animateFloatAsState(
        targetValue = if (startLogoAnimation) 1f else 0.82f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "logoScale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (startLogoAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "logoAlpha"
    )

    // 2. Subheading Animation (Staggered Slide-Up & Fade-In)
    val subAlpha by animateFloatAsState(
        targetValue = if (startSubheadingAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "subAlpha"
    )

    val subOffsetY by animateFloatAsState(
        targetValue = if (startSubheadingAnimation) 0f else 22f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "subOffsetY"
    )

    LaunchedEffect(Unit) {
        startLogoAnimation = true
        delay(350) // Stagger before subheading reveals
        startSubheadingAnimation = true
        delay(1450) // Allow user to perceive the animated tagline before instant seamless transition
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFCFCFE),
                        Color(0xFFF7F8FC),
                        Color(0xFFEEF2FF)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // App Logo with subtle elevation and soft purple shadow
            Image(
                painter = painterResource(id = R.drawable.matricmass_logo),
                contentDescription = "MetricMass Logo",
                modifier = Modifier
                    .size(96.dp)
                    .scale(scale)
                    .alpha(alpha)
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(24.dp),
                        spotColor = Color(0x406257F5),
                        ambientColor = Color(0x203B9CFF)
                    )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // App Name: MetricMass (Dual Tone Brand Typography)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .scale(scale)
                    .alpha(alpha)
            ) {
                Text(
                    text = "Metric",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF111B36),
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Mass",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF6257F5),
                    letterSpacing = (-0.5).sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Animated Subheading: "Train   •   Track   •   Transform"
            Text(
                text = "Train   •   Track   •   Transform",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF71809A),
                letterSpacing = 1.4.sp,
                modifier = Modifier
                    .graphicsLayer {
                        this.alpha = subAlpha
                        this.translationY = subOffsetY
                    }
            )
        }
    }
}

