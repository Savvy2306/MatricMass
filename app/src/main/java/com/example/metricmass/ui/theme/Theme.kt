package com.example.metricmass.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PremiumDarkColorScheme = darkColorScheme(
    primary = PrimaryIndigo,
    secondary = PrimaryPurple,
    tertiary = PrimaryBlue,
    background = BgDark,
    surface = CardDark,
    onBackground = Color.White,
    onSurface = Color.White,
    primaryContainer = CardDark,
    secondaryContainer = CardLight
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryIndigo,
    secondary = PrimaryPurple,
    tertiary = PrimaryBlue,
    background = Color(0xFFF3F4F6),
    surface = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black
)

@Composable
fun MetricMassTheme(
    darkTheme: Boolean = true, // Force Dark theme for premium SaaS look as specified
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PremiumDarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
