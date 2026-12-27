package org.polyfrost.polyblur.client.blur.phosphor

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.resource.RenderTargetDescriptor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.pipeline.RenderPipeline
import org.apache.logging.log4j.LogManager
import org.polyfrost.polyblur.client.blur.BlurPrewarm
import org.polyfrost.polyblur.client.blur.FrameClock
// import org.polyfrost.polyblur.client.blur.BlurProfiler

//? if >=26.3
import com.mojang.renderpearl.api.pipeline.UniformType
//? if >=26.4
import net.minecraft.client.renderer.RenderPassLayouts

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

object RenderTargetTracker {
    private val pipeline = RenderPipeline.builder()
        .withLocation(location("polyblur", "previous_frame_tracker"))
        .withVertexShader("core/screentriangle")
        .withFragmentShader("core/blit_screen")
        //? if >=26.2 {
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
        .withDepthStencilState(Optional.empty())
        .withColorTargetState(ColorTargetState.DEFAULT)
        .withBindGroupLayout(
            BindGroupLayout.builder()
                //? if >=26.3 {
                .withUniform("InSampler", UniformType.COMBINED_IMAGE_SAMPLER)
                //?} else {
                /*.withSampler("InSampler")
                *///?}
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
        /*.withSampler("InSampler")
        *///?}
        .build()

    private val logger = LogManager.getLogger(RenderTargetTracker::class.java)

    // Intel UHD 620 drivers silently drop copyTextureToTexture, which leaves the blur invisible
    private val copySupported by lazy {
        //? if >=26.2 {
        val vendor = RenderSystem.getDevice().deviceInfo.vendorName()
        //?} else {
        /*val vendor = RenderSystem.getDevice().vendor
        *///?}
        !vendor.contains("intel", ignoreCase = true)
    }

    private var framebufferFactory: RenderTargetDescriptor? = null
    private var prevWidth = -1
    private var prevHeight = -1
    private var targetA: RenderTarget? = null
    private var targetB: RenderTarget? = null
    private var parity = false
    private var bootstrap = true
    private var lastFrame = -1L

    private var skipLogged = false
    private var skipWarned = false

    private const val DESYNC_HINT =
        "; expected while the window is minimised or the swapchain is being recreated"

    private fun sized(target: RenderTarget?): RenderTarget? =
        target?.takeIf { it.width == prevWidth && it.height == prevHeight }

    val prevTarget: RenderTarget?
        get() = sized(if (parity) targetB else targetA)

    val writeTarget: RenderTarget?
        get() = sized(if (parity) targetA else targetB)

    fun swap() {
        parity = !parity
        lastFrame = FrameClock.frame
    }

    val needsBootstrap: Boolean
        get() = bootstrap || FrameClock.frame - lastFrame > 1

    fun requireBootstrap() {
        bootstrap = true
    }

    internal fun prewarm() = BlurPrewarm.compile(pipeline)

    fun ensureSize(width: Int, height: Int) = updateSize(width, height)

    fun captureIntoPrevious(sourceTarget: RenderTarget) {
        RenderSystem.assertOnRenderThread()

        updateSize(sourceTarget.width, sourceTarget.height)
        val currentTarget = prevTarget ?: return
        if (blit(sourceTarget, currentTarget)) {
            bootstrap = false
            lastFrame = FrameClock.frame
        }
    }

    private fun updateSize(width: Int, height: Int) {
        if (width == prevWidth && height == prevHeight && targetA != null && targetB != null) {
            return
        }

        if (framebufferFactory == null || framebufferFactory?.width != width || framebufferFactory?.height != height) {
            framebufferFactory = createTargetDescriptor(width, height)
        }

        free()
        targetA = framebufferFactory?.allocate()
        targetB = framebufferFactory?.allocate()
        prevWidth = width
        prevHeight = height
        bootstrap = true
    }

    private fun free() {
        targetA?.let { framebufferFactory?.free(it) }
        targetB?.let { framebufferFactory?.free(it) }
        targetA = null
        targetB = null
        prevWidth = -1
        prevHeight = -1
    }

    fun isAttachmentInSync(target: RenderTarget): Boolean {
        val texture = target.getColorTexture()
        val view = target.getColorTextureView()

        if (texture == null || view == null || texture.isClosed() || view.isClosed()) {
            return skipBlit { "colour attachment missing or closed (${target.width}x${target.height})" }
        }

        val textureWidth = texture.getWidth(0)
        val textureHeight = texture.getHeight(0)

        if (textureWidth <= 0 || textureHeight <= 0 ||
            textureWidth != target.width || textureHeight != target.height
        ) {
            return skipBlit {
                "attachment is out of sync with its render target " +
                    "(${target.width}x${target.height} backed by ${textureWidth}x$textureHeight)$DESYNC_HINT"
            }
        }

        skipLogged = false
        return true
    }

    fun blit(srcTarget: RenderTarget, dstTarget: RenderTarget): Boolean {
        if (BlurPrewarm.failed) return false
        RenderSystem.assertOnRenderThread()
        // BlurProfiler.countBlit()

        val srcTexture = srcTarget.getColorTexture()
        val dstTexture = dstTarget.getColorTexture()
        val srcView = srcTarget.getColorTextureView()
        val dstView = dstTarget.getColorTextureView()

        if (srcTexture == null || dstTexture == null || srcView == null || dstView == null ||
            srcTexture.isClosed() || dstTexture.isClosed() || srcView.isClosed() || dstView.isClosed()
        ) {
            return skipBlit {
                "colour attachment missing or closed " +
                    "(src ${srcTarget.width}x${srcTarget.height}, dst ${dstTarget.width}x${dstTarget.height})"
            }
        }

        val srcTextureWidth = srcTexture.getWidth(0)
        val srcTextureHeight = srcTexture.getHeight(0)
        val dstTextureWidth = dstTexture.getWidth(0)
        val dstTextureHeight = dstTexture.getHeight(0)

        val plan = planBlit(
            srcWidth = srcTarget.width,
            srcHeight = srcTarget.height,
            srcTextureWidth = srcTextureWidth,
            srcTextureHeight = srcTextureHeight,
            dstWidth = dstTarget.width,
            dstHeight = dstTarget.height,
            dstTextureWidth = dstTextureWidth,
            dstTextureHeight = dstTextureHeight,
            allowCopy = copySupported,
        )

        if (plan == BlitPlan.SKIP) {
            return skipBlit {
                "attachments are out of sync with their render targets (src " +
                    "${srcTarget.width}x${srcTarget.height} backed by ${srcTextureWidth}x$srcTextureHeight, dst " +
                    "${dstTarget.width}x${dstTarget.height} backed by ${dstTextureWidth}x$dstTextureHeight)$DESYNC_HINT"
            }
        }

        skipLogged = false

        if (plan == BlitPlan.COPY) {
            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
                srcTexture, dstTexture,
                0, 0, 0, 0, 0, srcTextureWidth, srcTextureHeight
            )
            return true
        }

        RenderSystem.getDevice().createCommandEncoder().createRenderPass(
            { "PolyBlur/Previous Frame Tracker Blit" },
            //? if >=26.4
            RenderPassLayouts.COLOR_ONLY,
            dstView,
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
            renderPass.setUniform("InSampler", srcView, BlurSampler.linearClamp)
            //?} else {
            /*renderPass.bindTexture("InSampler", srcView, BlurSampler.linearClamp)
            *///?}
            FullscreenPass.draw(renderPass)
        }
        return true
    }

    private inline fun skipBlit(reason: () -> String): Boolean {
        if (!skipLogged) {
            skipLogged = true
            if (skipWarned) {
                logger.debug("Skipping blit: {}", reason())
            } else {
                skipWarned = true
                logger.warn("Skipping blit: {}. Further occurrences are logged at debug level.", reason())
            }
        }
        return false
    }
}
//?}
