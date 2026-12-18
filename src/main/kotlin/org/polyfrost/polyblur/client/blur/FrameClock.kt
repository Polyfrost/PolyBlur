package org.polyfrost.polyblur.client.blur

object FrameClock {
    const val REF_FPS = 240f

    private var lastNs = 0L

    var dt = 1f / REF_FPS
        private set

    var frame = 0L
        private set

    private const val SMOOTH_FRAMES = 20
    private val recentDt = FloatArray(SMOOTH_FRAMES) { 1f / REF_FPS }
    private var recentIndex = 0
    private var seeded = false

    val smoothedDt: Float
        get() = recentDt.sum() / SMOOTH_FRAMES

    val ditherPhase: Float
        get() = ((frame * 0.618034) % 1.0).toFloat()

    val timeScale: Float
        get() = (1f / REF_FPS) / dt

    val decayExponent: Float
        get() = dt * REF_FPS

    @JvmStatic
    fun tick() {
        frame++
        val now = System.nanoTime()
        if (lastNs != 0L) {
            dt = ((now - lastNs) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.1f)
            if (!seeded) {
                recentDt.fill(dt)
                seeded = true
            }
            recentDt[recentIndex] = dt
            recentIndex = (recentIndex + 1) % SMOOTH_FRAMES
        }
        lastNs = now
    }
}
