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
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.DemoCatalog
import com.zpay.wallet.ui.components.DemoBadge
import com.zpay.wallet.ui.components.GlassCard
import com.zpay.wallet.ui.components.SectionHeader
import com.zpay.wallet.ui.components.TransactionRow
import com.zpay.wallet.ui.components.VirtualCardView
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.ElectricViolet
import com.zpay.wallet.ui.theme.LocalZPayColors
import com.zpay.wallet.ui.theme.PureWhite
import com.zpay.wallet.ui.theme.SuccessGreen
import com.zpay.wallet.ui.theme.WarningAmber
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
    onOpenReceipt: (com.zpay.wallet.data.local.TransactionEntity) -> Unit
) {
    val prefs = uiState.preferences
    val zColors = LocalZPayColors.current
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning,"
            hour < 18 -> "Good afternoon,"
            else -> "Good evening,"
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
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onNavigateProfile)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricViolet, CyanAccent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(greeting, style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                        Text(
                            text = prefs.profile.fullName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onNavigateNotifications,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(zColors.glassSurface)
                        .border(1.dp, zColors.glassBorder, CircleShape)
                ) {
                    BadgedBox(
                        badge = {
                            if (uiState.unreadNotificationCount > 0) {
                                Badge(containerColor = CyanAccent, contentColor = Color(0xFF0B1020)) {
                                    Text(uiState.unreadNotificationCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "Notifications")
                    }
                }
            }
        }

        // Wallet Overview Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1A1448), Color(0xFF2B1F76), Color(0xFF143154))
                        )
                    )
                    .border(1.dp, PureWhite.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
                    .padding(22.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Available Balance",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite.copy(alpha = 0.78f)
                            )
                            Surface(
                                color = PureWhite.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.clickable {
                                    val next = Currency.entries[(prefs.selectedCurrency.ordinal + 1) % Currency.entries.size]
                                    onCycleCurrency(next)
                                }
                            ) {
                                Text(
                                    text = "${prefs.selectedCurrency.code} ▾",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(onClick = onToggleBalanceHidden, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = if (prefs.balanceHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Show/hide balance",
                                tint = PureWhite.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (prefs.balanceHidden) "••••••••" else CurrencyConverter.format(prefs.balanceEgp, prefs.selectedCurrency),
                        style = MaterialTheme.typography.displayLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = PureWhite.copy(alpha = 0.09f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Pending", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.7f))
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (prefs.balanceHidden) "••••" else CurrencyConverter.format(prefs.pendingBalanceEgp, prefs.selectedCurrency),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WarningAmber,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f).clickable(onClick = onNavigateAnalytics),
                            color = PureWhite.copy(alpha = 0.09f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Monthly Spend", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.7f))
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (prefs.balanceHidden) "••••" else CurrencyConverter.format(uiState.analytics.monthlySpendingEgp, prefs.selectedCurrency),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyanAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionButton("Send", Icons.AutoMirrored.Rounded.Send, ElectricViolet, onNavigateSend)
                QuickActionButton("Receive", Icons.Rounded.QrCode2, CyanAccent, onNavigateReceive)
                QuickActionButton("Top Up", Icons.Rounded.AddCard, SuccessGreen, onNavigateTopUp)
                QuickActionButton("Pay", Icons.Rounded.Payments, WarningAmber, onNavigatePayCenter)
            }
        }

        // Promotional Banners
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    PromoBannerCard(
                        badge = "SIGNATURE FEATURE",
                        title = "Try zPay Tap Motion Pay",
                        subtitle = "Simulate contactless payments using your phone's gyroscope & accelerometer.",
                        accent = CyanAccent,
                        icon = Icons.Rounded.Contactless,
                        onClick = onNavigateTap
                    )
                }
                item {
                    PromoBannerCard(
                        badge = "DEMO FX",
                        title = "Multi-Currency Display",
                        subtitle = "View your wallet in EGP, USD, or EUR with instant demo rates.",
                        accent = ElectricViolet,
                        icon = Icons.Rounded.TrendingUp,
                        onClick = onNavigateWallet
                    )
                }
            }
        }

        // Virtual Card Preview
        uiState.activeCard?.let { card ->
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Virtual Debit Card", actionLabel = "Manage Cards", onActionClick = onNavigateCards)
                    VirtualCardView(card = card, revealDetails = false, onClick = onNavigateCards)
                }
            }
        }

        // Monthly Overview / Spending Stats
        item {
            val budgetRatio = (uiState.analytics.monthlySpendingEgp / prefs.monthlyBudgetEgp).toFloat().coerceIn(0f, 1f)
            GlassCard(onClick = onNavigateAnalytics) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Monthly Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Tap for full spending analytics", style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                        }
                        DemoBadge("${(budgetRatio * 100).toInt()}% OF BUDGET", if (budgetRatio > 0.85f) WarningAmber else SuccessGreen)
                    }
                    LinearProgressIndicator(
                        progress = { budgetRatio },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                        color = ElectricViolet,
                        trackColor = zColors.glassBorder
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Spent: ${CurrencyConverter.format(uiState.analytics.monthlySpendingEgp, prefs.selectedCurrency)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = zColors.mutedText
                        )
                        Text(
                            "Budget: ${CurrencyConverter.format(prefs.monthlyBudgetEgp, prefs.selectedCurrency)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanAccent
                        )
                    }
                }
            }
        }

        // Upcoming Simulated Payments
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Upcoming Simulated Bills", actionLabel = "Pay Center", onActionClick = onNavigatePayCenter)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(DemoCatalog.upcomingPayments) { item ->
                        GlassCard(
                            modifier = Modifier.width(210.dp),
                            onClick = onNavigatePayCenter,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Schedule, null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(item.dueLabel, style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                                }
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    CurrencyConverter.format(item.amountEgp, prefs.selectedCurrency),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyanAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Transactions
        item {
            SectionHeader(title = "Recent Activity", actionLabel = "See All", onActionClick = onNavigateWallet)
        }
        item {
            GlassCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                Column {
                    val recent = uiState.transactions.take(5)
                    if (recent.isEmpty()) {
                        Text(
                            "No transactions yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = zColors.mutedText,
                            modifier = Modifier.padding(12.dp)
                        )
                    } else {
                        recent.forEach { tx ->
                            TransactionRow(
                                transaction = tx,
                                currency = prefs.selectedCurrency,
                                onClick = { onOpenReceipt(tx) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    val zColors = LocalZPayColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(zColors.glassSurface)
                .border(1.dp, zColors.glassBorder, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun PromoBannerCard(
    badge: String,
    title: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val zColors = LocalZPayColors.current
    GlassCard(
        modifier = Modifier.width(285.dp),
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DemoBadge(badge, accent)
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(26.dp))
            }
        }
    }
}
