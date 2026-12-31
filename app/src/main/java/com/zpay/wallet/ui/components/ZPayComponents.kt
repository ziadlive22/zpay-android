package com.zpay.wallet.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.local.VirtualCardEntity
import com.zpay.wallet.data.model.CardDesign
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.TransactionStatus
import com.zpay.wallet.data.model.TransactionType
import com.zpay.wallet.ui.theme.CardCarbonEnd
import com.zpay.wallet.ui.theme.CardCarbonMid
import com.zpay.wallet.ui.theme.CardCarbonStart
import com.zpay.wallet.ui.theme.CardChampagneEnd
import com.zpay.wallet.ui.theme.CardChampagneFoil
import com.zpay.wallet.ui.theme.CardChampagneMid
import com.zpay.wallet.ui.theme.CardChampagneStart
import com.zpay.wallet.ui.theme.CardGlacierEnd
import com.zpay.wallet.ui.theme.CardGlacierMid
import com.zpay.wallet.ui.theme.CardGlacierStart
import com.zpay.wallet.ui.theme.CobaltAccentDark
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayMonoStyle
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ZPayLogo(
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val corner = size * 0.28f
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0E1320), Color(0xFF1A2947))
                )
            )
            .border(1.dp, Color(0x33FFFFFF), shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.24f)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.20f)
                lineTo(w * 0.32f, h * 0.80f)
                lineTo(w, h * 0.80f)
                lineTo(w, h)
                lineTo(0f, h)
                lineTo(0f, h * 0.80f)
                lineTo(w * 0.68f, h * 0.20f)
                lineTo(0f, h * 0.20f)
                close()
            }
            drawPath(path = path, color = Color(0xFFF4F7FC))
            drawCircle(
                color = CobaltAccentDark,
                radius = w * 0.105f,
                center = Offset(w * 0.90f, h * 0.10f)
            )
        }
    }
}

/**
 * Editorial split-decimal financial figure (e.g. "E£24,850" bold + ".75" muted & smaller).
 */
@Composable
fun SplitAmountText(
    formattedAmount: String,
    modifier: Modifier = Modifier,
    integerSize: TextUnit = 44.sp,
    decimalSize: TextUnit = 26.sp,
    color: Color = LocalZPayTokens.current.textPrimary,
    decimalColor: Color = LocalZPayTokens.current.textTertiary,
    textAlign: TextAlign? = null
) {
    val dotIdx = formattedAmount.lastIndexOf('.')
    val styled = remember(formattedAmount, integerSize, decimalSize, color, decimalColor) {
        buildAnnotatedString {
            if (dotIdx in 1 until formattedAmount.lastIndex) {
                withStyle(
                    SpanStyle(
                        fontSize = integerSize,
                        fontWeight = FontWeight.SemiBold,
                        color = color,
                        letterSpacing = (-1.2).sp
                    )
                ) {
                    append(formattedAmount.substring(0, dotIdx))
                }
                withStyle(
                    SpanStyle(
                        fontSize = decimalSize,
                        fontWeight = FontWeight.Medium,
                        color = decimalColor,
                        letterSpacing = (-0.4).sp
                    )
                ) {
                    append(formattedAmount.substring(dotIdx))
                }
            } else {
                withStyle(
                    SpanStyle(
                        fontSize = integerSize,
                        fontWeight = FontWeight.SemiBold,
                        color = color,
                        letterSpacing = (-1.0).sp
                    )
                ) {
                    append(formattedAmount)
                }
            }
        }
    }
    Text(
        text = styled,
        modifier = modifier,
        style = MaterialTheme.typography.displayLarge.copy(
            fontSize = integerSize,
            lineHeight = integerSize * 1.12f,
            fontFeatureSettings = "tnum"
        ),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign
    )
}

/**
 * Solid, high-contrast content-layer container.
 * Reserved for grouped data modules; Liquid Glass is kept strictly on the floating control plane.
 */
