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
data class ZPayExtendedColors(
    val glassSurface: Color,
    val glassBorder: Color,
    val cardElevated: Color,
    val mutedText: Color,
    val success: Color,
    val error: Color,
    val warning: Color,
    val cyan: Color,
    val violet: Color,
    val isDark: Boolean
)

val LocalZPayColors = staticCompositionLocalOf {
    ZPayExtendedColors(
        glassSurface = DeepNavy.copy(alpha = 0.88f),
        glassBorder = CardBorderDark,
        cardElevated = SlateNavy,
        mutedText = MutedGrey,
        success = SuccessGreen,
        error = ErrorRed,
        warning = WarningAmber,
        cyan = CyanAccent,
        violet = ElectricViolet,
        isDark = true
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = PureWhite,
    primaryContainer = ElectricVioletDark,
    onPrimaryContainer = PureWhite,
    secondary = CyanAccent,
    onSecondary = MidnightNavy,
    secondaryContainer = SlateNavy,
    onSecondaryContainer = CyanAccent,
    tertiary = SuccessGreen,
    onTertiary = MidnightNavy,
    background = MidnightNavy,
    onBackground = PureWhite,
    surface = DeepNavy,
    onSurface = PureWhite,
    surfaceVariant = SlateNavy,
    onSurfaceVariant = MutedGrey,
    outline = CardBorderDark,
    error = ErrorRed,
    onError = PureWhite
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricViolet,
    onPrimary = PureWhite,
    primaryContainer = ElectricViolet.copy(alpha = 0.14f),
    onPrimaryContainer = ElectricVioletDark,
    secondary = CyanAccent,
    onSecondary = MidnightNavy,
    secondaryContainer = CyanAccent.copy(alpha = 0.18f),
    onSecondaryContainer = MidnightNavy,
    tertiary = SuccessGreen,
    onTertiary = MidnightNavy,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMutedText,
    outline = LightBorder,
    error = ErrorRed,
    onError = PureWhite
)

@Composable
fun ZPayTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        ZPayExtendedColors(
            glassSurface = DeepNavy.copy(alpha = 0.88f),
            glassBorder = CardBorderDark,
            cardElevated = SlateNavy,
            mutedText = MutedGrey,
            success = SuccessGreen,
            error = ErrorRed,
            warning = WarningAmber,
            cyan = CyanAccent,
            violet = ElectricViolet,
            isDark = true
        )
    } else {
        ZPayExtendedColors(
            glassSurface = LightSurface.copy(alpha = 0.94f),
            glassBorder = LightBorder,
            cardElevated = LightSurfaceVariant,
            mutedText = LightMutedText,
            success = Color(0xFF15A874),
            error = Color(0xFFE03E52),
            warning = Color(0xFFD98A1C),
            cyan = Color(0xFF0EA5C6),
            violet = ElectricViolet,
            isDark = false
        )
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

    CompositionLocalProvider(LocalZPayColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ZPayTypography,
            content = content
        )
    }
}
