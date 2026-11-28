package org.polyfrost.polyblur.client.blur.motion

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderTarget
import org.polyfrost.polyblur.client.blur.phosphor.RenderTargetTracker
import org.polyfrost.polyblur.client.blur.phosphor.WorldSnapshotTracker

object HybridWorldPass {
    @JvmStatic
    fun run(mainTarget: RenderTarget) {
        val snapshot = WorldSnapshotTracker.ensure(mainTarget) ?: return

        // the hand pass skips too, so nothing reads the snapshot this frame
        if (HybridIdle.update()) {
            WorldSnapshotTracker.markCaptured(false)
            return
        }

        if (WorldCamera.velocitySettled) {
            WorldSnapshotTracker.markCaptured(RenderTargetTracker.blit(mainTarget, snapshot))
            return
        }

        MotionVelocityPass.run(mainTarget)
        if (MotionBlurReproject.render(mainTarget, snapshot)) {
            WorldSnapshotTracker.markCaptured(true)
        } else {
            WorldSnapshotTracker.markCaptured(RenderTargetTracker.blit(mainTarget, snapshot))
        }
    }
}
//?}
