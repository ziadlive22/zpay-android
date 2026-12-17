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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.zpay.wallet.ui.components.DemoBadge
import com.zpay.wallet.ui.components.GlassCard
import com.zpay.wallet.ui.components.GradientButton
import com.zpay.wallet.ui.components.TransactionRow
import com.zpay.wallet.ui.components.VirtualCardView
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.LocalZPayColors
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
    val zColors = LocalZPayColors.current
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
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ZPayTopBar(title = "Virtual Debit Cards", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                DemoBadge("FICTIONAL DEMO CARDS • NOT FOR REAL PAYMENTS")
            }

            // Card design switcher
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
                        OutlinedButton(
                            onClick = { revealDetails = !revealDetails },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(if (revealDetails) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (revealDetails) "Hide" else "Show Details")
                        }
                        OutlinedButton(
                            onClick = { onToggleFreeze(card.id, !card.isFrozen) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.AcUnit, null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (card.isFrozen) "Unfreeze" else "Freeze")
                        }
                    }
                }

                item {
                    GradientButton(
                        text = if (card.isSelected) "Active Card for zPay Tap" else "Set as Active Tap Card",
                        icon = if (card.isSelected) Icons.Rounded.CheckCircle else null,
                        enabled = !card.isSelected,
                        onClick = { onSelectCard(card.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Card Information", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Design: ${card.cardDesign.title}", style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                            Text(
                                "Monthly Demo Limit: ${CurrencyConverter.format(card.monthlyLimitEgp, prefs.selectedCurrency)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyanAccent
                            )
                            Text(
                                "Status: ${if (card.isFrozen) "Frozen (blocked from zPay Tap)" else "Active"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = zColors.mutedText
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Card Transactions (${cardTransactions.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                item {
                    GlassCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                        if (cardTransactions.isEmpty()) {
                            Text(
                                text = "No transactions on this virtual card yet. Try paying with zPay Tap!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = zColors.mutedText
                            )
                        } else {
                            Column {
                                cardTransactions.forEach { tx ->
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
    }
}
