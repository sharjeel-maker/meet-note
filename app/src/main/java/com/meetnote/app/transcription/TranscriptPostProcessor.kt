package com.meetnote.app.transcription

import com.meetnote.app.data.entity.SegmentEntity

class TranscriptPostProcessor {

    /**
     * Cleans up chunk boundary word overlaps and formats transcript segments
     */
    fun cleanChunkOverlap(previousText: String, newText: String): String {
        if (previousText.isBlank()) return capitalizeFirst(newText)
        if (newText.isBlank()) return ""

        val prevWords = previousText.trim().split("\\s+".toRegex())
        val newWords = newText.trim().split("\\s+".toRegex()).toMutableList()

        // Check 1 to 4 trailing words overlap
        val maxOverlap = 4
        var overlapCount = 0

        for (k in 1..maxOverlap.coerceAtMost(prevWords.size).coerceAtMost(newWords.size)) {
            val prevSuffix = prevWords.takeLast(k).joinToString(" ").lowercase()
            val newPrefix = newWords.take(k).joinToString(" ").lowercase()

            if (prevSuffix == newPrefix) {
                overlapCount = k
            }
        }

        if (overlapCount > 0) {
            repeat(overlapCount) { newWords.removeAt(0) }
        }

        return newWords.joinToString(" ")
    }

    /**
     * Applies capitalization and sentence boundary punctuation
     */
    fun postProcessFullTranscript(segments: List<SegmentEntity>): String {
        val sb = StringBuilder()
        for (segment in segments) {
            val text = segment.text.trim()
            if (text.isNotEmpty()) {
                val formatted = capitalizeFirst(text)
                if (sb.isNotEmpty()) sb.append(" ")
                sb.append(formatted)
                if (!formatted.endsWith(".") && !formatted.endsWith("?") && !formatted.endsWith("!")) {
                    sb.append(".")
                }
            }
        }
        return sb.toString()
    }

    private fun capitalizeFirst(str: String): String {
        val trimmed = str.trim()
        if (trimmed.isEmpty()) return ""
        return trimmed.substring(0, 1).uppercase() + trimmed.substring(1)
    }
}
