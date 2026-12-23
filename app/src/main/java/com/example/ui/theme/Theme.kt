package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

val LocalNegmAccent = compositionLocalOf { AppThemeAccent.RUBY }

private fun buildDarkColorScheme(accent: AppThemeAccent) = darkColorScheme(
    primary = accent.primary,
    onPrimary = accent.onPrimary,
    primaryContainer = accent.dark,
    onPrimaryContainer = CinemaTextPrimary,
    secondary = accent.secondary,
    onSecondary = accent.onSecondary,
    secondaryContainer = accent.secondarySoft,
    onSecondaryContainer = accent.secondary,
    tertiary = accent.vermilion,
    onTertiary = accent.onPrimary,
    background = CinemaBlack,
    onBackground = CinemaTextPrimary,
    surface = CinemaSurface,
    onSurface = CinemaTextPrimary,
    surfaceVariant = CinemaCard,
    onSurfaceVariant = CinemaTextSecondary,
    surfaceContainerLowest = CinemaBlack,
    surfaceContainerLow = CinemaObsidian,
    surfaceContainer = CinemaSurface,
    surfaceContainerHigh = CinemaCard,
    surfaceContainerHighest = CinemaElevated,
    outline = CinemaBorder,
    outlineVariant = CinemaBorder
)

val NegmShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NegmMoviesTheme(
    accent: AppThemeAccent = AppThemeAccent.RUBY,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalNegmAccent provides accent) {
        MaterialTheme(
            colorScheme = buildDarkColorScheme(accent),
            typography = NegmTypography,
            shapes = NegmShapes,
            content = content
        )
    }
}
