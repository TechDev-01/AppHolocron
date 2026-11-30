package com.steban.holocron.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val HolocronColorScheme = darkColorScheme(
    primary = StarYellow,
    onPrimary = SpaceBlack,
    primaryContainer = SpaceSurfaceVariant,
    onPrimaryContainer = StarYellowSoft,
    secondary = StarYellowSoft,
    onSecondary = SpaceBlack,
    background = SpaceBlack,
    onBackground = StarWhite,
    surface = SpaceSurface,
    onSurface = StarWhite,
    surfaceVariant = SpaceSurfaceVariant,
    onSurfaceVariant = StarGray,
    error = SithRed,
    onError = SpaceBlack
)

@Composable
fun HolocronTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HolocronColorScheme,
        typography = Typography,
        content = content
    )
}
