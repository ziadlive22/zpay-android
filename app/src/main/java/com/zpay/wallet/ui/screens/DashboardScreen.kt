package com.zpay.wallet.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.DemoCatalog
import com.zpay.wallet.ui.components.SectionHeader
import com.zpay.wallet.ui.components.TransactionRow
import com.zpay.wallet.ui.components.VirtualCardView
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.bgPrimary)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.sm, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(ZPaySpacing.lg)
    ) {
        // Minimal Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(ZPayRadius.md))
                        .clickable(onClick = onNavigateProfile)
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(tokens.surfaceElevated)
                            .border(1.dp, tokens.borderSubtle, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(greeting, style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
                        Text(prefs.profile.fullName, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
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
                                    Badge(containerColor = tokens.accentInteractive, contentColor = tokens.bgPrimary) {
                                        Text(uiState.unreadNotificationCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = tokens.textPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Focused Balance Hero (Clean, Typographic, Zero Gradient Clutter)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(ZPaySpacing.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Total Balance", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                        Surface(
                            color = tokens.surfaceSubtle,
                            shape = RoundedCornerShape(ZPayRadius.pill),
                            modifier = Modifier.clickable {
                                val next = Currency.entries[(prefs.selectedCurrency.ordinal + 1) % Currency.entries.size]
                                onCycleCurrency(next)
                            }
                        ) {
                            Text(
                                text = "${prefs.selectedCurrency.code} ▾",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.textPrimary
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

                Text(
                    text = if (prefs.balanceHidden) "••••••••" else CurrencyConverter.format(prefs.balanceEgp, prefs.selectedCurrency),
                    style = MaterialTheme.typography.displayLarge,
                    color = tokens.textPrimary
                )

                // Compact Pending / Monthly Spend Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ZPaySpacing.sm)
                ) {
                    ZPaySurfaceCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Column {
                            Text("Pending", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (prefs.balanceHidden) "••••" else CurrencyConverter.format(prefs.pendingBalanceEgp, prefs.selectedCurrency),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textPrimary
                            )
                        }
                    }
                    ZPaySurfaceCard(
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateAnalytics,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Column {
                            Text("30-Day Spend", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (prefs.balanceHidden) "••••" else CurrencyConverter.format(uiState.analytics.monthlySpendingEgp, prefs.selectedCurrency),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Restrained Quick Actions (Consistent Neutral Surfaces + Jade on Tap/Pay)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionTile("Send", Icons.AutoMirrored.Rounded.Send, onNavigateSend)
                QuickActionTile("Receive", Icons.Rounded.QrCode2, onNavigateReceive)
                QuickActionTile("Top Up", Icons.Rounded.Add, onNavigateTopUp)
                QuickActionTile("Pay", Icons.Rounded.Payments, onNavigatePayCenter)
            }
        }

        // Focused zPay Tap Shortcut Strip
        item {
            ZPaySurfaceCard(
                onClick = onNavigateTap,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tokens.accentInteractive.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Contactless, null, tint = tokens.accentInteractive, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("zPay Tap", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                            Text("Calibrated motion contactless simulator", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        }
                    }
                    Text("Open", style = MaterialTheme.typography.labelMedium, color = tokens.accentInteractive)
                }
            }
        }

        // Active Virtual Card Preview
        uiState.activeCard?.let { card ->
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ZPaySpacing.sm)) {
                    SectionHeader(title = "Active Card", actionLabel = "Manage", onActionClick = onNavigateCards)
                    VirtualCardView(card = card, revealDetails = false, onClick = onNavigateCards)
                }
            }
        }

        // Compact Monthly Budget Overview
        item {
            val budgetRatio = (uiState.analytics.monthlySpendingEgp / prefs.monthlyBudgetEgp).toFloat().coerceIn(0f, 1f)
            ZPaySurfaceCard(onClick = onNavigateAnalytics) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Monthly Budget", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                        Text(
                            "${(budgetRatio * 100).toInt()}% used",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = if (budgetRatio > 0.85f) tokens.warning else tokens.textSecondary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { budgetRatio },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                        color = if (budgetRatio > 0.85f) tokens.warning else tokens.accentInteractive,
                        trackColor = tokens.surfaceSubtle
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            CurrencyConverter.format(uiState.analytics.monthlySpendingEgp, prefs.selectedCurrency),
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = tokens.textSecondary
                        )
                        Text(
                            "of ${CurrencyConverter.format(prefs.monthlyBudgetEgp, prefs.selectedCurrency)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = tokens.textTertiary
                        )
                    }
                }
            }
        }

        // Upcoming Simulated Bills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(ZPaySpacing.sm)) {
                SectionHeader(title = "Upcoming Bills", actionLabel = "Pay Center", onActionClick = onNavigatePayCenter)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(ZPaySpacing.sm)) {
                    items(DemoCatalog.upcomingPayments) { item ->
                        ZPaySurfaceCard(
                            modifier = Modifier.width(196.dp),
                            onClick = onNavigatePayCenter,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.dueLabel, style = MaterialTheme.typography.labelSmall, color = tokens.warning)
                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                                Text(
                                    CurrencyConverter.format(item.amountEgp, prefs.selectedCurrency),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                    color = tokens.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Activity
        item {
            Column(verticalArrangement = Arrangement.spacedBy(ZPaySpacing.sm)) {
                SectionHeader(title = "Recent Activity", actionLabel = "See All", onActionClick = onNavigateWallet)
                ZPaySurfaceCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                    Column {
                        val recent = uiState.transactions.take(5)
                        if (recent.isEmpty()) {
                            Text(
                                "No transactions yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary,
                                modifier = Modifier.padding(12.dp)
                            )
                        } else {
                            recent.forEachIndexed { idx, tx ->
                                TransactionRow(
                                    transaction = tx,
                                    currency = prefs.selectedCurrency,
                                    onClick = { onOpenReceipt(tx) }
                                )
                                if (idx < recent.lastIndex) {
                                    HorizontalDivider(color = tokens.separator)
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
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val tokens = LocalZPayTokens.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(ZPayRadius.md))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(tokens.surfaceElevated)
                .border(1.dp, tokens.borderSubtle, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tokens.textPrimary, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
    }
}
