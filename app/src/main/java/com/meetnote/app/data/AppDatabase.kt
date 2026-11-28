package com.meetnote.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.meetnote.app.data.dao.CustomWordDao
import com.meetnote.app.data.dao.MeetingDao
import com.meetnote.app.data.dao.SegmentDao
import com.meetnote.app.data.entity.CustomWordEntity
import com.meetnote.app.data.entity.MeetingEntity
import com.meetnote.app.data.entity.MeetingFtsEntity
import com.meetnote.app.data.entity.SegmentEntity

@Database(
    entities = [
        MeetingEntity::class,
        SegmentEntity::class,
        CustomWordEntity::class,
        MeetingFtsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun meetingDao(): MeetingDao
    abstract fun segmentDao(): SegmentDao
    abstract fun customWordDao(): CustomWordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "meetnote_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
