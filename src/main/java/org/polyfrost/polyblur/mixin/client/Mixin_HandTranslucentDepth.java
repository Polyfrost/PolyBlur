package org.polyfrost.polyblur.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
//? if =1.8.9 {
/*import com.mojang.renderpearl.backend.opengl.GlStateManager;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.resource.model.ModelTransformations;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.polyfrost.polyblur.client.PolyBlurConfig;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?} else
import net.minecraft.client.renderer.GameRenderer;

//~ if =1.8.9 'GameRenderer' -> 'ItemInHandRenderer'
@Mixin(GameRenderer.class)
public class Mixin_HandTranslucentDepth {
    //? if =1.8.9 {
    /*// always passing the depth test keeps the vanilla look, where the inner slime cube shows through the outer one
    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/resource/model/ModelTransformations$Type;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;depthMask(Z)V", ordinal = 0, shift = At.Shift.AFTER)
    )
    private void polyblur$writeTranslucentHandDepth(LivingEntity entity, ItemStack stack, ModelTransformations.Type type, CallbackInfo ci) {
        if (polyblur$writesDepth(stack, type)) {
            GlStateManager.depthMask(true);
            GlStateManager.depthFunc(GL11.GL_ALWAYS);
            GL11.glDepthRange(0.95, 1.0);
        }
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/resource/model/ModelTransformations$Type;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;depthMask(Z)V", ordinal = 1)
    )
    private void polyblur$restoreDepthFunc(LivingEntity entity, ItemStack stack, ModelTransformations.Type type, CallbackInfo ci) {
        if (polyblur$writesDepth(stack, type)) {
            GlStateManager.depthFunc(GL11.GL_LEQUAL);
            GL11.glDepthRange(0.0, 1.0);
        }
    }

    @Unique
    private static boolean polyblur$writesDepth(ItemStack stack, ModelTransformations.Type type) {
        return type == ModelTransformations.Type.FIRST_PERSON && !stack.hasEnchantmentGlint()
                && GLX.useFbo() && GLX.usePostProcess && PolyBlurConfig.INSTANCE.isEnabled() && PolyBlurConfig.INSTANCE.getBlurType() == 2;
    }
    *///?}
}
