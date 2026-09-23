package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarnoetics.matricmass.R

data class NavItemSpec(
    val route: String,
    val label: String,
    val iconRes: Int
)

@Composable
fun PremiumBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems = remember {
        listOf(
            NavItemSpec("dashboard", "Dashboard", R.drawable.home),
            NavItemSpec("workout_log", "Workout", R.drawable.workout),
            NavItemSpec("nutrition", "Nutrition", R.drawable.nutrition),
            NavItemSpec("measurements", "Progress", R.drawable.progress),
            NavItemSpec("profile", "More", R.drawable.more)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(28.dp),
                    spotColor = Color(0x336C4DFF),
                    ambientColor = Color(0x1A269FEF)
                ),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFFFCFCFE) // Soft white with subtle lavender clarity
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        color = Color(0xFFE0E7FF).copy(alpha = 0.65f),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    navItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        PremiumNavItem(
                            item = item,
                            isSelected = isSelected,
                            onSelect = { onNavigate(item.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumNavItem(
    item: NavItemSpec,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillWidth by animateDpAsState(
        targetValue = if (isSelected) 54.dp else 40.dp,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "pillWidth"
    )

    val labelColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF6C4DFF) else Color(0xFF94A3B8),
        animationSpec = tween(durationMillis = 200),
        label = "labelColor"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color(0xFF8E9BAE),
        animationSpec = tween(durationMillis = 200),
        label = "iconTint"
    )

    val indicatorAlpha by animateDpAsState(
        targetValue = if (isSelected) 4.dp else 0.dp,
        animationSpec = tween(durationMillis = 200),
        label = "indicatorAlpha"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onSelect
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon with Gradient Pill for Selected State
        Box(
            modifier = Modifier
                .width(pillWidth)
                .height(30.dp)
                .then(
                    if (isSelected) {
                        Modifier
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(16.dp),
                                spotColor = Color(0x666C4DFF)
                            )
                            .background(
                                brush = Brush.horizontalGradient(
                                    listOf(Color(0xFF6C4DFF), Color(0xFF269FEF))
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                    } else {
                        Modifier.background(Color.Transparent)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = item.iconRes),
                contentDescription = item.label,
                tint = if (item.route == "profile" && isSelected) Color.White else iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        // Typography
        Text(
            text = item.label,
            color = labelColor,
            fontSize = 11.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )

        // Subtle Active Dot Indicator
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .size(width = indicatorAlpha, height = indicatorAlpha)
                .background(
                    if (isSelected) Color(0xFF6C4DFF) else Color.Transparent,
                    shape = CircleShape
                )
        )
    }
}
