package org.polyfrost.polyblur.mixin.client;

//? if >1.8.9
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import com.mojang.blaze3d.pipeline.RenderTarget;
//? if >1.8.9 && <1.21.11
//import com.mojang.blaze3d.systems.RenderSystem;
//? if >1.21.1 && <26.2 {
/*import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
*///?}
//? if =1.8.9
//import net.minecraft.client.render.platform.GLX;
import org.polyfrost.polyblur.client.PolyBlurConfig;
import org.polyfrost.polyblur.client.blur.BlurTargets;
import org.polyfrost.polyblur.client.blur.FrameClock;
//? if >1.21.5
import org.polyfrost.polyblur.client.blur.BlurPrewarm;
import org.polyfrost.polyblur.client.blur.BlurSettings;
import org.polyfrost.polyblur.client.blur.phosphor.PhosphorBlur;
//? if =1.21.1 {
/*import org.polyfrost.polyblur.client.blur.phosphor.LegacyProgram;
import org.polyfrost.polyblur.client.blur.motion.VelocityTarget;
*///?}
//? if >1.21.5 || =1.8.9
import org.polyfrost.polyblur.client.blur.phosphor.HybridHandPhosphor;
import org.polyfrost.polyblur.client.blur.motion.MotionBlur;
//? if >1.21.1
import org.polyfrost.polyblur.client.blur.motion.MainTargetHolder;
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
    @Shadow
    private Minecraft minecraft;
    //? if >=26.2
    @Shadow @Final private RenderTarget mainRenderTarget;
    //? if >1.21.1 && <26.2 {
    /*@Shadow @Final private FeatureRenderDispatcher featureRenderDispatcher;
    @Shadow @Final private RenderBuffers renderBuffers;
    *///?}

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
        boolean active = PolyBlurConfig.INSTANCE.isEnabled() && this.minecraft.level != null;
        BlurTargets.onBlurType(active ? PolyBlurConfig.INSTANCE.getBlurType() : BlurTargets.NONE);
    }

    //? if <=1.21.1 {
    /*//~ if =1.8.9 '"reloadShaders"' -> '"reload"'
    @Inject(method = "reloadShaders", at = @At("HEAD"))
    private void polyblur$dropOutdatedShaders(CallbackInfo ci) {
        MotionBlur.reload();
        //? if =1.8.9 {
        /^HybridHandPhosphor.reload();
        ^///?} else {
        /^PhosphorBlur.reload();
        LegacyProgram.free();
        VelocityTarget.free();
        ^///?}
    }
    *///?}

    @Inject(
            //~ if =1.8.9 '"render"' -> '"render(FJ)V"'
            method = "render",
            //? if =1.8.9 {
            /*at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderWorld(FJ)V",
                    shift = At.Shift.AFTER
            )
            *///?} elif =1.21.1 {
            /*at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V",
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
        if (!PolyBlurConfig.INSTANCE.isEnabled() || this.minecraft.level == null || this.minecraft.getConnection() == null) {
            return;
        }

        //? if >1.8.9 && <1.21.11
        //RenderSystem.resetTextureMatrix();
        //? if <=1.21.1
        //boolean useMotion = PolyBlurConfig.INSTANCE.getBlurType() == 1;
        //? if =1.8.9 {
        /*if (!GLX.usePostProcess) return;
        RenderTarget target = this.minecraft.getMainRenderTarget();
        if (PolyBlurConfig.INSTANCE.getBlurType() != 2 && PolyBlurConfig.INSTANCE.getBlurHand()) {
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
        if (!PolyBlurConfig.INSTANCE.isEnabled() || this.minecraft.level == null || this.minecraft.getConnection() == null) {
            return;
        }
        int blurType = PolyBlurConfig.INSTANCE.getBlurType();
        //? if >=26.2 {
        RenderTarget target = this.mainRenderTarget;
        //?} else {
        /*RenderTarget target = this.minecraft.getMainRenderTarget();
        *///?}
        if (blurType == 0) {
            if (PolyBlurConfig.INSTANCE.getBlurHand()) {
                PhosphorBlur.render(target);
            }
            return;
        }
        if (blurType != 1) return;
        if (!PolyBlurConfig.INSTANCE.getBlurHand()) return;
        if (BlurSettings.getVelocityBuffer()) {
            if (!WorldCamera.INSTANCE.getVelocitySettled()) {
                MotionBlurReproject.render(target);
            }
        } else {
            MotionBlur.render(target);
        }
    }

    @Inject(
            //? if >=26.3 {
            method = "render3dHud",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lcom/mojang/renderpearl/api/textures/GpuTextureView;)V",
                    shift = At.Shift.AFTER
            )
            //?} elif >=26.2 {
            /*method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(Lnet/minecraft/client/renderer/state/level/CameraRenderState;FLorg/joml/Matrix4fc;)V",
                    shift = At.Shift.AFTER
            )
            *///?} else {
            /*method = "renderLevel",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V",
                    args = "ldc=screenEffects"
            )
            *///?}
    )
    private void polyblur$applyHybridHandBlur(CallbackInfo ci) {
        if (PolyBlurConfig.INSTANCE.getBlurType() != 2 || !PolyBlurConfig.INSTANCE.isEnabled() || this.minecraft.level == null || this.minecraft.getConnection() == null) {
            return;
        }
        //? if >=26.2 {
        if (this.minecraft.gameRenderer.mainCamera().isPanoramicMode()) return;
        HybridHandPhosphor.render(this.mainRenderTarget);
        //?} elif >=26.1 {
        /*if (this.minecraft.gameRenderer.getMainCamera().isPanoramicMode()) return;
        this.featureRenderDispatcher.renderAllFeatures();
        this.renderBuffers.bufferSource().endBatch();
        HybridHandPhosphor.render(this.minecraft.getMainRenderTarget());
        *///?} else {
        /*if (this.minecraft.gameRenderer.isPanoramicMode()) return;
        this.featureRenderDispatcher.renderAllFeatures();
        this.renderBuffers.bufferSource().endBatch();
        HybridHandPhosphor.render(this.minecraft.getMainRenderTarget());
        *///?}
    }
    //?}

    //? if >1.21.1 {
    @Inject(method = "render", at = @At("HEAD"))
    //? if >=26.3 {
    private void polyblur$stashMainTarget(CallbackInfo ci) {
    //?} else {
    /*private void polyblur$stashMainTarget(DeltaTracker deltaTracker, boolean tick, CallbackInfo ci) {
    *///?}
        if (PolyBlurConfig.INSTANCE.isEnabled()) BlurPrewarm.run();
        //? if >=26.2 {
        MainTargetHolder.INSTANCE.setMainTarget(this.mainRenderTarget);
        //?} else {
        /*MainTargetHolder.INSTANCE.setMainTarget(this.minecraft.getMainRenderTarget());
        *///?}
    }
    //?}
}
