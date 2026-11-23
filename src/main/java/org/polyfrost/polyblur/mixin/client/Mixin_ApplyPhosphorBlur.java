package org.polyfrost.polyblur.mixin.client;

//? if >1.8.9
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
//? if >1.21.1
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.pipeline.RenderTarget;
//? if >1.8.9 && <1.21.11
//import com.mojang.blaze3d.systems.RenderSystem;
//? if =1.8.9
//import net.minecraft.client.render.platform.GLX;
import org.polyfrost.polyblur.client.PolyBlurConfig;
import org.polyfrost.polyblur.client.blur.FrameClock;
//? if >1.21.5
import org.polyfrost.polyblur.client.blur.BlurPrewarm;
import org.polyfrost.polyblur.client.blur.BlurSettings;
import org.polyfrost.polyblur.client.blur.phosphor.PhosphorBlur;
//? if >1.21.5 || =1.8.9
import org.polyfrost.polyblur.client.blur.phosphor.HybridHandPhosphor;
import org.polyfrost.polyblur.client.blur.motion.MotionBlur;
//? if >1.21.1
import org.polyfrost.polyblur.client.blur.motion.ResourcePoolHolder;
//? if >1.8.9 {
import org.polyfrost.polyblur.client.blur.motion.MotionBlurReproject;
import org.polyfrost.polyblur.client.blur.motion.WorldCamera;
//?}
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class Mixin_ApplyPhosphorBlur {
    @Shadow private Minecraft minecraft;
    //? if >1.21.1
    @Shadow @Final private CrossFrameResourcePool resourcePool;
    //? if >=26.2
    @Shadow @Final private RenderTarget mainRenderTarget;

    //~ if =1.8.9 '"render"' -> '"render(FJ)V"'
    @Inject(method = "render", at = @At("HEAD"))
    //? if >=26.3 {
    private void polyblur$tickFrameClock(CallbackInfo ci) {
    //?} elif >1.8.9 {
    /*private void polyblur$tickFrameClock(DeltaTracker deltaTracker, boolean tick, CallbackInfo ci) {
    *///?} else {
    /*private void polyblur$tickFrameClock(float tickDelta, long startTime, CallbackInfo ci) {
    *///?}
        FrameClock.tick();
    }

    @Inject(
            //~ if =1.8.9 '"render"' -> '"render(FJ)V"'
            method = "render",
            //? if =1.8.9 {
            /*at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/GameRenderer;renderWorld(FJ)V",
                    shift = At.Shift.AFTER
            )
            *///?} elif =1.21.1 {
            /*at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V",
                    shift = At.Shift.AFTER
            )
            *///?} elif =1.21.4 {
            /*at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V",
                    shift = At.Shift.AFTER
            )
            *///?} elif >=1.21.5 && <1.21.8 {
            /*at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;flush()V",
                    ordinal = 1,
                    shift = At.Shift.AFTER
            )
            *///?} elif >=26.1 {
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/render/GuiRenderer;endFrame()V",
                    shift = At.Shift.AFTER
            )
            //?} else {
            /*at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/render/GuiRenderer;incrementFrameNumber()V",
                    shift = At.Shift.AFTER
            )
            *///?}
    )
    //? if >=26.3 {
    private void polyblur$applyPhosphorBlur(CallbackInfo ci) {
    //?} elif >1.8.9 {
    /*private void polyblur$applyPhosphorBlur(DeltaTracker deltaTracker, boolean tick, CallbackInfo ci) {
    *///?} else {
    /*private void polyblur$applyPhosphorBlur(float tickDelta, long startTime, CallbackInfo ci) {
    *///?}
        //~ if =1.8.9 'level' -> 'world', 'getConnection' -> 'getNetworkHandler'
        if (!PolyBlurConfig.INSTANCE.isEnabled() || this.minecraft.level == null || this.minecraft.getConnection() == null) {
            return;
        }

        //? if >1.8.9 && <1.21.11
        //RenderSystem.resetTextureMatrix();
        boolean useMotion = PolyBlurConfig.INSTANCE.getBlurType() == 1;
        //? if =1.8.9 {
        /*if (!GLX.usePostProcess) return;
        RenderTarget target = this.minecraft.getRenderTarget();
        if (PolyBlurConfig.INSTANCE.getBlurType() == 2) {
            HybridHandPhosphor.render(target);
        } else if (PolyBlurConfig.INSTANCE.getBlurHand()) {
            if (useMotion) MotionBlur.render(target);
            else PhosphorBlur.render(target);
        }
        *///?} elif =1.21.1 {
        /*RenderTarget target = this.minecraft.getMainRenderTarget();
        // hybrid falls back to phosphor over the whole frame here, so it always covers the hand
        boolean blurHand = PolyBlurConfig.INSTANCE.getBlurType() == 2 || PolyBlurConfig.INSTANCE.getBlurHand();
        if (!useMotion) {
            if (blurHand) PhosphorBlur.render(target);
        } else if (BlurSettings.getVelocityBuffer()) {
            if (blurHand && !WorldCamera.INSTANCE.getVelocitySettled()) MotionBlurReproject.render(target);
        } else if (blurHand) {
            MotionBlur.render(target);
        }
        *///?} elif =1.21.4 {
        /*RenderTarget target = this.minecraft.getMainRenderTarget();
        // hybrid falls back to phosphor over the whole frame here, so it always covers the hand
        boolean blurHand = PolyBlurConfig.INSTANCE.getBlurType() == 2 || PolyBlurConfig.INSTANCE.getBlurHand();
        if (!useMotion) {
            if (blurHand) PhosphorBlur.render(target, this.resourcePool);
        } else if (BlurSettings.getVelocityBuffer()) {
            if (blurHand && !WorldCamera.INSTANCE.getVelocitySettled()) MotionBlurReproject.render(target);
        } else if (blurHand) {
            MotionBlur.render(target, this.resourcePool);
        }
        *///?} elif =1.21.5 {
        /*if (useMotion && !BlurSettings.getVelocityBuffer()) MotionBlur.render(this.minecraft.getMainRenderTarget(), this.resourcePool);
        *///?}
    }

    //? if >=1.21.5 {
    @Inject(
            method = "render",
            //? if >=26.3 {
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel()V",
                    shift = At.Shift.AFTER
            )
            //?} else {
            /*at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V",
                    shift = At.Shift.AFTER
            )
            *///?}
    )
    //? if >=26.3 {
    private void polyblur$applyReprojectBlur(CallbackInfo ci) {
    //?} else {
    /*private void polyblur$applyReprojectBlur(DeltaTracker deltaTracker, boolean tick, CallbackInfo ci) {
    *///?}
        //~ if =1.8.9 'level' -> 'world', 'getConnection' -> 'getNetworkHandler'
        if (!PolyBlurConfig.INSTANCE.isEnabled() || this.minecraft.level == null || this.minecraft.getConnection() == null) {
            return;
        }
        int blurType = PolyBlurConfig.INSTANCE.getBlurType();
        //? if >=26.2 {
        RenderTarget target = this.mainRenderTarget;
        //?} elif >1.8.9 {
        /*RenderTarget target = this.minecraft.getMainRenderTarget();
        *///?} else {
        /*RenderTarget target = this.minecraft.getRenderTarget();
        *///?}
        if (blurType == 0) {
            if (PolyBlurConfig.INSTANCE.getBlurHand()) {
                PhosphorBlur.render(target, this.resourcePool);
            }
            return;
        }
        //? if >1.21.5 {
        if (blurType == 2) {
            HybridHandPhosphor.render(target);
            return;
        }
        //?}
        if (blurType != 1) return;
        if (!PolyBlurConfig.INSTANCE.getBlurHand()) return;
        if (BlurSettings.getVelocityBuffer()) {
            if (!WorldCamera.INSTANCE.getVelocitySettled()) {
                MotionBlurReproject.render(target);
            }
        }
        //? if >1.21.5 {
        else {
            MotionBlur.render(target, this.resourcePool);
        }
        //?}
    }
    //?}

    //? if >1.21.1 {
    @Inject(method = "render", at = @At("HEAD"))
    //? if >=26.3 {
    private void polyblur$stashResourcePool(CallbackInfo ci) {
    //?} else {
    /*private void polyblur$stashResourcePool(DeltaTracker deltaTracker, boolean tick, CallbackInfo ci) {
    *///?}
        //? if >1.21.5
        if (PolyBlurConfig.INSTANCE.isEnabled()) BlurPrewarm.run();
        ResourcePoolHolder.INSTANCE.setPool(this.resourcePool);
        //? if >=26.2 {
        ResourcePoolHolder.INSTANCE.setMainTarget(this.mainRenderTarget);
        //?} elif >1.8.9 {
        /*ResourcePoolHolder.INSTANCE.setMainTarget(this.minecraft.getMainRenderTarget());
        *///?} else {
        /*ResourcePoolHolder.INSTANCE.setMainTarget(this.minecraft.getRenderTarget());
        *///?}
    }
    //?}
}
