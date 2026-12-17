package com.zpay.wallet.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.zpay.wallet.ui.components.DemoBadge
import com.zpay.wallet.ui.components.GlassCard
import com.zpay.wallet.ui.components.GradientButton
import com.zpay.wallet.ui.components.QrCodeImage
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.components.formatRelativeTimestamp
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.LocalZPayColors
import com.zpay.wallet.ui.theme.SuccessGreen
import com.zpay.wallet.ui.theme.WarningAmber
import com.zpay.wallet.ui.viewmodel.ZPayUiState

@Composable
fun ReceiveMoneyScreen(
    uiState: ZPayUiState,
    onBack: () -> Unit,
    onCreateRequest: (payer: String, amountEgp: Double, note: String) -> Unit,
    onSimulateFulfill: (PaymentRequestEntity) -> Unit
) {
    val prefs = uiState.preferences
    val zColors = LocalZPayColors.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var requestedAmount by remember { mutableStateOf("") }
    var payerLabel by remember { mutableStateOf("") }
    var requestNote by remember { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf(false) }

    val qrPayload = remember(prefs.profile.username, requestedAmount) {
        val amt = requestedAmount.toDoubleOrNull()?.takeIf { it > 0 }
        if (amt != null) {
            "zpay://demo-pay?user=${prefs.profile.username}&amount_egp=$amt"
        } else {
            "zpay://demo-pay?user=${prefs.profile.username}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ZPayTopBar(title = "Receive Money", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                GlassCard(contentPadding = PaddingValues(20.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DemoBadge("FICTIONAL zPay QR ID")
                        QrCodeImage(payload = qrPayload, size = 210.dp)
                        Text(
                            text = prefs.profile.fullName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = prefs.profile.username,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyanAccent
                        )
                        if (copiedNotice) {
                            Text("Copied zPay handle to clipboard!", color = SuccessGreen, style = MaterialTheme.typography.labelMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(prefs.profile.username))
                                    copiedNotice = true
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Copy ID")
                            }
                            OutlinedButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Pay me on zPay Demo (${prefs.profile.username}): $qrPayload"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share zPay Request"))
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Share, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }

            // Payment Request Generator
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Create Payment Request", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = requestedAmount,
                            onValueChange = { requestedAmount = it },
                            label = { Text("Requested Amount (EGP)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = payerLabel,
                            onValueChange = { payerLabel = it },
                            label = { Text("From (Optional Name / @handle)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = requestNote,
                            onValueChange = { requestNote = it },
                            label = { Text("Note") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        GradientButton(
                            text = "Generate Payment Request",
                            enabled = (requestedAmount.toDoubleOrNull() ?: 0.0) > 0.0,
                            onClick = {
                                val amt = requestedAmount.toDoubleOrNull() ?: return@GradientButton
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
                Text("Payment Request History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            items(uiState.paymentRequests) { req ->
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(req.payerLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(req.note, style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                            Text(
                                "${CurrencyConverter.format(req.amountEgp, prefs.selectedCurrency)} • ${formatRelativeTimestamp(req.createdAtMillis)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanAccent
                            )
                        }
                        if (req.isPaid) {
                            DemoBadge("PAID", SuccessGreen)
                        } else {
                            TextButton(onClick = { onSimulateFulfill(req) }) {
                                Text("Simulate Paid", color = WarningAmber)
                            }
                        }
                    }
                }
            }
        }
    }
}