@Composable
fun ZPaySurfaceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = ZPayRadius.lg,
    contentPadding: PaddingValues = PaddingValues(ZPaySpacing.md),
    content: @Composable () -> Unit
) {
    val tokens = LocalZPayTokens.current
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = tokens.surfaceElevated,
        border = BorderStroke(1.dp, tokens.borderSubtle.copy(alpha = if (tokens.isDark) 0.72f else 0.9f)),
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

/**
 * Spring-animated segmented control replacing default Material FilterChip rows.
 */
@Composable
fun <T> ZPaySegmentedControl(
    options: List<T>,
    selectedOption: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalZPayTokens.current
    val haptic = LocalHapticFeedback.current
    val selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(ZPayRadius.pill))
            .background(tokens.surfaceSubtle)
            .border(1.dp, tokens.borderSubtle.copy(alpha = 0.6f), RoundedCornerShape(ZPayRadius.pill))
            .padding(3.dp)
    ) {
        val segmentWidth = maxWidth / options.size.coerceAtLeast(1)
        val thumbOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = if (tokens.reducedMotion) {
                tween(0)
            } else {
                spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium)
            },
            label = "segmentThumbOffset"
        )

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(ZPayRadius.pill))
                .background(tokens.surfaceElevated)
                .border(
                    width = 0.75.dp,
                    color = if (tokens.isDark) Color(0x28FFFFFF) else tokens.borderSubtle,
                    shape = RoundedCornerShape(ZPayRadius.pill)
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEach { item ->
                val isSelected = item == selectedOption
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) tokens.textPrimary else tokens.textSecondary,
                    animationSpec = tween(160),
                    label = "segmentTextColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(ZPayRadius.pill))
                        .clickable(role = Role.Tab) {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(item)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelFor(item),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Refined hairline pill chip for horizontal filter rails and quick-amount presets.
 */
@Composable
fun ZPayPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalZPayTokens.current
    val bg by animateColorAsState(
        targetValue = if (selected) tokens.accentInteractive else tokens.surfaceElevated,
        animationSpec = tween(160),
        label = "pillBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else tokens.textSecondary,
        animationSpec = tween(160),
        label = "pillFg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) tokens.accentInteractive else tokens.borderSubtle,
        animationSpec = tween(160),
        label = "pillBorder"
    )

    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(ZPayRadius.pill))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(ZPayRadius.pill))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg,
            maxLines = 1
        )
    }
}

/**
 * Bespoke tonal text field replacing boxy default Material OutlinedTextField.
 */
@Composable
fun ZPayTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
    isError: Boolean = false
) {
    val tokens = LocalZPayTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> tokens.error
            focused -> tokens.accentInteractive
            else -> tokens.borderSubtle.copy(alpha = 0.8f)
        },
        animationSpec = tween(160),
        label = "fieldBorder"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (focused) tokens.accentInteractive else tokens.textSecondary
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(ZPayRadius.md))
                .background(tokens.surfaceSubtle.copy(alpha = if (tokens.isDark) 0.72f else 0.65f))
                .border(if (focused) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(ZPayRadius.md))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (focused) tokens.accentInteractive else tokens.textTertiary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
            }
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = tokens.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = singleLine,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = tokens.textPrimary),
                    keyboardOptions = keyboardOptions,
                    visualTransformation = visualTransformation,
                    interactionSource = interactionSource,
                    cursorBrush = SolidColor(tokens.accentInteractive)
                )
            }
            if (trailingContent != null) {
                Spacer(Modifier.width(6.dp))
                trailingContent()
            }
        }
    }
}

/**
 * Floating Liquid Glass Modal Dialog replacing generic Material AlertDialog.
 */
@Composable
fun ZPayGlassDialog(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalZPayTokens.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                variant = LiquidGlassVariant.REGULAR,
                cornerRadius = ZPayRadius.xl,
                contentPadding = PaddingValues(ZPaySpacing.lg)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(tokens.borderSubtle)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.textPrimary
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary
                            )
                        }
                    }
                    content()
                }
            }
        }
    }
}

