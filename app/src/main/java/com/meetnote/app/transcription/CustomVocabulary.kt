package com.meetnote.app.transcription

class CustomVocabulary {
    fun buildInitialPrompt(words: List<String>): String {
        if (words.isEmpty()) return "Meeting transcription in English."
        val terms = words.joinToString(", ")
        return "Vocabulary and domain terms: $terms. Meeting discussion in English."
    }
}
