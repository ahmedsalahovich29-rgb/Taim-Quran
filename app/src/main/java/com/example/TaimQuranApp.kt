package com.example

import android.app.Application
import com.example.data.local.TaimDatabase
import com.example.data.local.UserPreferences
import com.example.data.repository.TaimRepository
import com.example.data.util.AudioPlayerManager
import com.example.data.util.NotificationHelper

class TaimQuranApp : Application() {
    lateinit var database: TaimDatabase
        private set
    lateinit var preferences: UserPreferences
        private set
    lateinit var repository: TaimRepository
        private set
    lateinit var audioPlayer: AudioPlayerManager
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        database = TaimDatabase.getInstance(this)
        preferences = UserPreferences(this)
        repository = TaimRepository(this, database, preferences)
        audioPlayer = AudioPlayerManager(this)
    }
}
