package com.zpay.wallet.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
 * Optical Liquid Glass Material System (v3) — informed by Apple HIG Materials (WWDC25).
 *
 * Design discipline:
 * - Reserve Liquid Glass exclusively for floating controls, navigation chrome, modal sheets,
 *   and the tactile zPay Tap lens that sit ABOVE the content plane.
 * - Content lists and reading layers stay solid and high-contrast.
 *
 * Optical layers rendered (Android / Compose equivalent — not Apple native `.glassEffect()`):
 * 1. Soft diffused ambient shadow separating control plane from content plane.
 * 2. Calibrated translucent tonal substrate (or crisp opaque fallback when Reduced Transparency
 *    is active or SDK < 29).
 * 3. Internal refraction gradient & subtle upper caustic bloom that shifts dynamically with
 *    [specularShiftX] / [specularShiftY] (e.g. live gyroscope attitude on zPay Tap).
 * 4. Dual-layer lensing rim: subtle outer hairline + chromatic specular top-edge highlight.
 */
enum class LiquidGlassVariant {
    /** Balanced legibility for floating navigation bars, top buttons, and modal sheets. */
    REGULAR,
    /** Higher translucency with adaptive dimming protection for floating lenses. */
    CLEAR,
    /** Subtle semantic optical tint for prominent floating interactive controls. */
    TINTED
}

/**
 * Atmospheric canvas backdrop that gives floating Liquid Glass surfaces real luminous depth
 * to refract against, without adding noisy gradients behind content cards.
 */
@Composable
fun ZPayAmbientCanvas(
    modifier: Modifier = Modifier,
    glowCenterYFraction: Float = 0.04f,
    glowIntensity: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalZPayTokens.current
    val effectiveAlpha = if (tokens.reducedTransparency) 0f else (if (tokens.isDark) 0.58f else 0.72f) * glowIntensity

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.bgPrimary)
            .drawBehind {
                if (effectiveAlpha > 0.01f) {
                    val radius = size.width * 1.15f
                    val center = Offset(size.width * 0.5f, size.height * glowCenterYFraction)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                tokens.bgCanvasGlow.copy(alpha = effectiveAlpha),
                                tokens.bgCanvasGlow.copy(alpha = effectiveAlpha * 0.25f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
            },
        content = content
    )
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
                tintColor.copy(alpha = if (tokens.isDark) 0.26f else 0.16f)
            } else {
                tokens.glassFillOpaqueFallback
            }
        }
        variant == LiquidGlassVariant.CLEAR -> tokens.glassFillClear
        variant == LiquidGlassVariant.TINTED && tintColor != null ->
            tintColor.copy(alpha = if (tokens.isDark) 0.22f else 0.15f)
        else -> tokens.glassFillRegular
    }

    val elevationDp = when (variant) {
        LiquidGlassVariant.REGULAR -> if (tokens.isDark) 22.dp else 14.dp
        LiquidGlassVariant.CLEAR -> 10.dp
        LiquidGlassVariant.TINTED -> 16.dp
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
                        // Layer 1: Internal optical refraction sweep + upper caustic bloom
                        val sheenStart = Offset(
                            x = size.width * (0.20f + shiftX * 0.24f),
                            y = size.height * (0.0f + shiftY * 0.14f)
                        )
                        val sheenEnd = Offset(
                            x = size.width * (0.80f - shiftX * 0.24f),
                            y = size.height
                        )
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    tokens.glassInnerSpecular.copy(alpha = if (tokens.isDark) 0.14f else 0.42f),
                                    Color.Transparent,
                                    (tintColor ?: tokens.glassHighlightTint).copy(
                                        alpha = if (tokens.isDark) 0.06f else 0.05f
                                    )
                                ),
                                start = sheenStart,
                                end = sheenEnd
                            )
                        )

                        // Soft upper-left refractive highlight bloom
                        val bloomRadius = size.maxDimension * 0.65f
                        val bloomCenter = Offset(
                            x = size.width * (0.28f + shiftX * 0.20f),
                            y = size.height * (0.05f + shiftY * 0.15f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    tokens.glassInnerSpecular.copy(alpha = if (tokens.isDark) 0.11f else 0.36f),
                                    Color.Transparent
                                ),
                                center = bloomCenter,
                                radius = bloomRadius
                            ),
                            radius = bloomRadius,
                            center = bloomCenter
                        )

                        drawContent()

                        // Layer 2: Chromatic lensing rim (incident specular edge -> cool refraction -> soft return)
                        val r = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
                        val rimStroke = 1.15.dp.toPx()
                        val inset = rimStroke / 2f
                        val rimBrush = Brush.linearGradient(
                            colors = listOf(
                                tokens.glassHighlightStart,
                                tintColor?.copy(alpha = 0.42f) ?: tokens.glassHighlightTint,
                                tokens.glassBorder,
                                tokens.glassHighlightEnd,
                                tokens.glassBorder.copy(alpha = 0.55f)
                            ),
                            start = Offset(size.width * (0.12f + shiftX * 0.28f), 0f),
                            end = Offset(size.width * (0.88f - shiftX * 0.28f), size.height)
                        )
                        drawRoundRect(
                            brush = rimBrush,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - rimStroke, size.height - rimStroke),
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = rimStroke)
                        )
                    }
                } else {
                    // Crisp high-contrast hairline when Reduced Transparency is enabled
                    Modifier.drawWithContent {
                        drawContent()
                        val r = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
                        val strokePx = 1.dp.toPx()
                        drawRoundRect(
                            color = tokens.borderSubtle,
                            topLeft = Offset(strokePx / 2f, strokePx / 2f),
                            size = Size(size.width - strokePx, size.height - strokePx),
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = strokePx)
                        )
                    }
                }
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}
