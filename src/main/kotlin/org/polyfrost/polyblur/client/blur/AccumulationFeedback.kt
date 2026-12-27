package org.polyfrost.polyblur.client.blur

import org.polyfrost.polyblur.client.PolyBlurConfig
import kotlin.math.exp

object AccumulationFeedback {
    private const val TUNED_FPS = 60f

    @JvmStatic
    fun of(): Float {
        // clearing the history when the camera settles avoids the lingering smudges of trail blur
        if (AccumulationMotion.settled) return 0f

        val window = PolyBlurConfig.accumulationFrames.coerceIn(2f, 16f)
        val intensity = 0.5f + 0.5f * (PolyBlurConfig.strength / 10f).coerceIn(0.1f, 1f)
        return (exp(-FrameClock.dt * TUNED_FPS / window) * intensity).coerceIn(0f, 0.95f)
    }
}
