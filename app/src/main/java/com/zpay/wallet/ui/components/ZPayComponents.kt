package com.zpay.wallet.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.local.VirtualCardEntity
import com.zpay.wallet.data.model.CardDesign
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.TransactionStatus
import com.zpay.wallet.data.model.TransactionType
import com.zpay.wallet.ui.theme.CardEmeraldEnd
import com.zpay.wallet.ui.theme.CardEmeraldStart
import com.zpay.wallet.ui.theme.CardObsidianEnd
import com.zpay.wallet.ui.theme.CardObsidianStart
import com.zpay.wallet.ui.theme.CardTitaniumEnd
import com.zpay.wallet.ui.theme.CardTitaniumStart
import com.zpay.wallet.ui.theme.JadeAccentDark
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
    val tokens = LocalZPayTokens.current
    val corner = size * 0.28f
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(if (tokens.isDark) Color(0xFF14171C) else Color(0xFF111418))
            .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(corner)),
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
            drawPath(path = path, color = Color(0xFFF4F6F8))
            drawCircle(
                color = JadeAccentDark,
                radius = w * 0.095f,
                center = Offset(w * 0.90f, h * 0.10f)
            )
        }
    }
}

/**
 * Standard content-layer card.
 * Per Apple HIG Materials guidance, content containers stay solid and stable
 * so typography remains crisp, while Liquid Glass is reserved for floating controls.
 */
@Composable
fun ZPaySurfaceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(ZPaySpacing.md),
    content: @Composable () -> Unit
) {
    val tokens = LocalZPayTokens.current
    val shape = RoundedCornerShape(ZPayRadius.lg)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = tokens.surfaceElevated,
        border = BorderStroke(1.dp, tokens.borderSubtle),
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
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
    val container = if (useAccentTint) tokens.accentInteractive else tokens.accentPrimary
    val contentColor = if (useAccentTint) Color.White else tokens.accentPrimaryContent

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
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
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(ZPayRadius.md),
        border = BorderStroke(1.dp, tokens.borderSubtle),
        colors = ButtonDefaults.outlinedButtonColors(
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
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(ZPayRadius.pill),
        border = BorderStroke(0.75.dp, color.copy(alpha = 0.28f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium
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
            .padding(horizontal = ZPaySpacing.md, vertical = ZPaySpacing.sm),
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
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun VirtualCardView(
    card: VirtualCardEntity,
    revealDetails: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val gradientColors = when (card.cardDesign) {
        CardDesign.OBSIDIAN_VIOLET -> listOf(CardObsidianStart, CardObsidianEnd)
        CardDesign.CYBER_CYAN -> listOf(CardTitaniumStart, CardTitaniumEnd)
        CardDesign.MIDNIGHT_GOLD -> listOf(CardEmeraldStart, CardEmeraldEnd)
    }

    val shape = RoundedCornerShape(ZPayRadius.xl)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(194.dp)
            .clip(shape)
            .background(Brush.linearGradient(gradientColors))
            .border(1.dp, Color(0x24FFFFFF), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(22.dp)
    ) {
        // Subtle architectural hairline arc (restrained, non-neon)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0x0DFFFFFF),
                radius = size.height * 0.78f,
                center = Offset(size.width * 0.96f, size.height * 0.10f)
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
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
                        color = Color(0xFFF4F6F8),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "VIRTUAL DEMO CARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0x99F4F6F8),
                        letterSpacing = 1.sp
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (card.isFrozen) {
                        Surface(
                            color = Color(0x52000000),
                            shape = RoundedCornerShape(ZPayRadius.pill),
                            border = BorderStroke(0.75.dp, Color(0x33FFFFFF))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AcUnit, null, tint = Color(0xFFF4F6F8), modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Frozen", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF4F6F8))
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.Contactless,
                        contentDescription = "Simulated Contactless",
                        tint = Color(0xCCF4F6F8),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Text(
                text = if (revealDetails) card.demoNumber else "••••  ••••  ••••  ${card.lastFour}",
                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                color = Color(0xFFF4F6F8),
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.Medium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("CARDHOLDER", style = MaterialTheme.typography.labelSmall, color = Color(0x80F4F6F8))
                    Text(card.holderName, style = MaterialTheme.typography.titleSmall, color = Color(0xFFF4F6F8))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("EXPIRES", style = MaterialTheme.typography.labelSmall, color = Color(0x80F4F6F8))
                        Text(card.expiryDate, style = MaterialTheme.typography.titleSmall, color = Color(0xFFF4F6F8))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("CVV", style = MaterialTheme.typography.labelSmall, color = Color(0x80F4F6F8))
                        Text(if (revealDetails) card.demoCvv else "•••", style = MaterialTheme.typography.titleSmall, color = Color(0xFFF4F6F8))
                    }
                }
            }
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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ZPayRadius.md))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tokens.surfaceSubtle),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(ZPaySpacing.sm))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.title,
                style = MaterialTheme.typography.titleSmall,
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
                    Text("• Pending", style = MaterialTheme.typography.labelSmall, color = tokens.warning)
                } else if (transaction.isSimulatedTap) {
                    Text("• Simulated Tap", style = MaterialTheme.typography.labelSmall, color = tokens.accentInteractive)
                }
            }
        }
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
    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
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
                        .size(52.dp)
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
                Spacer(Modifier.height(ZPaySpacing.sm))
                StatusPill(
                    label = if (transaction.isSimulatedTap) "Simulated Tap Receipt" else "Demo Receipt",
                    color = tokens.textSecondary
                )
                Spacer(Modifier.height(ZPaySpacing.sm))
                Text(
                    text = CurrencyConverter.format(
                        amountEgp = transaction.amountEgp,
                        currency = currency,
                        includeSign = true,
                        isIncoming = transaction.isIncoming
                    ),
                    style = MaterialTheme.typography.displayMedium,
                    color = tokens.textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textSecondary
                )
                Spacer(Modifier.height(ZPaySpacing.md))
                HorizontalDivider(color = tokens.separator)
                Spacer(Modifier.height(ZPaySpacing.sm))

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
            overflow = TextOverflow.Ellipsis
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
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(maxDigits) { idx ->
                val filled = idx < pinLength
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (filled) tokens.accentPrimary else Color.Transparent)
                        .border(1.5.dp, if (filled) tokens.accentPrimary else tokens.borderSubtle, CircleShape)
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "DEL")
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    row.forEach { key ->
                        when (key) {
                            "" -> Spacer(Modifier.size(68.dp))
                            "DEL" -> Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onBackspace),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = "Backspace",
                                    tint = tokens.textPrimary
                                )
                            }
                            else -> Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(tokens.surfaceElevated)
                                    .border(1.dp, tokens.borderSubtle, CircleShape)
                                    .clickable { onDigit(key) },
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
            val dark = android.graphics.Color.parseColor("#0A0B0D")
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
            Text("QR Unavailable", color = Color(0xFF0A0B0D), style = MaterialTheme.typography.bodyMedium)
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
