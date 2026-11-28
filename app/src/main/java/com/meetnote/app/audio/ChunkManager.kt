package com.meetnote.app.audio

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

data class AudioChunk(
    val chunkIndex: Int,
    val startMs: Long,
    val endMs: Long,
    val pcmShorts: ShortArray
)

class ChunkManager(private val context: Context, val meetingId: String) {
    private val chunkFolder = File(context.filesDir, "audio_chunks/$meetingId").apply { mkdirs() }
    private val _chunkFlow = MutableSharedFlow<AudioChunk>(extraBufferCapacity = 64)
    val chunkFlow: SharedFlow<AudioChunk> = _chunkFlow

    private var currentIndex = 0
    private var totalSamplesRecorded = 0L
    private val overlapSamples = 8000 // 0.5 sec overlap @ 16kHz
    private val buffer = ArrayList<Short>()

    fun appendAudio(pcmShorts: ShortArray) {
        for (sample in pcmShorts) {
            buffer.add(sample)
        }
        totalSamplesRecorded += pcmShorts.size

        // 15-second window (~240,000 samples @ 16kHz)
        val windowSize = 240000
        if (buffer.size >= windowSize) {
            emitChunk()
        }
    }

    fun flushRemaining() {
        if (buffer.isNotEmpty()) {
            emitChunk()
        }
    }

    private fun emitChunk() {
        val chunkData = buffer.toShortArray()
        val durationMs = (chunkData.size * 1000L) / 16000
        val endMs = (totalSamplesRecorded * 1000L) / 16000
        val startMs = (endMs - durationMs).coerceAtLeast(0L)

        // Save chunk to disk for safety against process death
        val file = File(chunkFolder, "chunk_$currentIndex.pcm")
        try {
            FileOutputStream(file).use { fos ->
                val byteBuffer = java.nio.ByteBuffer.allocate(chunkData.size * 2)
                byteBuffer.asShortBuffer().put(chunkData)
                fos.write(byteBuffer.array())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val chunk = AudioChunk(currentIndex, startMs, endMs, chunkData)
        _chunkFlow.tryEmit(chunk)

        currentIndex++

        // Keep last 0.5s overlap for smooth transition
        buffer.clear()
        if (chunkData.size > overlapSamples) {
            for (i in (chunkData.size - overlapSamples) until chunkData.size) {
                buffer.add(chunkData[i])
            }
        }
    }

    fun clearChunks() {
        chunkFolder.deleteRecursively()
    }
}
