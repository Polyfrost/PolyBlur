package org.polyfrost.polyblur.client.blur.motion

//? if =1.8.9 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.render.PostPass
import org.polyfrost.polyblur.client.blur.phosphor.LegacyPasses
import org.polyfrost.polyblur.client.blur.phosphor.LegacyWorldTarget

object MotionBlur {
    private var pass: PostPass? = null
    private var loadFailed = false

    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        MotionVelocity.update(renderTarget.viewWidth, renderTarget.viewHeight)
        if (MotionVelocity.still) return
        val output = LegacyWorldTarget.ensure(renderTarget.width, renderTarget.height)
        val pass = getPass(renderTarget, output) ?: return renderTarget.bindWrite(true)
        val effect = pass.effect
        effect.getUniform("VelocityX")?.set(MotionVelocity.velX)
        effect.getUniform("VelocityY")?.set(MotionVelocity.velY)
        effect.getUniform("Samples")?.set(MotionVelocity.samples)
        effect.getUniform("Jitter")?.set(MotionVelocity.JITTER)
        LegacyPasses.run(pass)
        LegacyPasses.copy(output, renderTarget)
        LegacyPasses.restore(renderTarget)
    }

    @JvmStatic
    fun reload() {
        free()
        loadFailed = false
    }

    fun free() {
        pass?.close()
        pass = null
    }

    private fun getPass(renderTarget: RenderTarget, output: RenderTarget): PostPass? {
        if (loadFailed) return null
        pass?.let { if (it.inTarget === renderTarget && it.outTarget === output) return it }
        pass?.close()
        pass = LegacyPasses.create(
            "unity_motion_blur", renderTarget, output, "VelocityX", "VelocityY", "Samples", "Jitter"
        )
        loadFailed = pass == null
        return pass
    }
}
*///?}

//? if =1.21.1 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.shaders.Program
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import org.apache.logging.log4j.LogManager
import org.polyfrost.polyblur.client.blur.phosphor.location
import java.io.IOException

object MotionBlur {
    private val logger = LogManager.getLogger(MotionBlur::class.java)
    private val shaderLocation = location("minecraft", "shaders/post/unity_motion_blur.json")

    private var postChain: PostChain? = null
    private var loadFailed = false
    private var prevWidth = -1
    private var prevHeight = -1

    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        MotionVelocity.update(renderTarget.viewWidth, renderTarget.viewHeight)
        if (MotionVelocity.still) return
        val shader = getPostChain(renderTarget) ?: return
        shader.setUniform("VelocityX", MotionVelocity.velX)
        shader.setUniform("VelocityY", MotionVelocity.velY)
        shader.setUniform("Samples", MotionVelocity.samples)
        shader.setUniform("Jitter", MotionVelocity.JITTER)
        shader.process(0f)
    }

    @JvmStatic
    fun reload() {
        free()
        loadFailed = false
    }

    fun free() {
        postChain?.close()
        postChain = null
    }

    private fun getPostChain(renderTarget: RenderTarget): PostChain? {
        if (loadFailed) return null
        if (postChain != null && renderTarget.viewWidth == prevWidth && renderTarget.viewHeight == prevHeight) {
            return postChain
        }

        postChain?.close()
        postChain = null

        // vanilla keeps the shader cached when a chain fails to load, even after a reload
        Program.Type.FRAGMENT.programs.remove("unity_motion_blur")
        return try {
            val minecraft = Minecraft.getInstance()
            PostChain(minecraft.textureManager, minecraft.resourceManager, renderTarget, shaderLocation).also {
                it.resize(renderTarget.viewWidth, renderTarget.viewHeight)
                postChain = it
                prevWidth = renderTarget.viewWidth
                prevHeight = renderTarget.viewHeight
            }
        } catch (e: IOException) {
            logger.error("Could not load motion blur", e)
            loadFailed = true
            null
        } catch (e: JsonSyntaxException) {
            logger.error("Could not parse motion blur", e)
            loadFailed = true
            null
        }
    }
}
*///?}

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.renderpearl.api.pipeline.UniformType
import org.polyfrost.polyblur.PolyBlurConstants
import org.polyfrost.polyblur.client.blur.phosphor.FullscreenPass
import org.polyfrost.polyblur.client.blur.phosphor.InternalTargetTracker
import org.polyfrost.polyblur.client.blur.phosphor.RenderTargetTracker
import org.polyfrost.polyblur.client.blur.phosphor.location

