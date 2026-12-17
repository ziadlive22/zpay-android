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
import com.zpay.wallet.ui.components.DemoBadge
import com.zpay.wallet.ui.components.GlassCard
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.ElectricViolet
import com.zpay.wallet.ui.theme.ErrorRed
import com.zpay.wallet.ui.theme.LocalZPayColors
import com.zpay.wallet.ui.theme.SuccessGreen
import com.zpay.wallet.ui.theme.WarningAmber
import com.zpay.wallet.ui.viewmodel.ZPayUiState

@Composable
fun AnalyticsScreen(
    uiState: ZPayUiState,
    onNavigatePayCenter: () -> Unit
) {
    val prefs = uiState.preferences
    val analytics = uiState.analytics
    val zColors = LocalZPayColors.current

    var selectedCategory by remember { mutableStateOf<TransactionCategory?>(null) }

    val categoryPalette = remember {
        mapOf(
            TransactionCategory.FOOD to ElectricViolet,
            TransactionCategory.SHOPPING to CyanAccent,
            TransactionCategory.TRANSPORT to SuccessGreen,
            TransactionCategory.BILLS to WarningAmber,
            TransactionCategory.ENTERTAINMENT to ErrorRed,
            TransactionCategory.TRANSFER to Color(0xFF9E8CFF),
            TransactionCategory.RECHARGE to Color(0xFF5AE2C7),
            TransactionCategory.TOP_UP to SuccessGreen
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Activity & Analytics", style = MaterialTheme.typography.headlineLarge)
                    Text("Live metrics from your demo wallet", style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                }
                GlassCard(onClick = onNavigatePayCenter, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Payments, null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pay Center", style = MaterialTheme.typography.labelLarge, color = CyanAccent)
                    }
                }
            }
        }

        // Weekly & Monthly KPI Row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Weekly Spend", style = MaterialTheme.typography.labelMedium, color = zColors.mutedText)
                        Text(
                            CurrencyConverter.format(analytics.weeklySpendingEgp, prefs.selectedCurrency),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = CyanAccent
                        )
                        Text("${analytics.transactionCount} total txns", style = MaterialTheme.typography.labelSmall, color = zColors.mutedText)
                    }
                }
                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Monthly Spend", style = MaterialTheme.typography.labelMedium, color = zColors.mutedText)
                        Text(
                            CurrencyConverter.format(analytics.monthlySpendingEgp, prefs.selectedCurrency),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ElectricViolet
                        )
                        Text("Last 30 days", style = MaterialTheme.typography.labelSmall, color = zColors.mutedText)
                    }
                }
            }
        }

        // Income vs Expenses
        item {
            val totalFlow = (analytics.totalIncomeEgp + analytics.totalExpenseEgp).coerceAtLeast(1.0)
            val incomeFraction = (analytics.totalIncomeEgp / totalFlow).toFloat().coerceIn(0.05f, 1f)
            val expenseFraction = (analytics.totalExpenseEgp / totalFlow).toFloat().coerceIn(0.05f, 1f)

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Income vs Expenses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Income", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen)
                            Text(CurrencyConverter.format(analytics.totalIncomeEgp, prefs.selectedCurrency), fontWeight = FontWeight.SemiBold)
                        }
                        LinearProgressIndicator(
                            progress = { incomeFraction },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)),
                            color = SuccessGreen,
                            trackColor = zColors.glassBorder
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Expenses", style = MaterialTheme.typography.bodyMedium, color = ErrorRed)
                            Text(CurrencyConverter.format(analytics.totalExpenseEgp, prefs.selectedCurrency), fontWeight = FontWeight.SemiBold)
                        }
                        LinearProgressIndicator(
                            progress = { expenseFraction },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)),
                            color = ErrorRed,
                            trackColor = zColors.glassBorder
                        )
                    }
                }
            }
        }

        // 7-Day Spending Trends Bar Chart
        item {
            val maxDaily = (analytics.dailySpendingLast7Days.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("7-Day Spending Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        DemoBadge("LIVE")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(140.dp),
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
                                        .width(22.dp)
                                        .fillMaxHeight(ratio * 0.78f)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(if (amount > 0) ElectricViolet else zColors.glassBorder)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(label, style = MaterialTheme.typography.labelSmall, color = zColors.mutedText)
                            }
                        }
                    }
                }
            }
        }

        // Category Breakdown Donut + Legend
        item {
            val entries = analytics.categoryTotalsEgp.entries.toList()
            val totalCat = entries.sumOf { it.value }.coerceAtLeast(1.0)

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Category Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (entries.isEmpty()) {
                        Text("No spending recorded yet.", color = zColors.mutedText)
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(170.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(152.dp)) {
                                var startAngle = -90f
                                entries.forEach { (cat, value) ->
                                    val sweep = ((value / totalCat) * 360.0).toFloat()
                                    val color = categoryPalette[cat] ?: ElectricViolet
                                    drawArc(
                                        color = color,
                                        startAngle = startAngle,
                                        sweepAngle = (sweep - 3f).coerceAtLeast(2f),
                                        useCenter = false,
                                        style = Stroke(width = if (selectedCategory == cat) 28f else 22f, cap = StrokeCap.Round)
                                    )
                                    startAngle += sweep
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = selectedCategory?.label ?: "Total",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = zColors.mutedText
                                )
                                Text(
                                    text = CurrencyConverter.format(
                                        selectedCategory?.let { analytics.categoryTotalsEgp[it] } ?: totalCat,
                                        prefs.selectedCurrency
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            entries.forEach { (cat, value) ->
                                val color = categoryPalette[cat] ?: ElectricViolet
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
                                        Box(Modifier.size(12.dp).clip(CircleShape).background(color))
                                        Spacer(Modifier.width(10.dp))
                                        Text(cat.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    }
                                    Text(
                                        "${CurrencyConverter.format(value, prefs.selectedCurrency)} ($pct%)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CyanAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Budget Progress
        item {
            val budgetRatio = (analytics.monthlySpendingEgp / prefs.monthlyBudgetEgp).toFloat().coerceIn(0f, 1f)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Monthly Budget Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${(budgetRatio * 100).toInt()}%", color = CyanAccent, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { budgetRatio },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)),
                        color = if (budgetRatio > 0.85f) ErrorRed else CyanAccent,
                        trackColor = zColors.glassBorder
                    )
                    Text(
                        "Remaining: ${CurrencyConverter.format((prefs.monthlyBudgetEgp - analytics.monthlySpendingEgp).coerceAtLeast(0.0), prefs.selectedCurrency)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = zColors.mutedText
                    )
                }
            }
        }
    }
}
