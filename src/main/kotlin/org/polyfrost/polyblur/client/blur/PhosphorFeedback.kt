package org.polyfrost.polyblur.client.blur

import kotlin.math.exp

object PhosphorFeedback {
    private const val NATURAL_MS_PER_STRENGTH = 2.5f

    @JvmStatic
    @JvmOverloads
    fun of(mode: Int, strength: Float, dt: Float = FrameClock.dt): Float = when (mode) {
        0 -> 0.69f + strength * 0.03f
        3 -> exp(-dt * 1000f / (strength * NATURAL_MS_PER_STRENGTH))
        else -> strength / 10f
    }.coerceIn(0f, 0.99f)
}
