package org.polyfrost.polyblur.client.blur.phosphor

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.pipeline.RenderTarget

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.pipeline.UniformType
import org.polyfrost.polyblur.PolyBlurConstants
import org.polyfrost.polyblur.client.PolyBlurConfig
import org.polyfrost.polyblur.client.blur.PhosphorFeedback
import org.polyfrost.polyblur.client.blur.BlurPrewarm
// import org.polyfrost.polyblur.client.blur.BlurProfiler

//? if >=26.2 {
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import com.mojang.renderpearl.api.pipeline.BindGroupLayout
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

object HybridHandPhosphor {
    private val handStrength: Float
        get() = PhosphorFeedback.of(PhosphorBlur.phosphorMode, PolyBlurConfig.handBlurStrength)

    private val pipeline by lazy {
        RenderPipeline.builder()
            .withLocation(location(PolyBlurConstants.ID, "phosphor_hand_pipeline"))
            .withVertexShader("core/screentriangle")
            .withFragmentShader(location(PolyBlurConstants.ID, "post/phosphor_hand"))
            //? if >=26.2 {
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withDepthStencilState(Optional.empty())
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withBindGroupLayout(
                BindGroupLayout.builder()
                    //? if >=26.3 {
                    .withUniform("DiffuseSampler", UniformType.COMBINED_IMAGE_SAMPLER)
                    .withUniform("PrevSampler", UniformType.COMBINED_IMAGE_SAMPLER)
                    .withUniform("WorldSampler", UniformType.COMBINED_IMAGE_SAMPLER)
                    //?} else {
                    /*.withSampler("DiffuseSampler")
                    .withSampler("PrevSampler")
                    .withSampler("WorldSampler")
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
            .withSampler("WorldSampler")
            *///?}
            .build()
    }

    internal fun prewarm() = BlurPrewarm.compile(pipeline)

    @JvmStatic
    fun render(renderTarget: RenderTarget) =
        // BlurProfiler.section("hybrid.hand") { renderInner(renderTarget) }
        renderInner(renderTarget)

    private fun renderInner(renderTarget: RenderTarget) {
        if (BlurPrewarm.failed) return
        if (!RenderTargetTracker.isAttachmentInSync(renderTarget)) {
            RenderTargetTracker.requireBootstrap()
            return
        }

        RenderTargetTracker.ensureSize(renderTarget.width, renderTarget.height)

        val prevTarget = RenderTargetTracker.prevTarget
        if (prevTarget == null || RenderTargetTracker.needsBootstrap) {
            RenderTargetTracker.captureIntoPrevious(renderTarget)
            return
        }

        val worldTarget = WorldSnapshotTracker.snapshot
        if (worldTarget == null) {
            RenderTargetTracker.captureIntoPrevious(renderTarget)
            return
        }

        PhosphorBlurUniforms.upload(handStrength, PhosphorBlur.phosphorMode.toFloat())

        val tempTarget = RenderTargetTracker.writeTarget ?: return

        // all targets here are allocated with a color attachment
        RenderSystem.getDevice().createCommandEncoder().createRenderPass(
            { "PolyBlur/HybridHand" },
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
            renderPass.setUniform("PrevSampler", checkNotNull(prevTarget.getColorTextureView()), BlurSampler.linearClamp)
            renderPass.setUniform("WorldSampler", checkNotNull(worldTarget.getColorTextureView()), BlurSampler.linearClamp)
            //?} else {
            /*renderPass.bindTexture("DiffuseSampler", checkNotNull(renderTarget.getColorTextureView()), BlurSampler.linearClamp)
            renderPass.bindTexture("PrevSampler", checkNotNull(prevTarget.getColorTextureView()), BlurSampler.linearClamp)
            renderPass.bindTexture("WorldSampler", checkNotNull(worldTarget.getColorTextureView()), BlurSampler.linearClamp)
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

//? if =1.8.9 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import org.apache.logging.log4j.LogManager
import org.polyfrost.polyblur.client.PolyBlurConfig
import org.polyfrost.polyblur.client.blur.FrameClock
import org.polyfrost.polyblur.client.blur.PhosphorFeedback
import java.io.IOException

object HybridHandPhosphor {
    private val logger = LogManager.getLogger(HybridHandPhosphor::class.java)
    private val shaderLocation = location("minecraft", "shaders/post/phosphor_hand.json")

    private var postChain: PostChain? = null
    private var loadFailed = false
    private var prevWidth = -1
    private var prevHeight = -1
    private var lastFrame = -1L

    private val handStrength: Float
        get() = PhosphorFeedback.of(PhosphorBlur.phosphorMode, PolyBlurConfig.handBlurStrength)

    @JvmStatic
    fun snapshotWorld(renderTarget: RenderTarget) {
        getPostChain(renderTarget)?.processLegacy(0..0)
    }

    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        if (renderTarget.viewWidth != prevWidth || renderTarget.viewHeight != prevHeight) return
        val shader = postChain ?: return
        val bootstrap = FrameClock.frame != lastFrame + 1
        lastFrame = FrameClock.frame
        shader.setUniform("BlendFactor", if (bootstrap) 0f else handStrength)
        shader.setUniform("Mode", PhosphorBlur.phosphorMode.toFloat())
        val useDepth = renderTarget.useDepth
        renderTarget.useDepth = false
        try {
            shader.processLegacy(1..3)
        } finally {
            renderTarget.useDepth = useDepth
        }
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
            logger.error("Could not load hybrid hand blur", e)
            loadFailed = true
            null
        } catch (e: JsonSyntaxException) {
            logger.error("Could not parse hybrid hand blur", e)
            loadFailed = true
            null
        }
    }
}
*///?}
