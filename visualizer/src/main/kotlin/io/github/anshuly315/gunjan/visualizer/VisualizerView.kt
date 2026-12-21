package io.github.anshuly315.gunjan.visualizer

import android.content.Context
import android.opengl.GLSurfaceView
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * Full-bleed MilkDrop visualiser. Draws continuously while attached and listens to
 * [VisualizerFeed] only for as long as it is on screen.
 */
class VisualizerView(
    context: Context,
) : GLSurfaceView(context) {
    private val renderer = Renderer()

    /** False when projectM could not be loaded or created; the caller can say so. */
    val supported: Boolean get() = ProjectM.available

    init {
        setEGLContextClientVersion(3)
        preserveEGLContextOnPause = true
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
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
        VisualizerFeed.listening = true
    }

    override fun onDetachedFromWindow() {
        VisualizerFeed.listening = false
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

    private class Renderer : GLSurfaceView.Renderer {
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
        }

        override fun onSurfaceChanged(
            gl: GL10?,
            width: Int,
            height: Int,
        ) {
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
        }
    }

    private companion object {
        // A phone-sized warp mesh: MilkDrop's default 48x36 detail at a fraction of the vertex work
        // the desktop defaults would cost a mid-range GPU.
        const val MESH_X = 48
        const val MESH_Y = 32
    }
}
