package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val ClustercatColorScheme = lightColorScheme(
    primary = MintRibbonInactive,
    onPrimary = InkBlack,
    primaryContainer = MintRibbonActive,
    onPrimaryContainer = InkBlack,
    secondary = GoldCompleted,
    onSecondary = InkBlack,
    secondaryContainer = GoldCompletedLight,
    onSecondaryContainer = InkBlack,
    tertiary = CatnipGreen,
    onTertiary = InkBlack,
    background = NestBackdropTop,
    onBackground = ParchmentCream,
    surface = ParchmentCream,
    onSurface = InkBlack,
    surfaceVariant = ParchmentWarm,
    onSurfaceVariant = InkCharcoal,
    outline = InkBlack,
    error = RarityCursed,
    onError = ParchmentCream,
)

private val ClustercatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun ClustercatTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ClustercatColorScheme,
        typography = ClustercatTypography,
        shapes = ClustercatShapes,
        content = content,
    )
}
