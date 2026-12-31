package com.zpay.wallet.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.zpay.wallet.data.model.ThemeMode

@Immutable
data class ZPayTokens(
    val bgPrimary: Color,
    val bgCanvasGlow: Color,
    val bgSecondary: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accentPrimary: Color,
    val accentPrimaryContent: Color,
    val accentInteractive: Color,
    val accentSoft: Color,
    val borderSubtle: Color,
    val separator: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    // Optical Liquid Glass Material Tokens (floating controls, chrome & lenses ONLY)
    val glassFillRegular: Color,
    val glassFillClear: Color,
    val glassFillOpaqueFallback: Color,
    val glassHighlightStart: Color,
    val glassHighlightTint: Color,
    val glassHighlightEnd: Color,
    val glassInnerSpecular: Color,
    val glassBorder: Color,
    val glassShadow: Color,
    val isDark: Boolean,
    val reducedTransparency: Boolean,
    val reducedMotion: Boolean
)

val LocalZPayTokens = staticCompositionLocalOf {
    darkTokens(reducedTransparency = false, reducedMotion = false)
}

private fun darkTokens(reducedTransparency: Boolean, reducedMotion: Boolean) = ZPayTokens(
    bgPrimary = GraphiteCanvas,
    bgCanvasGlow = GraphiteGlow,
    bgSecondary = GraphiteSurface,
    surfaceElevated = GraphiteElevated,
    surfaceSubtle = GraphiteSubtle,
    textPrimary = DarkInkPrimary,
    textSecondary = DarkInkSecondary,
    textTertiary = DarkInkTertiary,
    accentPrimary = DarkInkPrimary,
    accentPrimaryContent = GraphiteCanvas,
    accentInteractive = CobaltAccentDark,
    accentSoft = CobaltSoftDark,
    borderSubtle = GraphiteBorder,
    separator = GraphiteSeparator,
    success = EmeraldSuccessDark,
    warning = AmberWarningDark,
    error = CoralErrorDark,
    glassFillRegular = Color(0xC8141A26),
    glassFillClear = Color(0x78101622),
    glassFillOpaqueFallback = Color(0xFA161C28),
    glassHighlightStart = Color(0x66FFFFFF),
    glassHighlightTint = Color(0x387AA8FF),
    glassHighlightEnd = Color(0x0DFFFFFF),
    glassInnerSpecular = Color(0x33FFFFFF),
    glassBorder = Color(0x2EFFFFFF),
    glassShadow = Color(0xA6000000),
    isDark = true,
    reducedTransparency = reducedTransparency,
    reducedMotion = reducedMotion
)

private fun lightTokens(reducedTransparency: Boolean, reducedMotion: Boolean) = ZPayTokens(
    bgPrimary = PorcelainCanvas,
    bgCanvasGlow = PorcelainGlow,
    bgSecondary = PorcelainSurface,
    surfaceElevated = PorcelainElevated,
    surfaceSubtle = PorcelainSubtle,
    textPrimary = LightInkPrimary,
    textSecondary = LightInkSecondary,
    textTertiary = LightInkTertiary,
    accentPrimary = LightInkPrimary,
    accentPrimaryContent = Color.White,
    accentInteractive = CobaltAccentLight,
    accentSoft = CobaltSoftLight,
    borderSubtle = PorcelainBorder,
    separator = PorcelainSeparator,
    success = EmeraldSuccessLight,
    warning = AmberWarningLight,
    error = CoralErrorLight,
    glassFillRegular = Color(0xD9FFFFFF),
    glassFillClear = Color(0x96FFFFFF),
    glassFillOpaqueFallback = Color(0xFCFFFFFF),
    glassHighlightStart = Color(0xF5FFFFFF),
    glassHighlightTint = Color(0x332264E5),
    glassHighlightEnd = Color(0x33FFFFFF),
    glassInnerSpecular = Color(0xCCFFFFFF),
    glassBorder = Color(0x220D1321),
    glassShadow = Color(0x220D1321),
    isDark = false,
    reducedTransparency = reducedTransparency,
    reducedMotion = reducedMotion
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkInkPrimary,
    onPrimary = GraphiteCanvas,
    primaryContainer = GraphiteSubtle,
    onPrimaryContainer = DarkInkPrimary,
    secondary = CobaltAccentDark,
    onSecondary = GraphiteCanvas,
    secondaryContainer = CobaltSoftDark,
    onSecondaryContainer = CobaltAccentDark,
    tertiary = EmeraldSuccessDark,
    onTertiary = GraphiteCanvas,
    background = GraphiteCanvas,
    onBackground = DarkInkPrimary,
    surface = GraphiteSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = GraphiteSubtle,
    onSurfaceVariant = DarkInkSecondary,
    outline = GraphiteBorder,
    outlineVariant = GraphiteSeparator,
    error = CoralErrorDark,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LightInkPrimary,
    onPrimary = Color.White,
    primaryContainer = PorcelainSubtle,
    onPrimaryContainer = LightInkPrimary,
    secondary = CobaltAccentLight,
    onSecondary = Color.White,
    secondaryContainer = CobaltSoftLight,
    onSecondaryContainer = CobaltAccentLight,
    tertiary = EmeraldSuccessLight,
    onTertiary = Color.White,
    background = PorcelainCanvas,
    onBackground = LightInkPrimary,
    surface = PorcelainElevated,
    onSurface = LightInkPrimary,
    surfaceVariant = PorcelainSubtle,
    onSurfaceVariant = LightInkSecondary,
    outline = PorcelainBorder,
    outlineVariant = PorcelainSeparator,
    error = CoralErrorLight,
    onError = Color.White
)

@Composable
fun ZPayTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    reducedTransparency: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val tokens = if (darkTheme) {
        darkTokens(reducedTransparency, reducedMotion)
    } else {
        lightTokens(reducedTransparency, reducedMotion)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalZPayTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ZPayTypography,
            content = content
        )
    }
}
