package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkBroadcastColorScheme = darkColorScheme(
    primary = CinemaCrimson,
    onPrimary = Color.White,
    primaryContainer = CinemaCrimsonContainer,
    onPrimaryContainer = OnCinemaCrimsonContainer,
    secondary = SaffronGold,
    onSecondary = Color(0xFF2B1A00),
    secondaryContainer = SaffronGoldContainer,
    onSecondaryContainer = OnSaffronGoldContainer,
    tertiary = StudioMint,
    onTertiary = Color(0xFF00291B),
    tertiaryContainer = StudioMintContainer,
    onTertiaryContainer = OnStudioMintContainer,
    background = StudioObsidian,
    onBackground = WarmIvoryText,
    surface = StudioSurface,
    onSurface = WarmIvoryText,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = WarmMutedText,
    surfaceContainerLowest = StudioObsidian,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceHigh,
    surfaceContainerHigh = StudioSurfaceHighest,
    outline = StudioOutline,
    outlineVariant = StudioOutlineVariant,
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF420004),
    errorContainer = Color(0xFF5A1518),
    onErrorContainer = Color(0xFFFFDAD8)
)

private val LightBroadcastColorScheme = lightColorScheme(
    primary = LightCinemaCrimson,
    onPrimary = Color.White,
    primaryContainer = LightCrimsonContainer,
    onPrimaryContainer = Color(0xFF410002),
    secondary = LightSaffronGold,
    onSecondary = Color.White,
    secondaryContainer = LightSaffronContainer,
    onSecondaryContainer = Color(0xFF331C00),
    tertiary = LightMint,
    onTertiary = Color.White,
    tertiaryContainer = LightMintContainer,
    onTertiaryContainer = Color(0xFF002114),
    background = LightStudioCanvas,
    onBackground = DarkInkText,
    surface = LightStudioSurface,
    onSurface = DarkInkText,
    surfaceVariant = LightStudioSurfaceHigh,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF3F0),
    surfaceContainer = LightStudioSurfaceHigh,
    surfaceContainerHigh = Color(0xFFF0E1DD),
    outline = LightStudioOutline,
    outlineVariant = Color(0xFFEBD9D4),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TubeSathiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkBroadcastColorScheme else LightBroadcastColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TubeSathiTypography,
        shapes = StudioShapes,
        content = content
    )
}
