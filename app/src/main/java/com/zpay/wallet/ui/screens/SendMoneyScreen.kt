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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.DemoCatalog
import com.zpay.wallet.data.repository.TransactionResult
import com.zpay.wallet.data.repository.TransactionValidator
import com.zpay.wallet.ui.components.PinPad
import com.zpay.wallet.ui.components.SplitAmountText
import com.zpay.wallet.ui.components.StatusPill
import com.zpay.wallet.ui.components.ZPayPillChip
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTextField
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState
import kotlinx.coroutines.delay
import java.util.UUID

private enum class SendStep(val stepIdx: Int) {
    RECIPIENT(0), AMOUNT(1), REVIEW(2), PIN(3), PROCESSING(4), RESULT(4)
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

    ZPayAmbientCanvas(glowCenterYFraction = 0.05f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ZPayTopBar(
                title = when (step) {
                    SendStep.RECIPIENT -> "Send Money"
                    SendStep.AMOUNT -> "Enter Amount"
                    SendStep.REVIEW -> "Review Transfer"
                    SendStep.PIN -> "Authorize Transfer"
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

            // Crisp 4-segment step progress indicator
            if (step != SendStep.RESULT) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ZPaySpacing.lg, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(4) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx <= step.stepIdx) tokens.accentInteractive
                                    else tokens.surfaceSubtle
                                )
                        )
                    }
                }
            }

            when (step) {
                SendStep.RECIPIENT -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(ZPaySpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            ZPayTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = "Search contacts or enter @username / phone",
                                leadingIcon = Icons.Rounded.Search
                            )
                        }

                        // Quick Recent Contacts Avatar Rail
                        if (searchQuery.isBlank()) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Quick send", style = MaterialTheme.typography.labelMedium, color = tokens.textTertiary)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        items(DemoCatalog.contacts) { contact ->
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .width(66.dp)
                                                    .clip(RoundedCornerShape(ZPayRadius.md))
                                                    .clickable {
                                                        recipientName = contact.name
                                                        recipientHandle = contact.username
                                                        errorText = null
                                                        step = SendStep.AMOUNT
                                                    }
                                                    .padding(vertical = 4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(54.dp)
                                                        .clip(CircleShape)
                                                        .background(tokens.accentSoft)
                                                        .border(1.dp, tokens.accentInteractive.copy(alpha = 0.28f), CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(contact.initials, color = tokens.accentInteractive, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                Text(
                                                    contact.name.substringBefore(" "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = tokens.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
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
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(tokens.accentSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("@", color = tokens.accentInteractive, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text("Send to \"${searchQuery.trim()}\"", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                                            Text("Continue with custom recipient", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text("All demo contacts", style = MaterialTheme.typography.labelMedium, color = tokens.textTertiary)
                        }

                        item {
                            Column {
                                filteredContacts.forEachIndexed { idx, contact ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(ZPayRadius.md))
                                            .clickable {
                                                recipientName = contact.name
                                                recipientHandle = contact.username
                                                errorText = null
                                                step = SendStep.AMOUNT
                                            }
                                            .padding(vertical = 12.dp, horizontal = 4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(tokens.surfaceElevated)
                                                .border(1.dp, tokens.borderSubtle, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(contact.initials, color = tokens.textPrimary, style = MaterialTheme.typography.labelLarge)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(contact.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                                            Text("${contact.username}  ${contact.phone}", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                        }
                                    }
                                    if (idx < filteredContacts.lastIndex) {
                                        HorizontalDivider(modifier = Modifier.padding(start = 60.dp), color = tokens.separator)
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
                        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(ZPayRadius.lg))
                                    .background(tokens.surfaceElevated)
                                    .border(1.dp, tokens.borderSubtle, RoundedCornerShape(ZPayRadius.lg))
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(tokens.accentSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        recipientName.take(2).uppercase(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = tokens.accentInteractive
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(recipientName, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                                    Text(recipientHandle, style = MaterialTheme.typography.bodySmall, color = tokens.accentInteractive)
                                }
                            }

                            ZPayTextField(
                                value = amountInput,
                                onValueChange = { amountInput = it; errorText = null },
                                label = "Amount (EGP)",
                                placeholder = "0.00",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = errorText != null
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("150", "350", "750", "1500").forEach { quick ->
                                    ZPayPillChip(
                                        label = "E£$quick",
                                        selected = amountInput == quick,
                                        onClick = { amountInput = quick; errorText = null },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Text(
                                text = "Available: ${CurrencyConverter.format(prefs.balanceEgp, prefs.selectedCurrency)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textSecondary
                            )

                            ZPayTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = "Note (Optional)",
                                placeholder = "Dinner, rent, split..."
                            )

                            if (errorText != null) {
                                Text(errorText!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        ZPayPrimaryButton(
                            text = "Review Transfer",
                            useAccentTint = true,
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
                        LiquidGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            variant = LiquidGlassVariant.REGULAR,
                            cornerRadius = ZPayRadius.xl,
                            contentPadding = PaddingValues(ZPaySpacing.lg)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                StatusPill("Simulated Local Transfer", tokens.accentInteractive)
                                SplitAmountText(
                                    formattedAmount = CurrencyConverter.format(amountEgp, prefs.selectedCurrency),
                                    integerSize = 36.sp,
                                    decimalSize = 22.sp
                                )
                                HorizontalDivider(color = tokens.separator)
                                SendReviewRow("Recipient", recipientName)
                                SendReviewRow("Handle", recipientHandle)
                                SendReviewRow("Transfer fee", "E£0.00 (Demo)")
                                SendReviewRow("Note", note.ifBlank { "—" })
                                SendReviewRow(
                                    "Balance after",
                                    CurrencyConverter.format((prefs.balanceEgp - amountEgp).coerceAtLeast(0.0), prefs.selectedCurrency)
                                )
                            }
                        }

                        ZPayPrimaryButton(
                            text = "Authorize with PIN",
                            useAccentTint = true,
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
                            Text("Configured demo PIN: ${prefs.pinCode}", style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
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
                        delay(if (tokens.reducedMotion) 350 else 800)
                        val amountEgp = amountInput.toDoubleOrNull() ?: 0.0
                        result = onExecuteSend(recipientName, recipientHandle, amountEgp, note, idempotencyKey)
                        step = SendStep.RESULT
                    }
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = tokens.accentInteractive, strokeWidth = 3.dp, modifier = Modifier.size(52.dp))
                            Spacer(Modifier.height(16.dp))
                            Text("Completing simulated transfer...", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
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
                                    LiquidGlassSurface(
                                        modifier = Modifier.size(92.dp),
                                        variant = LiquidGlassVariant.TINTED,
                                        tintColor = tokens.success,
                                        cornerRadius = ZPayRadius.pill
                                    ) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            null,
                                            tint = tokens.success,
                                            modifier = Modifier.align(Alignment.Center).size(44.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(20.dp))
                                    Text("Transfer Sent", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${CurrencyConverter.format(res.transaction.amountEgp, prefs.selectedCurrency)} to $recipientName",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = tokens.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    StatusPill(res.transaction.referenceCode, tokens.success)
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    ZPayPrimaryButton(
                                        text = "View Receipt",
                                        useAccentTint = true,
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
                                    LiquidGlassSurface(
                                        modifier = Modifier.size(92.dp),
                                        variant = LiquidGlassVariant.TINTED,
                                        tintColor = tokens.error,
                                        cornerRadius = ZPayRadius.pill
                                    ) {
                                        Icon(
                                            Icons.Rounded.ErrorOutline,
                                            null,
                                            tint = tokens.error,
                                            modifier = Modifier.align(Alignment.Center).size(44.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(20.dp))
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
}

@Composable
private fun SendReviewRow(label: String, value: String) {
    val tokens = LocalZPayTokens.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"), color = tokens.textPrimary)
    }
}
