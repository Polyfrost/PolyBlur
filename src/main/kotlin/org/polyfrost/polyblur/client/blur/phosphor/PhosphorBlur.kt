package org.polyfrost.polyblur.client.blur.phosphor
//? if =1.21.1 || =1.8.9 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.pipeline.RenderTarget
//? if =1.21.1
//import com.mojang.blaze3d.shaders.Program
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import org.apache.logging.log4j.LogManager
import org.polyfrost.polyblur.client.PolyBlurConfig
import org.polyfrost.polyblur.client.blur.PhosphorFeedback
import java.io.IOException
//? if =1.8.9 {
/*import com.mojang.renderpearl.backend.opengl.GlStateManager
import net.minecraft.client.render.platform.GLX
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL13
import org.lwjgl.opengl.GL14
import org.polyfrost.polyblur.client.blur.FrameClock
import org.polyfrost.polyblur.mixin.client.PostChainAccessor
import org.polyfrost.polyblur.client.blur.phosphor.FPSdependentRatioCalculator
*///?}

//? if =1.8.9 {
/*object PhosphorBlur {
    private val ratioCalculator = FPSdependentRatioCalculator(PolyBlurConfig.calibrationFPS)
    private var previous: RenderTarget? = null
    private var lastFrame = -1L

    @JvmStatic
    val phosphorMode: Int
        get() = PolyBlurConfig.phosphorMode

    @JvmStatic
    val currentStrength: Float
        get() = PhosphorFeedback.of(phosphorMode, PolyBlurConfig.strength)
    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        val width = renderTarget.viewWidth
        val height = renderTarget.viewHeight
        val resized = previous.let { it == null || it.viewWidth != width || it.viewHeight != height }
        if (resized) {
            previous?.destroyBuffers()
            previous = RenderTarget(width, height, false)
        }
        val prev = previous!!
        val continuous = !resized && FrameClock.frame - lastFrame in 0..1
        lastFrame = FrameClock.frame

        renderTarget.bindWrite(true)
        val feedback = if (continuous) {
            if (PolyBlurConfig.phosphorMode == 3) {
                ratioCalculator.calculateFromConfig().toFloat().coerceIn(0f, 0.99f)
            } else {
                currentStrength.coerceIn(0f, 0.99f)
            }
        } else {
            0f
        }
        blendPrevious(prev, feedback)
        GlStateManager.bindTexture(prev.colorTextureId)
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height)
    }

    fun free() {
        previous?.destroyBuffers()
        previous = null
    }

    // also runs on restart frames with no feedback, so main always ends up with alpha 1 like the post chain left it
    private fun blendPrevious(prev: RenderTarget, feedback: Float) {
        for (unit in MAX_SAMPLER_UNIT downTo 1) {
            GlStateManager.activeTexture(GLX.GL_TEXTURE0 + unit)
            GlStateManager.disableTexture()
        }
        GlStateManager.activeTexture(GLX.GL_TEXTURE0)
        GlStateManager.enableTexture()
        GlStateManager.bindTexture(prev.colorTextureId)
        GlStateManager.colorMask(true, true, true, true)
        GlStateManager.disableDepthTest()
        GlStateManager.depthMask(false)
        GlStateManager.disableAlphaTest()
        GlStateManager.disableLighting()
        GlStateManager.enableBlend()
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL13.GL_COMBINE)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_COMBINE_RGB, GL11.GL_MODULATE)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE0_RGB, GL11.GL_TEXTURE)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE1_RGB, GL13.GL_PRIMARY_COLOR)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND0_RGB, GL11.GL_SRC_COLOR)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND1_RGB, GL11.GL_SRC_COLOR)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_COMBINE_ALPHA, GL11.GL_REPLACE)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE0_ALPHA, GL13.GL_PRIMARY_COLOR)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND0_ALPHA, GL11.GL_SRC_ALPHA)
        GL14.glBlendEquation(if (phosphorMode == 0) GL14.GL_MAX else GL14.GL_FUNC_ADD)
        if (phosphorMode == 0) {
            GlStateManager.color4f(feedback, feedback, feedback, 1f)
        } else {
            GlStateManager.color4f(1f, 1f, 1f, 1f)
            GL14.glBlendColor(0f, 0f, 0f, if (phosphorMode == 2) minOf(0.675f, feedback * 0.95f) else feedback)
            GlStateManager.blendFuncSeparate(
                GL14.GL_CONSTANT_ALPHA, GL14.GL_ONE_MINUS_CONSTANT_ALPHA, GL11.GL_ONE, GL11.GL_ZERO
            )
        }
        for (mode in MATRIX_MODES) {
            GlStateManager.matrixMode(mode)
            GlStateManager.pushMatrix()
            GlStateManager.loadIdentity()
        }

        GL11.glBegin(GL11.GL_QUADS)
        GL11.glTexCoord2f(0f, 0f); GL11.glVertex2f(-1f, -1f)
        GL11.glTexCoord2f(1f, 0f); GL11.glVertex2f(1f, -1f)
        GL11.glTexCoord2f(1f, 1f); GL11.glVertex2f(1f, 1f)
        GL11.glTexCoord2f(0f, 1f); GL11.glVertex2f(-1f, 1f)
        GL11.glEnd()

        for (mode in MATRIX_MODES.reversedArray()) {
            GlStateManager.matrixMode(mode)
            GlStateManager.popMatrix()
        }
        GlStateManager.matrixMode(GL11.GL_MODELVIEW)
        GL14.glBlendEquation(GL14.GL_FUNC_ADD)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_COMBINE_ALPHA, GL11.GL_MODULATE)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE0_ALPHA, GL11.GL_TEXTURE)
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE)
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
        GlStateManager.color4f(1f, 1f, 1f, 1f)
        GlStateManager.disableBlend()
        GlStateManager.enableAlphaTest()
        GlStateManager.depthMask(true)
        GlStateManager.enableDepthTest()
        GlStateManager.colorMask(true, true, true, true)
    }

    private val MATRIX_MODES = intArrayOf(GL11.GL_TEXTURE, GL11.GL_PROJECTION, GL11.GL_MODELVIEW)
}
*///?} else {
object PhosphorBlur {
    private val logger = LogManager.getLogger(PhosphorBlur::class.java)
    private val shaderLocation = location("minecraft", "shaders/post/phosphor_motion_blur.json")

