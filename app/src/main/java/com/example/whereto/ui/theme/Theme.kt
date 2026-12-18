package com.example.whereto.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WhereToColorScheme = lightColorScheme(
    primary = Accent,
    secondary = PurpleGrey80,
    tertiary = Pink80,

    background = Background,
    surface = SurfaceDark,
    surfaceVariant = SurfaceLight,

    onPrimary = Color.White,
    onSecondary = TextPrimary,
    onTertiary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun WheretoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WhereToColorScheme,
        typography = Typography,
        content = content
    )
}