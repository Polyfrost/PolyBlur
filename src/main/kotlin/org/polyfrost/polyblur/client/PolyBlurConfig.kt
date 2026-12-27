package org.polyfrost.polyblur.client

import org.polyfrost.oneconfig.api.config.v1.KtConfig
import org.polyfrost.polyblur.PolyBlurConstants

object PolyBlurConfig : KtConfig(
    id = "${PolyBlurConstants.ID}.json",
    title = PolyBlurConstants.NAME,
    category = Category.COMBAT,
    icon = "/assets/polyblur/polyblur_dark.svg"
) {
    var isEnabled by switch(def = true, name = "polyblur.config.enabled", description = "polyblur.config.enabled.description")
    var blurType by dropdown(
        options = arrayOf("polyblur.config.blur-type.option.phosphor", "polyblur.config.blur-type.option.unity", "polyblur.config.blur-type.option.hybrid"),
        def = 2,
        name = "polyblur.config.blur-type",
        description = "polyblur.config.blur-type.description"
    )
    var phosphorMode by dropdown(
        options = arrayOf("polyblur.config.phosphor-mode.option.weighted-max", "polyblur.config.phosphor-mode.option.linear-mix", "polyblur.config.phosphor-mode.option.alpha-decay"),
        def = 2,
        name = "polyblur.config.phosphor-mode",
        description = "polyblur.config.phosphor-mode.description"
    )
    var strength by slider(
        min = 1f,
        max = 10f,
        def = 3f,
        name = "polyblur.config.strength",
        description = "polyblur.config.strength.description"
    )
    var handBlurStrength by slider(
        min = 1f,
        max = 10f,
        def = 5f,
        name = "polyblur.config.hand-blur-strength",
        description = "polyblur.config.hand-blur-strength.description"
    )
    var motionBlurSamples by slider(
        min = 4f,
        max = 32f,
        def = 16f,
        name = "polyblur.config.motion-blur-samples",
        description = "polyblur.config.motion-blur-samples.description"
    )

    var velocityBuffer by switch(
        def = true,
        name = "polyblur.config.velocity-buffer",
        description = "polyblur.config.velocity-buffer.description"
    )
    var translationParallax by switch(
        def = true,
        name = "polyblur.config.translation-parallax",
        description = "polyblur.config.translation-parallax.description"
    )
    var blurHand by switch(
        def = true,
        name = "polyblur.config.blur-hand",
        description = "polyblur.config.blur-hand.description"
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
