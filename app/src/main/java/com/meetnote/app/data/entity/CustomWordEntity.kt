package com.meetnote.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_vocabulary")
data class CustomWordEntity(
    @PrimaryKey
    val word: String,
    val addedTimestampMs: Long = System.currentTimeMillis()
)
