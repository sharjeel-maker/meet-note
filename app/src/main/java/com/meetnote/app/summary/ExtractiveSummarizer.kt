package com.meetnote.app.summary

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class MeetingSummary(
    val title: String,
    val overview: String,
    val keyPoints: List<String>,
    val decisions: List<String>,
    val actionItems: List<String>
)

class ExtractiveSummarizer {

    private val stopWords = setOf(
        "the", "is", "at", "which", "on", "a", "an", "and", "or", "but", "in", "with",
        "to", "for", "of", "it", "that", "this", "you", "i", "we", "they", "he", "she",
        "was", "were", "been", "be", "have", "has", "had", "do", "does", "did", "can",
        "could", "will", "would", "should", "my", "your", "our", "their", "so", "as"
    )

    fun summarize(transcript: String, detailed: Boolean = false): MeetingSummary {
        if (transcript.isBlank()) {
            return MeetingSummary(
                title = "Untitled Discussion",
                overview = "No transcript recorded for this session.",
                keyPoints = emptyList(),
                decisions = emptyList(),
                actionItems = emptyList()
            )
        }

        val sentences = splitSentences(transcript)
        if (sentences.isEmpty()) {
            return MeetingSummary(
                title = "Short Discussion",
                overview = transcript,
                keyPoints = listOf(transcript),
                decisions = emptyList(),
                actionItems = emptyList()
            )
        }

        // 1. Keyword Frequency Analysis
        val wordFreq = HashMap<String, Int>()
        for (sentence in sentences) {
            val words = sentence.lowercase().replace("[^a-z0-9 ]".toRegex(), "").split("\\s+".toRegex())
            for (word in words) {
                if (word.length > 2 && word !in stopWords) {
                    wordFreq[word] = wordFreq.getOrDefault(word, 0) + 1
                }
            }
        }

        // Generate Title from Top 2 Keywords
        val topKeywords = wordFreq.entries.sortedByDescending { it.value }.take(2).map { it.key.replaceFirstChar { c -> c.uppercase() } }
        val title = if (topKeywords.isNotEmpty()) {
            "${topKeywords.joinToString(" & ")} Discussion"
        } else {
            "Meeting Notes"
        }

        // 2. Sentence Scoring (TF-IDF style + Position weight)
        val scoredSentences = sentences.mapIndexed { index, sentence ->
            val words = sentence.lowercase().replace("[^a-z0-9 ]".toRegex(), "").split("\\s+".toRegex())
            var score = 0f
            for (w in words) {
                score += wordFreq.getOrDefault(w, 0)
            }
            // Position weight (boost beginning and ending sentences)
            val positionBonus = if (index == 0 || index == sentences.size - 1) 1.5f else 1.0f
            Pair(sentence, score * positionBonus)
        }

        // Pick top sentences for Overview (2-3 sentences)
        val overviewCount = if (detailed) 4 else 2
        val topSentences = scoredSentences.sortedByDescending { it.second }
            .take(overviewCount)
            .map { it.first }

        val overview = sentences.filter { it in topSentences }.joinToString(" ")

        // 3. Key Points Extraction (Top 3 - 5 sentences)
        val keyPointsCount = if (detailed) 6 else 3
        val keyPoints = scoredSentences.sortedByDescending { it.second }
            .take(keyPointsCount)
            .map { it.first }

        // 4. Pattern Rule Matching for Decisions and Action Items
        val decisions = ArrayList<String>()
        val actionItems = ArrayList<String>()

        val decisionKeywords = listOf("decided", "agreed", "consensus", "conclusion", "settled on")
        val actionKeywords = listOf("will", "need to", "should", "action", "deadline", "by monday", "assigned to", "follow up")

        for (sentence in sentences) {
            val lower = sentence.lowercase()

            if (decisionKeywords.any { lower.contains(it) }) {
                decisions.add(sentence)
            }

            if (actionKeywords.any { lower.contains(it) }) {
                actionItems.add(sentence)
            }
        }

        return MeetingSummary(
            title = title,
            overview = overview,
            keyPoints = keyPoints,
            decisions = decisions,
            actionItems = actionItems
        )
    }

    fun toJson(summary: MeetingSummary): String {
        return Json.encodeToString(summary)
    }

    fun fromJson(jsonStr: String): MeetingSummary? {
        return try {
            Json.decodeFromString<MeetingSummary>(jsonStr)
        } catch (e: Exception) {
            null
        }
    }

    private fun splitSentences(text: String): List<String> {
        return text.split("(?<=[.!?])\\s+".toRegex()).map { it.trim() }.filter { it.length > 5 }
    }
}
