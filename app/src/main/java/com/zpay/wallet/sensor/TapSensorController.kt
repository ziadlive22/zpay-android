package com.zpay.wallet.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Surface
import android.view.WindowManager
import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.TapSmoothing
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lifecycle-aware Android hardware controller wiring SensorManager & Vibrator
 * into [TapMotionEngine].
 *
 * Supports two clean modes:
 * - Preview / Diagnostics streaming (updates live orientation & diagnostics without triggering payments)
 * - Armed Tap mode (actively detects a single confirmed tap gesture, triggers haptics, and disarms)
 */
class TapSensorController(
    context: Context,
    private val onTapRecognized: () -> Unit = {}
) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    private val gyroSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val linearAccelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
    private val rawAccelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val capabilities = SensorCapabilities(
        hasGyroscope = gyroSensor != null,
        hasLinearAcceleration = linearAccelSensor != null,
        hasAccelerometer = rawAccelSensor != null
    )

    private val engine = TapMotionEngine(capabilities)
    private var isRegistered = false
    private var hapticsEnabled = true

    private val _diagnostics = MutableStateFlow(engine.snapshot())
    val diagnostics: StateFlow<SensorDiagnosticsSnapshot> = _diagnostics.asStateFlow()

    fun updateSettings(
        sensitivity: TapSensitivity,
        smoothing: TapSmoothing,
        invertAxis: Boolean,
        haptics: Boolean
    ) {
        hapticsEnabled = haptics
        engine.configure(
            sensitivity = sensitivity,
            smoothing = smoothing,
            invertAxis = invertAxis,
            rotation = currentDisplayRotation()
        )
    }

    fun startStreaming(armForPayment: Boolean) {
        engine.configure(rotation = currentDisplayRotation())
        if (!engine.isCalibrated) {
            engine.startCalibration()
        }
        if (armForPayment) {
            engine.arm()
        } else {
            engine.disarm()
        }
        registerListeners()
        _diagnostics.value = engine.snapshot()
    }

    fun recalibrate() {
        engine.configure(rotation = currentDisplayRotation())
        engine.startCalibration()
        registerListeners()
        _diagnostics.value = engine.snapshot()
    }

    fun resetNeutralPose() {
        engine.resetNeutralPose()
        _diagnostics.value = engine.snapshot()
    }

    fun stopStreaming() {
        engine.onLifecyclePause()
        unregisterListeners()
        _diagnostics.value = engine.snapshot()
    }

    fun triggerHapticPulse() {
        if (!hapticsEnabled) return
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                val effect = VibrationEffect.createWaveform(
                    longArrayOf(0, 40, 50, 75),
                    intArrayOf(0, 175, 0, 245),
                    -1
                )
                vibrator.vibrate(effect)
            }
        }
    }

    private fun registerListeners() {
        if (isRegistered || sensorManager == null) return
        gyroSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        linearAccelSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        rawAccelSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        isRegistered = true
    }

    private fun unregisterListeners() {
        if (!isRegistered || sensorManager == null) return
        sensorManager.unregisterListener(this)
        isRegistered = false
    }

    private fun currentDisplayRotation(): DisplayRotation {
        val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        @Suppress("DEPRECATION")
        val rot = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { appContext.display?.rotation }.getOrNull() ?: Surface.ROTATION_0
        } else {
            wm?.defaultDisplay?.rotation ?: Surface.ROTATION_0
        }
        return when (rot) {
            Surface.ROTATION_90 -> DisplayRotation.ROT_90
            Surface.ROTATION_180 -> DisplayRotation.ROT_180
            Surface.ROTATION_270 -> DisplayRotation.ROT_270
            else -> DisplayRotation.ROT_0
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val tsNs = event.timestamp
        when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> {
                _diagnostics.value = engine.onGyroscopeSample(
                    rx = event.values[0],
                    ry = event.values[1],
                    rz = event.values[2],
                    timestampNs = tsNs
                )
            }
            Sensor.TYPE_LINEAR_ACCELERATION -> {
                val (snap, recognized) = engine.onLinearAccelerationSample(
                    lx = event.values[0],
                    ly = event.values[1],
                    lz = event.values[2],
                    timestampNs = tsNs
                )
                _diagnostics.value = snap
                if (recognized) {
                    triggerHapticPulse()
                    stopStreaming()
                    onTapRecognized()
                }
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val useForTap = linearAccelSensor == null
                val (snap, recognized) = engine.onRawAccelerometerSample(
                    ax = event.values[0],
                    ay = event.values[1],
                    az = event.values[2],
                    timestampNs = tsNs,
                    useForTapDetection = useForTap
                )
                _diagnostics.value = snap
                if (recognized) {
                    triggerHapticPulse()
                    stopStreaming()
                    onTapRecognized()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
