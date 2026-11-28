package com.meetnote.app.data.repository

import com.meetnote.app.data.dao.MeetingDao
import com.meetnote.app.data.dao.SegmentDao
import com.meetnote.app.data.entity.MeetingEntity
import com.meetnote.app.data.entity.SegmentEntity
import kotlinx.coroutines.flow.Flow

class MeetingRepository(
    private val meetingDao: MeetingDao,
    private val segmentDao: SegmentDao
) {
    val allMeetings: Flow<List<MeetingEntity>> = meetingDao.getAllMeetings()

    fun searchMeetings(query: String): Flow<List<MeetingEntity>> {
        return if (query.isBlank()) {
            meetingDao.getAllMeetings()
        } else {
            meetingDao.searchMeetings("*$query*")
        }
    }

    fun observeMeeting(id: String): Flow<MeetingEntity?> = meetingDao.observeMeetingById(id)

    suspend fun getMeetingById(id: String): MeetingEntity? = meetingDao.getMeetingById(id)

    fun getSegmentsForMeeting(meetingId: String): Flow<List<SegmentEntity>> {
        return segmentDao.getSegmentsForMeeting(meetingId)
    }

    suspend fun insertMeeting(meeting: MeetingEntity) {
        meetingDao.insertMeeting(meeting)
    }

    suspend fun updateMeeting(meeting: MeetingEntity) {
        meetingDao.updateMeeting(meeting)
    }

    suspend fun deleteMeeting(meeting: MeetingEntity) {
        meetingDao.deleteMeeting(meeting)
    }

    suspend fun deleteMeetingById(id: String) {
        meetingDao.deleteMeetingById(id)
    }

    suspend fun insertSegments(segments: List<SegmentEntity>) {
        segmentDao.insertSegments(segments)
    }

    suspend fun updateSegmentText(segmentId: Long, newText: String) {
        segmentDao.updateSegmentText(segmentId, newText)
    }

    suspend fun renameSpeaker(meetingId: String, oldSpeaker: String, newSpeaker: String) {
        segmentDao.renameSpeaker(meetingId, oldSpeaker, newSpeaker)
    }
}
