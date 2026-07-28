package com.saloon.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SaloonDarkColorScheme = darkColorScheme(
    primary = SaloonBlue,
    onPrimary = Color.White,
    primaryContainer = SaloonBlueDark,
    onPrimaryContainer = SaloonBlueLight,

    secondary = SaloonCyan,
    onSecondary = Color.Black,
    secondaryContainer = SaloonCyanDark,
    onSecondaryContainer = Color(0xFFB3F0F5),

    tertiary = SaloonCyan,
    onTertiary = Color.White,

    background = BackgroundDark,
    onBackground = OnSurfaceColor,

    surface = SurfaceDark,
    onSurface = OnSurfaceColor,

    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceMuted,

    outline = OutlineColor,

    error = SaloonRed,
    onError = Color.White,
    errorContainer = Color(0xFF8B1A1A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val SaloonLightColorScheme = lightColorScheme(
    primary = SaloonBlue,
    onPrimary = Color.White,
    primaryContainer = SaloonBlueLight,
    onPrimaryContainer = SaloonBlueDark,

    secondary = SaloonCyan,
    onSecondary = Color.Black,
    secondaryContainer = SaloonCyanDark,
    onSecondaryContainer = Color.White,

    tertiary = SaloonCyan,
    onTertiary = Color.White,

    background = BackgroundLight,
    onBackground = OnSurfaceLight,

    surface = SurfaceLight,
    onSurface = OnSurfaceLight,

    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceMutedLight,

    outline = OutlineLight,

    error = SaloonRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun SaloonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        SaloonDarkColorScheme
    } else {
        SaloonLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SaloonTypography,
        content = content
    )
}
