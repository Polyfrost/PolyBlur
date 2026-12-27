package org.polyfrost.polyblur.client.blur.accumulation

//? if =1.8.9 || =1.21.1 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import org.apache.logging.log4j.LogManager
import org.polyfrost.polyblur.client.blur.AccumulationFeedback
import org.polyfrost.polyblur.client.blur.FrameClock
import org.polyfrost.polyblur.client.blur.phosphor.location
import java.io.IOException
//? if =1.8.9 {
/*import org.polyfrost.polyblur.client.blur.phosphor.processLegacy
import org.polyfrost.polyblur.client.blur.phosphor.setUniform
*///?}

object AccumulationBlur {
    private val logger = LogManager.getLogger(AccumulationBlur::class.java)
    private val shaderLocation = location("minecraft", "shaders/post/accumulation_motion_blur.json")

    private var postChain: PostChain? = null
    private var prevWidth = -1
    private var prevHeight = -1
    private var lastFrame = -1L

    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        val shader = getPostChain(renderTarget) ?: return
        val continuous = FrameClock.frame == lastFrame + 1
        lastFrame = FrameClock.frame
        shader.setUniform("Feedback", if (continuous) AccumulationFeedback.of() else 0f)
        //? if =1.8.9 {
        /*shader.processLegacy()
        *///?} else {
        shader.process(0f)
        //?}
    }

    private fun getPostChain(renderTarget: RenderTarget): PostChain? {
        if (postChain != null && renderTarget.viewWidth == prevWidth && renderTarget.viewHeight == prevHeight) {
            return postChain
        }

        postChain?.close()
        postChain = null

        return try {
            val minecraft = Minecraft.getInstance()
            PostChain(minecraft.textureManager, minecraft.resourceManager, renderTarget, shaderLocation).also {
                it.resize(renderTarget.viewWidth, renderTarget.viewHeight)
                postChain = it
                lastFrame = -1L
                prevWidth = renderTarget.viewWidth
                prevHeight = renderTarget.viewHeight
            }
        } catch (e: IOException) {
            logger.error("Could not load accumulation blur", e)
            null
        } catch (e: JsonSyntaxException) {
            logger.error("Could not parse accumulation blur", e)
            null
        }
    }
}
*///?}

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.pipeline.UniformType
import org.polyfrost.polyblur.PolyBlurConstants
import org.polyfrost.polyblur.client.PolyBlurConfig
import org.polyfrost.polyblur.client.blur.AccumulationFeedback
import org.polyfrost.polyblur.client.blur.AccumulationMotion
import org.polyfrost.polyblur.client.blur.BlurPrewarm
import org.polyfrost.polyblur.client.blur.FrameClock
import org.polyfrost.polyblur.client.blur.phosphor.BlurSampler
import org.polyfrost.polyblur.client.blur.phosphor.FullscreenPass
import org.polyfrost.polyblur.client.blur.phosphor.PhosphorBlurUniforms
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

object AccumulationBlur {
    private val pipeline by lazy {
        RenderPipeline.builder()
            .withLocation(location(PolyBlurConstants.ID, "accumulation_motion_blur_pipeline"))
            .withVertexShader("core/screentriangle")
            .withFragmentShader(location(PolyBlurConstants.ID, "post/accumulation_motion_blur"))
            //? if >=26.2 {
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withDepthStencilState(Optional.empty())
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withBindGroupLayout(
                BindGroupLayout.builder()
                    //? if >=26.3 {
                    .withUniform("DiffuseSampler", UniformType.COMBINED_IMAGE_SAMPLER)
                    .withUniform("PrevSampler", UniformType.COMBINED_IMAGE_SAMPLER)
                    //?} else {
                    /*.withSampler("DiffuseSampler")
                    .withSampler("PrevSampler")
                    *///?}
                    .withUniform("BlurConfig", UniformType.UNIFORM_BUFFER)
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
            /*.withUniform("BlurConfig", UniformType.UNIFORM_BUFFER)
            .withSampler("DiffuseSampler")
            .withSampler("PrevSampler")
            *///?}
            .build()
    }

    private var lastFrame = -1L
    private var lastBlurType = -1

    internal fun prewarm() = BlurPrewarm.compile(pipeline)

    @JvmStatic
    fun render(renderTarget: RenderTarget) = renderInner(renderTarget)

    private fun renderInner(renderTarget: RenderTarget) {
        if (BlurPrewarm.failed) return
        if (lastBlurType != PolyBlurConfig.blurType) {
            lastBlurType = PolyBlurConfig.blurType
            lastFrame = -1L
            AccumulationMotion.reset()
            RenderTargetTracker.requireBootstrap()
        }
        if (!RenderTargetTracker.isAttachmentInSync(renderTarget)) {
            RenderTargetTracker.requireBootstrap()
            return
        }

        RenderTargetTracker.ensureSize(renderTarget.width, renderTarget.height)

        if (FrameClock.frame != lastFrame + 1 || RenderTargetTracker.needsBootstrap) {
            lastFrame = FrameClock.frame
            RenderTargetTracker.captureIntoPrevious(renderTarget)
            return
        }
        lastFrame = FrameClock.frame

        PhosphorBlurUniforms.upload(AccumulationFeedback.of(), 0f)
        val tempTarget = RenderTargetTracker.writeTarget ?: return

        // all targets here are allocated with a color attachment
        RenderSystem.getDevice().createCommandEncoder().createRenderPass(
            { "PolyBlur/Accumulation" },
            //? if >=26.4
            RenderPassLayouts.COLOR_ONLY,
            checkNotNull(tempTarget.getColorTextureView()),
            //? if >=26.2 {
            Optional.empty()
            //?} else {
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
            //? if >=26.3 {
            renderPass.setUniform("PrevSampler", checkNotNull(RenderTargetTracker.prevTarget?.getColorTextureView()), BlurSampler.linearClamp)
            //?} else {
            /*renderPass.bindTexture("PrevSampler", checkNotNull(RenderTargetTracker.prevTarget?.getColorTextureView()), BlurSampler.linearClamp)
            *///?}

            renderPass.setUniform("BlurConfig", PhosphorBlurUniforms.buffer)
            FullscreenPass.draw(renderPass)
        }

        if (RenderTargetTracker.blit(tempTarget, renderTarget)) {
            RenderTargetTracker.swap()
        } else {
            RenderTargetTracker.requireBootstrap()
        }
    }
}
//?}