//? if >=26.2 {
import com.mojang.renderpearl.api.pipeline.BindGroupLayout
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import java.util.Optional
//?} else {
/*import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexFormat
import java.util.OptionalInt
*///?}

//? if >=26.1 {
import com.mojang.renderpearl.api.pipeline.ColorTargetState
//?} else
//import com.mojang.blaze3d.platform.DepthTestFunction

//? if >=26.4
import net.minecraft.client.renderer.RenderPassLayouts
import org.polyfrost.polyblur.client.blur.phosphor.BlurSampler

object MotionBlur {
    private val pipeline by lazy {
        RenderPipeline.builder()
            .withLocation(location(PolyBlurConstants.ID, "unity_motion_blur_pipeline"))
            .withVertexShader("core/screentriangle")
            .withFragmentShader(location(PolyBlurConstants.ID, "post/unity_motion_blur"))
            //? if >=26.2 {
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withDepthStencilState(Optional.empty())
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withBindGroupLayout(
                BindGroupLayout.builder()
                    //? if >=26.3 {
                    .withUniform("DiffuseSampler", UniformType.COMBINED_IMAGE_SAMPLER)
                    //?} else {
                    /*.withSampler("DiffuseSampler")
                    *///?}
                    .withUniform("MotionBlurConfig", UniformType.UNIFORM_BUFFER)
                    .build()
            )
            //?}
            //? if >=1.21.10 && <26.2 {
            /*.withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
            *///?}
            //? if >=26.1 && <26.2 {
            /*.withColorTargetState(ColorTargetState.DEFAULT)
            *///?}
            //? if <26.1 {
            /*.withDepthWrite(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withColorWrite(true, true)
            *///?}
            //? if <26.2 {
            /*.withUniform("MotionBlurConfig", UniformType.UNIFORM_BUFFER)
            .withSampler("DiffuseSampler")
            *///?}
            .build()
    }

    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        if (!RenderTargetTracker.isAttachmentInSync(renderTarget)) return

        InternalTargetTracker.updateSize(renderTarget.width, renderTarget.height)

        val tempTarget = InternalTargetTracker.target ?: return

        MotionVelocity.update(renderTarget.width, renderTarget.height)
        if (MotionVelocity.still) return
        MotionBlurUniforms.upload(
            MotionVelocity.velX,
            MotionVelocity.velY,
            MotionVelocity.samples,
            MotionVelocity.JITTER
        )

        // all targets here are allocated with a color attachment
        RenderSystem.getDevice().createCommandEncoder().createRenderPass(
            { "PolyBlur/Motion" },
            //? if >=26.4
            RenderPassLayouts.COLOR_ONLY,
            checkNotNull(tempTarget.getColorTextureView()),
            //? if >=26.2 {
            Optional.empty()
            //?}
            //? if <26.2 {
            /*OptionalInt.empty()
            *///?}
        ).use { renderPass ->
            //? if >=26.3 {
            //~ if >=26.4 '(pipeline)' -> '(pipeline, renderPass.activeSubpass())'
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, renderPass.activeSubpass()))
            //?} else {
            /*renderPass.setPipeline(pipeline)
            *///?}

            //? if >=26.3 {
            renderPass.setUniform("DiffuseSampler", checkNotNull(renderTarget.getColorTextureView()), BlurSampler.linearClamp)
            //?} else {
            /*renderPass.bindTexture("DiffuseSampler", checkNotNull(renderTarget.getColorTextureView()), BlurSampler.linearClamp)
            *///?}

            renderPass.setUniform("MotionBlurConfig", MotionBlurUniforms.buffer)
            FullscreenPass.draw(renderPass)
        }

        RenderTargetTracker.blit(tempTarget, renderTarget)
    }
}
//?}
