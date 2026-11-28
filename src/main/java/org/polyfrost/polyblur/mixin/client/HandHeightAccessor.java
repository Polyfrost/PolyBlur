package org.polyfrost.polyblur.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
//? if >1.21.5 {
import org.spongepowered.asm.mixin.gen.Accessor;
//?}
//? if >=26.3 {
import net.minecraft.client.player.FirstPersonHandsAndItems;
//?} elif >1.21.5 {
/*import net.minecraft.client.renderer.ItemInHandRenderer;
*///?} else {
/*import net.minecraft.client.Minecraft;
*///?}

// below 1.21.6 hybrid mode has no hand-only pass, so nothing reads these
//? if >=26.3 {
@Mixin(FirstPersonHandsAndItems.class)
//?} elif >1.21.5 {
/*@Mixin(ItemInHandRenderer.class)
*///?} else {
/*@Mixin(Minecraft.class)
*///?}
public interface HandHeightAccessor {
    //? if >1.21.5 {
    @Accessor("mainHandHeight")
    float polyblur_mainHandHeight();

    @Accessor("oMainHandHeight")
    float polyblur_oMainHandHeight();

    @Accessor("offHandHeight")
    float polyblur_offHandHeight();

    @Accessor("oOffHandHeight")
    float polyblur_oOffHandHeight();
    //?}
}
