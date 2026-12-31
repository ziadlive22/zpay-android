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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.zpay.wallet.ui.components.SplitAmountText
import com.zpay.wallet.ui.components.StatusPill
import com.zpay.wallet.ui.components.ZPayPillChip
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySegmentedControl
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTextField
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
import com.zpay.wallet.ui.theme.ZPayMonoStyle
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

    ZPayAmbientCanvas(
        glowCenterYFraction = if (stage == TapStage.ARMED_LISTENING) 0.38f else 0.05f,
        glowIntensity = if (stage == TapStage.ARMED_LISTENING) 1.35f else 1f
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.md, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(ZPaySpacing.md)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("zPay Tap", style = MaterialTheme.typography.headlineLarge, color = tokens.textPrimary)
                        Text("Simulated motion contactless • Not NFC", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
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
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(tokens.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Sensors, null, tint = tokens.accentInteractive, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(caps.fusionModeLabel, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${prefs.tapSensitivity.shortLabel} sensitivity • ${prefs.tapSmoothing.shortLabel} smoothing",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textSecondary
                                )
                            }
                        }
                        StatusPill(
                            label = if (caps.hasAnyMotionSensor) "SIMULATED TAP" else "MANUAL MODE",
                            color = if (caps.hasAnyMotionSensor) tokens.accentInteractive else tokens.warning
                        )
                    }
                }
            }

            when (stage) {
                TapStage.CONFIGURE -> {
                    // Merchant selector rail
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Select demo merchant", style = MaterialTheme.typography.labelMedium, color = tokens.textTertiary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(DemoCatalog.merchants) { merchant ->
                                    val selected = selectedMerchant.id == merchant.id
                                    Box(
                                        modifier = Modifier
                                            .width(168.dp)
                                            .clip(RoundedCornerShape(ZPayRadius.lg))
                                            .background(if (selected) tokens.accentSoft else tokens.surfaceElevated)
                                            .border(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) tokens.accentInteractive else tokens.borderSubtle,
                                                shape = RoundedCornerShape(ZPayRadius.lg)
                                            )
                                            .clickable {
                                                selectedMerchant = merchant
                                                amountInput = merchant.suggestedAmountEgp.toString()
                                                validationError = null
                                            }
                                            .padding(14.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                merchant.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = tokens.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                merchant.location,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = tokens.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                CurrencyConverter.format(merchant.suggestedAmountEgp, prefs.selectedCurrency),
                                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                                color = if (selected) tokens.accentInteractive else tokens.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Amount composer
                    item {
                        ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                ZPayTextField(
                                    value = amountInput,
                                    onValueChange = { amountInput = it; validationError = null },
                                    label = "Payment amount (EGP)",
                                    placeholder = "0.00",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    isError = validationError != null
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("95", "165", "350", "650").forEach { preset ->
                                        ZPayPillChip(
                                            label = "E£$preset",
                                            selected = amountInput == preset,
                                            onClick = { amountInput = preset; validationError = null },
                                            modifier = Modifier.weight(1f)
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

                    // Card & Sensitivity
                    item {
                        ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Virtual card", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(uiState.cards) { card ->
                                            ZPayPillChip(
                                                label = "${card.label.removePrefix("zPay ")} ••${card.lastFour}${if (card.isFrozen) " (Frozen)" else ""}",
                                                selected = card.id == selectedCard?.id,
                                                onClick = { selectedCardId = card.id; validationError = null }
                                            )
                                        }
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Motion sensitivity", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                                    ZPaySegmentedControl(
                                        options = TapSensitivity.entries,
                                        selectedOption = prefs.tapSensitivity,
                                        labelFor = { it.shortLabel },
                                        onSelect = onSelectSensitivity
                                    )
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
                            useAccentTint = true,
                            onClick = {
                                val amt = amountInput.toDoubleOrNull() ?: 0.0
                                val card = selectedCard
                                when {
                                    card == null -> validationError = "Select a virtual demo card."
                                    card.isFrozen -> validationError = "${card.label} is frozen. Unfreeze it in Cards or choose another card."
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
                        LiquidGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            variant = LiquidGlassVariant.REGULAR,
                            cornerRadius = ZPayRadius.xl,
                            contentPadding = PaddingValues(ZPaySpacing.lg)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                StatusPill("Explicit Confirmation Required", tokens.warning)
                                SplitAmountText(
                                    formattedAmount = CurrencyConverter.format(amt, prefs.selectedCurrency),
                                    integerSize = 36.sp,
                                    decimalSize = 22.sp
                                )
                                HorizontalDivider(color = tokens.separator)
                                TapSummaryLine("Merchant", selectedMerchant.name)
                                TapSummaryLine("Location", selectedMerchant.location)
                                TapSummaryLine("Card", "${selectedCard?.label ?: "Demo"} (•••• ${selectedCard?.lastFour ?: "0000"})")
                                TapSummaryLine("Mode", "SIMULATED TAP (Gyro + Accel)")
                                Text(
                                    text = "One confirmed gesture processes one local simulated payment. No real NFC hardware or banking network is contacted.",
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
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            StatusPill(
                                label = diag.statusLabel,
                                color = when (diag.calibrationState) {
                                    CalibrationState.UNSTABLE_RETRY -> tokens.error
                                    CalibrationState.CALIBRATING -> tokens.warning
                                    else -> tokens.accentInteractive
                                }
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                SplitAmountText(
                                    formattedAmount = CurrencyConverter.format(amt, prefs.selectedCurrency),
                                    integerSize = 34.sp,
                                    decimalSize = 20.sp
                                )
                                Text(
                                    text = "${selectedMerchant.name} • ${selectedCard?.label?.removePrefix("zPay ") ?: "Demo"} ••${selectedCard?.lastFour ?: "0000"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Signature Optical Liquid Glass Tap Lens with Live Attitude Horizon
                            OpticalAttitudeTapLens(
                                progress = if (diag.calibrationState == CalibrationState.CALIBRATING) diag.calibrationProgress else diag.normalizedTapProgress,
                                pitchDeg = diag.relativePitchDeg,
                                rollDeg = diag.relativeRollDeg,
                                isCalibrating = diag.calibrationState == CalibrationState.CALIBRATING,
                                isError = diag.calibrationState == CalibrationState.UNSTABLE_RETRY,
                                reducedMotion = tokens.reducedMotion
                            )

                            // Compact live attitude readout
                            Text(
                                text = "Pitch ${"%+.0f".format(diag.relativePitchDeg)}°   Roll ${"%+.0f".format(diag.relativeRollDeg)}°",
                                style = ZPayMonoStyle,
                                color = tokens.textTertiary
                            )

                            Text(
                                text = when (diag.calibrationState) {
                                    CalibrationState.CALIBRATING ->
                                        "Hold your phone steady briefly to establish a zero-drift baseline."
                                    CalibrationState.UNSTABLE_RETRY ->
                                        "Movement detected during calibration. Hold still and tap Recalibrate."
                                    else ->
                                        "Tilt and tap your phone forward smoothly toward an imaginary terminal."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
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
                                    Text("Recalibrate neutral position", color = tokens.accentInteractive)
                                }
                            }

                            ZPayPrimaryButton(
                                text = "Simulate Tap Manually (Fallback)",
                                icon = Icons.Rounded.TouchApp,
                                useAccentTint = true,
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

                TapStage.PROCESSING -> {
                    item {
                        LaunchedEffect(Unit) {
                            delay(if (tokens.reducedMotion) 400 else 900)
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
                        LiquidGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            variant = LiquidGlassVariant.REGULAR,
                            cornerRadius = ZPayRadius.xl,
                            contentPadding = PaddingValues(36.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CircularProgressIndicator(color = tokens.accentInteractive, strokeWidth = 3.dp, modifier = Modifier.size(54.dp))
                                Text("Completing Simulated Tap...", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                                Text("Updating local wallet balance and generating receipt", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }

                TapStage.RESULT -> {
                    item {
                        val res = tapResult
                        LiquidGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            variant = LiquidGlassVariant.REGULAR,
                            cornerRadius = ZPayRadius.xl,
                            contentPadding = PaddingValues(ZPaySpacing.xl)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                when (res) {
                                    is TransactionResult.Success -> {
                                        LiquidGlassSurface(
                                            modifier = Modifier.size(84.dp),
                                            variant = LiquidGlassVariant.TINTED,
                                            tintColor = tokens.success,
                                            cornerRadius = ZPayRadius.pill
                                        ) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                null,
                                                tint = tokens.success,
                                                modifier = Modifier.align(Alignment.Center).size(42.dp)
                                            )
                                        }
                                        StatusPill("SIMULATED TAP APPROVED", tokens.success)
                                        SplitAmountText(
                                            formattedAmount = CurrencyConverter.format(res.transaction.amountEgp, prefs.selectedCurrency),
                                            integerSize = 34.sp,
                                            decimalSize = 20.sp
                                        )
                                        Text("Paid to ${selectedMerchant.name}", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                                        ZPayPrimaryButton(
                                            text = "View Receipt",
                                            useAccentTint = true,
                                            onClick = { onOpenReceipt(res.transaction) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    is TransactionResult.Failure -> {
                                        LiquidGlassSurface(
                                            modifier = Modifier.size(84.dp),
                                            variant = LiquidGlassVariant.TINTED,
                                            tintColor = tokens.error,
                                            cornerRadius = ZPayRadius.pill
                                        ) {
                                            Icon(
                                                Icons.Rounded.ErrorOutline,
                                                null,
                                                tint = tokens.error,
                                                modifier = Modifier.align(Alignment.Center).size(42.dp)
                                            )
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
}

/**
 * Full-stage Optical Liquid Glass Tap Lens coupled live to fused gyroscope pitch/roll.
 * Renders concentric refractive waves, circular progress/calibration sweep arc,
 * live attitude crosshair dot, and tilt-reactive specular glass rim.
 */
@Composable
private fun OpticalAttitudeTapLens(
    progress: Float,
    pitchDeg: Float,
    rollDeg: Float,
    isCalibrating: Boolean,
    isError: Boolean,
    reducedMotion: Boolean
) {
    val tokens = LocalZPayTokens.current
    val infinite = rememberInfiniteTransition(label = "opticalTapLens")
    val wave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2100, easing = LinearEasing), RepeatMode.Restart),
        label = "opticalWave"
    )

    val ringColor = when {
        isError -> tokens.error
        isCalibrating -> tokens.warning
        else -> tokens.accentInteractive
    }
    val shiftX = (rollDeg / 32f).coerceIn(-1f, 1f)
    val shiftY = (pitchDeg / 32f).coerceIn(-1f, 1f)

    Box(modifier = Modifier.size(232.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxR = size.minDimension / 2f
            val trackR = maxR * 0.62f

            // Subtle calibrated dial track
            drawCircle(
                color = tokens.borderSubtle.copy(alpha = 0.55f),
                radius = trackR,
                style = Stroke(width = 3.dp.toPx())
            )

            // Live calibration or gesture-trigger progress sweep arc
            val sweep = (progress.coerceIn(0f, 1f) * 360f)
            if (sweep > 2f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - trackR, center.y - trackR),
                    size = androidx.compose.ui.geometry.Size(trackR * 2f, trackR * 2f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Concentric expanding optical wave
            if (!reducedMotion && !isError) {
                drawCircle(
                    color = ringColor.copy(alpha = (1f - wave) * 0.36f),
                    radius = trackR + (maxR - trackR) * wave,
                    style = Stroke(width = 1.75.dp.toPx())
                )
            }

            // Live tilt attitude dot orbiting smoothly inside outer dial
            val dotX = center.x + (if (reducedMotion) 0f else shiftX * trackR * 0.72f)
            val dotY = center.y + (if (reducedMotion) 0f else shiftY * trackR * 0.72f)
            drawCircle(
                color = ringColor.copy(alpha = 0.28f),
                radius = 10.dp.toPx(),
                center = Offset(dotX, dotY)
            )
            drawCircle(
                color = ringColor,
                radius = 4.dp.toPx(),
                center = Offset(dotX, dotY)
            )
        }

        LiquidGlassSurface(
            modifier = Modifier.size(116.dp),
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
                modifier = Modifier.align(Alignment.Center).size(50.dp)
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
        Text(value, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary, textAlign = TextAlign.End)
    }
}
