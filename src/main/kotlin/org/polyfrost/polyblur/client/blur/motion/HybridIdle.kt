package org.polyfrost.polyblur.client.blur.motion

//? if >1.21.5 {
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import org.polyfrost.polyblur.client.PolyBlurConfig
import org.polyfrost.polyblur.client.blur.FrameClock
import org.polyfrost.polyblur.client.blur.PhosphorFeedback
import org.polyfrost.polyblur.client.blur.phosphor.PhosphorBlur
import org.polyfrost.polyblur.mixin.client.HandHeightAccessor
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.min

/**
 * Decides when the hybrid passes can be skipped: the camera has settled and the first-person hand has
 * stopped moving, so the hand phosphor pass would only reproduce the current frame.
 */
object HybridIdle {
    // trail left in the history must fade below one 8-bit step before skipping, so the cut is invisible
    private const val RESIDUAL = 1f / 255f
    private const val MAX_SETTLE_FRAMES = 1024
    private const val BOB_EPSILON = 1e-4f
    private const val ROTATION_EPSILON = 1e-3f

    private var idleFrames = 0
    private var skipFrame = -1L

    /** Call once per frame before the world snapshot. Returns true when this frame's hybrid passes can be skipped. */
    fun update(): Boolean {
        if (!WorldCamera.velocitySettled || !handIdle()) {
            idleFrames = 0
            return false
        }
        if (idleFrames < settleFrames()) {
            idleFrames++
            return false
        }
        skipFrame = FrameClock.frame
        return true
    }

    val skipping: Boolean
        get() = skipFrame == FrameClock.frame

    private fun settleFrames(): Int {
        val mode = PhosphorBlur.phosphorMode
        var feedback = PhosphorFeedback.of(mode, PolyBlurConfig.handBlurStrength)
        // alpha decay reads its weight from the history alpha, which the hand pass always writes as 1
        if (mode == 2) feedback = min(0.675f, feedback * 0.95f)
        if (feedback <= RESIDUAL) return 0
        return min(MAX_SETTLE_FRAMES, ceil(ln(RESIDUAL) / ln(feedback)).toInt())
    }

    private fun handIdle(): Boolean {
        val player = Minecraft.getInstance().player ?: return true
        if (player.hurtTime > 0 || player.isUsingItem) return false
        if (swinging(player)) return false
        if (abs(player.xBob - player.xBobO) > ROTATION_EPSILON || abs(player.yBob - player.yBobO) > ROTATION_EPSILON) return false
        if (!bobSettled(player)) return false

        //? if >=26.3 {
        val hands = player.firstPersonHandsAndItems() as HandHeightAccessor
        //?} else {
        /*val hands = Minecraft.getInstance().gameRenderer.itemInHandRenderer as HandHeightAccessor
        *///?}
        return hands.polyblur_mainHandHeight() == hands.polyblur_oMainHandHeight() &&
                hands.polyblur_offHandHeight() == hands.polyblur_oOffHandHeight()
    }

    private fun swinging(player: LocalPlayer): Boolean {
        //? if >=26.3 {
        return player.isSwinging || player.getSwingAnimation(0f) != 0f || player.getSwingAnimation(1f) != 0f
        //?} else {
        /*return player.swinging || player.getAttackAnim(0f) != 0f || player.getAttackAnim(1f) != 0f
        *///?}
    }

    private fun bobSettled(player: LocalPlayer): Boolean {
        //? if >=1.21.10 {
        val state = player.avatarState()
        return abs(state.getInterpolatedBob(1f) - state.getInterpolatedBob(0f)) < BOB_EPSILON &&
                abs(state.getInterpolatedWalkDistance(1f) - state.getInterpolatedWalkDistance(0f)) < BOB_EPSILON
        //?} else {
        /*return abs(player.bob - player.oBob) < BOB_EPSILON && abs(player.walkDist - player.walkDistO) < BOB_EPSILON
        *///?}
    }
}
//?}
