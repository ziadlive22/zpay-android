package com.zpay.wallet.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.TapSmoothing
import com.zpay.wallet.sensor.CalibrationState
import com.zpay.wallet.sensor.TapSensorController
import com.zpay.wallet.ui.components.StatusPill
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySegmentedControl
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
import com.zpay.wallet.ui.theme.ZPayMonoStyle
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState

@Composable
fun SensorDiagnosticsScreen(
    uiState: ZPayUiState,
    onBack: () -> Unit,
    onSelectSensitivity: (TapSensitivity) -> Unit,
    onSelectSmoothing: (TapSmoothing) -> Unit,
    onToggleInvertAxis: (Boolean) -> Unit
) {
    val prefs = uiState.preferences
    val tokens = LocalZPayTokens.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val controller = remember { TapSensorController(context) }
    val diag by controller.diagnostics.collectAsState()

    LaunchedEffect(prefs.tapSensitivity, prefs.tapSmoothing, prefs.invertTapAxis, prefs.hapticFeedbackEnabled) {
        controller.updateSettings(
            sensitivity = prefs.tapSensitivity,
            smoothing = prefs.tapSmoothing,
            invertAxis = prefs.invertTapAxis,
            haptics = prefs.hapticFeedbackEnabled
        )
    }

    DisposableEffect(lifecycleOwner) {
        controller.startStreaming(armForPayment = false)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> controller.startStreaming(armForPayment = false)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> controller.stopStreaming()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controller.stopStreaming()
        }
    }

    ZPayAmbientCanvas(glowCenterYFraction = 0.06f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ZPayTopBar(title = "Sensor Diagnostics", onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.xs, bottom = 56.dp),
                verticalArrangement = Arrangement.spacedBy(ZPaySpacing.md)
            ) {
                // Live 2D Optical Attitude Horizon Instrument
                item {
                    val shiftX = (diag.relativeRollDeg / 45f).coerceIn(-1f, 1f)
                    val shiftY = (diag.relativePitchDeg / 45f).coerceIn(-1f, 1f)

                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        variant = LiquidGlassVariant.REGULAR,
                        cornerRadius = ZPayRadius.xl,
                        specularShiftX = shiftX,
                        specularShiftY = shiftY,
                        contentPadding = PaddingValues(ZPaySpacing.lg)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Live Attitude Horizon", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                                StatusPill(
                                    label = diag.calibrationState.label,
                                    color = when (diag.calibrationState) {
                                        CalibrationState.CALIBRATED -> tokens.success
                                        CalibrationState.UNSTABLE_RETRY -> tokens.error
                                        else -> tokens.warning
                                    }
                                )
                            }

                            Box(modifier = Modifier.size(164.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val r = size.minDimension / 2f - 4.dp.toPx()
                                    // Outer reticle rings
                                    drawCircle(tokens.borderSubtle, radius = r, style = Stroke(1.25.dp.toPx()))
                                    drawCircle(tokens.borderSubtle.copy(alpha = 0.45f), radius = r * 0.5f, style = Stroke(1.dp.toPx()))
                                    // Crosshair axes
                                    drawLine(tokens.borderSubtle.copy(alpha = 0.6f), Offset(center.x - r, center.y), Offset(center.x + r, center.y), 1.dp.toPx())
                                    drawLine(tokens.borderSubtle.copy(alpha = 0.6f), Offset(center.x, center.y - r), Offset(center.x, center.y + r), 1.dp.toPx())

                                    // Live tilt vector line & indicator puck
                                    val px = center.x + shiftX * r * 0.82f
                                    val py = center.y + shiftY * r * 0.82f
                                    drawLine(tokens.accentInteractive.copy(alpha = 0.5f), center, Offset(px, py), 2.dp.toPx(), StrokeCap.Round)
                                    drawCircle(tokens.accentInteractive.copy(alpha = 0.22f), radius = 14.dp.toPx(), center = Offset(px, py))
                                    drawCircle(tokens.accentInteractive, radius = 5.5.dp.toPx(), center = Offset(px, py))
                                }
                            }

                            Text(
                                text = "Pitch ${"%+.1f".format(diag.relativePitchDeg)}°   Roll ${"%+.1f".format(diag.relativeRollDeg)}°   ${"%.1f".format(diag.samplingRateHz)} Hz",
                                style = ZPayMonoStyle,
                                color = tokens.textSecondary
                            )

                            if (diag.calibrationState == CalibrationState.CALIBRATING) {
                                LinearProgressIndicator(
                                    progress = { diag.calibrationProgress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                                    color = tokens.accentInteractive,
                                    trackColor = tokens.surfaceSubtle
                                )
                            }

                            diag.lastError?.let { err ->
                                Text(err, style = MaterialTheme.typography.bodySmall, color = tokens.error)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                ZPayPrimaryButton(
                                    text = "Recalibrate",
                                    icon = Icons.Rounded.Refresh,
                                    useAccentTint = true,
                                    onClick = { controller.recalibrate() },
                                    modifier = Modifier.weight(1f)
                                )
                                ZPaySecondaryButton(
                                    text = "Zero Pose",
                                    icon = Icons.Rounded.Tune,
                                    onClick = { controller.resetNeutralPose() },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Hardware Capabilities & Live Telemetry
                item {
                    ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Hardware & Telemetry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                            HorizontalDivider(color = tokens.separator)
                            DiagRow("Fusion Mode", diag.capabilities.fusionModeLabel)
                            DiagRow("Gyroscope", if (diag.capabilities.hasGyroscope) "Available" else "Unavailable")
                            DiagRow("Linear Accel", if (diag.capabilities.hasLinearAcceleration) "Available" else "Unavailable")
                            DiagRow("Accelerometer", if (diag.capabilities.hasAccelerometer) "Available" else "Unavailable")
                            HorizontalDivider(color = tokens.separator)
                            DiagRow(
                                "Filtered Gyro (rad/s)",
                                "${"%+.2f".format(diag.filteredGyro.x)}, ${"%+.2f".format(diag.filteredGyro.y)}, ${"%+.2f".format(diag.filteredGyro.z)}",
                                mono = true
                            )
                            DiagRow(
                                "Raw Gyro (rad/s)",
                                "${"%+.2f".format(diag.rawGyro.x)}, ${"%+.2f".format(diag.rawGyro.y)}, ${"%+.2f".format(diag.rawGyro.z)}",
                                mono = true
                            )
                            DiagRow(
                                "Calibrated Bias",
                                "${"%+.3f".format(diag.gyroBias.x)}, ${"%+.3f".format(diag.gyroBias.y)}, ${"%+.3f".format(diag.gyroBias.z)}",
                                mono = true
                            )
                            DiagRow(
                                "Linear Accel (m/s²)",
                                "${"%+.2f".format(diag.linearAccel.x)}, ${"%+.2f".format(diag.linearAccel.y)}, ${"%+.2f".format(diag.linearAccel.z)}",
                                mono = true
                            )
                            DiagRow("Status", diag.statusLabel)
                        }
                    }
                }

                // Signal Tuning Controls
                item {
                    ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Signal Tuning", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Tap sensitivity", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                                ZPaySegmentedControl(
                                    options = TapSensitivity.entries,
                                    selectedOption = prefs.tapSensitivity,
                                    labelFor = { it.shortLabel },
                                    onSelect = onSelectSensitivity
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Gyroscope smoothing", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                                ZPaySegmentedControl(
                                    options = TapSmoothing.entries,
                                    selectedOption = prefs.tapSmoothing,
                                    labelFor = { it.shortLabel },
                                    onSelect = onSelectSmoothing
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Invert pitch axis", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                                    Text(
                                        "Flips forward/backward tilt direction for custom grip.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Switch(
                                    checked = prefs.invertTapAxis,
                                    onCheckedChange = onToggleInvertAxis,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = tokens.accentInteractive,
                                        uncheckedThumbColor = tokens.textSecondary,
                                        uncheckedTrackColor = tokens.surfaceSubtle,
                                        uncheckedBorderColor = tokens.borderSubtle
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagRow(label: String, value: String, mono: Boolean = false) {
    val tokens = LocalZPayTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        Text(
            text = value,
            style = if (mono) ZPayMonoStyle else MaterialTheme.typography.bodySmall,
            color = tokens.textPrimary,
            fontWeight = FontWeight.Medium
        )
    }
}
