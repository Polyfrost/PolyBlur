package org.polyfrost.polyblur.client.blur.phosphor

//? if =1.21.1 || =1.8.9 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import org.apache.logging.log4j.LogManager
import org.polyfrost.polyblur.client.PolyBlurConfig
import org.polyfrost.polyblur.client.blur.FrameClock
import org.polyfrost.polyblur.client.blur.PhosphorFeedback
import java.io.IOException
//? if =1.8.9 {
/*import com.mojang.renderpearl.backend.opengl.GlStateManager
import net.minecraft.client.render.Effect
import net.minecraft.client.render.platform.GLX
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL14
*///?}

//? if =1.8.9 {
/*object PhosphorBlur {
    private val logger = LogManager.getLogger(PhosphorBlur::class.java)
    private var previous: RenderTarget? = null
    private var lastFrame = -1L
    private val effect by lazy {
        try {
            Effect(Minecraft.getInstance().resourceManager, "phosphor_motion_blur")
        } catch (e: IOException) {
            logger.error("Could not load motion blur", e)
            null
        } catch (e: JsonSyntaxException) {
            logger.error("Could not parse motion blur", e)
            null
        }
    }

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
        val prev = checkNotNull(previous)
        val continuous = !resized && FrameClock.frame - lastFrame in 0..1
        lastFrame = FrameClock.frame

        renderTarget.bindWrite(true)
        blendPrevious(prev, if (continuous) currentStrength else 0f)
        GlStateManager.bindTexture(prev.colorTextureId)
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height)
    }

    // also runs on restart frames with no feedback, so main always ends up with alpha 1 like the post chain left it
    private fun blendPrevious(prev: RenderTarget, feedback: Float) {
        val effect = effect ?: return
        for (unit in MAX_SAMPLER_UNIT downTo 1) {
            GlStateManager.activeTexture(GLX.GL_TEXTURE0 + unit)
            GlStateManager.disableTexture()
        }
        effect.setSampler("PrevSampler", prev)
        effect.safeGetUniform("InSize").set(prev.width.toFloat(), prev.height.toFloat())
        effect.safeGetUniform("BlendFactor").set(feedback)
        effect.safeGetUniform("Mode").set(phosphorMode.toFloat())
        effect.safeGetUniform("DitherPhase").set(FrameClock.ditherPhase)
        effect.apply()
        GlStateManager.colorMask(true, true, true, true)
        GlStateManager.disableDepthTest()
        GlStateManager.depthMask(false)
        GlStateManager.disableAlphaTest()
        GlStateManager.disableLighting()
        GlStateManager.enableBlend()
        GL14.glBlendEquation(if (phosphorMode == 0) GL14.GL_MAX else GL14.GL_FUNC_ADD)
        if (phosphorMode != 0) {
            GL14.glBlendColor(0f, 0f, 0f, feedback)
            GlStateManager.blendFuncSeparate(
                GL14.GL_CONSTANT_ALPHA, GL14.GL_ONE_MINUS_CONSTANT_ALPHA, GL11.GL_ONE, GL11.GL_ZERO
            )
        }

        GL11.glBegin(GL11.GL_QUADS)
        GL11.glVertex2f(-1f, -1f)
        GL11.glVertex2f(1f, -1f)
        GL11.glVertex2f(1f, 1f)
        GL11.glVertex2f(-1f, 1f)
        GL11.glEnd()

        effect.clear()
        GlStateManager.enableTexture()
        GL14.glBlendEquation(GL14.GL_FUNC_ADD)
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
        GlStateManager.color4f(1f, 1f, 1f, 1f)
        GlStateManager.disableBlend()
        GlStateManager.enableAlphaTest()
        GlStateManager.depthMask(true)
        GlStateManager.enableDepthTest()
        GlStateManager.colorMask(true, true, true, true)
    }
}
*///?} else {
object PhosphorBlur {
    private val logger = LogManager.getLogger(PhosphorBlur::class.java)
    private val shaderLocation = location("minecraft", "shaders/post/phosphor_motion_blur.json")

    private var postChain: PostChain? = null
    private var prevWidth = -1
    private var prevHeight = -1
    private var lastFrame = -1L

    @JvmStatic
    val phosphorMode: Int
        get() = PolyBlurConfig.phosphorMode

    @JvmStatic
    val currentStrength: Float
        get() = PhosphorFeedback.of(phosphorMode, PolyBlurConfig.strength)

    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        val shader = getPostChain(renderTarget) ?: return
        val continuous = FrameClock.frame == lastFrame + 1
        lastFrame = FrameClock.frame
        shader.setUniform("BlendFactor", if (continuous) currentStrength else 0f)
        shader.setUniform("Mode", phosphorMode.toFloat())
        shader.setUniform("DitherPhase", FrameClock.ditherPhase)
        shader.process(0f)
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
            logger.error("Could not load motion blur", e)
            null
        } catch (e: JsonSyntaxException) {
            logger.error("Could not parse motion blur", e)
            null
        }
    }
}
//?}

//? if =1.8.9 {
/*fun PostChain.setUniform(name: String, value: Float) {
    for (pass in passes) {
        pass.effect.getUniform(name)?.set(value)
    }
}

private const val MAX_SAMPLER_UNIT = 2

fun PostChain.processLegacy(passes: IntRange? = null) {
    GlStateManager.matrixMode(GL11.GL_TEXTURE)
    GlStateManager.pushMatrix()
    GlStateManager.loadIdentity()
    if (passes == null) process(0f) else this.passes.slice(passes).forEach { it.process(0f) }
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
    Minecraft.getInstance().mainRenderTarget.bindWrite(true)
}
*///?}
*///?}

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderTarget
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
    fun render(renderTarget: RenderTarget) =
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
            //? if >=26.3 {
            renderPass.setUniform("PrevSampler", checkNotNull(prevTarget.getColorTextureView()), BlurSampler.linearClamp)
            //?} else {
            /*renderPass.bindTexture("PrevSampler", checkNotNull(prevTarget.getColorTextureView()), BlurSampler.linearClamp)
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
