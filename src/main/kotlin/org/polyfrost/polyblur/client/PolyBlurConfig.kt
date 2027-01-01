package org.polyfrost.polyblur.client

import org.polyfrost.oneconfig.api.config.v1.KtConfig
import org.polyfrost.polyblur.PolyBlurConstants

object PolyBlurConfig : KtConfig(
    id = "${PolyBlurConstants.ID}.json",
    title = PolyBlurConstants.NAME,
    category = Category.COMBAT,
    icon = "/assets/polyblur/polyblur_dark.svg"
) {
    var isEnabled by switch(def = true, name = "Enabled", description = "Turns PolyBlur on or off.")
    var blurType by dropdown(
        options = arrayOf("Trail", "Motion", "Mixed"),
        def = 2,
        name = "Blur Style",
        description = "Trail leaves a fading trail behind moving things. Motion blurs when the camera moves. Mixed uses Motion for the world and Trail for your hand."
    )
    var phosphorMode by dropdown(
        options = arrayOf("Bright", "Even", "Fading"),
        def = 2,
        name = "Trail Style",
        description = "How the trail looks and how long it stays."
    )
    var strength by slider(
        min = 1f,
        max = 10f,
        def = 3f,
        name = "Blur Strength",
        description = "How strong the blur is."
    )
    var handBlurStrength by slider(
        min = 1f,
        max = 10f,
        def = 5f,
        name = "Hand Blur Strength",
        description = "How strong the blur is on your held item in Mixed style."
    )
    var motionBlurSamples by slider(
        min = 4f,
        max = 32f,
        def = 16f,
        name = "Blur Quality",
        description = "Higher is smoother but lowers FPS."
    )

    var velocityBuffer by switch(
        def = true,
        name = "Accurate Blur",
        description = "More accurate blur, but a bit slower. Ignored while Iris shaders are on."
    )
    var translationParallax by switch(
        def = true,
        name = "Blur When Walking",
        description = "Also blurs when you walk around, not only when you turn the camera."
    )
    var blurHand by switch(
        def = true,
        name = "Blur Hand",
        description = "Blurs your held item along with the world."
    )

    init {
        hideIf(::phosphorMode) { blurType != 0 && blurType != 2 }
        hideIf(::blurHand) { blurType == 2 }
        hideIf(::handBlurStrength) { blurType != 2 }
        //? if =1.8.9 {
        /*hideIf(::velocityBuffer) { true }
        hideIf(::translationParallax) { true }
        *///?}
    }
}
