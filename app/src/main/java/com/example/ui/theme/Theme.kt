package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FocusFlowDarkColorScheme = darkColorScheme(
    primary = PrimaryCyan,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryFixedDim,
    onPrimaryContainer = PrimaryLight,
    secondary = SecondaryLime,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryFixed,
    tertiary = TertiaryOrange,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerHighest,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorRed,
    errorContainer = ErrorContainerRed
)

@Composable
fun FocusFlowTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FocusFlowDarkColorScheme,
        typography = Typography,
        content = content
    )
}
