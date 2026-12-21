// JNI bridge between io.github.anshuly315.gunjan.visualizer.ProjectM and projectM's C API.
// Every call here except nativePcm runs on the GLSurfaceView's render thread, which owns the GL
// context projectM draws with; nativePcm is called from that same thread too, just before a frame.
#include <jni.h>
#include <android/log.h>
#include <GLES3/gl3.h>
#include <projectM-4/projectM.h>

#define TAG "GoonjVis"

namespace {
projectm_handle handleOf(jlong h) { return reinterpret_cast<projectm_handle>(h); }
}

extern "C" {

JNIEXPORT jlong JNICALL
Java_io_github_anshuly315_gunjan_visualizer_ProjectM_nativeCreate(JNIEnv*, jclass, jint width, jint height, jint meshX,
                                                                  jint meshY) {
    projectm_handle pm = projectm_create();
    if (pm == nullptr) {
        __android_log_print(ANDROID_LOG_WARN, TAG, "projectm_create failed (no GLES 3 context?)");
        return 0;
    }
    projectm_set_window_size(pm, width, height);
    projectm_set_mesh_size(pm, meshX, meshY);
    projectm_set_fps(pm, 60);
    projectm_set_aspect_correction(pm, true);
    // Goonj picks the presets itself, so projectM must never switch on its own.
    projectm_set_hard_cut_enabled(pm, false);
    projectm_set_preset_locked(pm, true);
    projectm_set_preset_duration(pm, 1.0e9);
    projectm_set_soft_cut_duration(pm, 2.5);
    return reinterpret_cast<jlong>(pm);
}

JNIEXPORT void JNICALL
Java_io_github_anshuly315_gunjan_visualizer_ProjectM_nativeResize(JNIEnv*, jclass, jlong h, jint width, jint height) {
    if (h != 0) projectm_set_window_size(handleOf(h), width, height);
}

JNIEXPORT void JNICALL
Java_io_github_anshuly315_gunjan_visualizer_ProjectM_nativeLoadPreset(JNIEnv* env, jclass, jlong h, jstring data,
                                                                      jboolean smooth) {
    if (h == 0 || data == nullptr) return;
    const char* text = env->GetStringUTFChars(data, nullptr);
    if (text == nullptr) return;
    projectm_load_preset_data(handleOf(h), text, smooth == JNI_TRUE);
    env->ReleaseStringUTFChars(data, text);
}

JNIEXPORT void JNICALL
Java_io_github_anshuly315_gunjan_visualizer_ProjectM_nativePcm(JNIEnv* env, jclass, jlong h, jfloatArray samples,
                                                               jint frames) {
    if (h == 0 || frames <= 0) return;
    jfloat* data = env->GetFloatArrayElements(samples, nullptr);
    if (data == nullptr) return;
    projectm_pcm_add_float(handleOf(h), data, static_cast<unsigned int>(frames), PROJECTM_STEREO);
    env->ReleaseFloatArrayElements(samples, data, JNI_ABORT);
}

JNIEXPORT void JNICALL
Java_io_github_anshuly315_gunjan_visualizer_ProjectM_nativeRender(JNIEnv*, jclass, jlong h) {
    if (h == 0) return;
    glClearColor(0.f, 0.f, 0.f, 1.f);
    glClear(GL_COLOR_BUFFER_BIT);
    projectm_opengl_render_frame(handleOf(h));
}

JNIEXPORT void JNICALL
Java_io_github_anshuly315_gunjan_visualizer_ProjectM_nativeDestroy(JNIEnv*, jclass, jlong h) {
    if (h != 0) projectm_destroy(handleOf(h));
}

}  // extern "C"
