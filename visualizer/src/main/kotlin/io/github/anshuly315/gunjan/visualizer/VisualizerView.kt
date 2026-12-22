package io.github.anshuly315.gunjan.visualizer

import android.view.Choreographer
import android.content.Context
import android.graphics.PixelFormat
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * How the visual's edges meet what is around it, when it plays in a cover: corners rounded by
 * [cornerRadiusPx], and the outer [sideFade] of its width (each side), [topFade] and [bottomFade] of
 * its height dissolving to nothing, so it takes the same shape as the cover it stands in for.
 * Linear ramps, or smoothstep ones with [smooth]. [topCurve] arches the top ramp: at the sides it
 * starts this much of the height lower than in the middle.
 */
data class VisualizerEdgeMask(
    val cornerRadiusPx: Float = 0f,
    val sideFade: Float = 0f,
    val topFade: Float = 0f,
    val bottomFade: Float = 0f,
    val smooth: Boolean = false,
    val topCurve: Float = 0f,
)

/**
 * Full-bleed MilkDrop visualiser. Draws continuously while attached and listens to
 * [VisualizerFeed] only for as long as it is on screen.
 *
 * [translucent] gives the surface an alpha channel, which the edge mask needs: a surface stacked
 * above the window then lets the page show through wherever the mask fades it. Only for a surface
 * on top of the window (the cover modes); one under the window shows through a hole anyway.
 */
