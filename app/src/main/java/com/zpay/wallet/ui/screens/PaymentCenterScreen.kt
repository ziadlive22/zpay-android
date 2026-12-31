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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.DemoCatalog
import com.zpay.wallet.data.model.TransactionCategory
import com.zpay.wallet.data.model.TransactionType
import com.zpay.wallet.data.repository.TransactionResult
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState
import kotlinx.coroutines.launch
import java.util.UUID

private data class PayPrompt(
    val title: String,
    val provider: String,
    val defaultAmountEgp: Double,
    val type: TransactionType,
    val category: TransactionCategory,
    val referenceHint: String
)

@Composable
fun PaymentCenterScreen(
    uiState: ZPayUiState,
    onBack: () -> Unit,
    onPayService: suspend (
        title: String,
        provider: String,
        amountEgp: Double,
        type: TransactionType,
        category: TransactionCategory,
        note: String,
        idempotencyKey: String
    ) -> TransactionResult,
    onOpenReceipt: (TransactionEntity) -> Unit
) {
    val prefs = uiState.preferences
    val tokens = LocalZPayTokens.current
    val scope = rememberCoroutineScope()

    var activePrompt by remember { mutableStateOf<PayPrompt?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.bgPrimary)
            .statusBarsPadding()
    ) {
        ZPayTopBar(title = "Payment Center", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.xs, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(ZPaySpacing.md)
        ) {
            item {
                ZPaySurfaceCard(
                    onClick = {
                        activePrompt = PayPrompt(
                            title = "QR Merchant Payment",
                            provider = "zPay QR Terminal (Demo)",
                            defaultAmountEgp = 225.0,
                            type = TransactionType.OUTGOING,
                            category = TransactionCategory.SHOPPING,
                            referenceHint = "zpay://qr/merchant_demo_42"
                        )
                    }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tokens.accentInteractive.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, null, tint = tokens.accentInteractive, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("QR Payment Simulation", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                            Text("Simulate scanning a merchant QR code", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        }
                    }
                }
            }

            item {
                Text("Utility Bills", style = MaterialTheme.typography.titleSmall, color = tokens.textSecondary)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ServiceTile("Electricity", Icons.Rounded.Bolt, Modifier.weight(1f)) {
                        activePrompt = PayPrompt("Electricity Bill", "Cairo Grid Demo", 780.0, TransactionType.BILL_PAYMENT, TransactionCategory.BILLS, "Meter #449102")
                    }
                    ServiceTile("Internet", Icons.Rounded.Wifi, Modifier.weight(1f)) {
                        activePrompt = PayPrompt("Home Fiber Internet", "NileNet Fiber", 540.0, TransactionType.BILL_PAYMENT, TransactionCategory.BILLS, "Account #88320")
                    }
                    ServiceTile("Water", Icons.Rounded.WaterDrop, Modifier.weight(1f)) {
                        activePrompt = PayPrompt("Water Utility", "Delta Water Demo", 195.0, TransactionType.BILL_PAYMENT, TransactionCategory.BILLS, "Bill #10294")
                    }
                }
            }

            item {
                Text("Mobile Recharge", style = MaterialTheme.typography.titleSmall, color = tokens.textSecondary)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("NovaTel", "OrbitMobile", "Pulse5G").forEach { carrier ->
                        ServiceTile(carrier, Icons.Rounded.PhoneAndroid, Modifier.weight(1f)) {
                            activePrompt = PayPrompt(
                                title = "$carrier Top-Up",
                                provider = "$carrier Demo Carrier",
                                defaultAmountEgp = 100.0,
                                type = TransactionType.RECHARGE,
                                category = TransactionCategory.RECHARGE,
                                referenceHint = prefs.profile.phone
                            )
                        }
                    }
                }
            }

            item {
                Text("Demo Merchants", style = MaterialTheme.typography.titleSmall, color = tokens.textSecondary)
            }
            items(DemoCatalog.merchants) { merchant ->
                ZPaySurfaceCard(
                    onClick = {
                        activePrompt = PayPrompt(
                            title = merchant.name,
                            provider = "${merchant.name} • ${merchant.location}",
                            defaultAmountEgp = merchant.suggestedAmountEgp,
                            type = TransactionType.OUTGOING,
                            category = merchant.category,
                            referenceHint = merchant.tagline
                        )
                    },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tokens.surfaceSubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Storefront, null, tint = tokens.textPrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(merchant.name, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                            Text("${merchant.tagline} • ${merchant.location}", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        }
                        Text(
                            CurrencyConverter.format(merchant.suggestedAmountEgp, prefs.selectedCurrency),
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = tokens.textPrimary
                        )
                    }
                }
            }
        }
    }

    activePrompt?.let { prompt ->
        var amountInput by remember(prompt) { mutableStateOf(prompt.defaultAmountEgp.toString()) }
        var refInput by remember(prompt) { mutableStateOf(prompt.referenceHint) }
        var error by remember(prompt) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { activePrompt = null },
            title = { Text(prompt.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(prompt.provider, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                    OutlinedTextField(value = refInput, onValueChange = { refInput = it }, label = { Text("Reference / Number") }, singleLine = true)
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it; error = null },
                        label = { Text("Amount (EGP)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("100", "250", "500").forEach { quick ->
                            FilterChip(selected = amountInput == quick, onClick = { amountInput = quick }, label = { Text("E£$quick") })
                        }
                    }
                    if (error != null) {
                        Text(error!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amt = amountInput.toDoubleOrNull() ?: 0.0
                    scope.launch {
                        when (val res = onPayService(
                            prompt.title,
                            prompt.provider,
                            amt,
                            prompt.type,
                            prompt.category,
                            "Simulated payment ($refInput)",
                            UUID.randomUUID().toString()
                        )) {
                            is TransactionResult.Success -> {
                                activePrompt = null
                                onOpenReceipt(res.transaction)
                            }
                            is TransactionResult.Failure -> error = res.reason
                        }
                    }
                }) {
                    Text("Pay (Simulated)", color = tokens.accentInteractive)
                }
            },
            dismissButton = {
                TextButton(onClick = { activePrompt = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ServiceTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tokens = LocalZPayTokens.current
    ZPaySurfaceCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(14.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tokens.surfaceSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tokens.textPrimary, modifier = Modifier.size(20.dp))
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = tokens.textPrimary)
        }
    }
}
