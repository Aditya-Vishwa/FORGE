package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ForgeDarkColorScheme = darkColorScheme(
    primary = ForgeRed,
    onPrimary = ForgeWhite,
    primaryContainer = ForgeRedContainer,
    onPrimaryContainer = ForgeWhite,
    secondary = ForgeDarkRed,
    onSecondary = ForgeWhite,
    secondaryContainer = ForgeSurfaceElevated,
    onSecondaryContainer = ForgeWhite,
    tertiary = ForgeRedBright,
    onTertiary = ForgeWhite,
    background = ForgeBlack,
    onBackground = ForgeWhite,
    surface = ForgeBlack,
    onSurface = ForgeWhite,
    surfaceVariant = ForgeCharcoal,
    onSurfaceVariant = ForgeGrey,
    surfaceContainerLowest = ForgeBlack,
    surfaceContainerLow = ForgeCharcoal,
    surfaceContainer = ForgeSurfaceElevated,
    surfaceContainerHigh = ForgeSurfaceHigh,
    surfaceContainerHighest = ForgeBorder,
    outline = ForgeBorderStrong,
    outlineVariant = ForgeBorder,
    error = ForgeRedBright,
    onError = ForgeWhite,
)

@Composable
fun ForgeTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ForgeDarkColorScheme,
        typography = ForgeTypography,
        shapes = ForgeShapes,
        content = content
    )
}
