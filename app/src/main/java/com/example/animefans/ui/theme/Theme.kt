package com.example.animefans.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Paper,
    primaryContainer = PowderBlue,
    onPrimaryContainer = Navy,
    secondary = HeadlineBlue,
    onSecondary = Paper,
    secondaryContainer = PowderBlue,
    onSecondaryContainer = HeadlineBlue,
    tertiary = TagText,
    onTertiary = Paper,
    tertiaryContainer = TagBg,
    onTertiaryContainer = TagText,
    background = Paper,
    onBackground = HeadlineBlue,
    surface = Paper,
    onSurface = HeadlineBlue,
    surfaceVariant = CanvasGray,
    onSurfaceVariant = HeadlineBlue
)

@Composable
fun AnimeFansTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = animeFansTypography(),
        content = content
    )
}
