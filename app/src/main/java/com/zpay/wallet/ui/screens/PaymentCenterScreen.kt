package com.zpay.wallet.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.zpay.wallet.ui.components.ZPayGlassDialog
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

    ZPayAmbientCanvas(glowCenterYFraction = 0.05f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ZPayTopBar(title = "Payment Center", onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.xs, bottom = 56.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Featured Liquid Glass QR Scan Banner
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        variant = LiquidGlassVariant.REGULAR,
                        cornerRadius = ZPayRadius.xl,
                        contentPadding = PaddingValues(18.dp),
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
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(tokens.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.QrCodeScanner, null, tint = tokens.accentInteractive, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text("QR Payment Simulation", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                                Text("Simulate scanning a merchant QR terminal", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Utility bills", style = MaterialTheme.typography.titleSmall, color = tokens.textSecondary, fontWeight = FontWeight.SemiBold)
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
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Mobile recharge", style = MaterialTheme.typography.titleSmall, color = tokens.textSecondary, fontWeight = FontWeight.SemiBold)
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
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Demo merchants", style = MaterialTheme.typography.titleSmall, color = tokens.textSecondary, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        DemoCatalog.merchants.forEachIndexed { idx, merchant ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(ZPayRadius.md))
                                    .clickable {
                                        activePrompt = PayPrompt(
                                            title = merchant.name,
                                            provider = "${merchant.name} • ${merchant.location}",
                                            defaultAmountEgp = merchant.suggestedAmountEgp,
                                            type = TransactionType.OUTGOING,
                                            category = merchant.category,
                                            referenceHint = merchant.tagline
                                        )
                                    }
                                    .padding(vertical = 12.dp, horizontal = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(tokens.surfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Storefront, null, tint = tokens.accentInteractive, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(merchant.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                                    Text("${merchant.tagline} • ${merchant.location}", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                }
                                Text(
                                    CurrencyConverter.format(merchant.suggestedAmountEgp, prefs.selectedCurrency),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    color = tokens.textPrimary
                                )
                            }
                            if (idx < DemoCatalog.merchants.lastIndex) {
                                HorizontalDivider(modifier = Modifier.padding(start = 60.dp), color = tokens.separator)
                            }
                        }
                    }
                }
            }
        }
    }

    activePrompt?.let { prompt ->
        var amountInput by remember(prompt) { mutableStateOf(prompt.defaultAmountEgp.toString()) }
        var refInput by remember(prompt) { mutableStateOf(prompt.referenceHint) }
        var error by remember(prompt) { mutableStateOf<String?>(null) }

        ZPayGlassDialog(
            title = prompt.title,
            subtitle = prompt.provider,
            onDismiss = { activePrompt = null }
        ) {
            ZPayTextField(
                value = refInput,
                onValueChange = { refInput = it },
                label = "Reference / Account"
            )
            ZPayTextField(
                value = amountInput,
                onValueChange = { amountInput = it; error = null },
                label = "Amount (EGP)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = error != null
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("100", "250", "500").forEach { quick ->
                    ZPayPillChip(
                        label = "E£$quick",
                        selected = amountInput == quick,
                        onClick = { amountInput = quick; error = null },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (error != null) {
                Text(error!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ZPaySecondaryButton(text = "Cancel", onClick = { activePrompt = null }, modifier = Modifier.weight(1f))
                ZPayPrimaryButton(
                    text = "Pay (Demo)",
                    useAccentTint = true,
                    onClick = {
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
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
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
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(tokens.surfaceSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tokens.accentInteractive, modifier = Modifier.size(20.dp))
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = tokens.textPrimary, fontWeight = FontWeight.Medium)
        }
    }
}
