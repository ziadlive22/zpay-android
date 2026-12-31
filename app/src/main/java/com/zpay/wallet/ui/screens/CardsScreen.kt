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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.ui.components.StatusPill
import com.zpay.wallet.ui.components.TransactionRow
import com.zpay.wallet.ui.components.VirtualCardView
import com.zpay.wallet.ui.components.ZPayEmptyState
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState
import kotlin.math.absoluteValue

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
    val cards = uiState.cards

    val initialPage = remember(cards) {
        cards.indexOfFirst { it.isSelected }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { cards.size.coerceAtLeast(1) })
    var revealDetails by remember { mutableStateOf(false) }

    val selectedCard = cards.getOrNull(pagerState.currentPage) ?: uiState.activeCard
    val cardTransactions = remember(uiState.transactions, selectedCard?.id) {
        uiState.transactions.filter { it.cardId == selectedCard?.id }
    }
    val cardSpentEgp = remember(cardTransactions) {
        cardTransactions.filter { !it.isIncoming }.sumOf { it.amountEgp }
    }

    ZPayAmbientCanvas(glowCenterYFraction = 0.08f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ZPayTopBar(title = "Virtual Cards", onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = ZPaySpacing.xs, bottom = 56.dp),
                verticalArrangement = Arrangement.spacedBy(ZPaySpacing.lg)
            ) {
                // Parallax HorizontalPager Card Carousel
                if (cards.isNotEmpty()) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                contentPadding = PaddingValues(horizontal = 24.dp),
                                pageSpacing = 14.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) { page ->
                                val card = cards[page]
                                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                                val scale = (1f - pageOffset * 0.06f).coerceIn(0.92f, 1f)
                                val alpha = (1f - pageOffset * 0.25f).coerceIn(0.72f, 1f)

                                VirtualCardView(
                                    card = card,
                                    revealDetails = revealDetails && page == pagerState.currentPage,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        this.alpha = alpha
                                    }
                                )
                            }

                            // Pager Indicators
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                repeat(cards.size) { idx ->
                                    val active = idx == pagerState.currentPage
                                    Box(
                                        modifier = Modifier
                                            .height(6.dp)
                                            .width(if (active) 24.dp else 6.dp)
                                            .clip(CircleShape)
                                            .background(if (active) tokens.accentInteractive else tokens.borderSubtle)
                                    )
                                }
                            }
                        }
                    }
                }

                selectedCard?.let { card ->
                    // Tactile Action Controls
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = ZPaySpacing.lg),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            CardActionPill(
                                label = if (revealDetails) "Hide PAN" else "Show PAN",
                                icon = if (revealDetails) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                active = revealDetails,
                                onClick = { revealDetails = !revealDetails }
                            )
                            CardActionPill(
                                label = if (card.isFrozen) "Unfreeze" else "Freeze",
                                icon = Icons.Rounded.AcUnit,
                                active = card.isFrozen,
                                activeColor = tokens.warning,
                                onClick = { onToggleFreeze(card.id, !card.isFrozen) }
                            )
                            CardActionPill(
                                label = if (card.isSelected) "Tap Active" else "Set Active",
                                icon = if (card.isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.Contactless,
                                active = card.isSelected,
                                activeColor = tokens.success,
                                onClick = { if (!card.isSelected) onSelectCard(card.id) }
                            )
                        }
                    }

                    // Card Specifications & Limit Progress
                    item {
                        val limitRatio = (cardSpentEgp / card.monthlyLimitEgp.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                        ZPaySurfaceCard(
                            modifier = Modifier.padding(horizontal = ZPaySpacing.lg),
                            contentPadding = PaddingValues(ZPaySpacing.lg)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(card.cardDesign.title, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                                        Text(card.cardDesign.subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                    }
                                    StatusPill(
                                        label = if (card.isFrozen) "Frozen" else "Active",
                                        color = if (card.isFrozen) tokens.warning else tokens.success
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Card monthly limit", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                        Text(
                                            "${CurrencyConverter.format(cardSpentEgp, prefs.selectedCurrency)} / ${CurrencyConverter.format(card.monthlyLimitEgp, prefs.selectedCurrency)}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            color = tokens.textPrimary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { limitRatio },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                                        color = if (card.isFrozen) tokens.warning else tokens.accentInteractive,
                                        trackColor = tokens.surfaceSubtle
                                    )
                                }
                            }
                        }
                    }

                    // Card Activity Ledger
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = ZPaySpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Card activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                                Text("${cardTransactions.size} items", style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
                            }
                            if (cardTransactions.isEmpty()) {
                                ZPayEmptyState(
                                    icon = Icons.Rounded.CreditCard,
                                    title = "No card activity yet",
                                    subtitle = "Select this card in zPay Tap to simulate contactless charges."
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
                                            HorizontalDivider(modifier = Modifier.padding(start = 60.dp), color = tokens.separator)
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
}

@Composable
private fun CardActionPill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    activeColor: Color = LocalZPayTokens.current.accentInteractive,
    onClick: () -> Unit
) {
    val tokens = LocalZPayTokens.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(ZPayRadius.md))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(if (active) activeColor.copy(alpha = 0.16f) else tokens.surfaceElevated)
                .border(1.dp, if (active) activeColor else tokens.borderSubtle, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (active) activeColor else tokens.textPrimary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) activeColor else tokens.textSecondary,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}
