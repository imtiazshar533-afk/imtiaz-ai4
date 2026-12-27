package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = OnGold,
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldBright,
    secondary = EmeraldAccent,
    onSecondary = OnEmerald,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldAccent,
    tertiary = SkyInfo,
    onTertiary = ObsidianDeep,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = SkyInfo,
    background = ObsidianDeep,
    onBackground = SandText,
    surface = ObsidianSurface,
    onSurface = SandText,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MistText,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardHigh,
    surfaceContainerHighest = ObsidianBorder,
    outline = ObsidianBorder,
    outlineVariant = ObsidianCardHigh,
    error = CoralAlert,
    onError = ObsidianDeep,
    errorContainer = CoralContainer,
    onErrorContainer = CoralAlert
)

private val LightColorScheme = lightColorScheme(
    primary = DeepTealPrimary,
    onPrimary = IvorySurface,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldAccent,
    secondary = DeepGoldSecondary,
    onSecondary = IvorySurface,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldBright,
    tertiary = SkyInfo,
    onTertiary = ObsidianDeep,
    background = IvoryCanvas,
    onBackground = DeepEmeraldText,
    surface = IvorySurface,
    onSurface = DeepEmeraldText,
    surfaceVariant = IvoryCard,
    onSurfaceVariant = DeepEmeraldText,
    outline = ObsidianBorder
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ImtiazSharTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