@Composable
fun ZPayPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    useAccentTint: Boolean = false
) {
    val tokens = LocalZPayTokens.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !tokens.reducedMotion) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "primaryBtnScale"
    )

    val container = if (useAccentTint) tokens.accentInteractive else tokens.accentPrimary
    val contentColor = if (useAccentTint) Color.White else tokens.accentPrimaryContent

    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .scale(scale)
            .height(54.dp),
        shape = RoundedCornerShape(ZPayRadius.md),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = contentColor,
            disabledContainerColor = tokens.surfaceSubtle,
            disabledContentColor = tokens.textTertiary
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ZPaySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val tokens = LocalZPayTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !tokens.reducedMotion) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "secondaryBtnScale"
    )

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .scale(scale)
            .height(52.dp),
        shape = RoundedCornerShape(ZPayRadius.md),
        border = BorderStroke(1.dp, tokens.borderSubtle),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = tokens.surfaceElevated.copy(alpha = 0.6f),
            contentColor = tokens.textPrimary,
            disabledContentColor = tokens.textTertiary
        )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun StatusPill(
    label: String,
    color: Color = LocalZPayTokens.current.textSecondary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.13f),
        shape = RoundedCornerShape(ZPayRadius.pill),
        border = BorderStroke(0.75.dp, color.copy(alpha = 0.28f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ZPayTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val tokens = LocalZPayTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ZPaySpacing.lg, vertical = ZPaySpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            LiquidGlassSurface(
                modifier = Modifier
                    .size(44.dp)
                    .semantics { contentDescription = "Navigate back" },
                variant = LiquidGlassVariant.REGULAR,
                cornerRadius = ZPayRadius.pill,
                onClick = onBack
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = tokens.textPrimary,
                    modifier = Modifier.align(Alignment.Center).size(20.dp)
                )
            }
            Spacer(Modifier.width(ZPaySpacing.sm))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = tokens.textPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        trailing?.invoke()
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalZPayTokens.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = tokens.textPrimary
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = tokens.accentInteractive,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun ZPayEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalZPayTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(tokens.surfaceSubtle),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tokens.textTertiary, modifier = Modifier.size(22.dp))
        }
        Text(title, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Bespoke physical-grade Virtual Debit Card with brushed metallic sheen,
 * vector EMV chip, subtle corner specular highlight, and frozen frost overlay.
 */
@Composable
fun VirtualCardView(
    card: VirtualCardEntity,
    revealDetails: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val gradientColors = when (card.cardDesign) {
        CardDesign.OBSIDIAN_VIOLET -> listOf(CardCarbonStart, CardCarbonMid, CardCarbonEnd)
        CardDesign.CYBER_CYAN -> listOf(CardGlacierStart, CardGlacierMid, CardGlacierEnd)
        CardDesign.MIDNIGHT_GOLD -> listOf(CardChampagneStart, CardChampagneMid, CardChampagneEnd)
    }
    val foilColor = when (card.cardDesign) {
        CardDesign.MIDNIGHT_GOLD -> CardChampagneFoil
        else -> Color(0xFFF4F7FC)
    }

    val shape = RoundedCornerShape(ZPayRadius.xl)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(206.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset(0f, 0f),
                    end = Offset(900f, 620f)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color(0x48FFFFFF), Color(0x14FFFFFF), Color(0x28FFFFFF))
                ),
                shape = shape
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        // Metallic brushed sheen + architectural arcs + vector EMV chip
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle top-right metallic light reflection
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1EFFFFFF), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.12f),
                    radius = size.height * 0.95f
                ),
                radius = size.height * 0.95f,
                center = Offset(size.width * 0.88f, size.height * 0.12f)
            )
            // Fine architectural concentric arc
            drawCircle(
                color = Color(0x12FFFFFF),
                radius = size.height * 0.72f,
                center = Offset(size.width * 0.96f, size.height * 0.92f),
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color(0x0BFFFFFF),
                radius = size.height * 0.94f,
                center = Offset(size.width * 0.96f, size.height * 0.92f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Precision EMV chip silhouette on middle-left
            val chipLeft = 22.dp.toPx()
            val chipTop = size.height * 0.36f
            val chipW = 36.dp.toPx()
            val chipH = 26.dp.toPx()
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(foilColor.copy(alpha = 0.42f), foilColor.copy(alpha = 0.18f)),
                    start = Offset(chipLeft, chipTop),
                    end = Offset(chipLeft + chipW, chipTop + chipH)
                ),
                topLeft = Offset(chipLeft, chipTop),
                size = Size(chipW, chipH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                color = foilColor.copy(alpha = 0.45f),
                topLeft = Offset(chipLeft, chipTop),
                size = Size(chipW, chipH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 0.9.dp.toPx())
            )
            // EMV contact lines
            drawLine(
                color = foilColor.copy(alpha = 0.32f),
                start = Offset(chipLeft + chipW * 0.33f, chipTop),
                end = Offset(chipLeft + chipW * 0.33f, chipTop + chipH),
                strokeWidth = 0.8.dp.toPx()
            )
            drawLine(
                color = foilColor.copy(alpha = 0.32f),
                start = Offset(chipLeft + chipW * 0.67f, chipTop),
                end = Offset(chipLeft + chipW * 0.67f, chipTop + chipH),
                strokeWidth = 0.8.dp.toPx()
            )
            drawLine(
                color = foilColor.copy(alpha = 0.32f),
                start = Offset(chipLeft, chipTop + chipH * 0.5f),
                end = Offset(chipLeft + chipW, chipTop + chipH * 0.5f),
                strokeWidth = 0.8.dp.toPx()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = card.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = foilColor,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${card.cardDesign.title} • Demo",
                        style = MaterialTheme.typography.labelSmall,
                        color = foilColor.copy(alpha = 0.62f)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (card.isFrozen) {
                        Surface(
                            color = Color(0x66080A0F),
                            shape = RoundedCornerShape(ZPayRadius.pill),
                            border = BorderStroke(0.75.dp, Color(0x40FFFFFF))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AcUnit, null, tint = Color(0xFFF4F7FC), modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Frozen", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF4F7FC))
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.Contactless,
                        contentDescription = "Simulated Contactless",
                        tint = foilColor.copy(alpha = 0.78f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = if (revealDetails) card.demoNumber else "••••  ••••  ••••  ${card.lastFour}",
                style = ZPayMonoStyle.copy(fontSize = 17.sp, lineHeight = 22.sp, letterSpacing = 1.6.sp),
                color = foilColor,
                fontWeight = FontWeight.Medium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("Cardholder", style = MaterialTheme.typography.labelSmall, color = foilColor.copy(alpha = 0.54f))
                    Text(card.holderName, style = MaterialTheme.typography.titleSmall, color = foilColor)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Expires", style = MaterialTheme.typography.labelSmall, color = foilColor.copy(alpha = 0.54f))
                        Text(card.expiryDate, style = ZPayMonoStyle.copy(fontSize = 13.sp), color = foilColor)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("CVV", style = MaterialTheme.typography.labelSmall, color = foilColor.copy(alpha = 0.54f))
                        Text(if (revealDetails) card.demoCvv else "•••", style = ZPayMonoStyle.copy(fontSize = 13.sp), color = foilColor)
                    }
                }
            }
        }

        if (card.isFrozen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33080A0F))
            )
        }
    }
}

