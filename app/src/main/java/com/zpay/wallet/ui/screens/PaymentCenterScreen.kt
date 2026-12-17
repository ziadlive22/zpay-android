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
import androidx.compose.ui.graphics.Color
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
import com.zpay.wallet.ui.components.DemoBadge
import com.zpay.wallet.ui.components.GlassCard
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.ElectricViolet
import com.zpay.wallet.ui.theme.ErrorRed
import com.zpay.wallet.ui.theme.LocalZPayColors
import com.zpay.wallet.ui.theme.SuccessGreen
import com.zpay.wallet.ui.theme.WarningAmber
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
    val zColors = LocalZPayColors.current
    val scope = rememberCoroutineScope()

    var activePrompt by remember { mutableStateOf<PayPrompt?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ZPayTopBar(title = "Payment Center", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { DemoBadge("SIMULATED BILLS, QR & MERCHANTS") }

            // QR Payment Simulation
            item {
                GlassCard(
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
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CyanAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, null, tint = CyanAccent, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("QR Payment Simulation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Simulate scanning a merchant QR code", style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                        }
                    }
                }
            }

            // Utility Bills
            item {
                Text("Utility Bills (Mockups)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ServiceTile("Electricity", Icons.Rounded.Bolt, WarningAmber, Modifier.weight(1f)) {
                        activePrompt = PayPrompt("Electricity Bill", "Cairo Grid Demo", 780.0, TransactionType.BILL_PAYMENT, TransactionCategory.BILLS, "Meter #449102")
                    }
                    ServiceTile("Internet", Icons.Rounded.Wifi, ElectricViolet, Modifier.weight(1f)) {
                        activePrompt = PayPrompt("Home Fiber Internet", "NileNet Fiber", 540.0, TransactionType.BILL_PAYMENT, TransactionCategory.BILLS, "Account #88320")
                    }
                    ServiceTile("Water", Icons.Rounded.WaterDrop, CyanAccent, Modifier.weight(1f)) {
                        activePrompt = PayPrompt("Water Utility", "Delta Water Demo", 195.0, TransactionType.BILL_PAYMENT, TransactionCategory.BILLS, "Bill #10294")
                    }
                }
            }

            // Mobile Recharge
            item {
                Text("Mobile Recharge (Fictional Carriers)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("NovaTel", "OrbitMobile", "Pulse5G").forEach { carrier ->
                        ServiceTile(carrier, Icons.Rounded.PhoneAndroid, SuccessGreen, Modifier.weight(1f)) {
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

            // Merchant Directory
            item {
                Text("Fictional Merchant Directory", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            items(DemoCatalog.merchants) { merchant ->
                GlassCard(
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
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(merchant.accentHex).copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Storefront, null, tint = Color(merchant.accentHex))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(merchant.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("${merchant.tagline} • ${merchant.location}", style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                        }
                        Text(
                            CurrencyConverter.format(merchant.suggestedAmountEgp, prefs.selectedCurrency),
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanAccent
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
                    Text(prompt.provider, style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                    OutlinedTextField(
                        value = refInput,
                        onValueChange = { refInput = it },
                        label = { Text("Reference / Number") },
                        singleLine = true
                    )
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
                        Text(error!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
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
                    Text("Pay (Simulated)", color = CyanAccent)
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
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(14.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tint)
            }
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
        }
    }
}
