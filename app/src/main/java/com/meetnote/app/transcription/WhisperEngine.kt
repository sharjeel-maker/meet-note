package com.meetnote.app.transcription

import android.content.Context
import java.io.File
import java.io.FileOutputStream

class WhisperEngine(private val context: Context) {
    private var nativeContext: Long = 0

    init {
        try {
            System.loadLibrary("meetnote_native")
            val modelFile = ensureModelFile()
            nativeContext = nativeInitContext(modelFile.absolutePath)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun ensureModelFile(): File {
        val file = File(context.filesDir, "ggml-base.en-q5_1.bin")
        if (!file.exists()) {
            try {
                context.assets.open("ggml-base.en-q5_1.bin").use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
            } catch (e: Exception) {
                // If model asset missing in development, create placeholder file
                file.createNewFile()
            }
        }
        return file
    }

    fun transcribeChunk(pcmShorts: ShortArray, vocabularyPrompt: String = ""): String {
        if (nativeContext == 0L || pcmShorts.isEmpty()) return ""

        val floatArray = FloatArray(pcmShorts.size) { pcmShorts[it] / 32768.0f }
        val rawResult = nativeTranscribeBuffer(nativeContext, floatArray, floatArray.size, vocabularyPrompt)

        return filterHallucinations(rawResult)
    }

    private fun filterHallucinations(text: String): String {
        val trimmed = text.trim()
        val lower = trimmed.lowercase()

        val hallucinationPhrases = listOf(
            "thanks for watching",
            "thank you for watching",
            "subtitles by",
            "amara.org",
            "[music]",
            "(music)",
            "[upbeat music]",
            "(upbeat music)",
            "[applause]",
            "[silence]"
        )

        for (phrase in hallucinationPhrases) {
            if (lower.contains(phrase)) return ""
        }

        return trimmed
    }

    fun release() {
        if (nativeContext != 0L) {
            nativeFreeContext(nativeContext)
            nativeContext = 0L
        }
    }

    private external fun nativeInitContext(modelPath: String): Long
    private external fun nativeFreeContext(contextHandle: Long)
    private external fun nativeTranscribeBuffer(
        contextHandle: Long,
        pcmData: FloatArray,
        numSamples: Int,
        initialPrompt: String
    ): String
}
