package org.polyfrost.polyblur.client.blur

//? if >1.8.9 {
import net.minecraft.client.Minecraft
//?} else
//import org.lwjgl.opengl.Display
import org.polyfrost.polyblur.client.PolyBlurConfig

object FrameClock {
    const val REF_FPS = 240f
    private const val REFRESH_POLL_NS = 1_000_000_000L

    private var lastNs = 0L
    private var lastRefreshPollNs = 0L

    var dt = 1f / REF_FPS
        private set

    var frame = 0L
        private set

    var refreshRate = 60f
        private set

    val timeScale: Float
        get() = (1f / REF_FPS) / dt

    val decayExponent: Float
        get() = dt * REF_FPS

    val shutterScale: Float
        get() = Shutter.scale(dt, refreshRate, PolyBlurConfig.naturalShutter)

    val legacyShutterScale: Float
        get() = if (PolyBlurConfig.naturalShutter) shutterScale else 1f

    val blurCapScale: Float
        get() = Shutter.capScale(refreshRate, PolyBlurConfig.naturalShutter)

    @JvmStatic
    fun tick() {
        frame++
        val now = System.nanoTime()
        if (lastNs != 0L) {
            dt = ((now - lastNs) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.1f)
        }
        lastNs = now
        if (now - lastRefreshPollNs >= REFRESH_POLL_NS) {
            lastRefreshPollNs = now
            val hz = queryRefreshRate()
            if (hz > 0f) refreshRate = hz
        }
    }

    private fun queryRefreshRate(): Float =
        //? if >=26.3 {
        Minecraft.getInstance().window.findBestMonitor()?.currentMode()?.refreshRate ?: 0f
        //?} elif >1.8.9 {
        /*Minecraft.getInstance().window.refreshRate.toFloat()
        *///?} else
        //(Display.getDesktopDisplayMode()?.frequency ?: 0).toFloat()
}

object Shutter {
    fun scale(dt: Float, refreshRate: Float, natural: Boolean): Float =
        if (natural) maxOf(dt, 1f / refreshRate) / dt else (1f / FrameClock.REF_FPS) / dt

    fun capScale(refreshRate: Float, natural: Boolean): Float =
        if (natural) FrameClock.REF_FPS / refreshRate else 1f
}
