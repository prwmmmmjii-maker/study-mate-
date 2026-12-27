package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Dynamic color is intentionally disabled to uphold StudyMate's strict monochrome identity.
private val StudyMateMonochromeScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = CardSurfaceElevated,
    onPrimaryContainer = PureWhite,
    secondary = SecondaryText,
    onSecondary = PureBlack,
    secondaryContainer = CardSurface,
    onSecondaryContainer = SoftWhite,
    tertiary = MutedText,
    onTertiary = PureWhite,
    background = PureBlack,
    onBackground = PureWhite,
    surface = PureBlack,
    onSurface = PureWhite,
    surfaceVariant = CardSurface,
    onSurfaceVariant = SecondaryText,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardSurfaceElevated,
    surfaceContainerHighest = BorderSubtle,
    outline = BorderMedium,
    outlineVariant = BorderSubtle,
    error = PureWhite,
    onError = PureBlack,
    errorContainer = CardSurface,
    onErrorContainer = SoftWhite,
    scrim = PureBlack
)

val StudyMateShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun StudyMateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudyMateMonochromeScheme,
        typography = StudyMateTypography,
        shapes = StudyMateShapes,
        content = content
    )
}
