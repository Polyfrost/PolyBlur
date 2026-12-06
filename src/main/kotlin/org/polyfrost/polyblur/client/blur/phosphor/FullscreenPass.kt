package org.polyfrost.polyblur.client.blur.phosphor

//? if >1.21.5 {
import com.mojang.renderpearl.api.commands.RenderPass

object FullscreenPass {
    fun draw(renderPass: RenderPass) {
        //? if >=1.21.10 && <26.2 {
        /*renderPass.draw(0, 3)
        *///?}
        //? if >=26.2 {
        renderPass.draw(3, 1, 0, 0)
        //?}
    }
}
//?}
