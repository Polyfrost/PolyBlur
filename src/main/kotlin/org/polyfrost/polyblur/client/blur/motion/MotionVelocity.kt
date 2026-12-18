package org.polyfrost.polyblur.client.blur.motion

import net.minecraft.client.Minecraft
import net.minecraft.util.Mth
import org.polyfrost.polyblur.client.PolyBlurConfig
import org.polyfrost.polyblur.client.blur.FrameClock
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

object MotionVelocity {
    /** max smear half length in UV units at full strength */
    private const val MAX_BLUR = 0.08f
    const val JITTER = 1.0f
    private const val DEFAULT_STRENGTH = 3f
    private const val MAX_STRENGTH = 10f
    private const val MAX_STRENGTH_GAIN = 4f

    val strengthGain: Float
        get() = 1f + (PolyBlurConfig.strength - DEFAULT_STRENGTH).coerceAtLeast(0f) / (MAX_STRENGTH - DEFAULT_STRENGTH) * (MAX_STRENGTH_GAIN - 1f)

    private var prevYaw = Float.NaN
    private var prevPitch = Float.NaN

    val reproj = floatArrayOf(1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f)

    var velScale = 0f
        private set
    var intensity = 0f
        private set
    var maxSamples = 4f
        private set
    val sampleScale: Float
        get() = (maxSamples - 4f) / MAX_BLUR

    fun reset() {
        prevYaw = Float.NaN
        prevPitch = Float.NaN
        reproj.fill(0f)
        reproj[0] = 1f; reproj[4] = 1f; reproj[8] = 1f
        velScale = 0f
    }

    fun update(width: Int, height: Int) {
        val mc = Minecraft.getInstance()
        //? if >=26.2 {
        val camera = mc.gameRenderer.mainCamera()
        //?} elif >1.8.9 {
        /*val camera = mc.gameRenderer.mainCamera
        *///?} else {
        /*val camera = mc.entityRenderDispatcher
        *///?}
        //? if >=1.21.11 {
        val yaw = camera.yRot()
        val pitch = camera.xRot()
        //?} elif >1.8.9 {
        /*val yaw = camera.yRot
        val pitch = camera.xRot
        *///?} else {
        /*val yaw = camera.cameraYaw
        val pitch = if (mc.options.perspective == 2) -camera.cameraPitch else camera.cameraPitch
        *///?}

        intensity = (PolyBlurConfig.strength / 10f) * MAX_BLUR
        maxSamples = PolyBlurConfig.motionBlurSamples

        if (prevYaw.isNaN()) {
            reset()
            prevYaw = yaw
            prevPitch = pitch
            return
        }

        val dYaw = Mth.wrapDegrees(yaw - prevYaw)
        val prevPitchRad = Math.toRadians(prevPitch.toDouble())
        val pitchRad = Math.toRadians(pitch.toDouble())
        prevYaw = yaw
        prevPitch = pitch

        //? if >1.8.9 {
        val fovV = mc.options.fov().get().toInt().toFloat().coerceAtLeast(1f)
        //?} else
        //val fovV = mc.options.fov.coerceAtLeast(1f)
        val aspect = if (height > 0) width.toFloat() / height.toFloat() else 1f
        val tanV = tan(Math.toRadians(fovV / 2.0))
        val tanH = tanV * aspect

        val rot = mul(mul(rotX(prevPitchRad), rotY(Math.toRadians(-dYaw.toDouble()))), rotX(-pitchRad))
        val s = doubleArrayOf(tanH, tanV, -1.0)
        for (r in 0..2) for (c in 0..2) reproj[r * 3 + c] = (rot[r * 3 + c] * s[c] / s[r]).toFloat()

        velScale = 0.5f * FrameClock.timeScale * strengthGain
    }

    private fun rotX(a: Double): DoubleArray {
        val c = cos(a); val s = sin(a)
        return doubleArrayOf(1.0, 0.0, 0.0, 0.0, c, -s, 0.0, s, c)
    }

    private fun rotY(a: Double): DoubleArray {
        val c = cos(a); val s = sin(a)
        return doubleArrayOf(c, 0.0, s, 0.0, 1.0, 0.0, -s, 0.0, c)
    }

    private fun mul(a: DoubleArray, b: DoubleArray): DoubleArray {
        val out = DoubleArray(9)
        for (r in 0..2) for (c in 0..2) {
            out[r * 3 + c] = a[r * 3] * b[c] + a[r * 3 + 1] * b[3 + c] + a[r * 3 + 2] * b[6 + c]
        }
        return out
    }
}
