package com.zpay.wallet.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Liquid Glass Material Variants — informed by Apple HIG Materials (WWDC25).
 *
 * Architectural Rule:
 * - Reserve Liquid Glass for floating controls, navigation surfaces, toolbars,
 *   contextual overlays, and tactile lenses that sit ABOVE the content layer.
 * - Never wrap content-heavy lists or reading surfaces in Liquid Glass.
 *
 * Platform Note:
 * Android / Jetpack Compose does not expose Apple's SwiftUI `.glassEffect()` API.
 * This implementation renders a calibrated optical material equivalent:
 * - Translucent tonal base with adaptive luminosity contrast
 * - Directional specular rim (top-left incident light -> soft bottom-right falloff)
 * - Subtle inner refraction sheen + optional motion-coupled specular shift
 * - Graceful fallback on API 26-30 and full Reduced Transparency accessibility mode
 */
enum class LiquidGlassVariant {
    /** Balanced legibility for floating navigation bars, dialogs, and control bars. */
    REGULAR,
    /** Higher translucency for interactive lenses floating over rich or dark canvases. */
    CLEAR,
    /** Subtle semantic tint for prominent interactive glass controls (e.g., armed Tap pill). */
    TINTED
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    variant: LiquidGlassVariant = LiquidGlassVariant.REGULAR,
    cornerRadius: Dp = ZPayRadius.xl,
    tintColor: Color? = null,
    specularShiftX: Float = 0f,
    specularShiftY: Float = 0f,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalZPayTokens.current
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val useOpaqueFallback = tokens.reducedTransparency || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q

    val baseFill = when {
        useOpaqueFallback -> {
            if (variant == LiquidGlassVariant.TINTED && tintColor != null) {
                tintColor.copy(alpha = if (tokens.isDark) 0.24f else 0.16f)
            } else {
                tokens.glassFillOpaqueFallback
            }
        }
        variant == LiquidGlassVariant.CLEAR -> tokens.glassFillClear
        variant == LiquidGlassVariant.TINTED && tintColor != null ->
            tintColor.copy(alpha = if (tokens.isDark) 0.20f else 0.14f)
        else -> tokens.glassFillRegular
    }

    val elevationDp = when (variant) {
        LiquidGlassVariant.REGULAR -> if (tokens.isDark) 18.dp else 12.dp
        LiquidGlassVariant.CLEAR -> 8.dp
        LiquidGlassVariant.TINTED -> 14.dp
    }

    val shiftX = if (tokens.reducedMotion) 0f else specularShiftX.coerceIn(-1f, 1f)
    val shiftY = if (tokens.reducedMotion) 0f else specularShiftY.coerceIn(-1f, 1f)

    Box(
        modifier = modifier
            .shadow(
                elevation = elevationDp,
                shape = shape,
                ambientColor = tokens.glassShadow,
                spotColor = tokens.glassShadow
            )
            .clip(shape)
            .background(baseFill)
            .then(
                if (!useOpaqueFallback) {
                    Modifier.drawWithContent {
                        // Subtle top-to-bottom internal refraction sheen
                        val sheenStart = Offset(
                            x = size.width * (0.25f + shiftX * 0.22f),
                            y = size.height * (0.0f + shiftY * 0.12f)
                        )
                        val sheenEnd = Offset(
                            x = size.width * (0.75f - shiftX * 0.22f),
                            y = size.height
                        )
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    tokens.glassInnerSpecular.copy(alpha = if (tokens.isDark) 0.10f else 0.32f),
                                    Color.Transparent,
                                    tokens.glassInnerSpecular.copy(alpha = if (tokens.isDark) 0.04f else 0.12f)
                                ),
                                start = sheenStart,
                                end = sheenEnd
                            )
                        )

                        drawContent()

                        // Directional specular rim (lensing edge highlight)
                        val r = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
                        val rimBrush = Brush.linearGradient(
                            colors = listOf(
                                tokens.glassHighlightStart,
                                tokens.glassBorder,
                                tokens.glassHighlightEnd,
                                tokens.glassBorder.copy(alpha = 0.45f)
                            ),
                            start = Offset(size.width * (0.15f + shiftX * 0.25f), 0f),
                            end = Offset(size.width * (0.85f - shiftX * 0.25f), size.height)
                        )
                        drawRoundRect(
                            brush = rimBrush,
                            topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                            size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                } else {
                    // High-contrast crisp border when Reduced Transparency is enabled
                    Modifier.drawWithContent {
                        drawContent()
                        val r = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
                        drawRoundRect(
                            color = tokens.borderSubtle,
                            topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                            size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}
