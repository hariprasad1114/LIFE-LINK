package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LifeLinkLightColorScheme = lightColorScheme(
    primary = BrandGreen,
    onPrimary = SurfaceCard,
    primaryContainer = BrandGreenSoft,
    onPrimaryContainer = BrandGreenText,
    secondary = InkPrimary,
    onSecondary = SurfaceCard,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = InkPrimary,
    tertiary = CriticalRed,
    onTertiary = SurfaceCard,
    tertiaryContainer = CriticalRedSoft,
    onTertiaryContainer = CriticalRedText,
    background = CanvasBg,
    onBackground = InkPrimary,
    surface = SurfaceCard,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = SurfaceCard,
    surfaceContainerLow = CanvasBg,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceSubtle,
    surfaceContainerHighest = SurfacePressed,
    outline = BorderStrong,
    outlineVariant = BorderHairline,
    error = CriticalRed,
    onError = SurfaceCard,
    errorContainer = CriticalRedSoft,
    onErrorContainer = CriticalRedText
)

val LifeLinkShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun LifeLinkTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LifeLinkLightColorScheme,
        typography = AppTypography,
        shapes = LifeLinkShapes,
        content = content
    )
}
