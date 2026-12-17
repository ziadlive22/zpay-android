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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.DemoCatalog
import com.zpay.wallet.data.repository.TransactionResult
import com.zpay.wallet.data.repository.TransactionValidator
import com.zpay.wallet.ui.components.DemoBadge
import com.zpay.wallet.ui.components.GlassCard
import com.zpay.wallet.ui.components.GradientButton
import com.zpay.wallet.ui.components.PinPad
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.ElectricViolet
import com.zpay.wallet.ui.theme.ErrorRed
import com.zpay.wallet.ui.theme.LocalZPayColors
import com.zpay.wallet.ui.theme.PureWhite
import com.zpay.wallet.ui.theme.SuccessGreen
import com.zpay.wallet.ui.viewmodel.ZPayUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    val zColors = LocalZPayColors.current
    val scope = rememberCoroutineScope()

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
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ZPayTopBar(
            title = when (step) {
                SendStep.RECIPIENT -> "Send Money"
                SendStep.AMOUNT -> "Enter Amount"
                SendStep.REVIEW -> "Review Transfer"
                SendStep.PIN -> "Confirm with PIN"
                SendStep.PROCESSING -> "Processing..."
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
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item { DemoBadge("SIMULATED LOCAL TRANSFER") }
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search contacts or enter @username / phone") },
                            leadingIcon = { Icon(Icons.Rounded.Search, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                    if (searchQuery.trim().length >= 3) {
                        item {
                            GlassCard(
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
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(ElectricViolet.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("@", color = CyanAccent, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("Send to \"${searchQuery.trim()}\"", style = MaterialTheme.typography.titleSmall)
                                        Text("Tap to continue with manual recipient", style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text("Fictional zPay Contacts", style = MaterialTheme.typography.titleSmall, color = zColors.mutedText)
                    }
                    items(filteredContacts) { contact ->
                        GlassCard(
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
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(contact.accentHex).copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(contact.initials, color = Color(contact.accentHex), fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(contact.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("${contact.username} • ${contact.phone}", style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                                }
                            }
                        }
                    }
                }
            }

            SendStep.AMOUNT -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        GlassCard {
                            Column {
                                Text("Recipient", style = MaterialTheme.typography.labelMedium, color = zColors.mutedText)
                                Text(recipientName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(recipientHandle, style = MaterialTheme.typography.bodyMedium, color = CyanAccent)
                            }
                        }

                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it; errorText = null },
                            label = { Text("Amount (EGP)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )

                        Text(
                            text = "Available: ${CurrencyConverter.format(prefs.balanceEgp, prefs.selectedCurrency)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = zColors.mutedText
                        )

                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("Optional Note") },
                            placeholder = { Text("Dinner, rent, split...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )

                        if (errorText != null) {
                            Text(errorText!!, color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    GradientButton(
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
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    GlassCard(contentPadding = PaddingValues(20.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DemoBadge("CONFIRM BEFORE PROCESSING")
                            Text(
                                text = CurrencyConverter.format(amountEgp, prefs.selectedCurrency),
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider(color = zColors.glassBorder)
                            ReviewLine("To", recipientName)
                            ReviewLine("Handle", recipientHandle)
                            ReviewLine("Fee", "E£0.00 (Demo)")
                            ReviewLine("Note", note.ifBlank { "—" })
                            ReviewLine(
                                "Balance After",
                                CurrencyConverter.format((prefs.balanceEgp - amountEgp).coerceAtLeast(0.0), prefs.selectedCurrency)
                            )
                        }
                    }

                    GradientButton(
                        text = "Confirm with Demo PIN",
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
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Enter your 4-digit demo PIN", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Default demo PIN is ${prefs.pinCode}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = zColors.mutedText
                        )
                        if (errorText != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(errorText!!, color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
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
                    delay(1000)
                    val amountEgp = amountInput.toDoubleOrNull() ?: 0.0
                    result = onExecuteSend(recipientName, recipientHandle, amountEgp, note, idempotencyKey)
                    step = SendStep.RESULT
                }
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = CyanAccent, strokeWidth = 4.dp, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(20.dp))
                        Text("Simulating instant transfer...", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            SendStep.RESULT -> {
                val res = result
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(Modifier.height(12.dp))
                    when (res) {
                        is TransactionResult.Success -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(CircleShape)
                                        .background(SuccessGreen.copy(alpha = 0.16f))
                                        .border(2.dp, SuccessGreen, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(50.dp))
                                }
                                Spacer(Modifier.height(20.dp))
                                Text("Transfer Sent!", style = MaterialTheme.typography.displayMedium)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "${CurrencyConverter.format(res.transaction.amountEgp, prefs.selectedCurrency)} sent to $recipientName",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = zColors.mutedText,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(12.dp))
                                DemoBadge("REF: ${res.transaction.referenceCode}", SuccessGreen)
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                GradientButton(
                                    text = "View Receipt",
                                    onClick = { onOpenReceipt(res.transaction) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedButton(
                                    onClick = onBack,
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text("Back to Home")
                                }
                            }
                        }

                        is TransactionResult.Failure -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(CircleShape)
                                        .background(ErrorRed.copy(alpha = 0.16f))
                                        .border(2.dp, ErrorRed, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, null, tint = ErrorRed, modifier = Modifier.size(50.dp))
                                }
                                Spacer(Modifier.height(20.dp))
                                Text("Transfer Failed", style = MaterialTheme.typography.displayMedium)
                                Spacer(Modifier.height(8.dp))
                                Text(res.reason, color = ErrorRed, textAlign = TextAlign.Center)
                            }
                            GradientButton(text = "Try Again", onClick = { step = SendStep.AMOUNT }, modifier = Modifier.fillMaxWidth())
                        }

                        null -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = LocalZPayColors.current.mutedText)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}
