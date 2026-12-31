package com.zpay.wallet.sensor

import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.TapSmoothing
import kotlin.math.abs

data class SensorCapabilities(
    val hasGyroscope: Boolean,
    val hasLinearAcceleration: Boolean,
    val hasAccelerometer: Boolean
) {
    val hasAnyMotionSensor: Boolean
        get() = hasLinearAcceleration || hasAccelerometer

    val fusionModeLabel: String
        get() = when {
            hasGyroscope && hasLinearAcceleration -> "Gyro + Linear Accel Fusion"
            hasGyroscope && hasAccelerometer -> "Gyro + Accel Complementary"
            hasLinearAcceleration -> "Linear Accel Only"
            hasAccelerometer -> "Accelerometer Fallback"
            else -> "No Hardware Motion Sensors"
        }
}

data class SensorDiagnosticsSnapshot(
    val capabilities: SensorCapabilities = SensorCapabilities(false, false, false),
    val calibrationState: CalibrationState = CalibrationState.UNCALIBRATED,
    val calibrationProgress: Float = 0f,
    val isArmed: Boolean = false,
    val samplingRateHz: Float = 0f,
    val rawGyro: Vec3 = Vec3(),
    val filteredGyro: Vec3 = Vec3(),
    val gyroBias: Vec3 = Vec3(),
    val linearAccel: Vec3 = Vec3(),
    val relativePitchDeg: Float = 0f,
    val relativeRollDeg: Float = 0f,
    val normalizedTapProgress: Float = 0f,
    val statusLabel: String = "Idle",
    val lastError: String? = null
)

/**
 * Pure-Kotlin production motion & gyroscope processing engine for zPay Tap.
 *
 * Key engineering improvements:
 * 1. Exact monotonic nanosecond `dt` integration (frame-rate independent, clamped against pause spikes).
 * 2. Display-rotation axis remapping (`DisplayRotation`).
 * 3. Stationary zero-rate bias calibration + slow online thermal drift correction.
 * 4. Complementary filter fusing accelerometer gravity tilt with integrated gyroscope angular velocity.
 * 5. Adaptive low-pass smoothing + deadzone jitter suppression.
 * 6. Multi-criteria tap gesture state machine (coordinated forward thrust + deceleration + deliberate
 *    wrist pitch arc) with 3-second cooldown and strict one-shot disarming.
 */
