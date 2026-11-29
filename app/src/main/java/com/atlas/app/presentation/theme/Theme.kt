package com.atlas.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Paper,
    primaryContainer = Graphite,
    onPrimaryContainer = Paper,
    secondary = Graphite,
    onSecondary = Paper,
    secondaryContainer = Paper2,
    onSecondaryContainer = Ink,
    tertiary = Gold,
    onTertiary = Ink,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Paper2,
    onSurfaceVariant = Muted,
    outline = Line,
    outlineVariant = Line,
    error = ErrorRed,
    onError = Paper
)

private val DarkColors = darkColorScheme(
    primary = Paper,
    onPrimary = Ink,
    primaryContainer = Graphite,
    onPrimaryContainer = Paper,
    secondary = Muted2,
    onSecondary = Ink,
    secondaryContainer = Graphite,
    onSecondaryContainer = Paper,
    tertiary = Gold,
    onTertiary = Ink,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = Gold,
    background = Ink,
    onBackground = Paper,
    surface = InkSurface,
    onSurface = Paper,
    surfaceVariant = Graphite,
    onSurfaceVariant = InkMuted,
    outline = InkLine,
    outlineVariant = InkLine,
    error = ErrorRedDark,
    onError = Ink
)

val AtlasShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(9.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun AtlasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AtlasTypography,
        shapes = AtlasShapes,
        content = content
    )
}
