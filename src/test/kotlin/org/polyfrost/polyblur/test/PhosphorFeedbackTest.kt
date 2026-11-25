package org.polyfrost.polyblur.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.polyfrost.polyblur.client.blur.PhosphorFeedback
import kotlin.math.pow

class PhosphorFeedbackTest {

    @Test
    fun `natural decay is frame rate independent`() {
        val at60 = PhosphorFeedback.of(3, 5f, 1f / 60f)
        val at1000 = PhosphorFeedback.of(3, 5f, 1f / 1000f)
        assertEquals(at60.toDouble(), at1000.toDouble().pow(1000.0 / 60.0), 1e-4)
    }
}
