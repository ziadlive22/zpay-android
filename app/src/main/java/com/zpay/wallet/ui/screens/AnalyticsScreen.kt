package com.zpay.wallet.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.TransactionCategory
import com.zpay.wallet.ui.components.StatusPill
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState

@Composable
fun AnalyticsScreen(
    uiState: ZPayUiState,
    onNavigatePayCenter: () -> Unit
) {
    val prefs = uiState.preferences
    val analytics = uiState.analytics
    val tokens = LocalZPayTokens.current

    var selectedCategory by remember { mutableStateOf<TransactionCategory?>(null) }
    var selectedDayIndex by remember { mutableIntStateOf(analytics.dailySpendingLast7Days.lastIndex.coerceAtLeast(0)) }

    // Cohesive architectural slate/cobalt/semantic data palette
    val categoryPalette = remember(tokens.isDark) {
        mapOf(
            TransactionCategory.FOOD to tokens.accentInteractive,
            TransactionCategory.SHOPPING to Color(0xFF6B8EAE),
            TransactionCategory.TRANSPORT to Color(0xFF7D8FA6),
            TransactionCategory.BILLS to tokens.warning,
            TransactionCategory.ENTERTAINMENT to Color(0xFFB37D6B),
            TransactionCategory.TRANSFER to Color(0xFF5D9B9B),
            TransactionCategory.RECHARGE to Color(0xFF7D8E7A),
            TransactionCategory.TOP_UP to tokens.success
        )
    }

    ZPayAmbientCanvas(glowCenterYFraction = 0.04f) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.md, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(ZPaySpacing.md)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Activity", style = MaterialTheme.typography.headlineLarge, color = tokens.textPrimary)
                        Text("Live spending insights", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                    }
                    LiquidGlassSurface(
                        variant = LiquidGlassVariant.REGULAR,
                        cornerRadius = ZPayRadius.pill,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                        onClick = onNavigatePayCenter
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Payments, null, tint = tokens.accentInteractive, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pay Center", style = MaterialTheme.typography.labelMedium, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Editorial Metric Pair
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    ZPaySurfaceCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("7-day spend", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                            Text(
                                CurrencyConverter.format(analytics.weeklySpendingEgp, prefs.selectedCurrency),
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textPrimary
                            )
                            Text("${analytics.transactionCount} completed", style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                        }
                    }
                    ZPaySurfaceCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("30-day spend", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                            Text(
                                CurrencyConverter.format(analytics.monthlySpendingEgp, prefs.selectedCurrency),
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textPrimary
                            )
                            Text("Active billing cycle", style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                        }
                    }
                }
            }

            // Interactive 7-Day Tap-to-Inspect Trend Chart
            item {
                val days = analytics.dailySpendingLast7Days
                val maxDaily = (days.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
                val inspectedDay = days.getOrNull(selectedDayIndex)

                ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("7-day trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                                Text("Tap any day to inspect", style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
                            }
                            inspectedDay?.let { (label, amount) ->
                                StatusPill(
                                    label = "$label • ${CurrencyConverter.format(amount, prefs.selectedCurrency)}",
                                    color = tokens.accentInteractive
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            days.forEachIndexed { idx, (label, amount) ->
                                val isSelected = idx == selectedDayIndex
                                val targetRatio = (amount / maxDaily).toFloat().coerceIn(0.08f, 1f)
                                val animRatio by animateFloatAsState(
                                    targetValue = targetRatio,
                                    animationSpec = tween(if (tokens.reducedMotion) 0 else 320),
                                    label = "barRatio"
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedDayIndex = idx }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(if (isSelected) 24.dp else 18.dp)
                                            .fillMaxHeight(animRatio * 0.78f)
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                            .background(
                                                when {
                                                    isSelected -> tokens.accentInteractive
                                                    amount > 0 -> tokens.accentInteractive.copy(alpha = 0.35f)
                                                    else -> tokens.surfaceSubtle
                                                }
                                            )
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) tokens.textPrimary else tokens.textTertiary,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Cash Flow Comparison
            item {
                val totalFlow = (analytics.totalIncomeEgp + analytics.totalExpenseEgp).coerceAtLeast(1.0)
                val incomeFraction = (analytics.totalIncomeEgp / totalFlow).toFloat().coerceIn(0.05f, 1f)
                val expenseFraction = (analytics.totalExpenseEgp / totalFlow).toFloat().coerceIn(0.05f, 1f)

                ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Cash flow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Inflows", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                Text(
                                    CurrencyConverter.format(analytics.totalIncomeEgp, prefs.selectedCurrency),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                    color = tokens.success,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { incomeFraction },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                                color = tokens.success,
                                trackColor = tokens.surfaceSubtle
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Outflows", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                Text(
                                    CurrencyConverter.format(analytics.totalExpenseEgp, prefs.selectedCurrency),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                    color = tokens.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { expenseFraction },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                                color = tokens.accentInteractive,
                                trackColor = tokens.surfaceSubtle
                            )
                        }
                    }
                }
            }

            // Interactive Category Donut Chart
            item {
                val entries = analytics.categoryTotalsEgp.entries.toList()
                val totalCat = entries.sumOf { it.value }.coerceAtLeast(1.0)

                ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Category breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                        if (entries.isEmpty()) {
                            Text("No spending recorded yet.", color = tokens.textSecondary)
                        } else {
                            Box(modifier = Modifier.fillMaxWidth().height(172.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.size(152.dp)) {
                                    var startAngle = -90f
                                    entries.forEach { (cat, value) ->
                                        val sweep = ((value / totalCat) * 360.0).toFloat()
                                        val color = categoryPalette[cat] ?: tokens.accentInteractive
                                        val isActive = selectedCategory == cat
                                        drawArc(
                                            color = if (selectedCategory == null || isActive) color else color.copy(alpha = 0.28f),
                                            startAngle = startAngle,
                                            sweepAngle = (sweep - 3.5f).coerceAtLeast(2f),
                                            useCenter = false,
                                            style = Stroke(width = if (isActive) 26f else 18f, cap = StrokeCap.Round)
                                        )
                                        startAngle += sweep
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(selectedCategory?.label ?: "Total", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                                    Text(
                                        text = CurrencyConverter.format(
                                            selectedCategory?.let { analytics.categoryTotalsEgp[it] } ?: totalCat,
                                            prefs.selectedCurrency
                                        ),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                        color = tokens.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                entries.forEach { (cat, value) ->
                                    val color = categoryPalette[cat] ?: tokens.accentInteractive
                                    val pct = ((value / totalCat) * 100).toInt()
                                    val isSelected = selectedCategory == cat
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) tokens.surfaceSubtle else Color.Transparent)
                                            .clickable { selectedCategory = if (isSelected) null else cat }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                cat.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = tokens.textPrimary,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                        }
                                        Text(
                                            "${CurrencyConverter.format(value, prefs.selectedCurrency)} ($pct%)",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            color = if (isSelected) tokens.textPrimary else tokens.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Monthly Budget Card
            item {
                val budgetRatio = (analytics.monthlySpendingEgp / prefs.monthlyBudgetEgp).toFloat().coerceIn(0f, 1f)
                ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Monthly budget", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                            Text(
                                "${(budgetRatio * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                color = if (budgetRatio > 0.85f) tokens.warning else tokens.accentInteractive
                            )
                        }
                        LinearProgressIndicator(
                            progress = { budgetRatio },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                            color = if (budgetRatio > 0.85f) tokens.warning else tokens.accentInteractive,
                            trackColor = tokens.surfaceSubtle
                        )
                        Text(
                            "Remaining: ${CurrencyConverter.format((prefs.monthlyBudgetEgp - analytics.monthlySpendingEgp).coerceAtLeast(0.0), prefs.selectedCurrency)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = tokens.textSecondary
                        )
                    }
                }
            }
        }
    }
}
