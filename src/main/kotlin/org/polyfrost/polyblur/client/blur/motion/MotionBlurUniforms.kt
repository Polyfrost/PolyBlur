package org.polyfrost.polyblur.client.blur.motion

//? if >1.21.5 {
import com.mojang.blaze3d.buffers.Std140SizeCalculator
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.buffers.GpuBuffer
import java.nio.ByteBuffer

object MotionBlurUniforms {
    private const val FLOATS = 20
    private val blockSize = (0 until FLOATS).fold(Std140SizeCalculator()) { calc, _ -> calc.putFloat() }.get()
    private val device get() = RenderSystem.getDevice()

    val buffer: GpuBuffer by lazy {
        device.createBuffer(
            { "MotionBlur_UBO" },
            GpuBuffer.USAGE_UNIFORM or GpuBuffer.USAGE_MAP_WRITE,
            blockSize.toLong()
        )
    }

    fun upload(reproj: FloatArray, velScale: Float, intensity: Float, sampleScale: Float, maxSamples: Float, jitter: Float) {
        //? if >=26.2 {
        buffer.map(false, true).use { mapped ->
            write(mapped.data(), reproj, velScale, intensity, sampleScale, maxSamples, jitter)
        }
        //?} else {
        /*device.createCommandEncoder().mapBuffer(buffer, false, true).use { mapped ->
            write(mapped.data(), reproj, velScale, intensity, sampleScale, maxSamples, jitter)
        }
        *///?}
    }

    private fun write(data: ByteBuffer, reproj: FloatArray, velScale: Float, intensity: Float, sampleScale: Float, maxSamples: Float, jitter: Float) {
        for (row in 0..2) {
            data.putFloat(reproj[row * 3]).putFloat(reproj[row * 3 + 1]).putFloat(reproj[row * 3 + 2]).putFloat(0f)
        }
        data.putFloat(velScale).putFloat(intensity).putFloat(sampleScale).putFloat(maxSamples)
        data.putFloat(jitter).putFloat(0f).putFloat(0f).putFloat(0f)
    }
}
//?}
