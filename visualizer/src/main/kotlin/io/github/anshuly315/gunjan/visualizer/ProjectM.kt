package io.github.anshuly315.gunjan.visualizer

import android.util.Log

/** projectM through the goonjvis JNI wrapper. Every call must be made on the GL thread. */
internal object ProjectM {
    /** False when the native libraries could not be loaded; the visualiser then shows nothing. */
    val available: Boolean by lazy {
        try {
            System.loadLibrary("projectM-4")
            System.loadLibrary("goonjvis")
            true
        } catch (t: Throwable) {
            Log.w("GoonjVis", "projectM could not be loaded", t)
            false
        }
    }

    @JvmStatic external fun nativeCreate(width: Int, height: Int, meshX: Int, meshY: Int): Long

    @JvmStatic external fun nativeResize(handle: Long, width: Int, height: Int)

    @JvmStatic external fun nativeLoadPreset(handle: Long, data: String, smooth: Boolean)

    @JvmStatic external fun nativePcm(handle: Long, samples: FloatArray, frames: Int)

    @JvmStatic external fun nativeRender(handle: Long)

    @JvmStatic external fun nativeDestroy(handle: Long)
}
