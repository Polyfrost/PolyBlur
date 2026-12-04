package org.polyfrost.polyblur.client.blur.motion

//? if =1.8.9 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.render.PostPass
import org.polyfrost.polyblur.client.blur.phosphor.LegacyPasses
import org.polyfrost.polyblur.client.blur.phosphor.LegacyWorldTarget

object MotionBlur {
    private var pass: PostPass? = null

    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        MotionVelocity.update(renderTarget.viewWidth, renderTarget.viewHeight)
        if (MotionVelocity.still) return
        val output = LegacyWorldTarget.ensure(renderTarget.width, renderTarget.height)
        val pass = getPass(renderTarget, output) ?: return
        val effect = pass.effect
        effect.getUniform("VelocityX")?.set(MotionVelocity.velX)
        effect.getUniform("VelocityY")?.set(MotionVelocity.velY)
        effect.getUniform("Samples")?.set(MotionVelocity.samples)
        effect.getUniform("Jitter")?.set(MotionVelocity.JITTER)
        LegacyPasses.run(pass)
        LegacyPasses.copy(output, renderTarget)
        LegacyPasses.restore(renderTarget)
    }

    private fun getPass(renderTarget: RenderTarget, output: RenderTarget): PostPass? {
        pass?.let { if (it.inTarget === renderTarget && it.outTarget === output) return it }
        pass?.close()
        pass = LegacyPasses.create("unity_motion_blur", renderTarget, output)
        return pass
    }
}
*///?}

//? if =1.21.1 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import org.polyfrost.polyblur.client.blur.phosphor.LegacyBlit
import org.polyfrost.polyblur.client.blur.phosphor.LegacyPassState
import org.polyfrost.polyblur.client.blur.phosphor.LegacyProgram
import org.polyfrost.polyblur.client.blur.phosphor.LegacyQuad
import org.polyfrost.polyblur.client.blur.phosphor.LegacyScratchTarget

object MotionBlur {
    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        MotionVelocity.update(renderTarget.viewWidth, renderTarget.viewHeight)
        if (MotionVelocity.still) return
        val program = LegacyProgram.get("unity_motion_blur") ?: return

        LegacyScratchTarget.updateSize(renderTarget.width, renderTarget.height)
        val tempTarget = LegacyScratchTarget.target ?: return

        program.sampler("DiffuseSampler", renderTarget.colorTextureId)
        program.uniform("VelocityX").set(MotionVelocity.velX)
        program.uniform("VelocityY").set(MotionVelocity.velY)
        program.uniform("Samples").set(MotionVelocity.samples)
        program.uniform("Jitter").set(MotionVelocity.JITTER)

        LegacyPassState.begin()
        tempTarget.bindWrite(true)
        program.apply()
        LegacyQuad.draw()
        program.clear()
        LegacyBlit.blit(tempTarget, renderTarget)
        LegacyPassState.end(renderTarget)
    }
}
*///?}

//? if =1.21.4 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.framegraph.FrameGraphBuilder
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.resource.CrossFrameResourcePool
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import org.polyfrost.polyblur.PolyBlurConstants
import org.polyfrost.polyblur.client.blur.phosphor.location

object MotionBlur {
    private val logger = LogManager.getLogger(MotionBlur::class.java)
    private val shaderLocation by lazy { location(PolyBlurConstants.ID, "unity_motion_blur") }

    @JvmStatic
    fun render(renderTarget: RenderTarget, resourcePool: CrossFrameResourcePool) {
        val shader = try {
            Minecraft.getInstance().shaderManager.getPostChain(shaderLocation, MotionTargetBundle.TARGETS)
        } catch (e: JsonSyntaxException) {
            logger.error("Could not load motion blur", e)
            null
        }

        MotionVelocity.update(renderTarget.viewWidth, renderTarget.viewHeight)
        if (MotionVelocity.still) return
        shader?.setUniform("VelocityX", MotionVelocity.velX)
        shader?.setUniform("VelocityY", MotionVelocity.velY)
        shader?.setUniform("Samples", MotionVelocity.samples)
        shader?.setUniform("Jitter", MotionVelocity.JITTER)

        val builder = FrameGraphBuilder()
        val targetBundle = MotionTargetBundle(builder.importExternal("main", renderTarget))

        shader?.addToFrame(
            builder,
            renderTarget.viewWidth,
            renderTarget.viewHeight,
            targetBundle
        )

        builder.execute(resourcePool)
    }
}
*///?}

