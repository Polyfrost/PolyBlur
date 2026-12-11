package org.polyfrost.polyblur.client.blur

import org.polyfrost.polyblur.client.PolyBlurConfig
import kotlin.math.pow

object PhosphorFeedback {
    private const val TUNED_FPS = 60f

    @JvmStatic
    val world: Float
        get() = of(
            PolyBlurConfig.phosphorMode,
            if (PolyBlurConfig.blurType == 1) PolyBlurConfig.stillBlurStrength else PolyBlurConfig.strength
        )

    @JvmStatic
    fun of(mode: Int, strength: Float): Float {
        val perRefFrame = reference(mode, strength)
        if (perRefFrame <= 0f) return 0f
        return perRefFrame.pow(FrameClock.smoothedDt * TUNED_FPS)
    }

    private fun reference(mode: Int, strength: Float): Float {
        val f = when (mode) {
            0 -> 0.69f + strength * 0.03f
            else -> strength / 10f
        }.coerceIn(0f, 0.99f)
        return if (mode == 2) minOf(0.675f, f * 0.95f) else f
    }
}
