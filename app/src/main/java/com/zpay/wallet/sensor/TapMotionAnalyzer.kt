package com.zpay.wallet.sensor

import com.zpay.wallet.data.model.TapSensitivity
import kotlin.math.abs
import kotlin.math.sqrt

data class SensorCapabilities(
    val hasGyroscope: Boolean,
    val hasLinearAcceleration: Boolean,
    val hasAccelerometer: Boolean
) {
    val hasAnyMotionSensor: Boolean
        get() = hasLinearAcceleration || hasAccelerometer
}

data class MotionTelemetry(
    val isCalibrated: Boolean = false,
    val isArmed: Boolean = false,
    val linearMagnitude: Float = 0f,
    val gyroMagnitude: Float = 0f,
    val normalizedProgress: Float = 0f,
    val statusLabel: String = "Idle"
)

/**
 * Pure-Kotlin multi-sensor motion analyzer for zPay Tap (SIMULATED TAP).
 *
 * Detects a deliberate forward tapping gesture by combining:
 * 1. Baseline calibration (gravity removal for accelerometer fallback).
 * 2. Forward acceleration thrust followed by sharp deceleration.
 * 3. Gyroscope rotational velocity confirmation when a gyroscope is present.
 * 4. Debouncing, cooldown window, and strict one-shot arming to prevent duplicate triggers.
 */
