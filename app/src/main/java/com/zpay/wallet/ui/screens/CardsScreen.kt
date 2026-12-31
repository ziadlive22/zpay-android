package com.zpay.wallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.ui.components.TransactionRow
import com.zpay.wallet.ui.components.VirtualCardView
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState

@Composable
fun CardsScreen(
    uiState: ZPayUiState,
    onBack: () -> Unit,
    onSelectCard: (String) -> Unit,
    onToggleFreeze: (String, Boolean) -> Unit,
    onOpenReceipt: (TransactionEntity) -> Unit
) {
    val prefs = uiState.preferences
    val tokens = LocalZPayTokens.current
    var viewedCardId by remember(uiState.cards) {
        mutableStateOf(uiState.activeCard?.id ?: uiState.cards.firstOrNull()?.id ?: "")
    }
    var revealDetails by remember { mutableStateOf(false) }

    val selectedCard = uiState.cards.firstOrNull { it.id == viewedCardId } ?: uiState.activeCard
    val cardTransactions = remember(uiState.transactions, selectedCard?.id) {
        uiState.transactions.filter { it.cardId == selectedCard?.id }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.bgPrimary)
            .statusBarsPadding()
    ) {
        ZPayTopBar(title = "Virtual Cards", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.xs, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(ZPaySpacing.md)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.cards.forEach { card ->
                        FilterChip(
                            selected = card.id == selectedCard?.id,
                            onClick = { viewedCardId = card.id },
                            label = { Text(card.label.removePrefix("zPay ")) }
                        )
                    }
                }
            }

            selectedCard?.let { card ->
                item {
                    VirtualCardView(card = card, revealDetails = revealDetails)
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ZPaySecondaryButton(
                            text = if (revealDetails) "Hide Details" else "Show Details",
                            icon = if (revealDetails) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            onClick = { revealDetails = !revealDetails },
                            modifier = Modifier.weight(1f)
                        )
                        ZPaySecondaryButton(
                            text = if (card.isFrozen) "Unfreeze" else "Freeze",
                            icon = Icons.Rounded.AcUnit,
                            onClick = { onToggleFreeze(card.id, !card.isFrozen) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    ZPayPrimaryButton(
                        text = if (card.isSelected) "Active Card for zPay Tap" else "Set Active for zPay Tap",
                        icon = if (card.isSelected) Icons.Rounded.CheckCircle else null,
                        enabled = !card.isSelected,
                        onClick = { onSelectCard(card.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    ZPaySurfaceCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Card Details", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                            Text("Finish: ${card.cardDesign.title}", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                            Text(
                                "Monthly Limit: ${CurrencyConverter.format(card.monthlyLimitEgp, prefs.selectedCurrency)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textSecondary
                            )
                            Text(
                                "Status: ${if (card.isFrozen) "Frozen (blocked in zPay Tap)" else "Active"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (card.isFrozen) tokens.warning else tokens.success
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Card Transactions (${cardTransactions.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.textPrimary
                    )
                }

                item {
                    ZPaySurfaceCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                        if (cardTransactions.isEmpty()) {
                            Text(
                                text = "No transactions on this virtual card yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary
                            )
                        } else {
                            Column {
                                cardTransactions.forEachIndexed { idx, tx ->
                                    TransactionRow(
                                        transaction = tx,
                                        currency = prefs.selectedCurrency,
                                        onClick = { onOpenReceipt(tx) }
                                    )
                                    if (idx < cardTransactions.lastIndex) {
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
}