    private var postChain: PostChain? = null
    private var loadFailed = false
    private var bootstrap = false
    private var prevWidth = -1
    private var prevHeight = -1

    @JvmStatic
    val phosphorMode: Int
        get() = PolyBlurConfig.phosphorMode

    @JvmStatic
    val currentStrength: Float
        get() = PhosphorFeedback.of(phosphorMode, PolyBlurConfig.strength)

    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        val shader = getPostChain(renderTarget) ?: return
        // a new chain has no previous frame yet, and blending with black would darken the screen
        shader.setUniform("BlendFactor", if (bootstrap) 0f else currentStrength)
        bootstrap = false
        shader.setUniform("Mode", phosphorMode.toFloat())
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
        Program.Type.FRAGMENT.programs.remove("phosphor_motion_blur")
        return try {
            val minecraft = Minecraft.getInstance()
            PostChain(minecraft.textureManager, minecraft.resourceManager, renderTarget, shaderLocation).also {
                it.resize(renderTarget.viewWidth, renderTarget.viewHeight)
                postChain = it
                bootstrap = true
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
//?}

//? if =1.8.9 {
/*fun PostChain.setUniform(name: String, value: Float) {
    for (pass in (this as PostChainAccessor).passes) {
        pass.effect.getUniform(name)?.set(value)
    }
}

private const val MAX_SAMPLER_UNIT = 2

fun PostChain.processLegacy(passes: IntRange? = null) {
    GlStateManager.matrixMode(GL11.GL_TEXTURE)
    GlStateManager.pushMatrix()
    GlStateManager.loadIdentity()
    if (passes == null) process(0f) else (this as PostChainAccessor).passes.slice(passes).forEach { it.process(0f) }
    GlStateManager.popMatrix()
    GlStateManager.matrixMode(GL11.GL_MODELVIEW)
    for (unit in MAX_SAMPLER_UNIT downTo 1) {
        GlStateManager.activeTexture(GLX.GL_TEXTURE0 + unit)
        GlStateManager.disableTexture()
    }
    GlStateManager.activeTexture(GLX.GL_TEXTURE0)
    GlStateManager.enableTexture()
    GlStateManager.color4f(1f, 1f, 1f, 1f)
    GlStateManager.disableBlend()
    GlStateManager.enableDepthTest()
    GlStateManager.enableAlphaTest()
    Minecraft.getInstance().renderTarget.bindWrite(true)
}
*///?}
*///?}

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.resource.CrossFrameResourcePool
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.renderpearl.api.pipeline.UniformType
import org.polyfrost.polyblur.PolyBlurConstants
import org.polyfrost.polyblur.client.PolyBlurConfig
import org.polyfrost.polyblur.client.blur.PhosphorFeedback
import org.polyfrost.polyblur.client.blur.BlurPrewarm
// import org.polyfrost.polyblur.client.blur.BlurProfiler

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

object PhosphorBlur {
    private val pipeline by lazy {
        RenderPipeline.builder()
            .withLocation(location(PolyBlurConstants.ID, "phosphor_motion_blur_pipeline"))
            .withVertexShader("core/screentriangle")
            .withFragmentShader(location(PolyBlurConstants.ID, "post/phosphor_motion_blur"))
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

    @JvmStatic
    val phosphorMode: Int
        get() = PolyBlurConfig.phosphorMode

    @JvmStatic
    val currentStrength: Float
        get() = PhosphorFeedback.of(phosphorMode, PolyBlurConfig.strength)

    internal fun prewarm() = BlurPrewarm.compile(pipeline)

    @JvmStatic
    // the pool is only used by the 1.21.4/1.21.5 variants, kept so the mixin call sites stay shared
    @Suppress("UNUSED_PARAMETER")
    fun render(renderTarget: RenderTarget, resourcePool: CrossFrameResourcePool) =
        // BlurProfiler.section("phosphor") { renderInner(renderTarget) }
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

        PhosphorBlurUniforms.upload(currentStrength, phosphorMode.toFloat())

        val tempTarget = RenderTargetTracker.writeTarget ?: return

        // all targets here are allocated with a color attachment
        RenderSystem.getDevice().createCommandEncoder().createRenderPass(
            { "PolyBlur/Phosphor" },
            //? if >=26.4
            RenderPassLayouts.COLOR_ONLY,
            tempTarget.getColorTextureView()!!,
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
            renderPass.setUniform("DiffuseSampler", renderTarget.getColorTextureView()!!, BlurSampler.linearClamp)
            //?} else {
            /*renderPass.bindTexture("DiffuseSampler", renderTarget.getColorTextureView()!!, BlurSampler.linearClamp)
            *///?}
            //? if >=26.3 {
            renderPass.setUniform("PrevSampler", prevTarget.getColorTextureView()!!, BlurSampler.linearClamp)
            //?} else {
            /*renderPass.bindTexture("PrevSampler", prevTarget.getColorTextureView()!!, BlurSampler.linearClamp)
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
