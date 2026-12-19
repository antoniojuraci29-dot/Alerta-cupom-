package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val CupomAlertaDarkColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = TextOnAmber,
    primaryContainer = AmberTintBg,
    onPrimaryContainer = AmberLight,
    secondary = EmeraldSuccess,
    onSecondary = TextOnAmber,
    secondaryContainer = EmeraldTintBg,
    onSecondaryContainer = EmeraldLight,
    tertiary = UrgentOrange,
    onTertiary = TextPrimary,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = InputSurface,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardSurfaceElevated,
    surfaceContainerHighest = BorderSubtle,
    outline = BorderSubtle,
    outlineVariant = BorderDashed,
    error = UrgentCoral,
    onError = TextPrimary,
    errorContainer = UrgentTintBg,
    onErrorContainer = UrgentCoral
)

private val CupomAlertaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CupomAlertaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CupomAlertaDarkColorScheme,
        typography = Typography,
        shapes = CupomAlertaShapes,
        content = content
    )
}
