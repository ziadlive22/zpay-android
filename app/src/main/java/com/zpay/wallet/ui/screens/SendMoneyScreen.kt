package com.zpay.wallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.DemoCatalog
import com.zpay.wallet.data.repository.TransactionResult
import com.zpay.wallet.data.repository.TransactionValidator
import com.zpay.wallet.ui.components.PinPad
import com.zpay.wallet.ui.components.StatusPill
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState
import kotlinx.coroutines.delay
import java.util.UUID

private enum class SendStep {
    RECIPIENT, AMOUNT, REVIEW, PIN, PROCESSING, RESULT
}

@Composable
fun SendMoneyScreen(
    uiState: ZPayUiState,
    onBack: () -> Unit,
    onExecuteSend: suspend (
        recipientName: String,
        recipientHandle: String,
        amountEgp: Double,
        note: String,
        idempotencyKey: String
    ) -> TransactionResult,
    onOpenReceipt: (TransactionEntity) -> Unit
) {
    val prefs = uiState.preferences
    val tokens = LocalZPayTokens.current

    var step by remember { mutableStateOf(SendStep.RECIPIENT) }
    var searchQuery by remember { mutableStateOf("") }
    var recipientName by remember { mutableStateOf("") }
    var recipientHandle by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var enteredPin by remember { mutableStateOf("") }
    var idempotencyKey by remember { mutableStateOf(UUID.randomUUID().toString()) }
    var result by remember { mutableStateOf<TransactionResult?>(null) }

    val filteredContacts = remember(searchQuery) {
        if (searchQuery.isBlank()) DemoCatalog.contacts
        else DemoCatalog.contacts.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.username.contains(searchQuery, ignoreCase = true) ||
                it.phone.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.bgPrimary)
            .statusBarsPadding()
    ) {
        ZPayTopBar(
            title = when (step) {
                SendStep.RECIPIENT -> "Send Money"
                SendStep.AMOUNT -> "Amount"
                SendStep.REVIEW -> "Review Transfer"
                SendStep.PIN -> "Confirm PIN"
                SendStep.PROCESSING -> "Processing"
                SendStep.RESULT -> "Transfer Status"
            },
            onBack = {
                when (step) {
                    SendStep.RECIPIENT, SendStep.RESULT -> onBack()
                    SendStep.AMOUNT -> step = SendStep.RECIPIENT
                    SendStep.REVIEW -> step = SendStep.AMOUNT
                    SendStep.PIN -> { enteredPin = ""; step = SendStep.REVIEW }
                    SendStep.PROCESSING -> Unit
                }
            }
        )

        when (step) {
            SendStep.RECIPIENT -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(ZPaySpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search contacts or enter @username / phone") },
                            leadingIcon = { Icon(Icons.Rounded.Search, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(ZPayRadius.md)
                        )
                    }
                    if (searchQuery.trim().length >= 3) {
                        item {
                            ZPaySurfaceCard(
                                onClick = {
                                    recipientName = searchQuery.trim()
                                    recipientHandle = if (searchQuery.startsWith("@") || searchQuery.startsWith("+")) {
                                        searchQuery.trim()
                                    } else {
                                        "@${searchQuery.trim().lowercase().replace(" ", ".")}"
                                    }
                                    errorText = null
                                    step = SendStep.AMOUNT
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(tokens.accentInteractive.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("@", color = tokens.accentInteractive, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("Send to \"${searchQuery.trim()}\"", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                                        Text("Continue with manual recipient", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text("Demo Contacts", style = MaterialTheme.typography.labelMedium, color = tokens.textTertiary)
                    }
                    items(filteredContacts) { contact ->
                        ZPaySurfaceCard(
                            onClick = {
                                recipientName = contact.name
                                recipientHandle = contact.username
                                errorText = null
                                step = SendStep.AMOUNT
                            },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(tokens.surfaceSubtle),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(contact.initials, color = tokens.textPrimary, style = MaterialTheme.typography.labelLarge)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(contact.name, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                                    Text("${contact.username} • ${contact.phone}", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                }
                            }
                        }
                    }
                }
            }

            SendStep.AMOUNT -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(ZPaySpacing.xl),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        ZPaySurfaceCard {
                            Column {
                                Text("Recipient", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                                Text(recipientName, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                                Text(recipientHandle, style = MaterialTheme.typography.bodySmall, color = tokens.accentInteractive)
                            }
                        }

                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it; errorText = null },
                            label = { Text("Amount (EGP)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(ZPayRadius.md)
                        )

                        Text(
                            text = "Available: ${CurrencyConverter.format(prefs.balanceEgp, prefs.selectedCurrency)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = tokens.textSecondary
                        )

                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("Note (Optional)") },
                            placeholder = { Text("Dinner, rent, split...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(ZPayRadius.md)
                        )

                        if (errorText != null) {
                            Text(errorText!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    ZPayPrimaryButton(
                        text = "Review Transfer",
                        onClick = {
                            val amount = amountInput.toDoubleOrNull() ?: 0.0
                            val validation = TransactionValidator.validateOutgoingAmount(amount, prefs.balanceEgp)
                            if (validation != null) {
                                errorText = validation
                            } else {
                                idempotencyKey = UUID.randomUUID().toString()
                                step = SendStep.REVIEW
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            SendStep.REVIEW -> {
                val amountEgp = amountInput.toDoubleOrNull() ?: 0.0
                Column(
                    modifier = Modifier.fillMaxSize().padding(ZPaySpacing.xl),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatusPill("Simulated Local Transfer", tokens.textSecondary)
                            Text(
                                text = CurrencyConverter.format(amountEgp, prefs.selectedCurrency),
                                style = MaterialTheme.typography.displayMedium,
                                color = tokens.textPrimary
                            )
                            HorizontalDivider(color = tokens.separator)
                            SendReviewRow("To", recipientName)
                            SendReviewRow("Handle", recipientHandle)
                            SendReviewRow("Fee", "E£0.00 (Demo)")
                            SendReviewRow("Note", note.ifBlank { "—" })
                            SendReviewRow(
                                "Balance After",
                                CurrencyConverter.format((prefs.balanceEgp - amountEgp).coerceAtLeast(0.0), prefs.selectedCurrency)
                            )
                        }
                    }

                    ZPayPrimaryButton(
                        text = "Authorize with PIN",
                        onClick = {
                            enteredPin = ""
                            errorText = null
                            step = SendStep.PIN
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            SendStep.PIN -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(ZPaySpacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Enter 4-digit demo PIN", style = MaterialTheme.typography.headlineMedium, color = tokens.textPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text("Configured PIN: ${prefs.pinCode}", style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
                        if (errorText != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(errorText!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    PinPad(
                        pinLength = enteredPin.length,
                        onDigit = { digit ->
                            errorText = null
                            if (enteredPin.length < 4) {
                                enteredPin += digit
                                if (enteredPin.length == 4) {
                                    if (enteredPin == prefs.pinCode) {
                                        step = SendStep.PROCESSING
                                    } else {
                                        errorText = "Incorrect PIN. Expected ${prefs.pinCode}."
                                        enteredPin = ""
                                    }
                                }
                            }
                        },
                        onBackspace = { if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1) }
                    )

                    Spacer(Modifier.height(12.dp))
                }
            }

            SendStep.PROCESSING -> {
                LaunchedEffect(Unit) {
                    delay(if (tokens.reducedMotion) 400 else 850)
                    val amountEgp = amountInput.toDoubleOrNull() ?: 0.0
                    result = onExecuteSend(recipientName, recipientHandle, amountEgp, note, idempotencyKey)
                    step = SendStep.RESULT
                }
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = tokens.accentInteractive, strokeWidth = 3.dp, modifier = Modifier.size(52.dp))
                        Spacer(Modifier.height(16.dp))
                        Text("Processing simulated transfer...", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                    }
                }
            }

            SendStep.RESULT -> {
                val res = result
                Column(
                    modifier = Modifier.fillMaxSize().padding(ZPaySpacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(Modifier.height(12.dp))
                    when (res) {
                        is TransactionResult.Success -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .background(tokens.success.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = tokens.success, modifier = Modifier.size(44.dp))
                                }
                                Spacer(Modifier.height(18.dp))
                                Text("Transfer Sent", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${CurrencyConverter.format(res.transaction.amountEgp, prefs.selectedCurrency)} to $recipientName",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = tokens.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(10.dp))
                                StatusPill(res.transaction.referenceCode, tokens.success)
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                ZPayPrimaryButton(
                                    text = "View Receipt",
                                    onClick = { onOpenReceipt(res.transaction) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                ZPaySecondaryButton(
                                    text = "Back to Home",
                                    onClick = onBack,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        is TransactionResult.Failure -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .background(tokens.error.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, null, tint = tokens.error, modifier = Modifier.size(44.dp))
                                }
                                Spacer(Modifier.height(18.dp))
                                Text("Transfer Failed", style = MaterialTheme.typography.headlineLarge, color = tokens.textPrimary)
                                Spacer(Modifier.height(6.dp))
                                Text(res.reason, color = tokens.error, textAlign = TextAlign.Center)
                            }
                            ZPayPrimaryButton(text = "Try Again", onClick = { step = SendStep.AMOUNT }, modifier = Modifier.fillMaxWidth())
                        }

                        null -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun SendReviewRow(label: String, value: String) {
    val tokens = LocalZPayTokens.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"), color = tokens.textPrimary)
    }
}
