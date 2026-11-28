package com.meetnote.app.audio

import android.content.Context
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import kotlin.math.sqrt

enum class VadSensitivity(val threshold: Float) {
    QUIET_ROOM(0.35f),
    NORMAL(0.50f),
    NOISY_PLACE(0.65f),
    VERY_NOISY(0.80f)
}

class VadProcessor(
    private val context: Context,
    var sensitivity: VadSensitivity = VadSensitivity.NORMAL
) {
    private var ortEnv: OrtEnvironment? = null
    private var ortSession: OrtSession? = null

    init {
        try {
            ortEnv = OrtEnvironment.getEnvironment()
            // Model file will be loaded from assets when provided
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Calculates RMS energy level for input warning (0.0 to 1.0)
     */
    fun calculateRms(pcmShorts: ShortArray): Float {
        if (pcmShorts.isEmpty()) return 0f
        var sum = 0.0
        for (sample in pcmShorts) {
            sum += sample * sample
        }
        val rms = sqrt(sum / pcmShorts.size)
        return (rms / 32768.0).toFloat().coerceIn(0f, 1f)
    }

    /**
     * Determines whether speech is present in the frame
     */
    fun isSpeech(pcmShorts: ShortArray): Boolean {
        val rms = calculateRms(pcmShorts)
        return rms > (sensitivity.threshold * 0.05f)
    }

    fun release() {
        try {
            ortSession?.close()
            ortEnv?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