class TapMotionAnalyzer(
    private val capabilities: SensorCapabilities,
    private val cooldownMillis: Long = 3_000L
) {
    private var sensitivity: TapSensitivity = TapSensitivity.MEDIUM
    private var armed: Boolean = false
    private var lastTriggerTimeMs: Long = Long.MIN_VALUE

    // Calibration & gravity low-pass filter state
    private var calibrationSamples = 0
    private val requiredCalibrationSamples = 8
    private var gravityX = 0f
    private var gravityY = 0f
    private var gravityZ = 0f

    // Sliding motion features
    private var lastAccelMag = 0f
    private var peakForwardThrust = 0f
    private var peakThrustTimeMs = 0L
    private var recentGyroPeak = 0f
    private var recentGyroTimeMs = 0L

    val isCalibrated: Boolean
        get() = calibrationSamples >= requiredCalibrationSamples || !capabilities.hasAnyMotionSensor

    fun setSensitivity(newSensitivity: TapSensitivity) {
        sensitivity = newSensitivity
    }

    fun arm() {
        armed = true
        peakForwardThrust = 0f
        peakThrustTimeMs = 0L
        recentGyroPeak = 0f
        recentGyroTimeMs = 0L
        lastAccelMag = 0f
    }

    fun disarm() {
        armed = false
        peakForwardThrust = 0f
        recentGyroPeak = 0f
    }

    fun resetCalibration() {
        calibrationSamples = 0
        gravityX = 0f
        gravityY = 0f
        gravityZ = 0f
    }

    fun onGyroscopeSample(rx: Float, ry: Float, rz: Float, timestampMs: Long): MotionTelemetry {
        val gyroMag = sqrt(rx * rx + ry * ry + rz * rz)
        if (gyroMag > recentGyroPeak || (timestampMs - recentGyroTimeMs) > 450L) {
            recentGyroPeak = gyroMag
            recentGyroTimeMs = timestampMs
        }
        return currentTelemetry(lastAccelMag, gyroMag, triggered = false)
    }

    /**
     * Feeds a linear acceleration sample (or raw accelerometer sample when [isRawAccelerometer] is true).
     * Returns a pair of (telemetry, tapRecognized).
     */
    fun onAccelerationSample(
        ax: Float,
        ay: Float,
        az: Float,
        isRawAccelerometer: Boolean,
        timestampMs: Long
    ): Pair<MotionTelemetry, Boolean> {
        val linX: Float
        val linY: Float
        val linZ: Float

        if (isRawAccelerometer) {
            if (calibrationSamples < requiredCalibrationSamples) {
                val n = calibrationSamples + 1
                gravityX = ((gravityX * calibrationSamples) + ax) / n
                gravityY = ((gravityY * calibrationSamples) + ay) / n
                gravityZ = ((gravityZ * calibrationSamples) + az) / n
                calibrationSamples = n
                return currentTelemetry(0f, recentGyroPeak, triggered = false) to false
            }
            val alpha = 0.82f
            gravityX = alpha * gravityX + (1f - alpha) * ax
            gravityY = alpha * gravityY + (1f - alpha) * ay
            gravityZ = alpha * gravityZ + (1f - alpha) * az
            linX = ax - gravityX
            linY = ay - gravityY
            linZ = az - gravityZ
        } else {
            if (calibrationSamples < requiredCalibrationSamples) {
                calibrationSamples++
                return currentTelemetry(0f, recentGyroPeak, triggered = false) to false
            }
            linX = ax
            linY = ay
            linZ = az
        }

        val linearMag = sqrt(linX * linX + linY * linY + linZ * linZ)
        val forwardAxis = maxOf(abs(linZ), abs(linY) * 0.85f)
        val decelDrop = (lastAccelMag - linearMag).coerceAtLeast(0f)
        lastAccelMag = linearMag

        // Expire stale thrust or gyro peaks outside a 500ms tap gesture window
        if (timestampMs - peakThrustTimeMs > 550L) {
            peakForwardThrust = 0f
        }
        if (timestampMs - recentGyroTimeMs > 550L) {
            recentGyroPeak = 0f
        }

        if (linearMag > peakForwardThrust && forwardAxis >= sensitivity.accelThreshold * 0.45f) {
            peakForwardThrust = linearMag
            peakThrustTimeMs = timestampMs
        }

        if (!armed) {
            return currentTelemetry(linearMag, recentGyroPeak, triggered = false) to false
        }

        val inCooldown = lastTriggerTimeMs != Long.MIN_VALUE && (timestampMs - lastTriggerTimeMs) < cooldownMillis
        if (inCooldown) {
            return currentTelemetry(linearMag, recentGyroPeak, triggered = false) to false
        }

        val hasStrongThrust = peakForwardThrust >= sensitivity.accelThreshold
        val hasDeceleration = decelDrop >= (sensitivity.accelThreshold * 0.28f) || linearMag >= (sensitivity.accelThreshold * 1.45f)
        val hasGyroConfirmation = !capabilities.hasGyroscope || recentGyroPeak >= sensitivity.gyroThreshold
        val combinedScore = peakForwardThrust + (recentGyroPeak * 1.25f)

        val gestureDetected = hasStrongThrust &&
            hasDeceleration &&
            hasGyroConfirmation &&
            combinedScore >= sensitivity.combinedThreshold

        if (gestureDetected) {
            armed = false // Strict one-shot arming: prevents duplicate payment from one gesture
            lastTriggerTimeMs = timestampMs
            return currentTelemetry(linearMag, recentGyroPeak, triggered = true) to true
        }

        return currentTelemetry(linearMag, recentGyroPeak, triggered = false) to false
    }

    private fun currentTelemetry(accelMag: Float, gyroMag: Float, triggered: Boolean): MotionTelemetry {
        val progress = when {
            triggered -> 1f
            !isCalibrated -> 0f
            else -> ((accelMag + gyroMag * 1.1f) / sensitivity.combinedThreshold).coerceIn(0f, 0.96f)
        }
        val label = when {
            triggered -> "Tap Gesture Recognized!"
            !isCalibrated -> "Calibrating sensors..."
            !armed -> "Ready to arm"
            else -> "Listening for tap gesture"
        }
        return MotionTelemetry(
            isCalibrated = isCalibrated,
            isArmed = armed,
            linearMagnitude = accelMag,
            gyroMagnitude = gyroMag,
            normalizedProgress = progress,
            statusLabel = label
        )
    }
}
