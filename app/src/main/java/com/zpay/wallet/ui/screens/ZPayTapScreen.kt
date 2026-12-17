package com.zpay.wallet.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.model.DemoCatalog
import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.TransactionCategory
import com.zpay.wallet.data.repository.TransactionResult
import com.zpay.wallet.data.repository.TransactionValidator
import com.zpay.wallet.sensor.TapSensorController
import com.zpay.wallet.ui.components.DemoBadge
import com.zpay.wallet.ui.components.GlassCard
import com.zpay.wallet.ui.components.GradientButton
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.ElectricViolet
import com.zpay.wallet.ui.theme.ErrorRed
import com.zpay.wallet.ui.theme.LocalZPayColors
import com.zpay.wallet.ui.theme.PureWhite
import com.zpay.wallet.ui.theme.SuccessGreen
import com.zpay.wallet.ui.theme.WarningAmber
import com.zpay.wallet.ui.viewmodel.ZPayUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

private enum class TapStage {
    CONFIGURE, CONFIRM_SUMMARY, ARMED_LISTENING, PROCESSING, RESULT
}

@Composable
fun ZPayTapScreen(
    uiState: ZPayUiState,
    onSelectSensitivity: (TapSensitivity) -> Unit,
    onExecuteTapPayment: suspend (
        merchantName: String,
        category: TransactionCategory,
        amountEgp: Double,
        cardId: String,
        idempotencyKey: String
    ) -> TransactionResult,
    onOpenReceipt: (TransactionEntity) -> Unit
) {
    val prefs = uiState.preferences
    val zColors = LocalZPayColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var stage by remember { mutableStateOf(TapStage.CONFIGURE) }
    var selectedMerchant by remember { mutableStateOf(DemoCatalog.merchants.first()) }
    var amountInput by remember { mutableStateOf(DemoCatalog.merchants.first().suggestedAmountEgp.toString()) }
    var selectedCardId by remember(uiState.cards) {
        mutableStateOf(uiState.activeCard?.id ?: uiState.cards.firstOrNull()?.id ?: "")
    }
    var validationError by remember { mutableStateOf<String?>(null) }
    var idempotencyKey by remember { mutableStateOf(UUID.randomUUID().toString()) }
    var tapResult by remember { mutableStateOf<TransactionResult?>(null) }

    val selectedCard = uiState.cards.firstOrNull { it.id == selectedCardId } ?: uiState.activeCard

    val sensorController = remember {
        TapSensorController(context) {
            if (stage == TapStage.ARMED_LISTENING) {
                stage = TapStage.PROCESSING
            }
        }
    }
    val telemetry by sensorController.telemetry.collectAsState()

    LaunchedEffect(prefs.tapSensitivity, prefs.hapticFeedbackEnabled) {
        sensorController.updateSettings(prefs.tapSensitivity, prefs.hapticFeedbackEnabled)
    }

    // Lifecycle-aware sensor cleanup so sensors never leak when leaving screen or backgrounding
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                sensorController.stopListening()
                if (stage == TapStage.ARMED_LISTENING) {
                    stage = TapStage.CONFIRM_SUMMARY
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorController.stopListening()
        }
    }

    LaunchedEffect(stage) {
        if (stage == TapStage.ARMED_LISTENING) {
            sensorController.startListeningAndArm()
        } else {
            sensorController.stopListening()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Safety Banner
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("zPay Tap", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text("Motion-Based Contactless Simulator", style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                }
                DemoBadge("SIMULATED TAP", CyanAccent)
            }
        }

        // Sensor Capabilities Status Card
        item {
            val caps = sensorController.capabilities
            GlassCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Sensors, null, tint = CyanAccent, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = when {
                                    caps.hasGyroscope && caps.hasLinearAcceleration -> "Gyroscope + Linear Accel Active"
                                    caps.hasGyroscope && caps.hasAccelerometer -> "Gyroscope + Accel Fallback"
                                    caps.hasAnyMotionSensor -> "Accelerometer Motion Mode"
                                    else -> "No Motion Sensors (Manual Fallback)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Sensitivity: ${prefs.tapSensitivity.label} • Not actual NFC",
                                style = MaterialTheme.typography.labelSmall,
                                color = zColors.mutedText
                            )
                        }
                    }
                    DemoBadge(
                        label = if (caps.hasAnyMotionSensor) "READY" else "FALLBACK",
                        color = if (caps.hasAnyMotionSensor) SuccessGreen else WarningAmber
                    )
                }
            }
        }

        when (stage) {
            TapStage.CONFIGURE -> {
                item {
                    Text("1. Select Fictional Merchant", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DemoCatalog.merchants) { merchant ->
                            FilterChip(
                                selected = selectedMerchant.id == merchant.id,
                                onClick = {
                                    selectedMerchant = merchant
                                    amountInput = merchant.suggestedAmountEgp.toString()
                                    validationError = null
                                },
                                label = { Text(merchant.name) }
                            )
                        }
                    }
                }

                item {
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("2. Enter Payment Amount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { amountInput = it; validationError = null },
                                label = { Text("Amount (EGP)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("95", "165", "350", "650").forEach { preset ->
                                    FilterChip(
                                        selected = amountInput == preset,
                                        onClick = { amountInput = preset; validationError = null },
                                        label = { Text("E£$preset") }
                                    )
                                }
                            }
                            Text(
                                "Available Balance: ${CurrencyConverter.format(prefs.balanceEgp, prefs.selectedCurrency)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = zColors.mutedText
                            )
                        }
                    }
                }

                item {
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("3. Select Virtual Card", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(uiState.cards) { card ->
                                    FilterChip(
                                        selected = card.id == selectedCard?.id,
                                        onClick = { selectedCardId = card.id; validationError = null },
                                        label = {
                                            Text("${card.label} ••${card.lastFour}${if (card.isFrozen) " (Frozen)" else ""}")
                                        }
                                    )
                                }
                            }
                            Text("Motion Sensitivity", style = MaterialTheme.typography.labelMedium, color = zColors.mutedText)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TapSensitivity.entries.forEach { sens ->
                                    FilterChip(
                                        selected = prefs.tapSensitivity == sens,
                                        onClick = { onSelectSensitivity(sens) },
                                        label = { Text(sens.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (validationError != null) {
                    item {
                        Text(validationError!!, color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                item {
                    GradientButton(
                        text = "Review & Confirm Payment",
                        icon = Icons.Rounded.Contactless,
                        onClick = {
                            val amt = amountInput.toDoubleOrNull() ?: 0.0
                            val card = selectedCard
                            when {
                                card == null -> validationError = "Select a virtual demo card."
                                card.isFrozen -> validationError = "${card.label} is frozen. Unfreeze it in Cards or select another card."
                                else -> {
                                    val err = TransactionValidator.validateOutgoingAmount(amt, prefs.balanceEgp)
                                    if (err != null) {
                                        validationError = err
                                    } else {
                                        idempotencyKey = UUID.randomUUID().toString()
                                        stage = TapStage.CONFIRM_SUMMARY
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            TapStage.CONFIRM_SUMMARY -> {
                val amt = amountInput.toDoubleOrNull() ?: 0.0
                item {
                    GlassCard(contentPadding = PaddingValues(20.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DemoBadge("EXPLICIT CONFIRMATION REQUIRED", WarningAmber)
                            Text("Confirm Simulated Tap Payment", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                text = CurrencyConverter.format(amt, prefs.selectedCurrency),
                                style = MaterialTheme.typography.displayMedium,
                                color = CyanAccent,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider(color = zColors.glassBorder)
                            TapSummaryRow("Merchant", selectedMerchant.name)
                            TapSummaryRow("Location", selectedMerchant.location)
                            TapSummaryRow("Card", "${selectedCard?.label ?: "Demo"} (•••• ${selectedCard?.lastFour ?: "0000"})")
                            TapSummaryRow("Mode", "SIMULATED TAP (Motion Sensors)")
                            Text(
                                text = "This does not use NFC or charge a real card. One confirmed gesture processes one simulated payment.",
                                style = MaterialTheme.typography.bodySmall,
                                color = zColors.mutedText
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GradientButton(
                            text = "Confirm & Arm zPay Tap",
                            icon = Icons.Rounded.Contactless,
                            onClick = { stage = TapStage.ARMED_LISTENING },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { stage = TapStage.CONFIGURE },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Edit Payment Details")
                        }
                    }
                }
            }

            TapStage.ARMED_LISTENING -> {
                val amt = amountInput.toDoubleOrNull() ?: 0.0
                item {
                    GlassCard(contentPadding = PaddingValues(22.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            DemoBadge("ARMED • SIMULATED TAP", CyanAccent)
                            Text(
                                text = "${selectedMerchant.name} • ${CurrencyConverter.format(amt, prefs.selectedCurrency)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            // Glowing circular radar animation
                            TapRadarAnimation(intensity = telemetry.normalizedProgress)

                            Text(
                                text = telemetry.statusLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = CyanAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Perform a deliberate forward tapping motion with your phone (tilt & tap forward toward an imaginary terminal).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = zColors.mutedText,
                                textAlign = TextAlign.Center
                            )

                            // Live motion energy meter
                            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Motion Signal", style = MaterialTheme.typography.labelSmall, color = zColors.mutedText)
                                    Text(
                                        "Accel ${"%.1f".format(telemetry.linearMagnitude)} | Gyro ${"%.1f".format(telemetry.gyroMagnitude)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanAccent
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { telemetry.normalizedProgress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                                    color = CyanAccent,
                                    trackColor = zColors.glassBorder
                                )
                            }

                            // Manual fallback button
                            GradientButton(
                                text = "Simulate Tap Manually (Fallback)",
                                icon = Icons.Rounded.TouchApp,
                                onClick = {
                                    sensorController.triggerHapticPulse()
                                    stage = TapStage.PROCESSING
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedButton(
                                onClick = { stage = TapStage.CONFIRM_SUMMARY },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Cancel & Disarm")
                            }
                        }
                    }
                }
            }

            TapStage.PROCESSING -> {
                item {
                    LaunchedEffect(Unit) {
                        delay(1100)
                        val amt = amountInput.toDoubleOrNull() ?: 0.0
                        tapResult = onExecuteTapPayment(
                            selectedMerchant.name,
                            selectedMerchant.category,
                            amt,
                            selectedCard?.id ?: "",
                            idempotencyKey
                        )
                        stage = TapStage.RESULT
                    }
                    GlassCard(contentPadding = PaddingValues(36.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            CircularProgressIndicator(color = CyanAccent, strokeWidth = 4.dp, modifier = Modifier.size(64.dp))
                            Text("Authorizing Simulated Tap...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Updating local wallet & generating receipt", style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                        }
                    }
                }
            }

            TapStage.RESULT -> {
                item {
                    val res = tapResult
                    GlassCard(contentPadding = PaddingValues(24.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            when (res) {
                                is TransactionResult.Success -> {
                                    Box(
                                        modifier = Modifier
                                            .size(88.dp)
                                            .clip(CircleShape)
                                            .background(SuccessGreen.copy(alpha = 0.16f))
                                            .border(2.dp, SuccessGreen, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(48.dp))
                                    }
                                    DemoBadge("SIMULATED TAP APPROVED", SuccessGreen)
                                    Text(
                                        CurrencyConverter.format(res.transaction.amountEgp, prefs.selectedCurrency),
                                        style = MaterialTheme.typography.displayMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Paid to ${selectedMerchant.name}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = zColors.mutedText
                                    )
                                    GradientButton(
                                        text = "View Receipt",
                                        onClick = { onOpenReceipt(res.transaction) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                is TransactionResult.Failure -> {
                                    Box(
                                        modifier = Modifier
                                            .size(88.dp)
                                            .clip(CircleShape)
                                            .background(ErrorRed.copy(alpha = 0.16f))
                                            .border(2.dp, ErrorRed, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.ErrorOutline, null, tint = ErrorRed, modifier = Modifier.size(48.dp))
                                    }
                                    Text("Payment Declined", style = MaterialTheme.typography.headlineMedium)
                                    Text(res.reason, color = ErrorRed, textAlign = TextAlign.Center)
                                }

                                null -> Unit
                            }

                            OutlinedButton(
                                onClick = {
                                    tapResult = null
                                    idempotencyKey = UUID.randomUUID().toString()
                                    stage = TapStage.CONFIGURE
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("New Simulated Tap Payment")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TapRadarAnimation(intensity: Float) {
    val infinite = rememberInfiniteTransition(label = "tapRadar")
    val wave1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "wave1"
    )
    val wave2 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, delayMillis = 600, easing = LinearEasing), RepeatMode.Restart),
        label = "wave2"
    )

    Box(
        modifier = Modifier.size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxR = size.minDimension / 2f
            val baseR = maxR * 0.42f

            // Expanding wave 1
            drawCircle(
                color = CyanAccent.copy(alpha = (1f - wave1) * 0.55f),
                radius = baseR + (maxR - baseR) * wave1,
                style = Stroke(width = 3.dp.toPx())
            )
            // Expanding wave 2
            drawCircle(
                color = ElectricViolet.copy(alpha = (1f - wave2) * 0.55f),
                radius = baseR + (maxR - baseR) * wave2,
                style = Stroke(width = 3.dp.toPx())
            )
            // Reactive motion halo
            if (intensity > 0.05f) {
                drawCircle(
                    color = SuccessGreen.copy(alpha = intensity * 0.45f),
                    radius = baseR + (maxR - baseR) * intensity,
                    style = Stroke(width = 5.dp.toPx())
                )
            }
        }

        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(ElectricViolet, CyanAccent)))
                .border(2.dp, PureWhite.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Contactless,
                contentDescription = "Simulated Tap Symbol",
                tint = PureWhite,
                modifier = Modifier.size(54.dp)
            )
        }
    }
}

@Composable
private fun TapSummaryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = LocalZPayColors.current.mutedText)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}
