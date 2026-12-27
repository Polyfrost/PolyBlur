package org.polyfrost.polyblur.client.blur

import net.minecraft.client.Minecraft
import kotlin.math.abs

object AccumulationMotion {
    private const val EPSILON = 1e-5f
    private const val SETTLED_FRAMES = 2

    private var prevYaw = Float.NaN
    private var prevPitch = Float.NaN
    private var prevX = 0.0
    private var prevY = 0.0
    private var prevZ = 0.0
    private var stillFrames = 0

    /** True once the camera has been still long enough to stop accumulating old frames. */
    val settled: Boolean
        get() = update()

    fun reset() {
        prevYaw = Float.NaN
        stillFrames = 0
    }

    private fun update(): Boolean {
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

        val player = mc.player
        //? if =1.8.9 {
        /*val x = player?.x ?: 0.0
        val y = player?.y ?: 0.0
        val z = player?.z ?: 0.0
        *///?} else {
        val x = player?.getX() ?: 0.0
        val y = player?.getY() ?: 0.0
        val z = player?.getZ() ?: 0.0
        //?}

        if (prevYaw.isNaN()) {
            prevYaw = yaw
            prevPitch = pitch
            prevX = x
            prevY = y
            prevZ = z
            stillFrames = 0
            return false
        }

        val moving = abs(yaw - prevYaw) > EPSILON ||
            abs(pitch - prevPitch) > EPSILON ||
            abs(x - prevX) > EPSILON ||
            abs(y - prevY) > EPSILON ||
            abs(z - prevZ) > EPSILON
        prevYaw = yaw
        prevPitch = pitch
        prevX = x
        prevY = y
        prevZ = z
        if (moving) stillFrames = 0 else stillFrames++
        return stillFrames >= SETTLED_FRAMES
    }
}
