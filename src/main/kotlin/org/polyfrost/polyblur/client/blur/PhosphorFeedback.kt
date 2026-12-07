package org.polyfrost.polyblur.client.blur

import kotlin.math.pow

object PhosphorFeedback {
    @JvmStatic
    fun of(mode: Int, strength: Float, dt: Float = FrameClock.dt): Float = when (mode) {
        0 -> 0.69f + strength * 0.03f
        3 -> (strength * 0.096f).pow(dt * 60f)
        else -> strength / 10f
    }.coerceIn(0f, 0.99f)
}
