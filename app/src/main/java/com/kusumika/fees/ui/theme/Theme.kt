package com.kusumika.fees.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Kusumika Mission Color Palette
private val KusumikaPrimary = Color(0xFF2E7D32)      // Green - Education/Growth
private val KusumikaSecondary = Color(0xFFFF6F00)    // Orange - Warmth/Care
private val KusumikaAccent = Color(0xFF1976D2)       // Blue - Trust
private val KusumikaBackground = Color(0xFFF5F5F5)   // Light Gray
private val KusumikaSurface = Color(0xFFFFFFFF)      // White

private val LightColorScheme = lightColorScheme(
    primary = KusumikaPrimary,
    secondary = KusumikaSecondary,
    tertiary = KusumikaAccent,
    background = KusumikaBackground,
    surface = KusumikaSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF212121),
    onSurface = Color(0xFF212121),
)

@Composable
fun KusumikaMissionFeesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
