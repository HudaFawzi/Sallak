package com.sallak.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

val Colors = lightColorScheme(
    primary = md_theme_primary,
    onPrimary = md_theme_onPrimary,
    primaryContainer = md_theme_primaryContainer,
    onPrimaryContainer = md_theme_onPrimaryContainer,
    secondary = md_theme_secondary,
    onSecondary = md_theme_onSecondary,
    secondaryContainer = md_theme_secondaryContainer,
    onSecondaryContainer = md_theme_onSecondaryContainer,
    error = md_theme_error,
    errorContainer = md_theme_errorContainer,
    onError = md_theme_onError,
    onErrorContainer = md_theme_onErrorContainer,
    background = md_theme_background,
    onBackground = md_theme_onBackground,
    surface = md_theme_surface,
    onSurface = md_theme_onSurface,
    surfaceVariant = md_theme_surfaceVariant,
    onSurfaceVariant = md_theme_onSurfaceVariant,
    surfaceTint = md_theme_surfaceTint,
    surfaceContainer = md_theme_surfaceContainer,
    surfaceContainerHigh = md_theme_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_surfaceContainerHighest,
    surfaceContainerLow = md_theme_surfaceContainerLow,
    outline = md_theme_outline,
    outlineVariant = md_theme_outline_variant
)

@Composable
fun SallakTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = Colors,
        typography = sallakTypography(),
        content = content
    )
}