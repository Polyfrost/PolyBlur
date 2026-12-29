package org.polyfrost.polyblur.client.blur

//? if <=1.21.1 {
/*import net.minecraft.client.Minecraft
import org.polyfrost.polyblur.client.blur.motion.MotionBlur
import org.polyfrost.polyblur.client.blur.phosphor.PhosphorBlur
*///?}
//? if =1.8.9
//import org.polyfrost.polyblur.client.blur.phosphor.HybridHandPhosphor
//? if >1.8.9
import org.polyfrost.polyblur.client.blur.motion.VelocityTarget
//? if =1.21.1
//import org.polyfrost.polyblur.client.blur.phosphor.LegacyScratchTarget
//? if >1.21.5 {
import org.polyfrost.polyblur.client.blur.phosphor.InternalTargetTracker
import org.polyfrost.polyblur.client.blur.phosphor.RenderTargetTracker
import org.polyfrost.polyblur.client.blur.phosphor.WorldSnapshotTracker
//?}

object BlurTargets {
    const val NONE = -1

    private var activeType = NONE

    @JvmStatic
    fun onBlurType(type: Int) {
        if (type == activeType) return
        activeType = type
        free()
    }

    private fun free() {
        //? if <=1.21.1 {
        /*MotionBlur.free()
        PhosphorBlur.free()
        *///?}
        //? if =1.8.9
        //HybridHandPhosphor.free()
        //? if =1.21.1
        //LegacyScratchTarget.free()
        //? if >1.8.9
        VelocityTarget.free()
        //? if >1.21.5 {
        InternalTargetTracker.free()
        RenderTargetTracker.free()
        WorldSnapshotTracker.free()
        //?}
        // freeing a target unbinds the main one, and vanilla does not bind it again before rendering
        //? if <=1.21.1
        //Minecraft.getInstance().mainRenderTarget.bindWrite(true)
    }
}
