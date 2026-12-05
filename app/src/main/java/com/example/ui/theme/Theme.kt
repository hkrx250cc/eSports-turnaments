package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RoyalEagleDarkColorScheme = darkColorScheme(
    primary = ChampionshipGold,
    onPrimary = TextOnGold,
    primaryContainer = GoldContainer,
    onPrimaryContainer = RadiantGold,
    secondary = RoyalDarkGreen,
    onSecondary = RadiantGold,
    secondaryContainer = CarbonElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldLive,
    onTertiary = TextOnGold,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldLive,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = CarbonCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = CarbonCard,
    surfaceContainerHigh = CarbonElevated,
    outline = SlateBorder,
    outlineVariant = DeepBronzeGold,
    error = CrimsonPulse,
    onError = TextPrimary,
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFFFFB4B4)
)

val EsportsShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun EsportsTournamentTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RoyalEagleDarkColorScheme,
        typography = EsportsTypography,
        shapes = EsportsShapes,
        content = content
    )
}
