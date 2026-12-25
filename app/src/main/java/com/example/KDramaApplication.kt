package com.example

import android.app.Application
import com.example.data.local.KDramaDatabase
import com.example.data.repository.KDramaRepository
import com.example.notifications.ReminderNotificationHelper

class KDramaApplication : Application() {
    lateinit var repository: KDramaRepository
        private set

    override fun onCreate() {
        super.onCreate()
        ReminderNotificationHelper.createNotificationChannel(this)
        val db = KDramaDatabase.getInstance(this)
        repository = KDramaRepository(
            context = this,
            watchlistDao = db.watchlistDao(),
            reminderDao = db.reminderDao(),
            downloadDao = db.downloadDao(),
            watchedEpisodeDao = db.watchedEpisodeDao()
        )
    }
}
