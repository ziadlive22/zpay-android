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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.DeepNavy
import com.zpay.wallet.ui.theme.ElectricViolet
import com.zpay.wallet.ui.theme.LocalZPayColors
import com.zpay.wallet.ui.theme.MidnightNavy
import com.zpay.wallet.ui.theme.PureWhite
import com.zpay.wallet.ui.theme.SuccessGreen
import com.zpay.wallet.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ZPayLogo(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(
                    colors = listOf(MidnightNavy, DeepNavy, Color(0xFF1F174B))
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(CyanAccent, ElectricViolet)),
                shape = RoundedCornerShape(size * 0.28f)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.22f)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.22f)
                lineTo(w * 0.34f, h * 0.78f)
                lineTo(w, h * 0.78f)
                lineTo(w, h)
                lineTo(0f, h)
                lineTo(0f, h * 0.78f)
                lineTo(w * 0.66f, h * 0.22f)
                lineTo(0f, h * 0.22f)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(CyanAccent, ElectricViolet),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            drawCircle(
                color = PureWhite,
                radius = w * 0.09f,
                center = Offset(w * 0.88f, h * 0.11f)
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    val zColors = LocalZPayColors.current
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = zColors.glassSurface,
        border = BorderStroke(1.dp, zColors.glassBorder),
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(ElectricViolet, Color(0xFF5D76FF), CyanAccent))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF39425E), Color(0xFF39425E)))
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = PureWhite
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = PureWhite, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun DemoBadge(
    label: String = "DEMO SIMULATION",
    color: Color = CyanAccent,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(LocalZPayColors.current.glassSurface)
                    .border(1.dp, LocalZPayColors.current.glassBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.width(12.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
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
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = CyanAccent,
                modifier = Modifier.clickable(onClick = onActionClick)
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
        CardDesign.OBSIDIAN_VIOLET -> listOf(Color(0xFF1A1446), ElectricViolet, Color(0xFF281F66))
        CardDesign.CYBER_CYAN -> listOf(Color(0xFF0A243A), Color(0xFF176694), CyanAccent)
        CardDesign.MIDNIGHT_GOLD -> listOf(Color(0xFF1C1C2E), Color(0xFF3E2E5C), Color(0xFFD29E48))
    }

    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(198.dp)
            .clip(shape)
            .background(Brush.linearGradient(gradientColors))
            .border(
                width = 1.dp,
                color = PureWhite.copy(alpha = 0.22f),
                shape = shape
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(20.dp)
    ) {
        // Decorative subtle translucent circles
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = PureWhite.copy(alpha = 0.08f),
                radius = size.height * 0.72f,
                center = Offset(size.width * 0.92f, size.height * 0.15f)
            )
            drawCircle(
                color = CyanAccent.copy(alpha = 0.10f),
                radius = size.height * 0.55f,
                center = Offset(size.width * 0.10f, size.height * 0.95f)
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
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "DEMO VIRTUAL CARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.72f),
                        letterSpacing = 1.1.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (card.isFrozen) {
                        Surface(
                            color = Color(0xFF0B1020).copy(alpha = 0.7f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AcUnit, null, tint = CyanAccent, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("FROZEN", style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.Contactless,
                        contentDescription = "Simulated Contactless",
                        tint = PureWhite.copy(alpha = 0.9f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Text(
                text = if (revealDetails) card.demoNumber else "••••  ••••  ••••  ${card.lastFour}",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "CARDHOLDER",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.65f)
                    )
                    Text(
                        text = card.holderName,
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("EXPIRES", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.65f))
                        Text(card.expiryDate, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("CVV", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.65f))
                        Text(if (revealDetails) card.demoCvv else "•••", style = MaterialTheme.typography.titleSmall, color = PureWhite)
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
    val zColors = LocalZPayColors.current
    val icon = when (transaction.txType) {
        TransactionType.INCOMING -> Icons.AutoMirrored.Rounded.CallReceived
        TransactionType.OUTGOING -> Icons.AutoMirrored.Rounded.CallMade
        TransactionType.TAP_PAYMENT -> Icons.Rounded.Contactless
        TransactionType.TOP_UP -> Icons.Rounded.AccountBalanceWallet
        TransactionType.BILL_PAYMENT -> Icons.Rounded.Wifi
        TransactionType.RECHARGE -> Icons.Rounded.PhoneAndroid
    }
    val tint = when {
        transaction.txStatus == TransactionStatus.PENDING -> WarningAmber
        transaction.isIncoming -> zColors.success
        transaction.txType == TransactionType.TAP_PAYMENT -> CyanAccent
        else -> ElectricViolet
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = formatRelativeTimestamp(transaction.timestampMillis),
                    style = MaterialTheme.typography.bodyMedium,
                    color = zColors.mutedText
                )
                if (transaction.txStatus == TransactionStatus.PENDING) {
                    Text("• Pending", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                } else if (transaction.isSimulatedTap) {
                    Text("• Sim Tap", style = MaterialTheme.typography.labelSmall, color = CyanAccent)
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
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (transaction.isIncoming) zColors.success else MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun TransactionReceiptDialog(
    transaction: TransactionEntity,
    currency: Currency,
    onDismiss: () -> Unit
) {
    val zColors = LocalZPayColors.current
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(contentPadding = PaddingValues(22.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (transaction.txStatus == TransactionStatus.COMPLETED) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.ReceiptLong
                        },
                        contentDescription = null,
                        tint = if (transaction.txStatus == TransactionStatus.PENDING) WarningAmber else SuccessGreen,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                DemoBadge(label = if (transaction.isSimulatedTap) "SIMULATED TAP RECEIPT" else "DEMO RECEIPT")
                Spacer(Modifier.height(12.dp))
                Text(
                    text = CurrencyConverter.format(
                        amountEgp = transaction.amountEgp,
                        currency = currency,
                        includeSign = true,
                        isIncoming = transaction.isIncoming
                    ),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = zColors.mutedText
                )
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = zColors.glassBorder)
                Spacer(Modifier.height(14.dp))

                ReceiptRow("Status", transaction.txStatus.label)
                ReceiptRow("Type", transaction.txType.label)
                ReceiptRow("Counterparty", transaction.counterparty)
                ReceiptRow("Category", transaction.txCategory.label)
                ReceiptRow("Reference", transaction.referenceCode)
                ReceiptRow("Date", formatFullTimestamp(transaction.timestampMillis))
                if (transaction.note.isNotBlank()) {
                    ReceiptRow("Note", transaction.note)
                }

                Spacer(Modifier.height(20.dp))
                GradientButton(text = "Done", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = LocalZPayColors.current.mutedText
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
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
    val zColors = LocalZPayColors.current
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
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (filled) ElectricViolet else Color.Transparent)
                        .border(2.dp, if (filled) CyanAccent else zColors.glassBorder, CircleShape)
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

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    row.forEach { key ->
                        when (key) {
                            "" -> Spacer(Modifier.size(70.dp))
                            "DEL" -> Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onBackspace),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = "Backspace",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            else -> Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .background(zColors.glassSurface)
                                    .border(1.dp, zColors.glassBorder, CircleShape)
                                    .clickable { onDigit(key) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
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
            val dark = android.graphics.Color.parseColor("#0B1020")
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
            .clip(RoundedCornerShape(20.dp))
            .background(PureWhite)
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
            Text("QR Unavailable", color = MidnightNavy, style = MaterialTheme.typography.bodyMedium)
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
