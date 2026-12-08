package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EsportsColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = GoldOnButton,
    primaryContainer = GoldDeep,
    onPrimaryContainer = GoldHighlight,
    secondary = NeonCyan,
    onSecondary = BgVoid,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = NeonViolet,
    onTertiary = TextPrimary,
    background = BgVoid,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = GoldRim,
    outlineVariant = GlassBorder,
    error = DangerCoral,
    onError = TextPrimary
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun NmhTournamentTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EsportsColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
