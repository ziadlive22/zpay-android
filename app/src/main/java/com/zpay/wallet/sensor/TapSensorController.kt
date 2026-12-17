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
import com.zpay.wallet.data.model.TapSensitivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TapSensorController(
    context: Context,
    private val onTapRecognized: () -> Unit
) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    private val gyroSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val linearAccelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
    private val fallbackAccelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val capabilities = SensorCapabilities(
        hasGyroscope = gyroSensor != null,
        hasLinearAcceleration = linearAccelSensor != null,
        hasAccelerometer = fallbackAccelSensor != null
    )

    private val analyzer = TapMotionAnalyzer(capabilities)
    private var isRegistered = false
    private var hapticsEnabled = true

    private val _telemetry = MutableStateFlow(MotionTelemetry(isCalibrated = !capabilities.hasAnyMotionSensor))
    val telemetry: StateFlow<MotionTelemetry> = _telemetry.asStateFlow()

    fun updateSettings(sensitivity: TapSensitivity, haptics: Boolean) {
        analyzer.setSensitivity(sensitivity)
        hapticsEnabled = haptics
    }

    fun startListeningAndArm() {
        analyzer.resetCalibration()
        analyzer.arm()
        if (!isRegistered && sensorManager != null) {
            gyroSensor?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            }
            val accelToUse = linearAccelSensor ?: fallbackAccelSensor
            accelToUse?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            }
            isRegistered = true
        }
        _telemetry.value = MotionTelemetry(
            isCalibrated = analyzer.isCalibrated,
            isArmed = true,
            statusLabel = if (capabilities.hasAnyMotionSensor) "Calibrating sensors..." else "Manual tap fallback active"
        )
    }

    fun stopListening() {
        analyzer.disarm()
        if (isRegistered && sensorManager != null) {
            sensorManager.unregisterListener(this)
            isRegistered = false
        }
        _telemetry.value = MotionTelemetry(isCalibrated = analyzer.isCalibrated, isArmed = false, statusLabel = "Idle")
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
                val effect = VibrationEffect.createWaveform(longArrayOf(0, 45, 55, 85), intArrayOf(0, 180, 0, 255), -1)
                vibrator.vibrate(effect)
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val nowMs = System.currentTimeMillis()
        when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> {
                _telemetry.value = analyzer.onGyroscopeSample(
                    rx = event.values[0],
                    ry = event.values[1],
                    rz = event.values[2],
                    timestampMs = nowMs
                )
            }
            Sensor.TYPE_LINEAR_ACCELERATION -> {
                val (state, recognized) = analyzer.onAccelerationSample(
                    ax = event.values[0],
                    ay = event.values[1],
                    az = event.values[2],
                    isRawAccelerometer = false,
                    timestampMs = nowMs
                )
                _telemetry.value = state
                if (recognized) {
                    triggerHapticPulse()
                    stopListening()
                    onTapRecognized()
                }
            }
            Sensor.TYPE_ACCELEROMETER -> {
                if (linearAccelSensor == null) {
                    val (state, recognized) = analyzer.onAccelerationSample(
                        ax = event.values[0],
                        ay = event.values[1],
                        az = event.values[2],
                        isRawAccelerometer = true,
                        timestampMs = nowMs
                    )
                    _telemetry.value = state
                    if (recognized) {
                        triggerHapticPulse()
                        stopListening()
                        onTapRecognized()
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
