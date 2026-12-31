package com.zpay.wallet.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.TransactionCategory
import com.zpay.wallet.data.model.TransactionStatus
import com.zpay.wallet.data.repository.TransactionResult
import com.zpay.wallet.ui.components.SplitAmountText
import com.zpay.wallet.ui.components.TransactionRow
import com.zpay.wallet.ui.components.ZPayEmptyState
import com.zpay.wallet.ui.components.ZPayGlassDialog
import com.zpay.wallet.ui.components.ZPayPillChip
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySegmentedControl
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTextField
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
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

    ZPayAmbientCanvas(glowCenterYFraction = 0.04f) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.md, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(ZPaySpacing.md)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Wallet", style = MaterialTheme.typography.headlineLarge, color = tokens.textPrimary)
                    Text(
                        CurrencyConverter.demoRateSummary(prefs.selectedCurrency),
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textTertiary
                    )
                }
            }

            // Segmented Multi-Currency Switcher & Vault Balance
            item {
                ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        ZPaySegmentedControl(
                            options = Currency.entries,
                            selectedOption = prefs.selectedCurrency,
                            labelFor = { "${it.code} (${it.symbol})" },
                            onSelect = onSelectCurrency
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Available balance", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                            SplitAmountText(
                                formattedAmount = CurrencyConverter.format(prefs.balanceEgp, prefs.selectedCurrency),
                                integerSize = 36.sp,
                                decimalSize = 22.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            ZPayPrimaryButton(
                                text = "Top Up",
                                icon = Icons.Rounded.Add,
                                useAccentTint = true,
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

            // Bespoke Search Field
            item {
                ZPayTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search merchant, handle, or reference",
                    leadingIcon = Icons.Rounded.Search
                )
            }

            // Refined Pill Filter Rails
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DateFilter.entries) { filter ->
                            ZPayPillChip(
                                label = filter.label,
                                selected = selectedDateFilter == filter,
                                onClick = { selectedDateFilter = filter }
                            )
                        }
                        item {
                            ZPayPillChip(
                                label = "Pending",
                                selected = showPendingOnly,
                                onClick = { showPendingOnly = !showPendingOnly }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            ZPayPillChip(
                                label = "All",
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null }
                            )
                        }
                        items(TransactionCategory.entries) { cat ->
                            ZPayPillChip(
                                label = cat.label,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = if (selectedCategory == cat) null else cat }
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ledger", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                    Text("${filteredTransactions.size} items", style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
                }
            }

            // Borderless inset-hairline ledger
            item {
                if (filteredTransactions.isEmpty()) {
                    ZPayEmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = "No matching transactions",
                        subtitle = "Try clearing a category, date filter, or search term."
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

    if (showTopUpDialog) {
        var amountInput by remember { mutableStateOf("1000") }
        var error by remember { mutableStateOf<String?>(null) }

        ZPayGlassDialog(
            title = "Simulated Top Up",
            subtitle = "Add demo EGP funds to your local wallet.",
            onDismiss = { showTopUpDialog = false }
        ) {
            ZPayTextField(
                value = amountInput,
                onValueChange = { amountInput = it; error = null },
                label = "Amount (EGP)",
                placeholder = "1000",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = error != null
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("500", "2000", "5000").forEach { preset ->
                    ZPayPillChip(
                        label = "E£$preset",
                        selected = amountInput == preset,
                        onClick = { amountInput = preset; error = null },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (error != null) {
                Text(error!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ZPaySecondaryButton(
                    text = "Cancel",
                    onClick = { showTopUpDialog = false },
                    modifier = Modifier.weight(1f)
                )
                ZPayPrimaryButton(
                    text = "Add Funds",
                    useAccentTint = true,
                    onClick = {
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
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
