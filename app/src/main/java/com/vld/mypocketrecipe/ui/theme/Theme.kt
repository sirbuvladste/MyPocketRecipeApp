package com.vld.mypocketrecipe.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary              = Amber,
    onPrimary            = OnAmberLight,
    primaryContainer     = AmberContainerLight,
    onPrimaryContainer   = OnAmberContainerLight,

    secondary            = AmberSecLight,
    onSecondary          = OnAmberSecLight,
    secondaryContainer   = AmberSecContainerLight,
    onSecondaryContainer = OnAmberSecContainerLight,

    background           = BackgroundLight,
    onBackground         = OnBackgroundLight,
    surface              = SurfaceLight,
    onSurface            = OnSurfaceLight,
    surfaceVariant       = SurfaceVariantLight,
    outline              = OutlineLight,
)

private val DarkColorScheme = darkColorScheme(
    primary              = Amber,               // same #FFC107 — always the brand color
    onPrimary            = OnAmberDark,
    primaryContainer     = AmberContainerDark,
    onPrimaryContainer   = OnAmberContainerDark,

    secondary            = AmberSecDark,
    onSecondary          = OnAmberSecDark,
    secondaryContainer   = AmberSecContainerDark,
    onSecondaryContainer = OnAmberSecContainerDark,

    background           = BackgroundDark,
    onBackground         = OnBackgroundDark,
    surface              = SurfaceDark,
    onSurface            = OnSurfaceDark,
    surfaceVariant       = SurfaceVariantDark,
    outline              = OutlineDark,
)

@Composable
fun MyPocketRecipeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color intentionally disabled — on Android 12+ it would override
    // all custom colors with the system wallpaper palette.
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography  = Typography,
        content     = content
    )
}