class TapMotionEngine(
    private val capabilities: SensorCapabilities,
    private val cooldownNs: Long = 3_000_000_000L,
    requiredCalibrationSamples: Int = 18
) {
    private val calibrator = GyroscopeCalibrator(requiredSamples = requiredCalibrationSamples)

    private var sensitivity: TapSensitivity = TapSensitivity.MEDIUM
    private var smoothing: TapSmoothing = TapSmoothing.BALANCED
    private var invertAxis: Boolean = false
    private var displayRotation: DisplayRotation = DisplayRotation.ROT_0

    private var armed: Boolean = false
    private var lastTriggerNs: Long = Long.MIN_VALUE

    // Sensor timestamps (monotonic nanoseconds)
    private var lastGyroNs: Long = 0L
    private var lastAccelNs: Long = 0L
    private var estimatedHz: Float = 0f

    // Filtered signals & orientation state
    private var rawGyro = Vec3()
    private var filteredGyro = Vec3()
    private var dynamicBias = Vec3()
    private var gravityEstimate = Vec3(0f, 0f, 9.81f)
    private var filteredLinearAccel = Vec3()

    private var fusedPitchDeg = 0f
    private var fusedRollDeg = 0f
    private var neutralPitchDeg = 0f
    private var neutralRollDeg = 0f

    // Sliding gesture window (nanoseconds)
    private var lastLinearMag = 0f
    private var peakForwardThrust = 0f
    private var peakThrustNs = 0L
    private var peakGyroPitchRate = 0f
    private var peakGyroNs = 0L
    private var peakPitchDeltaDeg = 0f
    private var lastError: String? = null

    val isCalibrated: Boolean
        get() = calibrator.snapshot().state == CalibrationState.CALIBRATED

    fun configure(
        sensitivity: TapSensitivity = this.sensitivity,
        smoothing: TapSmoothing = this.smoothing,
        invertAxis: Boolean = this.invertAxis,
        rotation: DisplayRotation = this.displayRotation
    ) {
        this.sensitivity = sensitivity
        this.smoothing = smoothing
        this.invertAxis = invertAxis
        this.displayRotation = rotation
    }

    fun startCalibration() {
        lastError = null
        resetTiming()
        if (!capabilities.hasAnyMotionSensor && !capabilities.hasGyroscope) {
            calibrator.markCalibratedWithoutSensors()
        } else {
            calibrator.startCalibration()
        }
    }

    fun resetNeutralPose() {
        neutralPitchDeg = fusedPitchDeg
        neutralRollDeg = fusedRollDeg
        calibrator.setNeutralOrientation(neutralPitchDeg, neutralRollDeg)
    }

    fun arm() {
        if (!isCalibrated) {
            startCalibration()
        }
        armed = true
        clearGesturePeaks()
    }

    fun disarm() {
        armed = false
        clearGesturePeaks()
    }

    /** Call on Activity/Lifecycle pause so resuming never produces a huge dt integration jump. */
    fun onLifecyclePause() {
        armed = false
        resetTiming()
        clearGesturePeaks()
    }

    fun onGyroscopeSample(rx: Float, ry: Float, rz: Float, timestampNs: Long): SensorDiagnosticsSnapshot {
        val remapped = OrientationMath.remapToDisplay(Vec3(rx, ry, rz), displayRotation)
        rawGyro = remapped

        val cal = calibrator.snapshot()
        if (cal.state == CalibrationState.CALIBRATING) {
            val updated = calibrator.addGyroSample(remapped)
            if (updated.state == CalibrationState.CALIBRATED) {
                applyCalibration(updated)
            } else if (updated.state == CalibrationState.UNSTABLE_RETRY) {
                lastError = "Device moved during calibration. Hold still and recalibrate."
            }
            lastGyroNs = timestampNs
            return snapshot(triggered = false)
        }

        val dtSec = computeClampedDt(timestampNs, lastGyroNs)
        lastGyroNs = timestampNs
        if (dtSec > 0f) {
            val instantHz = (1f / dtSec).coerceIn(1f, 400f)
            estimatedHz = if (estimatedHz == 0f) instantHz else estimatedHz * 0.85f + instantHz * 0.15f
        }

        // Subtract calibrated bias + slow online thermal drift correction when stationary
        val unbiased = remapped - dynamicBias
        val deadzoned = Vec3(
            OrientationMath.applyDeadzone(unbiased.x, 0.04f),
            OrientationMath.applyDeadzone(unbiased.y, 0.04f),
            OrientationMath.applyDeadzone(unbiased.z, 0.04f)
        )
        filteredGyro = OrientationMath.lowPass(filteredGyro, deadzoned, smoothing.filterAlpha)

        if (remapped.magnitude() < 0.08f && filteredLinearAccel.magnitude() < 0.25f) {
            dynamicBias = OrientationMath.lowPass(dynamicBias, remapped, 0.015f)
        }

        // Integrate pitch & roll with gyroscope dt (complementary fusion refined in accel step)
        if (dtSec > 0f) {
            val pitchSign = if (invertAxis) -1f else 1f
            fusedPitchDeg = (fusedPitchDeg + OrientationMath.radPerSecToDegPerSec(filteredGyro.x) * dtSec * pitchSign)
                .coerceIn(-90f, 90f)
            fusedRollDeg = (fusedRollDeg + OrientationMath.radPerSecToDegPerSec(filteredGyro.y) * dtSec)
                .coerceIn(-90f, 90f)
        }

        // Track deliberate tapping pitch velocity & relative pitch arc
        val pitchRate = abs(filteredGyro.x)
        val totalGyroRate = filteredGyro.magnitude()
        val effectiveRate = maxOf(pitchRate, totalGyroRate * 0.85f)
        if (effectiveRate > peakGyroPitchRate || (timestampNs - peakGyroNs) > 550_000_000L) {
            peakGyroPitchRate = effectiveRate
            peakGyroNs = timestampNs
        }
        val relPitch = abs(fusedPitchDeg - neutralPitchDeg)
        if (relPitch > peakPitchDeltaDeg) {
            peakPitchDeltaDeg = relPitch
        }

        return snapshot(triggered = false)
    }

    /**
     * Feeds raw accelerometer (gravity + motion) to update the complementary filter tilt reference,
     * and when [useForTapDetection] is true (no TYPE_LINEAR_ACCELERATION sensor), also runs tap detection.
     */
    fun onRawAccelerometerSample(
        ax: Float,
        ay: Float,
        az: Float,
        timestampNs: Long,
        useForTapDetection: Boolean
    ): Pair<SensorDiagnosticsSnapshot, Boolean> {
        val remapped = OrientationMath.remapToDisplay(Vec3(ax, ay, az), displayRotation)

        val cal = calibrator.snapshot()
        if (cal.state == CalibrationState.CALIBRATING) {
            val updated = calibrator.addAccelSample(remapped)
            if (updated.state == CalibrationState.CALIBRATED) {
                applyCalibration(updated)
            }
            gravityEstimate = remapped
            lastAccelNs = timestampNs
            return snapshot(triggered = false) to false
        }

        // Low-pass gravity vector for complementary tilt stabilization (prevents gyro drift)
        gravityEstimate = OrientationMath.lowPass(gravityEstimate, remapped, 0.14f)
        val (accelPitch, accelRoll) = OrientationMath.accelToPitchRollDeg(gravityEstimate)
        val pitchSign = if (invertAxis) -1f else 1f
        val targetPitch = accelPitch * pitchSign
        val complementaryAlpha = if (capabilities.hasGyroscope) 0.94f else 0.70f
        fusedPitchDeg = complementaryAlpha * fusedPitchDeg + (1f - complementaryAlpha) * targetPitch
        fusedRollDeg = complementaryAlpha * fusedRollDeg + (1f - complementaryAlpha) * accelRoll

        if (!useForTapDetection) {
            lastAccelNs = timestampNs
            return snapshot(triggered = false) to false
        }

        val linear = remapped - gravityEstimate
        return processLinearAcceleration(linear, timestampNs)
    }

    /**
     * Feeds hardware-fused TYPE_LINEAR_ACCELERATION (gravity already removed).
     */
    fun onLinearAccelerationSample(
        lx: Float,
        ly: Float,
        lz: Float,
        timestampNs: Long
    ): Pair<SensorDiagnosticsSnapshot, Boolean> {
        val remapped = OrientationMath.remapToDisplay(Vec3(lx, ly, lz), displayRotation)
        val cal = calibrator.snapshot()
        if (cal.state == CalibrationState.CALIBRATING) {
            // If gyroscope isn't present, linear accel samples advance calibration
            if (!capabilities.hasGyroscope) {
                val updated = calibrator.addAccelSample(Vec3(0f, 0f, 9.81f))
                if (updated.state == CalibrationState.CALIBRATED) {
                    applyCalibration(updated)
                }
            }
            lastAccelNs = timestampNs
            return snapshot(triggered = false) to false
        }
        return processLinearAcceleration(remapped, timestampNs)
    }

    private fun processLinearAcceleration(
        linear: Vec3,
        timestampNs: Long
    ): Pair<SensorDiagnosticsSnapshot, Boolean> {
        val dtSec = computeClampedDt(timestampNs, lastAccelNs)
        lastAccelNs = timestampNs
        if (!capabilities.hasGyroscope && dtSec > 0f) {
            val instantHz = (1f / dtSec).coerceIn(1f, 400f)
            estimatedHz = if (estimatedHz == 0f) instantHz else estimatedHz * 0.85f + instantHz * 0.15f
        }

        filteredLinearAccel = OrientationMath.lowPass(filteredLinearAccel, linear, smoothing.filterAlpha)
        val linearMag = filteredLinearAccel.magnitude()
        val forwardComponent = maxOf(abs(filteredLinearAccel.z), abs(filteredLinearAccel.y) * 0.85f)
        val decelDrop = (lastLinearMag - linearMag).coerceAtLeast(0f)
        lastLinearMag = linearMag

        val windowNs = 600_000_000L
        if (timestampNs - peakThrustNs > windowNs) {
            peakForwardThrust = 0f
            peakPitchDeltaDeg = abs(fusedPitchDeg - neutralPitchDeg)
        }
        if (timestampNs - peakGyroNs > windowNs) {
            peakGyroPitchRate = 0f
        }

        if (linearMag > peakForwardThrust && forwardComponent >= sensitivity.accelThreshold * 0.40f) {
            peakForwardThrust = linearMag
            peakThrustNs = timestampNs
        }

        if (!armed || !isCalibrated) {
            return snapshot(triggered = false) to false
        }

        val inCooldown = lastTriggerNs != Long.MIN_VALUE && (timestampNs - lastTriggerNs) < cooldownNs
        if (inCooldown) {
            return snapshot(triggered = false) to false
        }

        val hasForwardThrust = peakForwardThrust >= sensitivity.accelThreshold
        val hasDecelOrImpact = decelDrop >= (sensitivity.accelThreshold * 0.25f) ||
            linearMag >= (sensitivity.accelThreshold * 1.35f)
        val hasGyroRotation = !capabilities.hasGyroscope ||
            (peakGyroPitchRate >= sensitivity.gyroThreshold ||
                (peakGyroPitchRate >= sensitivity.gyroThreshold * 0.72f && peakPitchDeltaDeg >= sensitivity.pitchDeltaDeg))
        val combinedScore = peakForwardThrust + (peakGyroPitchRate * 1.3f)

        val recognized = hasForwardThrust &&
            hasDecelOrImpact &&
            hasGyroRotation &&
            combinedScore >= sensitivity.combinedThreshold

        if (recognized) {
            armed = false // Strict one-shot disarm prevents duplicate transactions
            lastTriggerNs = timestampNs
            return snapshot(triggered = true) to true
        }

        return snapshot(triggered = false) to false
    }

    private fun applyCalibration(cal: CalibrationResult) {
        dynamicBias = cal.gyroBias
        gravityEstimate = cal.gravityBaseline
        val pitchSign = if (invertAxis) -1f else 1f
        neutralPitchDeg = cal.neutralPitchDeg * pitchSign
        neutralRollDeg = cal.neutralRollDeg
        fusedPitchDeg = neutralPitchDeg
        fusedRollDeg = neutralRollDeg
        lastError = null
    }

    private fun computeClampedDt(nowNs: Long, prevNs: Long): Float {
        if (prevNs == 0L || nowNs <= prevNs) return 0f
        val dt = (nowNs - prevNs) * 1e-9f
        return if (dt > 0.15f) 0f else dt.coerceIn(0.001f, 0.08f)
    }

    private fun resetTiming() {
        lastGyroNs = 0L
        lastAccelNs = 0L
    }

    private fun clearGesturePeaks() {
        lastLinearMag = 0f
        peakForwardThrust = 0f
        peakThrustNs = 0L
        peakGyroPitchRate = 0f
        peakGyroNs = 0L
        peakPitchDeltaDeg = 0f
    }

    fun snapshot(triggered: Boolean = false): SensorDiagnosticsSnapshot {
        val cal = calibrator.snapshot()
        val relPitch = (fusedPitchDeg - neutralPitchDeg).coerceIn(-90f, 90f)
        val relRoll = (fusedRollDeg - neutralRollDeg).coerceIn(-90f, 90f)
        val progress = when {
            triggered -> 1f
            cal.state != CalibrationState.CALIBRATED -> cal.progress * 0.25f
            else -> ((filteredLinearAccel.magnitude() + filteredGyro.magnitude() * 1.15f) / sensitivity.combinedThreshold)
                .coerceIn(0f, 0.96f)
        }
        val status = when {
            triggered -> "Tap Gesture Recognized"
            !capabilities.hasAnyMotionSensor && !capabilities.hasGyroscope -> "No Motion Sensors — Use Manual Tap"
            cal.state == CalibrationState.CALIBRATING -> "Calibrating — Hold Steady"
            cal.state == CalibrationState.UNSTABLE_RETRY -> "Hold Still to Recalibrate"
            !armed -> "Calibrated • Ready"
            else -> "Armed — Tap Forward"
        }

        return SensorDiagnosticsSnapshot(
            capabilities = capabilities,
            calibrationState = cal.state,
            calibrationProgress = cal.progress,
            isArmed = armed,
            samplingRateHz = estimatedHz,
            rawGyro = rawGyro,
            filteredGyro = filteredGyro,
            gyroBias = dynamicBias,
            linearAccel = filteredLinearAccel,
            relativePitchDeg = relPitch,
            relativeRollDeg = relRoll,
            normalizedTapProgress = progress,
            statusLabel = status,
            lastError = lastError
        )
    }
}
