package com.meetnote.app.data.repository

import com.meetnote.app.data.dao.CustomWordDao
import com.meetnote.app.data.entity.CustomWordEntity
import kotlinx.coroutines.flow.Flow

class VocabularyRepository(private val customWordDao: CustomWordDao) {
    val allWords: Flow<List<CustomWordEntity>> = customWordDao.getAllCustomWords()

    suspend fun getWordList(): List<String> = customWordDao.getCustomWordList()

    suspend fun addWord(word: String) {
        val trimmed = word.trim()
        if (trimmed.isNotEmpty()) {
            customWordDao.insertCustomWord(CustomWordEntity(word = trimmed))
        }
    }

    suspend fun deleteWord(word: CustomWordEntity) {
        customWordDao.deleteCustomWord(word)
    }
}
