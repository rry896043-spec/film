package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NegmDarkColorScheme = darkColorScheme(
    primary = NegmRed,
    onPrimary = CinemaTextPrimary,
    primaryContainer = NegmRedDark,
    onPrimaryContainer = CinemaTextPrimary,
    secondary = NegmGold,
    onSecondary = CinemaBlack,
    secondaryContainer = NegmGoldSoft,
    onSecondaryContainer = NegmGold,
    tertiary = NegmVermilion,
    onTertiary = CinemaTextPrimary,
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
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NegmDarkColorScheme,
        typography = NegmTypography,
        shapes = NegmShapes,
        content = content
    )
}
