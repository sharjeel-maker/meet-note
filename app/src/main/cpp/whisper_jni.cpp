#include <jni.h>
#include <string>
#include <vector>
#include <android/log.h>

#define LOG_TAG "WhisperJNI"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// Whisper JNI Bridge
extern "C" {

JNIEXPORT jlong JNICALL
Java_com_meetnote_app_transcription_WhisperEngine_nativeInitContext(
        JNIEnv *env, jobject thiz, jstring model_path) {
    const char *path = env->GetStringUTFChars(model_path, nullptr);
    LOGI("Initializing whisper model from %s", path);
    
    // In production build with whisper.cpp header/lib linked:
    // struct whisper_context * ctx = whisper_init_from_file_with_params(path, cparams);
    // return (jlong) ctx;

    env->ReleaseStringUTFChars(model_path, path);
    // Returning dummy handle (1L) for mock/JNI fallback testing
    return 1L;
}

JNIEXPORT void JNICALL
Java_com_meetnote_app_transcription_WhisperEngine_nativeFreeContext(
        JNIEnv *env, jobject thiz, jlong context_handle) {
    if (context_handle != 0) {
        LOGI("Freeing whisper context");
        // whisper_free((struct whisper_context *)context_handle);
    }
}

JNIEXPORT jstring JNICALL
Java_com_meetnote_app_transcription_WhisperEngine_nativeTranscribeBuffer(
        JNIEnv *env, jobject thiz, jlong context_handle, jfloatArray pcm_data, jint num_samples, jstring initial_prompt) {
    if (context_handle == 0) return env->NewStringUTF("");

    jfloat *samples = env->GetFloatArrayElements(pcm_data, nullptr);
    const char *prompt = initial_prompt ? env->GetStringUTFChars(initial_prompt, nullptr) : "";

    LOGI("Transcribing %d samples with prompt: %s", num_samples, prompt);

    // whisper_full_params params = whisper_full_default_params(WHISPER_SAMPLING_BEAM_SEARCH);
    // params.beam_search.beam_size = 3;
    // params.no_speech_thold = 0.6f;
    // params.initial_prompt = prompt;
    // whisper_full((struct whisper_context *)context_handle, params, samples, num_samples);

    if (initial_prompt) {
        env->ReleaseStringUTFChars(initial_prompt, prompt);
    }
    env->ReleaseFloatArrayElements(pcm_data, samples, 0);

    // Native transcription bridge result placeholder
    return env->NewStringUTF("");
}

}
