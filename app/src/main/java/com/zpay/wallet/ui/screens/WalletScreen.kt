package com.zpay.wallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.TransactionCategory
import com.zpay.wallet.data.model.TransactionStatus
import com.zpay.wallet.data.repository.TransactionResult
import com.zpay.wallet.ui.components.TransactionRow
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState
import kotlinx.coroutines.launch

private enum class DateFilter(val label: String, val days: Int?) {
    ALL("All Time", null),
    TODAY("Today", 1),
    WEEK("7 Days", 7),
    MONTH("30 Days", 30)
}

@Composable
fun WalletScreen(
    uiState: ZPayUiState,
    openTopUpInitially: Boolean = false,
    onSelectCurrency: (Currency) -> Unit,
    onTopUp: suspend (Double, String) -> TransactionResult,
    onNavigateCards: () -> Unit,
    onNavigateReceive: () -> Unit,
    onOpenReceipt: (TransactionEntity) -> Unit
) {
    val prefs = uiState.preferences
    val tokens = LocalZPayTokens.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<TransactionCategory?>(null) }
    var selectedDateFilter by remember { mutableStateOf(DateFilter.ALL) }
    var showPendingOnly by remember { mutableStateOf(false) }
    var showTopUpDialog by remember { mutableStateOf(openTopUpInitially) }

    val filteredTransactions = remember(
        uiState.transactions,
        searchQuery,
        selectedCategory,
        selectedDateFilter,
        showPendingOnly
    ) {
        val now = System.currentTimeMillis()
        uiState.transactions.filter { tx ->
            val matchesQuery = searchQuery.isBlank() ||
                tx.title.contains(searchQuery, ignoreCase = true) ||
                tx.counterparty.contains(searchQuery, ignoreCase = true) ||
                tx.referenceCode.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == null || tx.txCategory == selectedCategory
            val matchesDate = selectedDateFilter.days == null ||
                (now - tx.timestampMillis) <= selectedDateFilter.days!! * 86_400_000L
            val matchesPending = !showPendingOnly || tx.txStatus == TransactionStatus.PENDING
            matchesQuery && matchesCategory && matchesDate && matchesPending
        }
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
            Text("Wallet", style = MaterialTheme.typography.headlineLarge, color = tokens.textPrimary)
        }

        item {
            ZPaySurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Currency.entries.forEach { currency ->
                            FilterChip(
                                selected = prefs.selectedCurrency == currency,
                                onClick = { onSelectCurrency(currency) },
                                label = { Text("${currency.code} (${currency.symbol})") }
                            )
                        }
                    }

                    Column {
                        Text("Available Balance", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = CurrencyConverter.format(prefs.balanceEgp, prefs.selectedCurrency),
                            style = MaterialTheme.typography.displayMedium,
                            color = tokens.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = CurrencyConverter.demoRateSummary(prefs.selectedCurrency),
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.textTertiary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ZPayPrimaryButton(
                            text = "Top Up",
                            icon = Icons.Rounded.Add,
                            onClick = { showTopUpDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                        ZPaySecondaryButton(
                            text = "Cards",
                            icon = Icons.Rounded.CreditCard,
                            onClick = onNavigateCards,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ZPaySecondaryButton(
                        text = "Receive via QR & Request",
                        icon = Icons.Rounded.QrCode2,
                        onClick = onNavigateReceive,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search merchant, handle, or reference") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(ZPayRadius.md)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DateFilter.entries) { filter ->
                        FilterChip(
                            selected = selectedDateFilter == filter,
                            onClick = { selectedDateFilter = filter },
                            label = { Text(filter.label) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = showPendingOnly,
                            onClick = { showPendingOnly = !showPendingOnly },
                            label = { Text("Pending") }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All") }
                        )
                    }
                    items(TransactionCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                Text("${filteredTransactions.size} items", style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
            }
        }

        item {
            ZPaySurfaceCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                if (filteredTransactions.isEmpty()) {
                    Text(
                        text = "No transactions match your filters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                } else {
                    Column {
                        filteredTransactions.forEachIndexed { idx, tx ->
                            TransactionRow(
                                transaction = tx,
                                currency = prefs.selectedCurrency,
                                onClick = { onOpenReceipt(tx) }
                            )
                            if (idx < filteredTransactions.lastIndex) {
                                HorizontalDivider(color = tokens.separator)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTopUpDialog) {
        var amountInput by remember { mutableStateOf("1000") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showTopUpDialog = false },
            title = { Text("Simulated Top Up") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add simulated EGP funds to your local wallet.", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it; error = null },
                        label = { Text("Amount (EGP)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("500", "2000", "5000").forEach { preset ->
                            FilterChip(selected = amountInput == preset, onClick = { amountInput = preset }, label = { Text("E£$preset") })
                        }
                    }
                    if (error != null) {
                        Text(error!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = amountInput.toDoubleOrNull()
                    if (value == null || value <= 0.0) {
                        error = "Enter a valid positive amount."
                    } else {
                        scope.launch {
                            when (val res = onTopUp(value, "Simulated Demo Reload")) {
                                is TransactionResult.Success -> {
                                    showTopUpDialog = false
                                    onOpenReceipt(res.transaction)
                                }
                                is TransactionResult.Failure -> error = res.reason
                            }
                        }
                    }
                }) {
                    Text("Add Funds", color = tokens.accentInteractive)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTopUpDialog = false }) { Text("Cancel") }
            }
        )
    }
}
