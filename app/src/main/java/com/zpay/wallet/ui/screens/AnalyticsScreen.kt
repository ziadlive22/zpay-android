package com.zpay.wallet.ui.screens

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
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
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

    // Cohesive, restrained architectural data palette (no neon rainbow)
    val categoryPalette = remember(tokens.isDark) {
        mapOf(
            TransactionCategory.FOOD to tokens.accentInteractive,
            TransactionCategory.SHOPPING to Color(0xFF6B8EAE),
            TransactionCategory.TRANSPORT to Color(0xFF8C96A6),
            TransactionCategory.BILLS to tokens.warning,
            TransactionCategory.ENTERTAINMENT to Color(0xFFB37D6B),
            TransactionCategory.TRANSFER to Color(0xFF5D9B9B),
            TransactionCategory.RECHARGE to Color(0xFF7D8E7A),
            TransactionCategory.TOP_UP to tokens.success
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.bgPrimary)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.md, bottom = 112.dp),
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
                    Text("Live spending analytics", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                }
                LiquidGlassSurface(
                    variant = LiquidGlassVariant.REGULAR,
                    cornerRadius = ZPayRadius.pill,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    onClick = onNavigatePayCenter
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Payments, null, tint = tokens.accentInteractive, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pay Center", style = MaterialTheme.typography.labelMedium, color = tokens.textPrimary)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ZPaySurfaceCard(modifier = Modifier.weight(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("7-Day Spend", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                        Text(
                            CurrencyConverter.format(analytics.weeklySpendingEgp, prefs.selectedCurrency),
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            color = tokens.textPrimary
                        )
                        Text("${analytics.transactionCount} completed", style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                    }
                }
                ZPaySurfaceCard(modifier = Modifier.weight(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("30-Day Spend", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                        Text(
                            CurrencyConverter.format(analytics.monthlySpendingEgp, prefs.selectedCurrency),
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            color = tokens.textPrimary
                        )
                        Text("Current period", style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                    }
                }
            }
        }

        item {
            val totalFlow = (analytics.totalIncomeEgp + analytics.totalExpenseEgp).coerceAtLeast(1.0)
            val incomeFraction = (analytics.totalIncomeEgp / totalFlow).toFloat().coerceIn(0.05f, 1f)
            val expenseFraction = (analytics.totalExpenseEgp / totalFlow).toFloat().coerceIn(0.05f, 1f)

            ZPaySurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Cash Flow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Income", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                            Text(
                                CurrencyConverter.format(analytics.totalIncomeEgp, prefs.selectedCurrency),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                color = tokens.success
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
                            Text("Expenses", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                            Text(
                                CurrencyConverter.format(analytics.totalExpenseEgp, prefs.selectedCurrency),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textPrimary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { expenseFraction },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                            color = tokens.textSecondary,
                            trackColor = tokens.surfaceSubtle
                        )
                    }
                }
            }
        }

        item {
            val maxDaily = (analytics.dailySpendingLast7Days.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
            ZPaySurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("7-Day Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(132.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        analytics.dailySpendingLast7Days.forEach { (label, amount) ->
                            val ratio = (amount / maxDaily).toFloat().coerceIn(0.08f, 1f)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .fillMaxHeight(ratio * 0.78f)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(if (amount > 0) tokens.accentInteractive else tokens.surfaceSubtle)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(label, style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                            }
                        }
                    }
                }
            }
        }

        item {
            val entries = analytics.categoryTotalsEgp.entries.toList()
            val totalCat = entries.sumOf { it.value }.coerceAtLeast(1.0)

            ZPaySurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Categories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                    if (entries.isEmpty()) {
                        Text("No spending recorded yet.", color = tokens.textSecondary)
                    } else {
                        Box(modifier = Modifier.fillMaxWidth().height(164.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(144.dp)) {
                                var startAngle = -90f
                                entries.forEach { (cat, value) ->
                                    val sweep = ((value / totalCat) * 360.0).toFloat()
                                    val color = categoryPalette[cat] ?: tokens.accentInteractive
                                    drawArc(
                                        color = color,
                                        startAngle = startAngle,
                                        sweepAngle = (sweep - 3f).coerceAtLeast(2f),
                                        useCenter = false,
                                        style = Stroke(width = if (selectedCategory == cat) 24f else 18f, cap = StrokeCap.Round)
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

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            entries.forEach { (cat, value) ->
                                val color = categoryPalette[cat] ?: tokens.accentInteractive
                                val pct = ((value / totalCat) * 100).toInt()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedCategory = if (selectedCategory == cat) null else cat }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                                        Spacer(Modifier.width(10.dp))
                                        Text(cat.label, style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
                                    }
                                    Text(
                                        "${CurrencyConverter.format(value, prefs.selectedCurrency)} ($pct%)",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                        color = tokens.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            val budgetRatio = (analytics.monthlySpendingEgp / prefs.monthlyBudgetEgp).toFloat().coerceIn(0f, 1f)
            ZPaySurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Monthly Budget", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                        Text("${(budgetRatio * 100).toInt()}%", style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"), color = tokens.textPrimary)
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
