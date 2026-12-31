package com.zpay.wallet.sensor

import kotlin.math.abs

enum class CalibrationState(val label: String) {
    UNCALIBRATED("Not Calibrated"),
    CALIBRATING("Calibrating — Hold Steady"),
    CALIBRATED("Calibrated"),
    UNSTABLE_RETRY("Movement Detected — Hold Still")
}

data class CalibrationResult(
    val state: CalibrationState,
    val progress: Float,
    val gyroBias: Vec3 = Vec3(),
    val gravityBaseline: Vec3 = Vec3(0f, 0f, 9.81f),
    val neutralPitchDeg: Float = 0f,
    val neutralRollDeg: Float = 0f
)

/**
 * Multi-sample stationary zero-reference calibrator for MEMS gyroscope and accelerometer.
 *
 * Estimates 3-axis gyroscope zero-rate bias and neutral holding posture while verifying
 * that the device is genuinely stationary. Rejects corrupted calibrations if excessive
 * motion occurs during the sampling window.
 */
class GyroscopeCalibrator(
    private val requiredSamples: Int = 18,
    private val maxStationaryGyroRadPerSec: Float = 0.60f
) {
    private val gyroSamples = mutableListOf<Vec3>()
    private val accelSamples = mutableListOf<Vec3>()

    private var state: CalibrationState = CalibrationState.UNCALIBRATED
    private var bias = Vec3()
    private var gravityBaseline = Vec3(0f, 0f, 9.81f)
    private var neutralPitchDeg = 0f
    private var neutralRollDeg = 0f

    fun startCalibration() {
        gyroSamples.clear()
        accelSamples.clear()
        state = CalibrationState.CALIBRATING
    }

    fun markCalibratedWithoutSensors() {
        state = CalibrationState.CALIBRATED
        bias = Vec3()
    }

    fun setNeutralOrientation(pitchDeg: Float, rollDeg: Float) {
        neutralPitchDeg = pitchDeg
        neutralRollDeg = rollDeg
    }

    fun addGyroSample(sample: Vec3): CalibrationResult {
        if (state != CalibrationState.CALIBRATING) return snapshot()
        if (sample.magnitude() > maxStationaryGyroRadPerSec * 1.6f) {
            state = CalibrationState.UNSTABLE_RETRY
            gyroSamples.clear()
            return snapshot()
        }
        gyroSamples.add(sample)
        evaluateCompletion()
        return snapshot()
    }

    fun addAccelSample(sample: Vec3): CalibrationResult {
        if (state != CalibrationState.CALIBRATING) return snapshot()
        accelSamples.add(sample)
        evaluateCompletion()
        return snapshot()
    }

    private fun evaluateCompletion() {
        val count = maxOf(gyroSamples.size, accelSamples.size)
        if (count < requiredSamples) return

        // Validate stationary stability on gyroscope samples if present
        if (gyroSamples.isNotEmpty()) {
            val meanGyro = average(gyroSamples)
            val maxDeviation = gyroSamples.maxOf { (it - meanGyro).magnitude() }
            if (maxDeviation > maxStationaryGyroRadPerSec) {
                state = CalibrationState.UNSTABLE_RETRY
                gyroSamples.clear()
                accelSamples.clear()
                return
            }
            bias = meanGyro
        } else {
            bias = Vec3()
        }

        if (accelSamples.isNotEmpty()) {
            gravityBaseline = average(accelSamples)
            val (p, r) = OrientationMath.accelToPitchRollDeg(gravityBaseline)
            neutralPitchDeg = p
            neutralRollDeg = r
        }

        state = CalibrationState.CALIBRATED
    }

    fun snapshot(): CalibrationResult {
        val progress = when (state) {
            CalibrationState.CALIBRATED -> 1f
            CalibrationState.CALIBRATING -> {
                val count = maxOf(gyroSamples.size, accelSamples.size)
                (count.toFloat() / requiredSamples.toFloat()).coerceIn(0f, 0.99f)
            }
            CalibrationState.UNCALIBRATED, CalibrationState.UNSTABLE_RETRY -> 0f
        }
        return CalibrationResult(
            state = state,
            progress = progress,
            gyroBias = bias,
            gravityBaseline = gravityBaseline,
            neutralPitchDeg = neutralPitchDeg,
            neutralRollDeg = neutralRollDeg
        )
    }

    private fun average(samples: List<Vec3>): Vec3 {
        var sx = 0f
        var sy = 0f
        var sz = 0f
        for (v in samples) {
            sx += v.x
            sy += v.y
            sz += v.z
        }
        val n = samples.size.toFloat()
        return Vec3(sx / n, sy / n, sz / n)
    }
}
