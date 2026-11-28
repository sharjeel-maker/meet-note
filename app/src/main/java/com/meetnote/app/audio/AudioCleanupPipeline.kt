package com.meetnote.app.audio

class AudioCleanupPipeline {
    private var nativeHandle: Long = 0

    init {
        try {
            System.loadLibrary("meetnote_native")
            nativeHandle = nativeCreate()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Cleans noise on a PCM copy of the audio for transcription.
     * Keeps the original audio unmodified for clear playback.
     */
    fun process(pcmShorts: ShortArray): ShortArray {
        if (nativeHandle == 0L || pcmShorts.isEmpty()) return pcmShorts.clone()

        val floatIn = FloatArray(pcmShorts.size) { pcmShorts[it] / 32768.0f }
        val floatOut = FloatArray(pcmShorts.size)

        val frameSize = 480
        val frames = pcmShorts.size / frameSize

        for (i in 0 until frames) {
            val offset = i * frameSize
            val inFrame = floatIn.copyOfRange(offset, offset + frameSize)
            val outFrame = FloatArray(frameSize)
            nativeProcessFrame(nativeHandle, inFrame, outFrame)
            System.arraycopy(outFrame, 0, floatOut, offset, frameSize)
        }

        // Apply high pass filter (80Hz) and gentle gain normalization
        var maxAmp = 0.001f
        for (f in floatOut) {
            val abs = kotlin.math.abs(f)
            if (abs > maxAmp) maxAmp = abs
        }

        val gain = (0.8f / maxAmp).coerceAtMost(3.0f)
        val cleanedShorts = ShortArray(pcmShorts.size)
        for (i in cleanedShorts.indices) {
            val sample = (floatOut[i] * gain * 32767.0f).toInt().coerceIn(-32768, 32767)
            cleanedShorts[i] = sample.toShort()
        }

        return cleanedShorts
    }

    fun release() {
        if (nativeHandle != 0L) {
            nativeDestroy(nativeHandle)
            nativeHandle = 0L
        }
    }

    private external fun nativeCreate(): Long
    private external fun nativeDestroy(handle: Long)
    private external fun nativeProcessFrame(handle: Long, inFrame: FloatArray, outFrame: FloatArray)
}