@Composable
fun TransactionRow(
    transaction: TransactionEntity,
    currency: Currency,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalZPayTokens.current
    val icon = when (transaction.txType) {
        TransactionType.INCOMING -> Icons.AutoMirrored.Rounded.CallReceived
        TransactionType.OUTGOING -> Icons.AutoMirrored.Rounded.CallMade
        TransactionType.TAP_PAYMENT -> Icons.Rounded.Contactless
        TransactionType.TOP_UP -> Icons.Rounded.AccountBalanceWallet
        TransactionType.BILL_PAYMENT -> Icons.Rounded.Wifi
        TransactionType.RECHARGE -> Icons.Rounded.PhoneAndroid
    }
    val iconTint = when {
        transaction.txStatus == TransactionStatus.PENDING -> tokens.warning
        transaction.isIncoming -> tokens.success
        transaction.txType == TransactionType.TAP_PAYMENT -> tokens.accentInteractive
        else -> tokens.textSecondary
    }
    val iconBg = when {
        transaction.txStatus == TransactionStatus.PENDING -> tokens.warning.copy(alpha = 0.12f)
        transaction.isIncoming -> tokens.success.copy(alpha = 0.12f)
        transaction.txType == TransactionType.TAP_PAYMENT -> tokens.accentInteractive.copy(alpha = 0.14f)
        else -> tokens.surfaceSubtle
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ZPayRadius.md))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = tokens.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = formatRelativeTimestamp(transaction.timestampMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textTertiary
                )
                if (transaction.txStatus == TransactionStatus.PENDING) {
                    Text("Pending", style = MaterialTheme.typography.labelSmall, color = tokens.warning)
                } else if (transaction.isSimulatedTap) {
                    Text("Simulated Tap", style = MaterialTheme.typography.labelSmall, color = tokens.accentInteractive)
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = CurrencyConverter.format(
                amountEgp = transaction.amountEgp,
                currency = currency,
                includeSign = true,
                isIncoming = transaction.isIncoming
            ),
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.SemiBold,
            color = if (transaction.isIncoming) tokens.success else tokens.textPrimary
        )
    }
}