class VisualizerView(
    context: Context,
    private val translucent: Boolean = false,
) : GLSurfaceView(context) {
    private val renderer = Renderer(translucent)

    /** False when projectM could not be loaded or created; the caller can say so. */
    val supported: Boolean get() = ProjectM.available

    init {
        setEGLContextClientVersion(3)
        preserveEGLContextOnPause = true
        if (translucent) {
            setEGLConfigChooser(8, 8, 8, 8, 16, 0)
            holder.setFormat(PixelFormat.TRANSLUCENT)
        }
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    /** The cover's shape, applied after every frame. Needs [translucent]; ignored without it. */
    fun setEdgeMask(mask: VisualizerEdgeMask?) {
        queueEvent { renderer.mask = mask }
    }

    /**
     * Draw at most ~30 frames a second instead of every display frame: about half the GPU and CPU
     * for a picture that still moves smoothly. Set on the main thread.
     */
    var capTo30: Boolean = false
        set(value) {
            if (field == value) return
            field = value
            renderMode = if (value) RENDERMODE_WHEN_DIRTY else RENDERMODE_CONTINUOUSLY
            if (value && isAttachedToWindow) startTicker() else stopTicker()
        }

    private var ticking = false
    private var lastTickNs = 0L
    private val ticker =
        object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (!ticking) return
                // Every other frame at 60 Hz, every third at 90, every fourth at 120: ~33 ms apart.
                if (frameTimeNanos - lastTickNs >= TICK_NS) {
                    lastTickNs = frameTimeNanos
                    requestRender()
                }
                Choreographer.getInstance().postFrameCallback(this)
            }
        }

    private fun startTicker() {
        if (ticking) return
        ticking = true
        Choreographer.getInstance().postFrameCallback(ticker)
    }

    private fun stopTicker() {
        ticking = false
        Choreographer.getInstance().removeFrameCallback(ticker)
    }

    /** Switch to [preset]; [smooth] blends from the current one instead of cutting. */
    fun show(
        preset: VisualizerPreset,
        smooth: Boolean,
    ) {
        val data = VisualizerPresets.read(context, preset) ?: return
        queueEvent { renderer.load(data, smooth) }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        VisualizerFeed.clear()
        VisualizerFeed.attach()
        if (capTo30) startTicker()
    }

    override fun onDetachedFromWindow() {
        stopTicker()
        VisualizerFeed.detach()
        // projectM's GL objects belong to this view's context, so it must be torn down on the GL
        // thread while that context still exists — i.e. before super stops the thread.
        val done = CountDownLatch(1)
        queueEvent {
            renderer.release()
            done.countDown()
        }
        done.await(500, TimeUnit.MILLISECONDS)
        super.onDetachedFromWindow()
    }

    private class Renderer(
        private val translucent: Boolean,
    ) : GLSurfaceView.Renderer {
        var mask: VisualizerEdgeMask? = null
        private var width = 0
        private var height = 0
        private var maskProgram = 0
        private var maskVao = 0
        private var maskChecked = false
        private var maskSeen = false
        private var uSize = -1
        private var uRadius = -1
        private var uFade = -1
        private var uSmooth = -1
        private var uCurve = -1
        private var handle = 0L
        private var pending: Pair<String, Boolean>? = null
        private val pcm = FloatArray(2048 * 2)
        private var heardAudio = false

        fun load(
            data: String,
            smooth: Boolean,
        ) {
            if (handle == 0L) {
                pending = data to smooth
            } else {
                ProjectM.nativeLoadPreset(handle, data, smooth)
            }
        }

        fun release() {
            if (handle != 0L) ProjectM.nativeDestroy(handle)
            handle = 0L
        }

        override fun onSurfaceCreated(
            gl: GL10?,
            config: EGLConfig?,
        ) {
            // A new context means the old one, and every GL object projectM made in it, is gone.
            // Its native state is abandoned rather than destroyed, because destroying it here
            // would issue deletes against names that may already belong to this new context.
            handle = 0L
            maskProgram = 0
            maskVao = 0
        }

        override fun onSurfaceChanged(
            gl: GL10?,
            width: Int,
            height: Int,
        ) {
            this.width = width
            this.height = height
            if (!ProjectM.available) return
            if (handle == 0L) {
                handle = ProjectM.nativeCreate(width, height, MESH_X, MESH_Y)
                pending?.let { (data, _) -> if (handle != 0L) ProjectM.nativeLoadPreset(handle, data, false) }
                pending = null
            } else {
                ProjectM.nativeResize(handle, width, height)
            }
        }

        override fun onDrawFrame(gl: GL10?) {
            if (handle == 0L) return
            val frames = VisualizerFeed.drain(pcm)
            if (frames > 0) {
                if (!heardAudio) {
                    heardAudio = true
                    android.util.Log.i("GoonjVis", "audio reaching the visualizer ($frames frames)")
                }
                ProjectM.nativePcm(handle, pcm, frames)
            }
            ProjectM.nativeRender(handle)
            if (translucent) finishTranslucent()
        }

        /**
         * projectM leaves whatever it likes in the alpha channel, which a translucent surface would
         * show as holes; so alpha is set to 1 everywhere first, then the mask scales the whole pixel
         * (premultiplied, as the compositor expects) toward 0 where the cover's shape fades out.
         */
        private fun finishTranslucent() {
            GLES30.glViewport(0, 0, width, height)
            GLES30.glDisable(GLES30.GL_SCISSOR_TEST)
            GLES30.glDisable(GLES30.GL_DEPTH_TEST)
            GLES30.glDisable(GLES30.GL_STENCIL_TEST)
            GLES30.glColorMask(false, false, false, true)
            GLES30.glClearColor(0f, 0f, 0f, 1f)
            GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT)
            GLES30.glColorMask(true, true, true, true)
            if (!maskSeen && mask != null) {
                maskSeen = true
                android.util.Log.i("GoonjVis", "edge mask set: $mask")
            }
            val m = mask ?: return
            if (m.cornerRadiusPx <= 0f && m.sideFade <= 0f && m.topFade <= 0f && m.bottomFade <= 0f) return
            if (maskProgram == 0 && !buildMaskProgram()) return
            GLES30.glUseProgram(maskProgram)
            GLES30.glUniform2f(uSize, width.toFloat(), height.toFloat())
            GLES30.glUniform1f(uRadius, m.cornerRadiusPx)
            GLES30.glUniform3f(uFade, m.sideFade, m.topFade, m.bottomFade)
            GLES30.glUniform1f(uSmooth, if (m.smooth) 1f else 0f)
            GLES30.glUniform1f(uCurve, m.topCurve)
            // An array of its own, even with no attributes: drawing with array 0 bound is refused by
            // desktop-GL-backed drivers (the emulator's) without a word.
            GLES30.glBindVertexArray(maskVao)
            GLES30.glEnable(GLES30.GL_BLEND)
            GLES30.glBlendEquation(GLES30.GL_FUNC_ADD)
            GLES30.glBlendFuncSeparate(GLES30.GL_ZERO, GLES30.GL_SRC_ALPHA, GLES30.GL_ZERO, GLES30.GL_SRC_ALPHA)
            GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
            GLES30.glDisable(GLES30.GL_BLEND)
            GLES30.glBindVertexArray(0)
            GLES30.glUseProgram(0)
            if (!maskChecked) {
                maskChecked = true
                val error = GLES30.glGetError()
                android.util.Log.i("GoonjVis", "edge mask drawn ${width}x$height, gl error $error")
            }
        }

        private fun buildMaskProgram(): Boolean {
            val vs = compile(GLES30.GL_VERTEX_SHADER, MASK_VS) ?: return false
            val fs = compile(GLES30.GL_FRAGMENT_SHADER, MASK_FS) ?: return false
            val program = GLES30.glCreateProgram()
            GLES30.glAttachShader(program, vs)
            GLES30.glAttachShader(program, fs)
            GLES30.glLinkProgram(program)
            GLES30.glDeleteShader(vs)
            GLES30.glDeleteShader(fs)
            val ok = IntArray(1)
            GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, ok, 0)
            if (ok[0] == 0) {
                android.util.Log.w("GoonjVis", "edge mask link failed: " + GLES30.glGetProgramInfoLog(program))
                GLES30.glDeleteProgram(program)
                mask = null
                return false
            }
            maskProgram = program
            val vao = IntArray(1)
            GLES30.glGenVertexArrays(1, vao, 0)
            maskVao = vao[0]
            uSize = GLES30.glGetUniformLocation(program, "uSize")
            uRadius = GLES30.glGetUniformLocation(program, "uRadius")
            uFade = GLES30.glGetUniformLocation(program, "uFade")
            uSmooth = GLES30.glGetUniformLocation(program, "uSmooth")
            uCurve = GLES30.glGetUniformLocation(program, "uCurve")
            return true
        }

        private fun compile(
            type: Int,
            source: String,
        ): Int? {
            val shader = GLES30.glCreateShader(type)
            GLES30.glShaderSource(shader, source)
            GLES30.glCompileShader(shader)
            val ok = IntArray(1)
            GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, ok, 0)
            if (ok[0] == 0) {
                android.util.Log.w("GoonjVis", "edge mask shader failed: " + GLES30.glGetShaderInfoLog(shader))
                GLES30.glDeleteShader(shader)
                mask = null
                return null
            }
            return shader
        }
    }

    private companion object {
        // A phone-sized warp mesh: MilkDrop's default 48x36 detail at a fraction of the vertex work
        // the desktop defaults would cost a mid-range GPU.
        const val MESH_X = 48
        const val MESH_Y = 32

        // A little under 33.3 ms, so vsync jitter cannot push a tick to the frame after.
        const val TICK_NS = 30_000_000L

        // One triangle that covers the screen, from the vertex index alone: no buffers to manage.
        const val MASK_VS = """#version 300 es
void main() {
    vec2 p = vec2(gl_VertexID == 1 ? 3.0 : -1.0, gl_VertexID == 2 ? 3.0 : -1.0);
    gl_Position = vec4(p, 0.0, 1.0);
}
"""

        // The cover's shape as a coverage value: side, top and bottom ramps multiplied, then a
        // rounded rectangle (signed distance, one pixel of antialiasing) for the corners.
        const val MASK_FS = """#version 300 es
precision highp float;
uniform vec2 uSize;
uniform float uRadius;
uniform vec3 uFade;
uniform float uSmooth;
uniform float uCurve;
out vec4 outColor;
float ramp(float t, float f) {
    if (f <= 0.0) return 1.0;
    float v = clamp(t / f, 0.0, 1.0);
    return uSmooth > 0.5 ? v * v * (3.0 - 2.0 * v) : v;
}
void main() {
    vec2 p = gl_FragCoord.xy;
    float x = p.x / uSize.x;
    float fromTop = 1.0 - p.y / uSize.y;
    float side = 2.0 * x - 1.0;
    float m = ramp(x, uFade.x) * ramp(1.0 - x, uFade.x) * ramp(fromTop - uCurve * side * side, uFade.y) * ramp(1.0 - fromTop, uFade.z);
    if (uRadius > 0.0) {
        vec2 h = uSize * 0.5;
        vec2 q = abs(p - h) - (h - vec2(uRadius));
        float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - uRadius;
        m *= clamp(0.5 - d, 0.0, 1.0);
    }
    outColor = vec4(m);
}
"""
    }
}
