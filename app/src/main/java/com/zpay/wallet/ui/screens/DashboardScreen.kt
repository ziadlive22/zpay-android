package com.zpay.wallet.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.DemoCatalog
import com.zpay.wallet.ui.components.SectionHeader
import com.zpay.wallet.ui.components.SplitAmountText
import com.zpay.wallet.ui.components.TransactionRow
import com.zpay.wallet.ui.components.VirtualCardView
import com.zpay.wallet.ui.components.ZPayEmptyState
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState
import java.util.Calendar

@Composable
fun DashboardScreen(
    uiState: ZPayUiState,
    onToggleBalanceHidden: () -> Unit,
    onCycleCurrency: (Currency) -> Unit,
    onNavigateSend: () -> Unit,
    onNavigateReceive: () -> Unit,
    onNavigateTopUp: () -> Unit,
    onNavigatePayCenter: () -> Unit,
    onNavigateTap: () -> Unit,
    onNavigateCards: () -> Unit,
    onNavigateWallet: () -> Unit,
    onNavigateAnalytics: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateProfile: () -> Unit,
    onOpenReceipt: (TransactionEntity) -> Unit
) {
    val prefs = uiState.preferences
    val tokens = LocalZPayTokens.current
    val haptic = LocalHapticFeedback.current

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val initials = prefs.profile.fullName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "ZP" }

    ZPayAmbientCanvas(glowCenterYFraction = 0.02f) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.sm, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Minimal Editorial Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(ZPayRadius.pill))
                            .clickable(onClick = onNavigateProfile)
                            .padding(end = 8.dp, top = 2.dp, bottom = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(tokens.accentSoft)
                                .border(1.dp, tokens.accentInteractive.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.accentInteractive,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(greeting, style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
                            Text(
                                prefs.profile.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.textPrimary
                            )
                        }
                    }

                    LiquidGlassSurface(
                        modifier = Modifier.size(44.dp),
                        variant = LiquidGlassVariant.REGULAR,
                        cornerRadius = ZPayRadius.pill,
                        onClick = onNavigateNotifications
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            BadgedBox(
                                badge = {
                                    if (uiState.unreadNotificationCount > 0) {
                                        Badge(containerColor = tokens.accentInteractive, contentColor = Color.White) {
                                            Text(uiState.unreadNotificationCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Rounded.Notifications,
                                    contentDescription = "Notifications",
                                    tint = tokens.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Open Editorial Balance Hero (Unboxed, High-Craft Typographic Stage)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Available balance", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                            Surface(
                                color = tokens.surfaceSubtle,
                                shape = RoundedCornerShape(ZPayRadius.pill),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(ZPayRadius.pill))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val next = Currency.entries[(prefs.selectedCurrency.ordinal + 1) % Currency.entries.size]
                                        onCycleCurrency(next)
                                    }
                            ) {
                                Text(
                                    text = "${prefs.selectedCurrency.code} ▾",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        IconButton(onClick = onToggleBalanceHidden, modifier = Modifier.size(40.dp)) {
                            Icon(
                                imageVector = if (prefs.balanceHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle balance visibility",
                                tint = tokens.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (prefs.balanceHidden) {
                        Text(
                            text = "••••••••",
                            style = MaterialTheme.typography.displayLarge,
                            color = tokens.textPrimary
                        )
                    } else {
                        SplitAmountText(
                            formattedAmount = CurrencyConverter.format(prefs.balanceEgp, prefs.selectedCurrency),
                            integerSize = 44.sp,
                            decimalSize = 26.sp
                        )
                    }

                    // Hairline inline metadata strip (breaks the "everything in cards" habit)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Column(modifier = Modifier.clickable(onClick = onNavigateWallet)) {
                            Text("Pending", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                            Text(
                                text = if (prefs.balanceHidden) "••••" else CurrencyConverter.format(prefs.pendingBalanceEgp, prefs.selectedCurrency),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(tokens.borderSubtle)
                        )
                        Column(modifier = Modifier.clickable(onClick = onNavigateAnalytics)) {
                            Text("30-day spend", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                            Text(
                                text = if (prefs.balanceHidden) "••••" else CurrencyConverter.format(uiState.analytics.monthlySpendingEgp, prefs.selectedCurrency),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Tactile 4-Action Dock
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickActionOrb("Send", Icons.AutoMirrored.Rounded.Send, isPrimary = true, onClick = onNavigateSend)
                    QuickActionOrb("Receive", Icons.Rounded.QrCode2, isPrimary = false, onClick = onNavigateReceive)
                    QuickActionOrb("Top Up", Icons.Rounded.Add, isPrimary = false, onClick = onNavigateTopUp)
                    QuickActionOrb("Pay", Icons.Rounded.Payments, isPrimary = false, onClick = onNavigatePayCenter)
                }
            }

            // Active Card Preview with Integrated Floating Liquid Glass Tap Pill
            uiState.activeCard?.let { card ->
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(ZPaySpacing.sm)) {
                        SectionHeader(title = "Active Card", actionLabel = "Manage", onActionClick = onNavigateCards)
                        Box(modifier = Modifier.fillMaxWidth()) {
                            VirtualCardView(card = card, revealDetails = false, onClick = onNavigateCards)
                            LiquidGlassSurface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(14.dp),
                                variant = LiquidGlassVariant.CLEAR,
                                cornerRadius = ZPayRadius.pill,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                onClick = onNavigateTap
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        Icons.Rounded.Contactless,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        "zPay Tap",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Streamlined Monthly Budget Bar + zPay Tap Motion Entry
            item {
                val budgetRatio = (uiState.analytics.monthlySpendingEgp / prefs.monthlyBudgetEgp).toFloat().coerceIn(0f, 1f)
                ZPaySurfaceCard(onClick = onNavigateAnalytics) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Monthly budget", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${CurrencyConverter.format(uiState.analytics.monthlySpendingEgp, prefs.selectedCurrency)} of ${CurrencyConverter.format(prefs.monthlyBudgetEgp, prefs.selectedCurrency)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = tokens.textSecondary
                                )
                            }
                            Text(
                                "${(budgetRatio * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = if (budgetRatio > 0.85f) tokens.warning else tokens.accentInteractive
                            )
                        }
                        LinearProgressIndicator(
                            progress = { budgetRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = if (budgetRatio > 0.85f) tokens.warning else tokens.accentInteractive,
                            trackColor = tokens.surfaceSubtle
                        )
                    }
                }
            }

            // Upcoming Simulated Bills Rail
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ZPaySpacing.sm)) {
                    SectionHeader(title = "Upcoming Bills", actionLabel = "Pay Center", onActionClick = onNavigatePayCenter)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(DemoCatalog.upcomingPayments) { item ->
                            ZPaySurfaceCard(
                                modifier = Modifier.width(198.dp),
                                onClick = onNavigatePayCenter,
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(item.dueLabel, style = MaterialTheme.typography.labelSmall, color = tokens.warning, fontWeight = FontWeight.SemiBold)
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = tokens.textTertiary, modifier = Modifier.size(14.dp))
                                    }
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        CurrencyConverter.format(item.amountEgp, prefs.selectedCurrency),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                        color = tokens.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Clean Borderless Recent Activity Ledger (Whisper-thin inset dividers)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionHeader(title = "Recent Activity", actionLabel = "See All", onActionClick = onNavigateWallet)
                    Spacer(Modifier.height(2.dp))
                    val recent = uiState.transactions.take(5)
                    if (recent.isEmpty()) {
                        ZPayEmptyState(
                            icon = Icons.Rounded.ReceiptLong,
                            title = "No activity yet",
                            subtitle = "Simulated transfers, top-ups, and zPay Tap payments will appear here."
                        )
                    } else {
                        recent.forEachIndexed { idx, tx ->
                            TransactionRow(
                                transaction = tx,
                                currency = prefs.selectedCurrency,
                                onClick = { onOpenReceipt(tx) }
                            )
                            if (idx < recent.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 60.dp),
                                    color = tokens.separator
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
private fun QuickActionOrb(
    label: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalZPayTokens.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !tokens.reducedMotion) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "quickActionScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(ZPayRadius.md))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(if (isPrimary) tokens.accentInteractive else tokens.surfaceElevated)
                .border(
                    width = 1.dp,
                    color = if (isPrimary) Color(0x40FFFFFF) else tokens.borderSubtle,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isPrimary) Color.White else tokens.textPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tokens.textSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}
