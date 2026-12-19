plugins {
    id("dev.kikugie.stonecutter")
    id("org.polyfrost.mod.root")
}

stonecutter active "26.4-fabric" /* [SC] DO NOT EDIT */

polyfrost {
    format { ratchetFrom = "origin/main" }
}

stonecutter parameters {
    // shaders only used on targets below 1.21.9 have no directives and must keep #version 150
    files.exclude("assets/minecraft/shaders/**")
    replacements {
        // vanilla raised its GLSL version to 330 in 1.21.9
        string(eval(current.version, ">=1.21.10")) {
            replace("#version 150", "#version 330")
        }
        string(eval(current.version, "= 1.8.9")) {
            replace("com.mojang.blaze3d.platform.GlStateManager", "net.minecraft.client.render.platform.GlStateManager")
        }
        string(eval(current.version, ">= 26.3")) {
            replace("com.mojang.blaze3d.GpuFormat", "com.mojang.renderpearl.api.GpuFormat")
            replace("com.mojang.blaze3d.PrimitiveTopology", "com.mojang.renderpearl.api.pipeline.PrimitiveTopology")
            replace("com.mojang.blaze3d.buffers.GpuBuffer", "com.mojang.renderpearl.api.buffers.GpuBuffer")
            replace("com.mojang.blaze3d.pipeline.BindGroupLayout", "com.mojang.renderpearl.api.pipeline.BindGroupLayout")
            replace("com.mojang.blaze3d.pipeline.ColorTargetState", "com.mojang.renderpearl.api.pipeline.ColorTargetState")
            replace("com.mojang.blaze3d.pipeline.DepthStencilState", "com.mojang.renderpearl.api.pipeline.DepthStencilState")
            replace("com.mojang.blaze3d.platform.CompareOp", "com.mojang.renderpearl.api.pipeline.CompareOp")
            replace("com.mojang.blaze3d.platform.GlStateManager", "com.mojang.renderpearl.backend.opengl.GlStateManager")
            replace("com.mojang.blaze3d.shaders.UniformType", "com.mojang.renderpearl.api.pipeline.UniformType")
            replace("com.mojang.blaze3d.systems.RenderPass", "com.mojang.renderpearl.api.commands.RenderPass")
            replace("com.mojang.blaze3d.textures.AddressMode", "com.mojang.renderpearl.api.textures.AddressMode")
            replace("com.mojang.blaze3d.textures.FilterMode", "com.mojang.renderpearl.api.textures.FilterMode")
            replace("com.mojang.blaze3d.textures.GpuSampler", "com.mojang.renderpearl.api.textures.GpuSampler")
        }
        // 26.4 moved these back to blaze3d
        string(eval(current.version, "=26.3")) {
            replace("com.mojang.blaze3d.pipeline.RenderPipeline", "com.mojang.renderpearl.api.pipeline.RenderPipeline")
            replace("com.mojang.blaze3d.vertex.VertexFormat", "com.mojang.renderpearl.api.vertex.VertexFormat")
        }
        string(eval(current.version, ">=26.4")) {
            replace("\"core/screenquad\"", "\"core/screentriangle\"")
        }
    }
}
