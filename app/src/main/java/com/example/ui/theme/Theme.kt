package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = MoheetAmber,
    secondary = MoheetTeal,
    tertiary = MoheetBlue,
    background = IndustrialSlateDark,
    surface = IndustrialSurfaceDark,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFFE2E6EA),
    onSurface = Color(0xFFE2E6EA)
)

private val LightColorScheme = lightColorScheme(
    primary = MoheetBlue,
    secondary = MoheetAmber,
    tertiary = MoheetTeal,
    background = IndustrialLightBack,
    surface = IndustrialSurfaceLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF1C2229),
    onSurface = Color(0xFF1C2229)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
