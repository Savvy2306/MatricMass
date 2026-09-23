package com.sarnoetics.matricmass.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

// Permanent Luxury Light Color Scheme
private val LightColorScheme = lightColorScheme(
    primary = PrimaryIndigo,
    secondary = PrimaryPurple,
    tertiary = PrimaryBlue,
    background = BgDark,
    surface = CardDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    primaryContainer = CardLight,
    secondaryContainer = CardLight
)

@Composable
fun MetricMassTheme(
    content: @Composable () -> Unit
) {
    // 1. Force fixed font scale (1.0f) so system font scaling / accessibility text sizes do not alter app layout
    val currentDensity = LocalDensity.current
    val fixedDensity = Density(
        density = currentDensity.density,
        fontScale = 1.0f
    )

    // 2. Lock app into LightColorScheme permanently, ignoring system dark mode
    CompositionLocalProvider(
        LocalDensity provides fixedDensity
    ) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = Typography
        ) {
            ProvideTextStyle(value = Typography.bodyLarge) {
                content()
            }
        }
    }
}

