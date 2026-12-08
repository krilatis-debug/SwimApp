package com.example.swimapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = SwimBluePrimary,
    onPrimary = Color.White,
    primaryContainer = SwimIceContainer,
    onPrimaryContainer = SwimBluePrimary,
    secondary = SwimAquaSecondary,
    onSecondary = Color.White,
    secondaryContainer = SwimIceContainer,
    onSecondaryContainer = SwimTextPrimary,
    background = SwimBackground,
    onBackground = SwimTextPrimary,
    surface = SwimBackground,
    onSurface = SwimTextPrimary,
    surfaceVariant = SwimIceSurface,
    onSurfaceVariant = SwimTextSecondary,
    outline = SwimOutline,
    outlineVariant = SwimOutline
)

@Composable
fun SwimAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}