//? if =1.21.5 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.framegraph.FrameGraphBuilder
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.resource.CrossFrameResourcePool
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import org.polyfrost.polyblur.PolyBlurConstants
import org.polyfrost.polyblur.client.blur.phosphor.location

object MotionBlur {
    private val logger = LogManager.getLogger(MotionBlur::class.java)
    private val shaderLocation by lazy { location(PolyBlurConstants.ID, "unity_motion_blur") }

    @JvmStatic
    fun render(renderTarget: RenderTarget, resourcePool: CrossFrameResourcePool) {
        val shader = try {
            Minecraft.getInstance().shaderManager.getPostChain(shaderLocation, MotionTargetBundle.TARGETS)
        } catch (e: JsonSyntaxException) {
            logger.error("Could not load motion blur", e)
            null
        }

        MotionVelocity.update(renderTarget.viewWidth, renderTarget.viewHeight)
        if (MotionVelocity.still) return

        val builder = FrameGraphBuilder()
        val targetBundle = MotionTargetBundle(builder.importExternal("main", renderTarget))

        shader?.addToFrame(
            builder,
            renderTarget.viewWidth,
            renderTarget.viewHeight,
            targetBundle
        ) { renderPass ->
            renderPass.setUniform("VelocityX", MotionVelocity.velX)
            renderPass.setUniform("VelocityY", MotionVelocity.velY)
            renderPass.setUniform("Samples", MotionVelocity.samples)
            renderPass.setUniform("Jitter", MotionVelocity.JITTER)
        }

        builder.execute(resourcePool)
    }
}
*///?}

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.resource.CrossFrameResourcePool
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.pipeline.RenderPipeline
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
import com.mojang.renderpearl.api.vertex.VertexFormat
import java.util.OptionalInt
*///?}

//? if >=26.1 {
import com.mojang.renderpearl.api.pipeline.ColorTargetState
//?} else
//import com.mojang.blaze3d.platform.DepthTestFunction

//? if >=1.21.11
import org.polyfrost.polyblur.client.blur.phosphor.BlurSampler

object MotionBlur {
    private val pipeline by lazy {
        RenderPipeline.builder()
            .withLocation(location(PolyBlurConstants.ID, "unity_motion_blur_pipeline"))
            //? if >=1.21.10 {
            .withVertexShader("core/screenquad")
            //?}
            //? if <1.21.10 {
            /*.withVertexShader(location(PolyBlurConstants.ID, "core/fullscreen_quad"))
            *///?}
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
            //? if <1.21.10 {
            /*.withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS)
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
    // the pool is only used by the 1.21.4/1.21.5 variants, kept so the mixin call sites stay shared
    @Suppress("UNUSED_PARAMETER")
    fun render(renderTarget: RenderTarget, resourcePool: CrossFrameResourcePool) {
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
            tempTarget.getColorTextureView()!!,
            //? if >=26.2 {
            Optional.empty()
            //?}
            //? if <26.2 {
            /*OptionalInt.empty()
            *///?}
        ).use { renderPass ->
            //? if >=26.3 {
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline))
            //?} else {
            /*renderPass.setPipeline(pipeline)
            *///?}

            //? if >=26.3 {
            renderPass.setUniform("DiffuseSampler", renderTarget.getColorTextureView()!!, BlurSampler.linearClamp)
            //?} elif >=1.21.11 {
            /*renderPass.bindTexture("DiffuseSampler", renderTarget.getColorTextureView()!!, BlurSampler.linearClamp)
            *///?} else {
            /*renderPass.bindSampler("DiffuseSampler", renderTarget.getColorTextureView()!!)
            *///?}

            renderPass.setUniform("MotionBlurConfig", MotionBlurUniforms.buffer)
            FullscreenPass.draw(renderPass)
        }

        RenderTargetTracker.blit(tempTarget, renderTarget)
    }
}
//?}
