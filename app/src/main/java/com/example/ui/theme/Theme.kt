package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SigmaXColorScheme = darkColorScheme(
    primary = PrecisionCyan,
    onPrimary = OnPrecisionCyan,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = PrecisionCyan,
    secondary = OlympiadGold,
    onSecondary = OnOlympiadGold,
    secondaryContainer = DeepGoldContainer,
    onSecondaryContainer = OlympiadGold,
    tertiary = ProofEmerald,
    onTertiary = OnProofEmerald,
    tertiaryContainer = DeepEmeraldContainer,
    onTertiaryContainer = ProofEmerald,
    error = CrimsonLife,
    onError = OnCrimsonLife,
    errorContainer = DeepCrimsonContainer,
    onErrorContainer = CrimsonLife,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = HighestSlate,
    surfaceContainerHighest = HighestSlate,
    outline = SubtleOutline,
    outlineVariant = SubtleOutline.copy(alpha = 0.6f),
)

val SigmaXShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SigmaXTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SigmaXColorScheme,
        typography = AppTypography,
        shapes = SigmaXShapes,
        content = content
    )
}
