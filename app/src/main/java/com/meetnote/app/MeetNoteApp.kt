package com.meetnote.app

import android.app.Application
import com.meetnote.app.data.AppDatabase

class MeetNoteApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: MeetNoteApp
            private set
    }
}
