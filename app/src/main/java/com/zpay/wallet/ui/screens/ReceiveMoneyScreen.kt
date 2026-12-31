package com.zpay.wallet.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.local.PaymentRequestEntity
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.ui.components.QrCodeImage
import com.zpay.wallet.ui.components.StatusPill
import com.zpay.wallet.ui.components.ZPayEmptyState
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTextField
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.components.formatRelativeTimestamp
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState

@Composable
fun ReceiveMoneyScreen(
    uiState: ZPayUiState,
    onBack: () -> Unit,
    onCreateRequest: (payer: String, amountEgp: Double, note: String) -> Unit,
    onSimulateFulfill: (PaymentRequestEntity) -> Unit
) {
    val prefs = uiState.preferences
    val tokens = LocalZPayTokens.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var requestedAmount by remember { mutableStateOf("") }
    var payerLabel by remember { mutableStateOf("") }
    var requestNote by remember { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf(false) }

    val qrPayload = remember(prefs.profile.username, requestedAmount) {
        val amt = requestedAmount.toDoubleOrNull()?.takeIf { it > 0 }
        if (amt != null) "zpay://demo-pay?user=${prefs.profile.username}&amount_egp=$amt"
        else "zpay://demo-pay?user=${prefs.profile.username}"
    }

    ZPayAmbientCanvas(glowCenterYFraction = 0.08f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ZPayTopBar(title = "Receive Money", onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.xs, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(ZPaySpacing.lg)
            ) {
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        variant = LiquidGlassVariant.REGULAR,
                        cornerRadius = ZPayRadius.xl,
                        contentPadding = PaddingValues(ZPaySpacing.lg)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatusPill("Simulated zPay QR", tokens.accentInteractive)
                            QrCodeImage(payload = qrPayload, size = 206.dp)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(prefs.profile.fullName, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                                Text(prefs.profile.username, style = MaterialTheme.typography.bodyMedium, color = tokens.accentInteractive)
                            }
                            if (copiedNotice) {
                                Text("Copied handle to clipboard", color = tokens.success, style = MaterialTheme.typography.labelSmall)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                ZPaySecondaryButton(
                                    text = "Copy ID",
                                    icon = Icons.Rounded.ContentCopy,
                                    onClick = {
                                        clipboard.setText(AnnotatedString(prefs.profile.username))
                                        copiedNotice = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                ZPayPrimaryButton(
                                    text = "Share",
                                    icon = Icons.Rounded.Share,
                                    useAccentTint = true,
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "Pay me on zPay Demo (${prefs.profile.username}): $qrPayload")
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share zPay Request"))
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                item {
                    ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Create payment request", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                            ZPayTextField(
                                value = requestedAmount,
                                onValueChange = { requestedAmount = it },
                                label = "Requested Amount (EGP)",
                                placeholder = "0.00",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            ZPayTextField(
                                value = payerLabel,
                                onValueChange = { payerLabel = it },
                                label = "From (Optional)",
                                placeholder = "Name or @handle"
                            )
                            ZPayTextField(
                                value = requestNote,
                                onValueChange = { requestNote = it },
                                label = "Note",
                                placeholder = "Dinner split, tickets..."
                            )
                            ZPayPrimaryButton(
                                text = "Generate Request",
                                useAccentTint = true,
                                enabled = (requestedAmount.toDoubleOrNull() ?: 0.0) > 0.0,
                                onClick = {
                                    val amt = requestedAmount.toDoubleOrNull() ?: return@ZPayPrimaryButton
                                    onCreateRequest(payerLabel, amt, requestNote)
                                    requestedAmount = ""
                                    payerLabel = ""
                                    requestNote = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                item {
                    Text("Request history", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                }

                item {
                    if (uiState.paymentRequests.isEmpty()) {
                        ZPayEmptyState(
                            icon = Icons.Rounded.RequestQuote,
                            title = "No payment requests",
                            subtitle = "Create a simulated request above to test incoming fulfillment."
                        )
                    } else {
                        Column {
                            uiState.paymentRequests.forEachIndexed { idx, req ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(req.payerLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                                        Text(req.note, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                        Text(
                                            "${CurrencyConverter.format(req.amountEgp, prefs.selectedCurrency)} • ${formatRelativeTimestamp(req.createdAtMillis)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            color = tokens.textTertiary
                                        )
                                    }
                                    if (req.isPaid) {
                                        StatusPill("Paid", tokens.success)
                                    } else {
                                        TextButton(onClick = { onSimulateFulfill(req) }) {
                                            Text("Simulate Paid", color = tokens.accentInteractive, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                                if (idx < uiState.paymentRequests.lastIndex) {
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
