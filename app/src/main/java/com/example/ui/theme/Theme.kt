package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WonderDarkColorScheme = darkColorScheme(
    primary = SunriseGold,
    onPrimary = ObsidianNight,
    primaryContainer = Color(0xFF3A2B0E),
    onPrimaryContainer = SunriseGold,
    secondary = KampalaCrimson,
    onSecondary = WarmIvory,
    secondaryContainer = SoftTerracotta,
    onSecondaryContainer = Color(0xFFFFDAD6),
    tertiary = NileEmerald,
    onTertiary = ObsidianNight,
    background = ObsidianNight,
    onBackground = WarmIvory,
    surface = DeepBasalt,
    onSurface = WarmIvory,
    surfaceVariant = WarmCharcoal,
    onSurfaceVariant = MutedSand,
    surfaceContainerLowest = ObsidianNight,
    surfaceContainerLow = DeepBasalt,
    surfaceContainer = WarmCharcoal,
    surfaceContainerHigh = ElevatedSlate,
    outline = OutlineSubtle,
    outlineVariant = Color(0xFF232734)
)

private val WonderLightColorScheme = lightColorScheme(
    primary = RichOchre,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5B4),
    onPrimaryContainer = Color(0xFF2E1B00),
    secondary = KampalaCrimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDAD6),
    onSecondaryContainer = Color(0xFF410002),
    tertiary = NileEmerald,
    onTertiary = Color.White,
    background = SavannahCream,
    onBackground = DeepUmberInk,
    surface = WarmParchment,
    onSurface = DeepUmberInk,
    surfaceVariant = SoftSandCard,
    onSurfaceVariant = MutedBronze,
    outline = Color(0xFFD1C6B4)
)

val WonderShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun WonderUgandaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) WonderDarkColorScheme else WonderLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WonderTypography,
        shapes = WonderShapes,
        content = content
    )
}
