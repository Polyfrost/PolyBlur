package org.polyfrost.polyblur.client.blur.phosphor

//? if >1.8.9 && <1.21.5 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.shaders.AbstractUniform
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.renderpearl.api.vertex.VertexFormat
import net.minecraft.client.Minecraft
import org.lwjgl.opengl.GL13
*///?}
//? if =1.21.1 {
/*import com.google.gson.JsonSyntaxException
import net.minecraft.client.renderer.EffectInstance
import org.apache.logging.log4j.LogManager
import java.io.IOException
*///?}
//? if =1.21.4 {
/*import net.minecraft.client.renderer.CompiledShaderProgram
import net.minecraft.client.renderer.ShaderDefines
import net.minecraft.client.renderer.ShaderProgram
import org.polyfrost.polyblur.PolyBlurConstants
*///?}

//? if >1.8.9 && <1.21.5 {
/*// clip space quad matching the polyblur fullscreen quad vertex shader
object LegacyQuad {
    fun draw() {
        val builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION)
        builder.addVertex(-1f, -1f, 0f)
        builder.addVertex(1f, -1f, 0f)
        builder.addVertex(1f, 1f, 0f)
        builder.addVertex(-1f, 1f, 0f)
        BufferUploader.draw(builder.buildOrThrow())
    }
}

object LegacyPassState {
    fun begin() {
        RenderSystem.colorMask(true, true, true, true)
        RenderSystem.disableBlend()
        RenderSystem.disableDepthTest()
        RenderSystem.depthMask(false)
    }

    fun end(mainTarget: RenderTarget) {
        RenderSystem.activeTexture(GL13.GL_TEXTURE0)
        RenderSystem.depthMask(true)
        RenderSystem.enableDepthTest()
        mainTarget.bindWrite(true)
    }
}
*///?}

//? if =1.21.1 {
/*class LegacyProgram private constructor(private val effect: EffectInstance) {
    fun sampler(name: String, textureId: Int) = effect.setSampler(name) { textureId }

    fun uniform(name: String): AbstractUniform = effect.safeGetUniform(name)

    fun apply() = effect.apply()

    fun clear() = effect.clear()

    companion object {
        private val logger = LogManager.getLogger(LegacyProgram::class.java)
        private val cache = HashMap<String, LegacyProgram?>()

        fun get(name: String): LegacyProgram? {
            if (cache.containsKey(name)) return cache[name]

            val program = try {
                LegacyProgram(EffectInstance(Minecraft.getInstance().resourceManager, "polyblur_$name"))
            } catch (e: IOException) {
                logger.error("Could not load shader polyblur_{}", name, e)
                null
            } catch (e: JsonSyntaxException) {
                logger.error("Could not parse shader polyblur_{}", name, e)
                null
            }

            cache[name] = program
            return program
        }
    }
}
*///?}

//? if =1.21.4 {
/*class LegacyProgram private constructor(private val program: CompiledShaderProgram) {
    fun sampler(name: String, textureId: Int) = program.bindSampler(name, textureId)

    fun uniform(name: String): AbstractUniform = program.safeGetUniform(name)

    fun apply() = program.apply()

    fun clear() = program.clear()

    companion object {
        // the shader manager drops its compiled programs on every resource reload, so the lookup is not cached
        fun get(name: String): LegacyProgram? {
            val shader = Minecraft.getInstance().shaderManager.getProgram(
                ShaderProgram(
                    location(PolyBlurConstants.ID, "post/" + name + "_legacy"),
                    DefaultVertexFormat.POSITION,
                    ShaderDefines.EMPTY
                )
            ) ?: return null
            return LegacyProgram(shader)
        }
    }
}
*///?}

//? if =1.8.9 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.renderpearl.backend.opengl.GlStateManager
import net.minecraft.client.Minecraft
import net.minecraft.client.render.PostPass
import net.minecraft.client.render.platform.GLX
import org.apache.logging.log4j.LogManager
import org.lwjgl.opengl.GL11
import org.lwjgl.util.vector.Matrix4f
import java.io.IOException

class LegacyTarget(width: Int, height: Int) : RenderTarget(width, height, false) {
    override fun clear() {}
}

object LegacyWorldTarget {
    var target: LegacyTarget? = null
        private set

    fun ensure(width: Int, height: Int): LegacyTarget {
        target?.let { if (it.width == width && it.height == height) return it }
        target?.destroyBuffers()
        return LegacyTarget(width, height).also { target = it }
    }
}

object LegacyPasses {
    private val logger = LogManager.getLogger(LegacyPasses::class.java)
    private const val MAX_SAMPLER_UNIT = 2

    fun create(program: String, input: RenderTarget, output: RenderTarget): PostPass? = try {
        PostPass(Minecraft.getInstance().resourceManager, program, input, output).also {
            it.setOrthoMatrix(ortho(output.width, output.height))
        }
    } catch (e: IOException) {
        logger.error("Could not load shader {}", program, e)
        null
    }

    fun run(pass: PostPass) {
        GlStateManager.activeTexture(GLX.GL_TEXTURE0)
        GlStateManager.matrixMode(GL11.GL_TEXTURE)
        GlStateManager.pushMatrix()
        GlStateManager.loadIdentity()
        pass.process(0f)
        GlStateManager.activeTexture(GLX.GL_TEXTURE0)
        GlStateManager.popMatrix()
        GlStateManager.matrixMode(GL11.GL_MODELVIEW)
    }

    fun copy(src: RenderTarget, dst: RenderTarget) {
        src.bindWrite(false)
        GlStateManager.activeTexture(GLX.GL_TEXTURE0)
        GlStateManager.bindTexture(dst.colorTextureId)
        GL11.glCopyTexSubImage2D(
            GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0,
            minOf(src.width, dst.width), minOf(src.height, dst.height)
        )
    }

    fun restore(mainTarget: RenderTarget) {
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
        mainTarget.bindWrite(true)
    }

    private fun ortho(width: Int, height: Int) = Matrix4f().apply {
        setIdentity()
        m00 = 2f / width
        m11 = 2f / -height
        m22 = -0.0020001999f
        m33 = 1f
        m03 = -1f
        m13 = 1f
        m23 = -1.0001999f
    }
}
*///?}
