package org.polyfrost.polyblur.client.blur

//? if >1.8.9 {
import net.minecraft.client.Minecraft
//?} else
//import org.lwjgl.opengl.Display
//? if >=26.3 {
import org.lwjgl.sdl.SDLVideo
//?} elif >1.8.9
//import org.lwjgl.glfw.GLFW
import org.polyfrost.polyblur.client.PolyBlurConfig

object FrameClock {
    const val REF_FPS = 240f
    private const val REFRESH_POLL_NS = 1_000_000_000L

    private var lastNs = 0L
    private var lastRefreshPollNs = 0L

    var dt = 1f / REF_FPS
        private set

    private var elapsed = 1f / REF_FPS

    var frame = 0L
        private set

    var refreshRate = 60f
        private set

    val timeScale: Float
        get() = (1f / REF_FPS) / dt

    val decayExponent: Float
        get() = dt * REF_FPS

    val shutterScale: Float
        get() = Shutter.scale(elapsed, refreshRate, PolyBlurConfig.naturalShutter)

    val legacyShutterScale: Float
        get() = if (PolyBlurConfig.naturalShutter) shutterScale else 1f

    val blurCapScale: Float
        get() = Shutter.capScale(refreshRate, PolyBlurConfig.naturalShutter)

    @JvmStatic
    fun tick() {
        frame++
        val now = System.nanoTime()
        if (lastNs != 0L) {
            elapsed = ((now - lastNs) / 1_000_000_000.0).toFloat().coerceAtLeast(0.001f)
            dt = elapsed.coerceAtMost(0.1f)
        }
        lastNs = now
        if (PolyBlurConfig.naturalShutter && now - lastRefreshPollNs >= REFRESH_POLL_NS) {
            lastRefreshPollNs = now
            val hz = queryRefreshRate()
            if (hz > 0f) refreshRate = hz
        }
    }

    private fun queryRefreshRate(): Float =
        //? if >=26.3 {
        SDLVideo.SDL_GetCurrentDisplayMode(SDLVideo.SDL_GetDisplayForWindow(Minecraft.getInstance().window.handle()))?.refresh_rate() ?: 0f
        //?} elif >=26.2 {
        /*(Minecraft.getInstance().window.findBestMonitor()?.let { GLFW.glfwGetVideoMode(it.monitor())?.refreshRate() } ?: 0).toFloat()
        *///?} elif >1.8.9 {
        /*(Minecraft.getInstance().window.findBestMonitor()?.let { GLFW.glfwGetVideoMode(it.monitor)?.refreshRate() } ?: 0).toFloat()
        *///?} else
        //(Display.getDisplayMode()?.frequency?.takeIf { Display.isFullscreen() && it > 0 } ?: Display.getDesktopDisplayMode()?.frequency ?: 0).toFloat()
}

object Shutter {
    fun scale(dt: Float, refreshRate: Float, natural: Boolean): Float =
        if (natural) 1f / (refreshRate * dt) else (1f / FrameClock.REF_FPS) / dt.coerceAtMost(0.1f)

    fun capScale(refreshRate: Float, natural: Boolean): Float =
        if (natural) FrameClock.REF_FPS / refreshRate else 1f
}
