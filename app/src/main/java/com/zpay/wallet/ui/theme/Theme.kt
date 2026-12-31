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
    val bgSecondary: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accentPrimary: Color,
    val accentPrimaryContent: Color,
    val accentInteractive: Color,
    val borderSubtle: Color,
    val separator: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    // Liquid Glass Optical Material Tokens (for floating controls & navigation ONLY)
    val glassFillRegular: Color,
    val glassFillClear: Color,
    val glassFillOpaqueFallback: Color,
    val glassHighlightStart: Color,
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
    bgPrimary = ObsidianBackground,
    bgSecondary = ObsidianSurface,
    surfaceElevated = ObsidianElevated,
    surfaceSubtle = ObsidianSubtle,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textTertiary = DarkTextTertiary,
    accentPrimary = DarkTextPrimary,
    accentPrimaryContent = ObsidianBackground,
    accentInteractive = JadeAccentDark,
    borderSubtle = ObsidianBorder,
    separator = ObsidianSeparator,
    success = JadeAccentDark,
    warning = OchreWarningDark,
    error = CrimsonErrorDark,
    glassFillRegular = Color(0xCC181B21),
    glassFillClear = Color(0x7814171D),
    glassFillOpaqueFallback = Color(0xF7191C22),
    glassHighlightStart = Color(0x52FFFFFF),
    glassHighlightEnd = Color(0x0DFFFFFF),
    glassInnerSpecular = Color(0x2EFFFFFF),
    glassBorder = Color(0x29FFFFFF),
    glassShadow = Color(0x8A000000),
    isDark = true,
    reducedTransparency = reducedTransparency,
    reducedMotion = reducedMotion
)

private fun lightTokens(reducedTransparency: Boolean, reducedMotion: Boolean) = ZPayTokens(
    bgPrimary = AlabasterBackground,
    bgSecondary = AlabasterSubtle,
    surfaceElevated = AlabasterElevated,
    surfaceSubtle = AlabasterSubtle,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextTertiary,
    accentPrimary = LightTextPrimary,
    accentPrimaryContent = Color.White,
    accentInteractive = JadeAccentLight,
    borderSubtle = AlabasterBorder,
    separator = AlabasterSeparator,
    success = JadeAccentLight,
    warning = OchreWarningLight,
    error = CrimsonErrorLight,
    glassFillRegular = Color(0xCCFFFFFF),
    glassFillClear = Color(0x8CFFFFFF),
    glassFillOpaqueFallback = Color(0xFAFFFFFF),
    glassHighlightStart = Color(0xE6FFFFFF),
    glassHighlightEnd = Color(0x26FFFFFF),
    glassInnerSpecular = Color(0xB3FFFFFF),
    glassBorder = Color(0x24101318),
    glassShadow = Color(0x1F101318),
    isDark = false,
    reducedTransparency = reducedTransparency,
    reducedMotion = reducedMotion
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTextPrimary,
    onPrimary = ObsidianBackground,
    primaryContainer = ObsidianSubtle,
    onPrimaryContainer = DarkTextPrimary,
    secondary = JadeAccentDark,
    onSecondary = ObsidianBackground,
    secondaryContainer = Color(0xFF132920),
    onSecondaryContainer = JadeAccentDark,
    tertiary = OchreWarningDark,
    onTertiary = ObsidianBackground,
    background = ObsidianBackground,
    onBackground = DarkTextPrimary,
    surface = ObsidianSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = ObsidianSubtle,
    onSurfaceVariant = DarkTextSecondary,
    outline = ObsidianBorder,
    outlineVariant = ObsidianSeparator,
    error = CrimsonErrorDark,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LightTextPrimary,
    onPrimary = Color.White,
    primaryContainer = AlabasterSubtle,
    onPrimaryContainer = LightTextPrimary,
    secondary = JadeAccentLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3F4EC),
    onSecondaryContainer = JadeAccentLight,
    tertiary = OchreWarningLight,
    onTertiary = Color.White,
    background = AlabasterBackground,
    onBackground = LightTextPrimary,
    surface = AlabasterSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = AlabasterSubtle,
    onSurfaceVariant = LightTextSecondary,
    outline = AlabasterBorder,
    outlineVariant = AlabasterSeparator,
    error = CrimsonErrorLight,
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
