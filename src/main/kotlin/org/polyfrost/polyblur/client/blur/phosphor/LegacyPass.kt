package org.polyfrost.polyblur.client.blur.phosphor

//? if >1.8.9 && <1.21.5 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.shaders.AbstractUniform
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.Minecraft
import org.lwjgl.opengl.GL13
*///?}
//? if =1.21.1 {
/*import com.google.gson.JsonSyntaxException
import net.minecraft.client.renderer.EffectInstance
import org.apache.logging.log4j.LogManager
import java.io.IOException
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

        @JvmStatic
        fun free() {
            cache.values.forEach { it?.effect?.close() }
            cache.clear()
        }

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

//? if =1.8.9 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.renderpearl.backend.opengl.GlStateManager
import net.minecraft.client.Minecraft
import net.minecraft.client.render.PostPass
import net.minecraft.client.render.platform.GLX
import net.minecraft.client.render.shaders.Program
import org.apache.logging.log4j.LogManager
import org.lwjgl.opengl.GL11
import org.lwjgl.util.vector.Matrix4f

// reads from a copy of the screen and draws straight to it, because Argentum's Direct Rendering
// turns itself off when a pass uses the main target
class ScreenTarget private constructor(width: Int, height: Int) : RenderTarget(width, height, false) {
    override fun bindWrite(viewport: Boolean) = Minecraft.getInstance().mainRenderTarget.bindWrite(viewport)

    override fun clear() {}

    companion object {
        private var instance: ScreenTarget? = null

        fun ofSize(width: Int, height: Int): ScreenTarget {
            instance?.let { if (it.width == width && it.height == height) return it }
            free()
            return ScreenTarget(width, height).also { instance = it }
        }

        fun free() {
            instance?.destroyBuffers()
            instance = null
        }
    }
}

object LegacyPasses {
    private val logger = LogManager.getLogger(LegacyPasses::class.java)
    private const val MAX_SAMPLER_UNIT = 2

    fun create(program: String, screen: ScreenTarget, vararg uniforms: String): PostPass? {
        // vanilla keeps the shader cached when a pass fails to load, even after a reload
        Program.Type.FRAGMENT.programs.remove(program)
        var pass: PostPass? = null
        return runCatching {
            PostPass(Minecraft.getInstance().resourceManager, program, screen, screen).also {
                pass = it
                it.setOrthoMatrix(ortho(screen.width, screen.height))
                // vanilla only warns when a shader does not link, which leaves it without uniforms
                for (name in uniforms) requireNotNull(it.effect.getUniform(name)) { "No uniform $name" }.set(0f)
            }
        }.onFailure {
            logger.error("Could not load shader {}", program, it)
            pass?.close()
        }.getOrNull()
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

    fun copyScreen(screen: ScreenTarget) {
        screen.bindWrite(false)
        GlStateManager.activeTexture(GLX.GL_TEXTURE0)
        GlStateManager.bindTexture(screen.colorTextureId)
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, screen.width, screen.height)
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
