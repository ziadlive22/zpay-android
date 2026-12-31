package com.zpay.wallet

import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.TapSmoothing
import com.zpay.wallet.sensor.CalibrationState
import com.zpay.wallet.sensor.DisplayRotation
import com.zpay.wallet.sensor.OrientationMath
import com.zpay.wallet.sensor.SensorCapabilities
import com.zpay.wallet.sensor.TapMotionEngine
import com.zpay.wallet.sensor.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class TapMotionEngineTest {

    private val fullCaps = SensorCapabilities(
        hasGyroscope = true,
        hasLinearAcceleration = true,
        hasAccelerometer = true
    )

    @Test
    fun calibratesStationaryGyroBiasAndSuppressesDrift() {
        val engine = TapMotionEngine(fullCaps, requiredCalibrationSamples = 10)
        engine.configure(sensitivity = TapSensitivity.MEDIUM, smoothing = TapSmoothing.BALANCED)
        engine.startCalibration()

        var tNs = 1_000_000_000L
        val constantBias = Vec3(0.12f, -0.08f, 0.05f)
        repeat(10) {
            engine.onGyroscopeSample(constantBias.x, constantBias.y, constantBias.z, tNs)
            engine.onRawAccelerometerSample(0f, 0f, 9.81f, tNs, useForTapDetection = false)
            tNs += 20_000_000L
        }

        val calSnap = engine.snapshot()
        assertEquals(CalibrationState.CALIBRATED, calSnap.calibrationState)
        assertEquals(0.12f, calSnap.gyroBias.x, 0.01f)
        assertEquals(-0.08f, calSnap.gyroBias.y, 0.01f)

        // Feed 30 stationary biased samples -> filtered gyro must stay ~0 and relative pitch must not drift
        repeat(30) {
            engine.onGyroscopeSample(constantBias.x, constantBias.y, constantBias.z, tNs)
            engine.onRawAccelerometerSample(0f, 0f, 9.81f, tNs, useForTapDetection = false)
            tNs += 20_000_000L
        }
        val steadySnap = engine.snapshot()
        assertTrue("Filtered gyro should be near zero after bias removal", steadySnap.filteredGyro.magnitude() < 0.05f)
        assertTrue("Stationary pitch should not drift", abs(steadySnap.relativePitchDeg) < 1.5f)
    }

    @Test
    fun rejectsUnstableCalibrationWhenDeviceMoves() {
        val engine = TapMotionEngine(fullCaps, requiredCalibrationSamples = 10)
        engine.startCalibration()

        var tNs = 1_000_000_000L
        engine.onGyroscopeSample(0.01f, 0.01f, 0.01f, tNs)
        tNs += 20_000_000L
        val snap = engine.onGyroscopeSample(2.5f, 0.3f, 0.1f, tNs)
        assertEquals(CalibrationState.UNSTABLE_RETRY, snap.calibrationState)
        assertFalse(engine.isCalibrated)
    }

    @Test
    fun remapsAxesAcrossDisplayRotations() {
        val v = Vec3(1f, 2f, 3f)
        assertEquals(Vec3(1f, 2f, 3f), OrientationMath.remapToDisplay(v, DisplayRotation.ROT_0))
        assertEquals(Vec3(-2f, 1f, 3f), OrientationMath.remapToDisplay(v, DisplayRotation.ROT_90))
        assertEquals(Vec3(-1f, -2f, 3f), OrientationMath.remapToDisplay(v, DisplayRotation.ROT_180))
        assertEquals(Vec3(2f, -1f, 3f), OrientationMath.remapToDisplay(v, DisplayRotation.ROT_270))
    }

    @Test
    fun recognizesDeliberateTapAndDisarmsImmediately() {
        val engine = TapMotionEngine(fullCaps, cooldownNs = 3_000_000_000L, requiredCalibrationSamples = 8)
        engine.configure(sensitivity = TapSensitivity.MEDIUM, smoothing = TapSmoothing.RESPONSIVE)
        engine.arm()

        var tNs = 5_000_000_000L
        repeat(8) {
            engine.onGyroscopeSample(0f, 0f, 0f, tNs)
            engine.onRawAccelerometerSample(0f, 0f, 9.81f, tNs, useForTapDetection = false)
            tNs += 20_000_000L
        }
        assertTrue(engine.isCalibrated)

        // Deliberate wrist pitch + forward thrust + deceleration
        repeat(3) {
            engine.onGyroscopeSample(2.6f, 0.3f, 0.1f, tNs)
            tNs += 20_000_000L
        }
        val (_, s1) = engine.onLinearAccelerationSample(0.1f, 0.8f, 6.2f, tNs)
        tNs += 20_000_000L
        val (_, s2) = engine.onLinearAccelerationSample(0.1f, 0.8f, 6.8f, tNs)
        tNs += 20_000_000L
        val (snap, s3) = engine.onLinearAccelerationSample(0f, 0.1f, 0.5f, tNs)

        assertTrue("Expected calibrated multi-sensor tap recognition", s1 || s2 || s3)
        assertFalse("Must disarm immediately after recognition", snap.isArmed)

        // Repeat identical gesture while disarmed -> must never double-trigger
        tNs += 40_000_000L
        engine.onGyroscopeSample(3.0f, 0.2f, 0f, tNs)
        val (_, dup1) = engine.onLinearAccelerationSample(0f, 0.5f, 7.5f, tNs + 20_000_000L)
        val (_, dup2) = engine.onLinearAccelerationSample(0f, 0.1f, 0.3f, tNs + 40_000_000L)
        assertFalse(dup1 || dup2)
    }

    @Test
    fun enforcesCooldownEvenWhenRearmedEarly() {
        val engine = TapMotionEngine(
            SensorCapabilities(hasGyroscope = false, hasLinearAcceleration = true, hasAccelerometer = true),
            cooldownNs = 3_000_000_000L,
            requiredCalibrationSamples = 6
        )
        engine.configure(sensitivity = TapSensitivity.HIGH, smoothing = TapSmoothing.RESPONSIVE)
        engine.arm()

        var tNs = 10_000_000_000L
        repeat(6) {
            engine.onLinearAccelerationSample(0f, 0f, 0f, tNs)
            tNs += 20_000_000L
        }

        val (_, f1) = engine.onLinearAccelerationSample(0f, 0f, 6.5f, tNs)
        val (_, f2) = engine.onLinearAccelerationSample(0f, 0f, 7.0f, tNs + 20_000_000L)
        val (_, f3) = engine.onLinearAccelerationSample(0f, 0f, 0.2f, tNs + 40_000_000L)
        assertTrue(f1 || f2 || f3)

        // Re-arm within 500ms (inside 3s cooldown)
        engine.arm()
        tNs += 500_000_000L
        val (_, cd1) = engine.onLinearAccelerationSample(0f, 0f, 7.0f, tNs)
        val (_, cd2) = engine.onLinearAccelerationSample(0f, 0f, 7.5f, tNs + 20_000_000L)
        val (_, cd3) = engine.onLinearAccelerationSample(0f, 0f, 0.2f, tNs + 40_000_000L)
        assertFalse("Must block tap during cooldown", cd1 || cd2 || cd3)

        // After 3.5s cooldown expires
        tNs += 3_500_000_000L
        val (_, ok1) = engine.onLinearAccelerationSample(0f, 0f, 7.0f, tNs)
        val (_, ok2) = engine.onLinearAccelerationSample(0f, 0f, 7.5f, tNs + 20_000_000L)
        val (_, ok3) = engine.onLinearAccelerationSample(0f, 0f, 0.2f, tNs + 40_000_000L)
        assertTrue("Tap should succeed after cooldown expires", ok1 || ok2 || ok3)
    }

    @Test
    fun lifecyclePausePreventsLargeDtJumpOnResume() {
        val engine = TapMotionEngine(fullCaps, requiredCalibrationSamples = 6)
        engine.configure(smoothing = TapSmoothing.RESPONSIVE)
        engine.startCalibration()

        var tNs = 1_000_000_000L
        repeat(6) {
            engine.onGyroscopeSample(0f, 0f, 0f, tNs)
            engine.onRawAccelerometerSample(0f, 0f, 9.81f, tNs, useForTapDetection = false)
            tNs += 20_000_000L
        }

        engine.onLifecyclePause()
        // Simulate 30 seconds backgrounded
        tNs += 30_000_000_000L
        val snap = engine.onGyroscopeSample(1.5f, 0f, 0f, tNs)
        assertTrue("First sample after resume must not cause a massive angle jump", abs(snap.relativePitchDeg) < 2.0f)
    }

    @Test
    fun accelerometerFallbackRemovesGravityAndDetectsTap() {
        val engine = TapMotionEngine(
            SensorCapabilities(hasGyroscope = false, hasLinearAcceleration = false, hasAccelerometer = true),
            cooldownNs = 2_000_000_000L,
            requiredCalibrationSamples = 8
        )
        engine.configure(sensitivity = TapSensitivity.MEDIUM, smoothing = TapSmoothing.RESPONSIVE)
        engine.arm()

        var tNs = 2_000_000_000L
        repeat(8) {
            engine.onRawAccelerometerSample(0f, 0f, 9.81f, tNs, useForTapDetection = true)
            tNs += 20_000_000L
        }

        val (_, a1) = engine.onRawAccelerometerSample(0f, 0f, 19.0f, tNs, useForTapDetection = true)
        tNs += 20_000_000L
        val (_, a2) = engine.onRawAccelerometerSample(0f, 0f, 20.5f, tNs, useForTapDetection = true)
        tNs += 20_000_000L
        val (_, a3) = engine.onRawAccelerometerSample(0f, 0f, 9.81f, tNs, useForTapDetection = true)
        assertTrue("Accelerometer fallback should detect forward tap", a1 || a2 || a3)
    }
}
