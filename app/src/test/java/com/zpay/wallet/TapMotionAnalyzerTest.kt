package com.zpay.wallet

import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.sensor.SensorCapabilities
import com.zpay.wallet.sensor.TapMotionAnalyzer
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TapMotionAnalyzerTest {

    @Test
    fun recognizesDeliberateMultiSensorTapAndDisarmsImmediately() {
        val analyzer = TapMotionAnalyzer(
            capabilities = SensorCapabilities(
                hasGyroscope = true,
                hasLinearAcceleration = true,
                hasAccelerometer = true
            ),
            cooldownMillis = 3_000L
        )
        analyzer.setSensitivity(TapSensitivity.MEDIUM)
        analyzer.arm()

        var t = 1_000L
        // Calibration samples (8 samples)
        repeat(8) {
            val (_, triggered) = analyzer.onAccelerationSample(0f, 0f, 0f, isRawAccelerometer = false, timestampMs = t)
            assertFalse(triggered)
            t += 20L
        }
        assertTrue(analyzer.isCalibrated)

        // Gyroscope wrist tilt + forward linear acceleration thrust + deceleration
        analyzer.onGyroscopeSample(2.2f, 0.5f, 0.2f, timestampMs = t)
        t += 20L
        val (_, thrustTriggered) = analyzer.onAccelerationSample(0.2f, 1.0f, 5.4f, isRawAccelerometer = false, timestampMs = t)
        t += 25L
        val (telemetry, decelTriggered) = analyzer.onAccelerationSample(0.1f, 0.2f, 0.8f, isRawAccelerometer = false, timestampMs = t)

        assertTrue("Expected tap gesture to be recognized", thrustTriggered || decelTriggered)
        assertFalse("Analyzer must disarm after one recognized gesture", telemetry.isArmed)

        // Subsequent identical gesture while disarmed must NEVER trigger duplicate payment
        t += 40L
        analyzer.onGyroscopeSample(2.8f, 0.4f, 0.2f, timestampMs = t)
        val (_, dup1) = analyzer.onAccelerationSample(0f, 1.0f, 6.2f, isRawAccelerometer = false, timestampMs = t + 20L)
        val (_, dup2) = analyzer.onAccelerationSample(0f, 0.1f, 0.5f, isRawAccelerometer = false, timestampMs = t + 40L)
        assertFalse(dup1)
        assertFalse(dup2)
    }

    @Test
    fun blocksRetriggerDuringCooldownEvenWhenRearmed() {
        val analyzer = TapMotionAnalyzer(
            capabilities = SensorCapabilities(hasGyroscope = false, hasLinearAcceleration = true, hasAccelerometer = true),
            cooldownMillis = 3_000L
        )
        analyzer.setSensitivity(TapSensitivity.HIGH)
        analyzer.arm()

        var t = 10_000L
        repeat(8) {
            analyzer.onAccelerationSample(0f, 0f, 0f, isRawAccelerometer = false, timestampMs = t)
            t += 20L
        }

        // First valid tap
        val (_, firstThrust) = analyzer.onAccelerationSample(0f, 0f, 5.2f, isRawAccelerometer = false, timestampMs = t)
        val (_, firstDecel) = analyzer.onAccelerationSample(0f, 0f, 0.4f, isRawAccelerometer = false, timestampMs = t + 20L)
        assertTrue(firstThrust || firstDecel)

        // Re-arm immediately within 500ms (inside 3000ms cooldown)
        analyzer.arm()
        t += 500L
        val (_, cd1) = analyzer.onAccelerationSample(0f, 0f, 5.8f, isRawAccelerometer = false, timestampMs = t)
        val (_, cd2) = analyzer.onAccelerationSample(0f, 0f, 0.2f, isRawAccelerometer = false, timestampMs = t + 20L)
        assertFalse("Must ignore gesture during cooldown window", cd1 || cd2)

        // After cooldown expires (3500ms later), tap should succeed
        t += 3_500L
        val (_, after1) = analyzer.onAccelerationSample(0f, 0f, 5.8f, isRawAccelerometer = false, timestampMs = t)
        val (_, after2) = analyzer.onAccelerationSample(0f, 0f, 0.2f, isRawAccelerometer = false, timestampMs = t + 20L)
        assertTrue("Expected tap to succeed after cooldown", after1 || after2)
    }

    @Test
    fun accelerometerFallbackRemovesGravityAndDetectsTap() {
        val analyzer = TapMotionAnalyzer(
            capabilities = SensorCapabilities(hasGyroscope = false, hasLinearAcceleration = false, hasAccelerometer = true),
            cooldownMillis = 2_000L
        )
        analyzer.setSensitivity(TapSensitivity.MEDIUM)
        analyzer.arm()

        var t = 5_000L
        // Resting phone with 9.81 m/s^2 gravity on Z axis
        repeat(8) {
            val (_, triggered) = analyzer.onAccelerationSample(0f, 0f, 9.81f, isRawAccelerometer = true, timestampMs = t)
            assertFalse(triggered)
            t += 20L
        }

        // Forward thrust adding +7.5 m/s^2 on Z axis, then returning to gravity
        val (_, s1) = analyzer.onAccelerationSample(0f, 0f, 17.5f, isRawAccelerometer = true, timestampMs = t)
        val (_, s2) = analyzer.onAccelerationSample(0f, 0f, 9.81f, isRawAccelerometer = true, timestampMs = t + 25L)
        assertTrue("Expected accelerometer fallback to recognize tap", s1 || s2)
    }
}
