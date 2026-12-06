package com.example.bks.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class BksSemanticColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceMuted: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val gold: Color,
    val goldAccentText: Color,
    val goldContainer: Color,
    val onGold: Color,
    val success: Color,
    val successContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val pickupGreen: Color,
    val dropOrange: Color,
    val promoDarkSurface: Color,
    val mapBackground: Color,
    val mapGrid: Color,
    val mapRoad: Color
)

private val LightBksColors = BksSemanticColors(
    isDark = false,
    background = BksLightBackground,
    surface = BksLightSurface,
    surfaceElevated = BksLightSurfaceElevated,
    surfaceMuted = BksLightSurfaceMuted,
    border = BksLightBorder,
    textPrimary = BksLightTextPrimary,
    textSecondary = BksLightTextSecondary,
    textMuted = BksLightTextMuted,
    gold = BksGold,
    goldAccentText = BksLightGoldAccentText,
    goldContainer = BksLightGoldContainer,
    onGold = BksOnGold,
    success = BksLightSuccess,
    successContainer = BksLightSuccessContainer,
    info = BksLightInfo,
    infoContainer = BksLightInfoContainer,
    warning = BksLightWarning,
    warningContainer = BksLightWarningContainer,
    error = BksLightError,
    errorContainer = BksLightErrorContainer,
    pickupGreen = BksPickupGreen,
    dropOrange = BksDropOrange,
    promoDarkSurface = BksBlack,
    mapBackground = Color(0xFFEAEEF5),
    mapGrid = Color(0xFFD9E0EC),
    mapRoad = Color(0xFFFFFFFF)
)

private val DarkBksColors = BksSemanticColors(
    isDark = true,
    background = BksDarkBackground,
    surface = BksDarkSurface,
    surfaceElevated = BksDarkSurfaceElevated,
    surfaceMuted = BksDarkSurfaceMuted,
    border = BksDarkBorder,
    textPrimary = BksDarkTextPrimary,
    textSecondary = BksDarkTextSecondary,
    textMuted = BksDarkTextMuted,
    gold = BksGold,
    goldAccentText = BksDarkGoldAccentText,
    goldContainer = BksDarkGoldContainer,
    onGold = BksOnGold,
    success = BksDarkSuccess,
    successContainer = BksDarkSuccessContainer,
    info = BksDarkInfo,
    infoContainer = BksDarkInfoContainer,
    warning = BksDarkWarning,
    warningContainer = BksDarkWarningContainer,
    error = BksDarkError,
    errorContainer = BksDarkErrorContainer,
    pickupGreen = BksPickupGreen,
    dropOrange = BksDropOrange,
    promoDarkSurface = Color(0xFF1A1D26),
    mapBackground = Color(0xFF10131C),
    mapGrid = Color(0xFF1B2030),
    mapRoad = Color(0xFF252A3B)
)

val LocalBksColors = staticCompositionLocalOf { LightBksColors }

object BksTheme {
    val colors: BksSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBksColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = BksGold,
    onPrimary = BksOnGold,
    primaryContainer = BksDarkGoldContainer,
    onPrimaryContainer = BksGoldBright,
    secondary = BksDarkSurfaceElevated,
    onSecondary = BksDarkTextPrimary,
    secondaryContainer = BksDarkSurfaceElevated,
    onSecondaryContainer = BksDarkTextPrimary,
    tertiary = BksDarkInfo,
    onTertiary = BksDarkBackground,
    background = BksDarkBackground,
    onBackground = BksDarkTextPrimary,
    surface = BksDarkSurface,
    onSurface = BksDarkTextPrimary,
    surfaceVariant = BksDarkSurfaceElevated,
    onSurfaceVariant = BksDarkTextSecondary,
    outline = BksDarkBorder,
    outlineVariant = BksDarkSurfaceElevated,
    error = BksDarkError,
    onError = Color.White,
    errorContainer = BksDarkErrorContainer,
    onErrorContainer = BksDarkError
)

private val LightColorScheme = lightColorScheme(
    primary = BksGold,
    onPrimary = BksOnGold,
    primaryContainer = BksLightGoldContainer,
    onPrimaryContainer = BksLightTextPrimary,
    secondary = BksLightTextPrimary,
    onSecondary = Color.White,
    secondaryContainer = BksLightSurfaceElevated,
    onSecondaryContainer = BksLightTextPrimary,
    tertiary = BksLightInfo,
    onTertiary = Color.White,
    background = BksLightBackground,
    onBackground = BksLightTextPrimary,
    surface = BksLightSurface,
    onSurface = BksLightTextPrimary,
    surfaceVariant = BksLightSurfaceElevated,
    onSurfaceVariant = BksLightTextSecondary,
    outline = BksLightBorder,
    outlineVariant = BksLightSurfaceMuted,
    error = BksLightError,
    onError = Color.White,
    errorContainer = BksLightErrorContainer,
    onErrorContainer = BksLightError
)

@Composable
fun BKSTheme(
    themeMode: BksThemeMode = BksThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        BksThemeMode.LIGHT -> false
        BksThemeMode.DARK -> true
        BksThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
    val bksColors = if (useDarkTheme) DarkBksColors else LightBksColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = colorScheme.background.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = colorScheme.surface.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !useDarkTheme
                insetsController.isAppearanceLightNavigationBars = !useDarkTheme
            }
        }
    }

    CompositionLocalProvider(LocalBksColors provides bksColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

