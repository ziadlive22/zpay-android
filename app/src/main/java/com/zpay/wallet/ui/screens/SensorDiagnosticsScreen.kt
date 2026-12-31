package com.zpay.wallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayMonoStyle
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.bgPrimary)
            .statusBarsPadding()
    ) {
        ZPayTopBar(title = "Sensor Diagnostics", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = ZPaySpacing.md,
                end = ZPaySpacing.md,
                top = ZPaySpacing.xs,
                bottom = 48.dp
            ),
            verticalArrangement = Arrangement.spacedBy(ZPaySpacing.md)
        ) {
            // Hardware & Calibration Status
            item {
                ZPaySurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Hardware Pipeline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            StatusPill(
                                label = diag.calibrationState.label,
                                color = when (diag.calibrationState) {
                                    CalibrationState.CALIBRATED -> tokens.success
                                    CalibrationState.UNSTABLE_RETRY -> tokens.error
                                    else -> tokens.warning
                                }
                            )
                        }
                        DiagRow("Fusion Mode", diag.capabilities.fusionModeLabel)
                        DiagRow("Gyroscope", if (diag.capabilities.hasGyroscope) "Available" else "Unavailable")
                        DiagRow("Linear Accel", if (diag.capabilities.hasLinearAcceleration) "Available" else "Unavailable")
                        DiagRow("Accelerometer", if (diag.capabilities.hasAccelerometer) "Available" else "Unavailable")
                        DiagRow("Sampling Rate", "${"%.1f".format(diag.samplingRateHz)} Hz", mono = true)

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

            // Live Orientation & Telemetry
            item {
                ZPaySurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Live Telemetry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        HorizontalDivider(color = tokens.separator)
                        DiagRow(
                            "Relative Pitch / Roll",
                            "${"%+.1f".format(diag.relativePitchDeg)}°  /  ${"%+.1f".format(diag.relativeRollDeg)}°",
                            mono = true
                        )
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
                        DiagRow("Processing Status", diag.statusLabel)
                    }
                }
            }

            // Tuning Controls
            item {
                ZPaySurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Signal Tuning", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                        Text("Tap Sensitivity", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TapSensitivity.entries.forEach { s ->
                                FilterChip(
                                    selected = prefs.tapSensitivity == s,
                                    onClick = { onSelectSensitivity(s) },
                                    label = { Text(s.shortLabel) }
                                )
                            }
                        }

                        Text("Gyroscope Smoothing", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TapSmoothing.entries.forEach { sm ->
                                FilterChip(
                                    selected = prefs.tapSmoothing == sm,
                                    onClick = { onSelectSmoothing(sm) },
                                    label = { Text(sm.shortLabel) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Invert Pitch Axis", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Flips forward/backward tilt direction if needed for custom grip.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textSecondary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Switch(checked = prefs.invertTapAxis, onCheckedChange = onToggleInvertAxis)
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
