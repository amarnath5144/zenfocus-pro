package com.zenfocus.pro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CalmSanctuaryColorScheme = darkColorScheme(
    primary = EmeraldGlow,
    onPrimary = DeepForestObsidian,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = JadeMist,
    secondary = WarmGold,
    onSecondary = DeepForestObsidian,
    secondaryContainer = SanctuaryCardElevated,
    onSecondaryContainer = WarmGoldSoft,
    tertiary = EmeraldVibrant,
    onTertiary = DeepForestObsidian,
    background = DeepForestObsidian,
    onBackground = JadeMist,
    surface = SanctuarySurface,
    onSurface = JadeMist,
    surfaceVariant = SanctuaryCardSurface,
    onSurfaceVariant = SageMuted,
    outline = SlateBorder,
    error = AlertCoral,
    onError = DeepForestObsidian,
    errorContainer = AlertCoralContainer,
    onErrorContainer = AlertCoral
)

@Composable
fun ZenFocusProTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CalmSanctuaryColorScheme,
        typography = Typography,
        content = content
    )
}