@Composable
fun TransactionReceiptDialog(
    transaction: TransactionEntity,
    currency: Currency,
    onDismiss: () -> Unit
) {
    val tokens = LocalZPayTokens.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                variant = LiquidGlassVariant.REGULAR,
                cornerRadius = ZPayRadius.xl,
                contentPadding = PaddingValues(ZPaySpacing.lg)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(tokens.borderSubtle)
                    )
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                (if (transaction.txStatus == TransactionStatus.PENDING) tokens.warning else tokens.success)
                                    .copy(alpha = 0.14f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (transaction.txStatus == TransactionStatus.COMPLETED) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.ReceiptLong
                            },
                            contentDescription = null,
                            tint = if (transaction.txStatus == TransactionStatus.PENDING) tokens.warning else tokens.success,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    StatusPill(
                        label = if (transaction.isSimulatedTap) "Simulated Tap Receipt" else "Local Demo Receipt",
                        color = if (transaction.isSimulatedTap) tokens.accentInteractive else tokens.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    SplitAmountText(
                        formattedAmount = CurrencyConverter.format(
                            amountEgp = transaction.amountEgp,
                            currency = currency,
                            includeSign = true,
                            isIncoming = transaction.isIncoming
                        ),
                        integerSize = 32.sp,
                        decimalSize = 20.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary
                    )

                    Spacer(Modifier.height(18.dp))
                    // Subtle dotted receipt perforation line
                    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                        val dashW = 6.dp.toPx()
                        val gap = 5.dp.toPx()
                        var x = 0f
                        while (x < size.width) {
                            drawLine(
                                color = tokens.borderSubtle,
                                start = Offset(x, 0f),
                                end = Offset((x + dashW).coerceAtMost(size.width), 0f),
                                strokeWidth = 1.dp.toPx()
                            )
                            x += dashW + gap
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    ReceiptRow("Status", transaction.txStatus.label)
                    ReceiptRow("Type", transaction.txType.label)
                    ReceiptRow("Counterparty", transaction.counterparty)
                    ReceiptRow("Category", transaction.txCategory.label)
                    ReceiptRow("Reference", transaction.referenceCode, mono = true)
                    ReceiptRow("Date", formatFullTimestamp(transaction.timestampMillis))
                    if (transaction.note.isNotBlank()) {
                        ReceiptRow("Note", transaction.note)
                    }

                    Spacer(Modifier.height(ZPaySpacing.lg))
                    ZPayPrimaryButton(text = "Done", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, mono: Boolean = false) {
    val tokens = LocalZPayTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = if (mono) ZPayMonoStyle else MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = tokens.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun PinPad(
    pinLength: Int,
    maxDigits: Int = 4,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalZPayTokens.current
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(maxDigits) { idx ->
                val filled = idx < pinLength
                val dotScale by animateFloatAsState(
                    targetValue = if (filled && !tokens.reducedMotion) 1.18f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                    label = "pinDotScale"
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .scale(dotScale)
                        .clip(CircleShape)
                        .background(if (filled) tokens.accentInteractive else Color.Transparent)
                        .border(1.5.dp, if (filled) tokens.accentInteractive else tokens.borderSubtle, CircleShape)
                )
            }
        }

        Spacer(Modifier.height(30.dp))

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "DEL")
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    row.forEach { key ->
                        when (key) {
                            "" -> Spacer(Modifier.size(70.dp))
                            "DEL" -> Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onBackspace()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = "Backspace",
                                    tint = tokens.textPrimary
                                )
                            }
                            else -> {
                                val interactionSource = remember { MutableInteractionSource() }
                                val pressed by interactionSource.collectIsPressedAsState()
                                val keyScale by animateFloatAsState(
                                    targetValue = if (pressed && !tokens.reducedMotion) 0.92f else 1f,
                                    animationSpec = spring(stiffness = Spring.StiffnessHigh),
                                    label = "pinKeyScale"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .scale(keyScale)
                                        .clip(CircleShape)
                                        .background(if (pressed) tokens.surfaceSubtle else tokens.surfaceElevated)
                                        .border(1.dp, tokens.borderSubtle.copy(alpha = 0.8f), CircleShape)
                                        .clickable(
                                            interactionSource = interactionSource,
                                            indication = null
                                        ) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onDigit(key)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                        color = tokens.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QrCodeImage(
    payload: String,
    size: Dp = 200.dp,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(payload) {
        runCatching {
            val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 512, 512)
            val width = matrix.width
            val height = matrix.height
            val pixels = IntArray(width * height)
            val dark = android.graphics.Color.parseColor("#0D1321")
            val light = android.graphics.Color.WHITE
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (matrix[x, y]) dark else light
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        }.getOrNull()
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(ZPayRadius.lg))
            .background(Color.White)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "zPay QR Code",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text("QR Unavailable", color = Color(0xFF0D1321), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

fun formatRelativeTimestamp(timestampMillis: Long): String {
    val diff = System.currentTimeMillis() - timestampMillis
    val minutes = diff / 60_000L
    val hours = diff / 3_600_000L
    val days = diff / 86_400_000L
    return when {
        minutes < 2 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days == 1L -> "Yesterday"
        days < 7 -> "${days}d ago"
        else -> SimpleDateFormat("MMM d", Locale.US).format(Date(timestampMillis))
    }
}

fun formatFullTimestamp(timestampMillis: Long): String {
    return SimpleDateFormat("MMM d, yyyy • HH:mm", Locale.US).format(Date(timestampMillis))
}
