package com.zpay.wallet.sensor

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt

data class Vec3(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
) {
    fun magnitude(): Float = sqrt(x * x + y * y + z * z)
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float) = Vec3(x * scalar, y * scalar, z * scalar)
}

enum class DisplayRotation {
    ROT_0, ROT_90, ROT_180, ROT_270
}

/**
 * Coordinate-system remapping and orientation math for Android hardware sensors.
 * Keeps pitch/roll/forward-tap axes physically consistent across screen rotations.
 */
object OrientationMath {

    private const val RAD_TO_DEG = (180.0 / PI).toFloat()

    /**
     * Remaps a 3-axis sensor vector from native device coordinates into the current
     * display coordinate frame (standard Android right-handed remapping).
     */
    fun remapToDisplay(v: Vec3, rotation: DisplayRotation): Vec3 = when (rotation) {
        DisplayRotation.ROT_0 -> v
        DisplayRotation.ROT_90 -> Vec3(-v.y, v.x, v.z)
        DisplayRotation.ROT_180 -> Vec3(-v.x, -v.y, v.z)
        DisplayRotation.ROT_270 -> Vec3(v.y, -v.x, v.z)
    }

    /**
     * Computes tilt pitch (degrees, rotation around X axis) and roll (degrees, rotation around Y axis)
     * from a gravity/accelerometer vector. Returns Pair(pitchDeg, rollDeg).
     */
    fun accelToPitchRollDeg(gravity: Vec3): Pair<Float, Float> {
        val pitchRad = atan2(gravity.y.toDouble(), sqrt((gravity.x * gravity.x + gravity.z * gravity.z).toDouble()))
        val rollRad = atan2(-gravity.x.toDouble(), gravity.z.toDouble())
        return (pitchRad.toFloat() * RAD_TO_DEG) to (rollRad.toFloat() * RAD_TO_DEG)
    }

    fun radPerSecToDegPerSec(radPerSec: Float): Float = radPerSec * RAD_TO_DEG

    /**
     * Applies symmetric deadzone suppression to eliminate MEMS micro-jitter around zero.
     */
    fun applyDeadzone(value: Float, deadzone: Float): Float {
        return if (kotlin.math.abs(value) < deadzone) 0f else value
    }

    fun lowPass(previous: Vec3, current: Vec3, alpha: Float): Vec3 {
        val a = alpha.coerceIn(0.05f, 1f)
        return Vec3(
            x = previous.x + a * (current.x - previous.x),
            y = previous.y + a * (current.y - previous.y),
            z = previous.z + a * (current.z - previous.z)
        )
    }
}
