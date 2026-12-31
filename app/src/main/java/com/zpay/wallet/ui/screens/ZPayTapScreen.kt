package com.zpay.wallet.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.zpay.wallet.sensor.CalibrationState
import com.zpay.wallet.sensor.TapSensorController
import com.zpay.wallet.ui.components.StatusPill
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState
import kotlinx.coroutines.delay
import java.util.UUID

private enum class TapStage {
    CONFIGURE, CONFIRM_SUMMARY, ARMED_LISTENING, PROCESSING, RESULT
}

@Composable
fun ZPayTapScreen(
    uiState: ZPayUiState,
    onSelectSensitivity: (TapSensitivity) -> Unit,
    onOpenDiagnostics: () -> Unit,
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
    val tokens = LocalZPayTokens.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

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
    val diag by sensorController.diagnostics.collectAsState()

    LaunchedEffect(prefs.tapSensitivity, prefs.tapSmoothing, prefs.invertTapAxis, prefs.hapticFeedbackEnabled) {
        sensorController.updateSettings(
            sensitivity = prefs.tapSensitivity,
            smoothing = prefs.tapSmoothing,
            invertAxis = prefs.invertTapAxis,
            haptics = prefs.hapticFeedbackEnabled
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                sensorController.stopStreaming()
                if (stage == TapStage.ARMED_LISTENING) {
                    stage = TapStage.CONFIRM_SUMMARY
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorController.stopStreaming()
        }
    }

    LaunchedEffect(stage) {
        if (stage == TapStage.ARMED_LISTENING) {
            sensorController.startStreaming(armForPayment = true)
        } else {
            sensorController.stopStreaming()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.bgPrimary)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.md, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(ZPaySpacing.md)
    ) {
        // Header with unobtrusive Diagnostics button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("zPay Tap", style = MaterialTheme.typography.headlineLarge, color = tokens.textPrimary)
                    Text("Simulated contactless motion payment • Not NFC", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                }
                LiquidGlassSurface(
                    modifier = Modifier.size(44.dp),
                    variant = LiquidGlassVariant.REGULAR,
                    cornerRadius = ZPayRadius.pill,
                    onClick = onOpenDiagnostics
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Sensor Diagnostics",
                        tint = tokens.textPrimary,
                        modifier = Modifier.align(Alignment.Center).size(20.dp)
                    )
                }
            }
        }

        // Floating Liquid Glass Sensor Readiness Pill
        item {
            val caps = sensorController.capabilities
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                variant = LiquidGlassVariant.REGULAR,
                cornerRadius = ZPayRadius.lg,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Sensors, null, tint = tokens.accentInteractive, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(caps.fusionModeLabel, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                            Text(
                                "Sensitivity: ${prefs.tapSensitivity.shortLabel} • Smoothing: ${prefs.tapSmoothing.shortLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary
                            )
                        }
                    }
                    StatusPill(
                        label = if (caps.hasAnyMotionSensor) "Simulated Tap" else "Manual Mode",
                        color = if (caps.hasAnyMotionSensor) tokens.accentInteractive else tokens.warning
                    )
                }
            }
        }

        when (stage) {
            TapStage.CONFIGURE -> {
                item {
                    ZPaySurfaceCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("1. Merchant", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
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
                            Text(
                                "${selectedMerchant.tagline} • ${selectedMerchant.location}",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary
                            )
                        }
                    }
                }

                item {
                    ZPaySurfaceCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("2. Amount", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { amountInput = it; validationError = null },
                                label = { Text("Amount (EGP)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(ZPayRadius.md)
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
                                "Available: ${CurrencyConverter.format(prefs.balanceEgp, prefs.selectedCurrency)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textSecondary
                            )
                        }
                    }
                }

                item {
                    ZPaySurfaceCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("3. Virtual Card & Sensitivity", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TapSensitivity.entries.forEach { sens ->
                                    FilterChip(
                                        selected = prefs.tapSensitivity == sens,
                                        onClick = { onSelectSensitivity(sens) },
                                        label = { Text(sens.shortLabel) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (validationError != null) {
                    item {
                        Text(validationError!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                item {
                    ZPayPrimaryButton(
                        text = "Review Payment",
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
                    ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatusPill("Explicit Confirmation Required", tokens.warning)
                            Text(
                                text = CurrencyConverter.format(amt, prefs.selectedCurrency),
                                style = MaterialTheme.typography.displayMedium,
                                color = tokens.textPrimary
                            )
                            HorizontalDivider(color = tokens.separator)
                            TapSummaryLine("Merchant", selectedMerchant.name)
                            TapSummaryLine("Location", selectedMerchant.location)
                            TapSummaryLine("Card", "${selectedCard?.label ?: "Demo"} (•••• ${selectedCard?.lastFour ?: "0000"})")
                            TapSummaryLine("Mode", "SIMULATED TAP (Gyro + Accel)")
                            Text(
                                text = "One confirmed gesture executes one local simulated payment. No real NFC or banking network is contacted.",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textTertiary
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ZPayPrimaryButton(
                            text = "Arm zPay Tap",
                            icon = Icons.Rounded.Contactless,
                            useAccentTint = true,
                            onClick = { stage = TapStage.ARMED_LISTENING },
                            modifier = Modifier.fillMaxWidth()
                        )
                        ZPaySecondaryButton(
                            text = "Edit Details",
                            onClick = { stage = TapStage.CONFIGURE },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            TapStage.ARMED_LISTENING -> {
                val amt = amountInput.toDoubleOrNull() ?: 0.0
                item {
                    ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            StatusPill(
                                label = diag.statusLabel,
                                color = when (diag.calibrationState) {
                                    CalibrationState.UNSTABLE_RETRY -> tokens.error
                                    CalibrationState.CALIBRATING -> tokens.warning
                                    else -> tokens.accentInteractive
                                }
                            )
                            Text(
                                text = "${selectedMerchant.name} • ${CurrencyConverter.format(amt, prefs.selectedCurrency)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = tokens.textPrimary,
                                textAlign = TextAlign.Center
                            )

                            // Liquid Glass Motion-Coupled Tap Lens
                            LiquidGlassTapLens(
                                progress = diag.normalizedTapProgress,
                                pitchDeg = diag.relativePitchDeg,
                                rollDeg = diag.relativeRollDeg,
                                isCalibrating = diag.calibrationState == CalibrationState.CALIBRATING,
                                reducedMotion = tokens.reducedMotion
                            )

                            Text(
                                text = when (diag.calibrationState) {
                                    CalibrationState.CALIBRATING ->
                                        "Hold your phone steady for a moment to establish a zero-drift baseline."
                                    CalibrationState.UNSTABLE_RETRY ->
                                        "Too much movement during calibration. Hold still and tap Recalibrate."
                                    else ->
                                        "Tilt and tap your phone forward smoothly toward an imaginary terminal."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary,
                                textAlign = TextAlign.Center
                            )

                            LinearProgressIndicator(
                                progress = {
                                    if (diag.calibrationState == CalibrationState.CALIBRATING) diag.calibrationProgress
                                    else diag.normalizedTapProgress
                                },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                                color = tokens.accentInteractive,
                                trackColor = tokens.surfaceSubtle
                            )

                            if (diag.calibrationState == CalibrationState.UNSTABLE_RETRY) {
                                ZPaySecondaryButton(
                                    text = "Recalibrate Sensors",
                                    icon = Icons.Rounded.Refresh,
                                    onClick = { sensorController.recalibrate() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                TextButton(onClick = { sensorController.recalibrate() }) {
                                    Text("Recalibrate Neutral Position", color = tokens.textSecondary)
                                }
                            }

                            ZPayPrimaryButton(
                                text = "Simulate Tap Manually (Fallback)",
                                icon = Icons.Rounded.TouchApp,
                                onClick = {
                                    sensorController.triggerHapticPulse()
                                    stage = TapStage.PROCESSING
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            ZPaySecondaryButton(
                                text = "Cancel & Disarm",
                                onClick = { stage = TapStage.CONFIRM_SUMMARY },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            TapStage.PROCESSING -> {
                item {
                    LaunchedEffect(Unit) {
                        delay(if (tokens.reducedMotion) 450 else 950)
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
                    ZPaySurfaceCard(contentPadding = PaddingValues(36.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(color = tokens.accentInteractive, strokeWidth = 3.dp, modifier = Modifier.size(52.dp))
                            Text("Completing Simulated Tap...", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                            Text("Updating local wallet balance and receipt", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        }
                    }
                }
            }

            TapStage.RESULT -> {
                item {
                    val res = tapResult
                    ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.xl)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            when (res) {
                                is TransactionResult.Success -> {
                                    Box(
                                        modifier = Modifier
                                            .size(78.dp)
                                            .clip(CircleShape)
                                            .background(tokens.success.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, null, tint = tokens.success, modifier = Modifier.size(42.dp))
                                    }
                                    StatusPill("Simulated Tap Approved", tokens.success)
                                    Text(
                                        CurrencyConverter.format(res.transaction.amountEgp, prefs.selectedCurrency),
                                        style = MaterialTheme.typography.displayMedium,
                                        color = tokens.textPrimary
                                    )
                                    Text("Paid to ${selectedMerchant.name}", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                                    ZPayPrimaryButton(
                                        text = "View Receipt",
                                        onClick = { onOpenReceipt(res.transaction) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                is TransactionResult.Failure -> {
                                    Box(
                                        modifier = Modifier
                                            .size(78.dp)
                                            .clip(CircleShape)
                                            .background(tokens.error.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.ErrorOutline, null, tint = tokens.error, modifier = Modifier.size(42.dp))
                                    }
                                    Text("Payment Declined", style = MaterialTheme.typography.headlineMedium, color = tokens.textPrimary)
                                    Text(res.reason, color = tokens.error, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                                }

                                null -> Unit
                            }

                            ZPaySecondaryButton(
                                text = "New Simulated Tap Payment",
                                onClick = {
                                    tapResult = null
                                    idempotencyKey = UUID.randomUUID().toString()
                                    stage = TapStage.CONFIGURE
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassTapLens(
    progress: Float,
    pitchDeg: Float,
    rollDeg: Float,
    isCalibrating: Boolean,
    reducedMotion: Boolean
) {
    val tokens = LocalZPayTokens.current
    val infinite = rememberInfiniteTransition(label = "tapLens")
    val wave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
        label = "wave"
    )

    val ringColor = if (isCalibrating) tokens.warning else tokens.accentInteractive
    val shiftX = (rollDeg / 35f).coerceIn(-1f, 1f)
    val shiftY = (pitchDeg / 35f).coerceIn(-1f, 1f)

    Box(modifier = Modifier.size(196.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxR = size.minDimension / 2f
            val baseR = maxR * 0.46f

            if (!reducedMotion) {
                drawCircle(
                    color = ringColor.copy(alpha = (1f - wave) * 0.35f),
                    radius = baseR + (maxR - baseR) * wave,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            if (progress > 0.06f) {
                drawCircle(
                    color = ringColor.copy(alpha = (progress * 0.55f).coerceAtMost(0.6f)),
                    radius = baseR + (maxR - baseR) * progress,
                    style = Stroke(width = 3.5.dp.toPx())
                )
            }
        }

        LiquidGlassSurface(
            modifier = Modifier.size(104.dp),
            variant = LiquidGlassVariant.TINTED,
            cornerRadius = ZPayRadius.pill,
            tintColor = ringColor,
            specularShiftX = shiftX,
            specularShiftY = shiftY
        ) {
            Icon(
                imageVector = Icons.Rounded.Contactless,
                contentDescription = "Armed Simulated Tap Lens",
                tint = ringColor,
                modifier = Modifier.align(Alignment.Center).size(46.dp)
            )
        }
    }
}

@Composable
private fun TapSummaryLine(label: String, value: String) {
    val tokens = LocalZPayTokens.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
    }
}
