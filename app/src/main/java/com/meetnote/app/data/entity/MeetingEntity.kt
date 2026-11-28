package com.meetnote.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meetings")
data class MeetingEntity(
    @PrimaryKey
    val id: String, // UUID
    val title: String,
    val timestampMs: Long,
    val durationMs: Long,
    val audioPath: String,
    val summaryOverview: String = "",
    val keyPointsJson: String = "[]", // JSON string list
    val decisionsJson: String = "[]",  // JSON string list
    val actionItemsJson: String = "[]",// JSON string list
    val fullTranscript: String = "",
    val hasActions: Boolean = false,
    val isFavorite: Boolean = false
)
