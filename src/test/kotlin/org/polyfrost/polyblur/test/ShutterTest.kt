package org.polyfrost.polyblur.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.polyfrost.polyblur.client.blur.Shutter

class ShutterTest {

    @Test
    fun `natural spans one refresh above the refresh rate`() {
        assertEquals(4f, Shutter.scale(1f / 240f, 60f, true), 1e-4f)
        assertEquals(2f, Shutter.scale(1f / 120f, 60f, true), 1e-4f)
    }

    @Test
    fun `natural spans one refresh below the refresh rate`() {
        assertEquals(0.5f, Shutter.scale(1f / 30f, 60f, true), 1e-4f)
    }

    @Test
    fun `long frames scale by real elapsed time`() {
        assertEquals(1f / 18f, Shutter.scale(0.3f, 60f, true), 1e-4f)
        assertEquals(1f / 24f, Shutter.scale(0.3f, 60f, false), 1e-4f)
    }

    @Test
    fun `default keeps the fixed reference shutter`() {
        assertEquals(0.5f, Shutter.scale(1f / 120f, 60f, false), 1e-4f)
        assertEquals(1f, Shutter.capScale(60f, false))
    }

    @Test
    fun `natural cap grows with the longer shutter`() {
        assertEquals(4f, Shutter.capScale(60f, true), 1e-4f)
    }
}
