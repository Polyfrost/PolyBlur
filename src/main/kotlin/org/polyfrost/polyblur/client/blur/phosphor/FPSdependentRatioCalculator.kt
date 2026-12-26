package org.polyfrost.polyblur.client.blur.phosphor
//? =1.8.9 {
/*
import org.polyfrost.polyblur.client.PolyBlurConfig
import net.minecraft.client.Minecraft
class FPSdependentRatioCalculator(referenceFPS: Float) {
    private var refFPS = referenceFPS.toDouble().coerceAtLeast(1.0)
    private var refFPSnew = 1.0 / refFPS
    fun calculate (fps: Int, blur: Double): Double {
        if (refFPS != PolyBlurConfig.calibrationFPS.toDouble()) {
            refFPS = PolyBlurConfig.calibrationFPS.toDouble()
            refFPSnew = 1.0 / refFPS.coerceAtLeast(1.0)
        }
        return blur * (fps*refFPSnew).coerceAtMost(1.0)
    }
    fun calculateFromConfig(): Double {
        return calculate(Minecraft.getCurrentFps().coerceAtLeast(1), PolyBlurConfig.strength.toDouble()/10.0)
    }
}
*///?}