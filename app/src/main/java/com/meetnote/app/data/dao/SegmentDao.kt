package com.meetnote.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.meetnote.app.data.entity.SegmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SegmentDao {
    @Query("SELECT * FROM transcript_segments WHERE meetingId = :meetingId ORDER BY startMs ASC")
    fun getSegmentsForMeeting(meetingId: String): Flow<List<SegmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSegment(segment: SegmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSegments(segments: List<SegmentEntity>)

    @Update
    suspend fun updateSegment(segment: SegmentEntity)

    @Query("UPDATE transcript_segments SET text = :newText WHERE id = :segmentId")
    suspend fun updateSegmentText(segmentId: Long, newText: String)

    @Query("UPDATE transcript_segments SET speakerTag = :newSpeaker WHERE meetingId = :meetingId AND speakerTag = :oldSpeaker")
    suspend fun renameSpeaker(meetingId: String, oldSpeaker: String, newSpeaker: String)

    @Query("DELETE FROM transcript_segments WHERE meetingId = :meetingId")
    suspend fun deleteSegmentsForMeeting(meetingId: String)
}
