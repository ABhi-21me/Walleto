package com.walleto.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryForestGreen,
    onPrimary = SurfaceWhite,
    primaryContainer = SurfaceTintGreen,
    onPrimaryContainer = PrimaryForestGreen,
    secondary = PrimaryGradientEnd,
    onSecondary = SurfaceWhite,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceWhite,
    onSurfaceVariant = TextSecondary,
    error = AlertRed,
    onError = SurfaceWhite
)

@Composable
fun WalletoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = WalletoTypography,
        shapes = WalletoShapes,
        content = content
    )
}
