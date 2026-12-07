package org.polyfrost.polyblur.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.polyfrost.polyblur.client.blur.PhosphorFeedback
import kotlin.math.pow

class PhosphorFeedbackTest {

    @Test
    fun `natural decay is frame rate independent`() {
        val at60 = PhosphorFeedback.of(3, 5f, 1f / 60f)
        val at240 = PhosphorFeedback.of(3, 5f, 1f / 240f)
        assertEquals(at60.toDouble(), at240.toDouble().pow(4.0), 1e-4)
    }

    @Test
    fun `natural strength scales feedback at 60 fps`() {
        assertEquals(0.48f, PhosphorFeedback.of(3, 5f, 1f / 60f), 1e-4f)
    }
}
