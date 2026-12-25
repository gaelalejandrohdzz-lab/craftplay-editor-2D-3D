package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CraftPlayDarkColors = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = NightSlate,
    primaryContainer = ElectricCyanDark,
    onPrimaryContainer = TextPrimary,
    secondary = IsometricViolet,
    onSecondary = TextPrimary,
    secondaryContainer = IsometricVioletDark,
    onSecondaryContainer = TextPrimary,
    tertiary = CoinGold,
    onTertiary = NightSlate,
    tertiaryContainer = CoinGoldDark,
    onTertiaryContainer = NightSlate,
    background = NightSlate,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = NightSlate,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceHigh,
    surfaceContainerHigh = StudioSurfaceBright,
    surfaceContainerHighest = StudioSurfaceBright,
    outline = StudioBorder,
    outlineVariant = StudioBorder.copy(alpha = 0.6f),
    error = DangerCoral,
    onError = TextPrimary
)

val CraftPlayShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CraftPlayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CraftPlayDarkColors,
        typography = Typography,
        shapes = CraftPlayShapes,
        content = content
    )
}
