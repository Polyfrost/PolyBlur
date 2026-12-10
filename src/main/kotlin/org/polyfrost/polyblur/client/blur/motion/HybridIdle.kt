package org.polyfrost.polyblur.client.blur.motion

//? if >1.21.5 || =1.8.9 {
import net.minecraft.client.Minecraft
//? if >1.21.5 {
import net.minecraft.client.player.LocalPlayer
//?} else
//import net.minecraft.client.entity.living.player.LocalClientPlayerEntity as LocalPlayer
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
    private const val MAX_STUCK_STEPS = 4f
    private const val MAX_SETTLE_FRAMES = 1024
    private const val BOB_EPSILON = 1e-4f
    private const val ROTATION_EPSILON = 1e-3f

    private var idleFrames = 0
    private var skipFrame = -1L

    /** Call once per frame before the world snapshot. Returns true when this frame's hybrid passes can be skipped. */
    fun update(): Boolean {
        if (!cameraSettled() || !handIdle()) {
            idleFrames = 0
            return false
        }
        val settle = settleFrames()
        if (settle < 0) return false
        if (idleFrames < settle) {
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
        if (0.5f / (1f - feedback) > MAX_STUCK_STEPS) return -1
        return min(MAX_SETTLE_FRAMES, ceil(ln(RESIDUAL) / ln(feedback)).toInt())
    }

    private fun cameraSettled(): Boolean {
        //? if >1.21.5 {
        return WorldCamera.velocitySettled
        //?} else {
        /*val player = Minecraft.getInstance().player ?: return true
        return MotionVelocity.still && player.x == player.lastX && player.y == player.lastY && player.z == player.lastZ
        *///?}
    }

    private fun handIdle(): Boolean {
        val player = Minecraft.getInstance().player ?: return true
        //? if >1.21.5 {
        if (player.hurtTime > 0 || player.isUsingItem) return false
        if (swinging(player)) return false
        if (abs(player.xBob - player.xBobO) > ROTATION_EPSILON || abs(player.yBob - player.yBobO) > ROTATION_EPSILON) return false
        //?} else {
        /*if (player.damagedTimer > 0 || player.hasItemInUse()) return false
        if (swinging(player)) return false
        if (abs(player.easedPitch - player.lastEasedPitch) > ROTATION_EPSILON || abs(player.easedYaw - player.lastEasedYaw) > ROTATION_EPSILON) return false
        *///?}
        if (!bobSettled(player)) return false

        //? if >=26.3 {
        val hands = player.firstPersonHandsAndItems() as HandHeightAccessor
        //?} elif >1.21.5 {
        /*val hands = Minecraft.getInstance().gameRenderer.itemInHandRenderer as HandHeightAccessor
        *///?} else {
        /*val hands = Minecraft.getInstance().itemInHandRenderer as HandHeightAccessor
        *///?}
        //? if >1.21.5 {
        return hands.polyblur_mainHandHeight() == hands.polyblur_oMainHandHeight() &&
                hands.polyblur_offHandHeight() == hands.polyblur_oOffHandHeight()
        //?} else
        //return hands.polyblur_mainHandHeight() == hands.polyblur_oMainHandHeight()
    }

    private fun swinging(player: LocalPlayer): Boolean {
        //? if >=26.3 {
        return player.isSwinging || player.getSwingAnimation(0f) != 0f || player.getSwingAnimation(1f) != 0f
        //?} elif >1.21.5 {
        /*return player.swinging || player.getAttackAnim(0f) != 0f || player.getAttackAnim(1f) != 0f
        *///?} else {
        /*return player.armSwinging || player.attackAnimationProgress != 0f || player.lastAttackAnimationProgress != 0f
        *///?}
    }

    private fun bobSettled(player: LocalPlayer): Boolean {
        //? if >=1.21.10 {
        val state = player.avatarState()
        return abs(state.getInterpolatedBob(1f) - state.getInterpolatedBob(0f)) < BOB_EPSILON &&
                abs(state.getInterpolatedWalkDistance(1f) - state.getInterpolatedWalkDistance(0f)) < BOB_EPSILON
        //?} elif >1.21.5 {
        /*return abs(player.bob - player.oBob) < BOB_EPSILON && abs(player.walkDist - player.walkDistO) < BOB_EPSILON
        *///?} else {
        /*return abs(player.bob - player.lastBob) < BOB_EPSILON && abs(player.tilt - player.lastTilt) < BOB_EPSILON &&
                abs(player.walkDistance - player.lastWalkDistance) < BOB_EPSILON
        *///?}
    }
}
//?}
