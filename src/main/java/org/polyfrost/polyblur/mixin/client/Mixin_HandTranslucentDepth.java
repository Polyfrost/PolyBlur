package org.polyfrost.polyblur.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
//? if =1.8.9 {
/*import com.mojang.renderpearl.backend.opengl.GlStateManager;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.polyfrost.polyblur.client.PolyBlurConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.nio.ByteBuffer;
*///?} else
import net.minecraft.client.renderer.GameRenderer;

//~ if =1.8.9 'GameRenderer' -> 'ItemInHandRenderer'
@Mixin(GameRenderer.class)
public class Mixin_HandTranslucentDepth {
    //? if =1.8.9 {
    /*@Shadow @Final private ItemRenderer renderer;

    @Unique
    private static final ByteBuffer polyblur$colorMask = BufferUtils.createByteBuffer(16);

    @Inject(
            method = "render(Lnet/minecraft/entity/living/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/block/ModelTransformations$Type;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;depthMask(Z)V", ordinal = 1)
    )
    private void polyblur$writeTranslucentHandDepth(LivingEntity entity, ItemStack stack, ModelTransformations.Type type, CallbackInfo ci) {
        if (type != ModelTransformations.Type.FIRST_PERSON || !GLX.usePostProcess || !PolyBlurConfig.INSTANCE.isEnabled() || PolyBlurConfig.INSTANCE.getBlurType() != 2) {
            return;
        }

        GL11.glGetBoolean(GL11.GL_COLOR_WRITEMASK, polyblur$colorMask);
        GlStateManager.colorMask(false, false, false, false);
        GlStateManager.depthMask(true);
        this.renderer.renderItemInHand(stack, entity, type);
        GlStateManager.colorMask(polyblur$colorMask.get(0) != 0, polyblur$colorMask.get(1) != 0, polyblur$colorMask.get(2) != 0, polyblur$colorMask.get(3) != 0);
    }
    *///?}
}
