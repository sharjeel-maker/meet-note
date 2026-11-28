package com.meetnote.app.data.entity

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.PrimaryKey

@Fts4(contentEntity = MeetingEntity::class)
@Entity(tableName = "meetings_fts")
data class MeetingFtsEntity(
    @PrimaryKey
    val rowid: Int,
    val title: String,
    val summaryOverview: String,
    val fullTranscript: String
)
