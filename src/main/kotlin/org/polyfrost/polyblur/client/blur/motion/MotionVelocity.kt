package org.polyfrost.polyblur.client.blur.motion

import net.minecraft.client.Minecraft
import net.minecraft.util.Mth
import org.polyfrost.polyblur.client.PolyBlurConfig
import org.polyfrost.polyblur.client.blur.FrameClock
import kotlin.math.hypot
import kotlin.math.min

object MotionVelocity {
    /** max smear half length in UV units at full strength */
    private const val MAX_BLUR = 0.08f
    const val JITTER = 1.0f
    private const val DEFAULT_STRENGTH = 3f
    private const val MAX_STRENGTH = 10f
    private const val MAX_STRENGTH_GAIN = 4f

    val strengthGain: Float
        get() = 1f + (PolyBlurConfig.strength - DEFAULT_STRENGTH).coerceAtLeast(0f) / (MAX_STRENGTH - DEFAULT_STRENGTH) * (MAX_STRENGTH_GAIN - 1f)

    private var prevPerspective: Any? = null
    private var prevYaw = Float.NaN
    private var prevPitch = Float.NaN

    var velX = 0f
        private set
    var velY = 0f
        private set
    var samples = 4f
        private set

    val still: Boolean
        get() = velX * velX + velY * velY < 1e-9f

    fun reset() {
        prevYaw = Float.NaN
        prevPitch = Float.NaN
        velX = 0f
        velY = 0f
        samples = 4f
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
        val pitch = camera.cameraPitch
        *///?}

        //? if >1.8.9 {
        val perspective = mc.options.cameraType
        //?} else
        //val perspective = mc.options.perspective
        val perspectiveChanged = perspective != prevPerspective
        prevPerspective = perspective

        if (prevYaw.isNaN() || perspectiveChanged) {
            prevYaw = yaw
            prevPitch = pitch
            velX = 0f
            velY = 0f
            samples = 4f
            return
        }

        val dYaw = Mth.wrapDegrees(yaw - prevYaw)
        val dPitch = pitch - prevPitch
        prevYaw = yaw
        prevPitch = pitch

        //? if >1.8.9 {
        val fovV = mc.options.fov().get().toFloat().coerceAtLeast(1f)
        //?} else
        //val fovV = mc.options.fov.coerceAtLeast(1f)
        val aspect = if (height > 0) width.toFloat() / height.toFloat() else 1f
        val fovH = fovV * aspect

        val ts = FrameClock.timeScale * strengthGain
        var vx = -(dYaw / fovH) * ts
        var vy = (dPitch / fovV) * ts

        val mag = hypot(vx, vy)
        val intensity = (PolyBlurConfig.strength / 10f) * MAX_BLUR
        if (mag > 1e-6f) {
            val scale = min(intensity, mag) / mag // clamp magnitude to the max smear
            vx *= scale
            vy *= scale
        } else {
            vx = 0f
            vy = 0f
        }

        velX = vx
        velY = vy

        val maxSamples = PolyBlurConfig.motionBlurSamples
        val clampedMag = min(mag, intensity)
        val pixels = hypot(velX * width, velY * height)
        samples = min(4f + (clampedMag / MAX_BLUR) * (maxSamples - 4f), pixels).coerceIn(4f, maxSamples)
    }
}
