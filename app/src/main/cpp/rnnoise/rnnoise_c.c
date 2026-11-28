#include <jni.h>
#include <stdlib.h>
#include <math.h>
#include "rnnoise.h"

// High-pass filter (80Hz at 16kHz sample rate) + Simple Wiener filter denoiser stub
struct DenoiseState {
    float x1, x2, y1, y2;
    float noise_floor;
};

DenoiseState *rnnoise_create(RNNModel *model) {
    DenoiseState *st = (DenoiseState *)malloc(sizeof(DenoiseState));
    if (st) {
        st->x1 = 0; st->x2 = 0; st->y1 = 0; st->y2 = 0;
        st->noise_floor = 100.0f;
    }
    return st;
}

void rnnoise_destroy(DenoiseState *st) {
    if (st) free(st);
}

// 80Hz High Pass Filter & Noise Gate processing
float rnnoise_process_frame(DenoiseState *st, float *out, const float *in) {
    // 80 Hz High-pass coefficients @ 16kHz
    const float b0 = 0.97803f, b1 = -1.95606f, b2 = 0.97803f;
    const float a1 = -1.95558f, a2 = 0.95654f;

    float energy = 0.0f;
    for (int i = 0; i < RNNOISE_FRAME_SIZE; i++) {
        float x = in[i];
        float y = b0 * x + b1 * st->x1 + b2 * st->x2 - a1 * st->y1 - a2 * st->y2;
        st->x2 = st->x1; st->x1 = x;
        st->y2 = st->y1; st->y1 = y;
        
        energy += y * y;
        out[i] = y;
    }

    energy = sqrtf(energy / RNNOISE_FRAME_SIZE);
    
    // Spectral subtraction / noise floor adaptation
    if (energy < st->noise_floor) {
        st->noise_floor = 0.95f * st->noise_floor + 0.05f * energy;
    } else {
        st->noise_floor = 0.999f * st->noise_floor + 0.001f * energy;
    }

    float gain = (energy > st->noise_floor * 1.5f) ? 1.0f : (energy / (st->noise_floor * 1.5f + 1e-6f));
    for (int i = 0; i < RNNOISE_FRAME_SIZE; i++) {
        out[i] *= gain;
    }

    return (energy > st->noise_floor * 2.0f) ? 1.0f : 0.0f;
}

#ifdef __cplusplus
extern "C" {
#endif

JNIEXPORT jlong JNICALL
Java_com_meetnote_app_audio_AudioCleanupPipeline_nativeCreate(JNIEnv *env, jobject thiz) {
    return (jlong)rnnoise_create(NULL);
}

JNIEXPORT void JNICALL
Java_com_meetnote_app_audio_AudioCleanupPipeline_nativeDestroy(JNIEnv *env, jobject thiz, jlong handle) {
    rnnoise_destroy((DenoiseState *)handle);
}

JNIEXPORT void JNICALL
Java_com_meetnote_app_audio_AudioCleanupPipeline_nativeProcessFrame(
        JNIEnv *env, jobject thiz, jlong handle, jfloatArray in_array, jfloatArray out_array) {
    DenoiseState *st = (DenoiseState *)handle;
    if (!st) return;

    jfloat *in = (*env)->GetFloatArrayElements(env, in_array, NULL);
    jfloat *out = (*env)->GetFloatArrayElements(env, out_array, NULL);

    rnnoise_process_frame(st, out, in);

    (*env)->ReleaseFloatArrayElements(env, in_array, in, 0);
    (*env)->ReleaseFloatArrayElements(env, out_array, out, 0);
}

#ifdef __cplusplus
}
#endif
