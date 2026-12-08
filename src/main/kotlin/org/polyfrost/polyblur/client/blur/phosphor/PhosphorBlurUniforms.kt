package org.polyfrost.polyblur.client.blur.phosphor

//? if >1.21.5 {
import com.mojang.blaze3d.buffers.Std140SizeCalculator
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.buffers.GpuBuffer
import org.polyfrost.polyblur.client.blur.FrameClock

object PhosphorBlurUniforms {
    private val blockSize = Std140SizeCalculator().putFloat().putFloat().putFloat().putFloat().get()
    private val device get() = RenderSystem.getDevice()

    val buffer: GpuBuffer by lazy {
        device.createBuffer(
            { "PhosphorBlur_UBO" },
            GpuBuffer.USAGE_UNIFORM or GpuBuffer.USAGE_MAP_WRITE,
            blockSize.toLong()
        )
    }

    fun upload(strength: Float, mode: Float, worldStrength: Float = 0f) {
        //? if >=26.2 {
        buffer.map(false, true).use { mapped ->
            mapped.data().putFloat(strength).putFloat(mode).putFloat(worldStrength).putFloat(FrameClock.ditherFrame)
        }
        //?} else {
        /*device.createCommandEncoder().mapBuffer(buffer, false, true).use { mapped ->
            mapped.data().putFloat(strength).putFloat(mode).putFloat(worldStrength).putFloat(FrameClock.ditherFrame)
        }
        *///?}
    }
}
//?}
