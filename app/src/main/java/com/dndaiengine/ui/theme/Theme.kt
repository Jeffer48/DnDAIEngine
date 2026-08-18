package com.dndaiengine.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DnDColorScheme = darkColorScheme(
    background = DnDColors.BackgroundPrimary,
    onBackground = DnDColors.TextPrimary,
    surface = DnDColors.BackgroundSecondary,
    onSurface = DnDColors.TextPrimary,
    surfaceVariant = DnDColors.BackgroundTertiary,
    onSurfaceVariant = DnDColors.TextSecondary,
    primary = DnDColors.AccentGold,
    onPrimary = DnDColors.TextOnGold,
    primaryContainer = DnDColors.AccentGoldDark,
    onPrimaryContainer = DnDColors.TextOnGold,
    secondary = DnDColors.AccentBlue,
    onSecondary = DnDColors.TextPrimary,
    secondaryContainer = DnDColors.AccentBlueDark,
    onSecondaryContainer = DnDColors.TextPrimary,
    tertiary = DnDColors.Success,
    onTertiary = DnDColors.TextOnGold,
    error = DnDColors.Error,
    onError = DnDColors.TextPrimary,
    errorContainer = Color(0xFF8B0000),
    onErrorContainer = DnDColors.TextPrimary,
    outline = DnDColors.BorderSubtle,
    outlineVariant = DnDColors.BorderStrong
)

@Composable
fun DnDAIEngineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DnDColorScheme,
        typography = DnDTypography,
        content = content
    )
}
