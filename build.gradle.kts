plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    oneconfig()
    modJson {
        onlyOn("ornithe") { accessWidener() }
    }
}

tasks.processResources {
    if (sc.current.project.endsWith("-ornithe")) {
        exclude(
            "assets/polyblur/shaders/**",
            "assets/minecraft/shaders/program/polyblur_*",
            "assets/minecraft/shaders/program/*_motion_blur.fsh",
            "assets/minecraft/shaders/**/phosphor_motion_blur.json",
        )
        filesMatching("assets/minecraft/shaders/program/*_glsl120.*") {
            name = name.replace("_glsl120", "")
        }
    } else {
        exclude("assets/minecraft/shaders/program/*_glsl120.*")
        exclude("assets/minecraft/shaders/**/phosphor_hand.json")
        if (sc.current.version != "1.21.1") {
            exclude("assets/minecraft/shaders/**")
        }
    }
}
