package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WatchlistEntryEntity::class,
        EpisodeReminderEntity::class,
        EpisodeDownloadEntity::class,
        WatchedEpisodeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KDramaDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao
    abstract fun reminderDao(): ReminderDao
    abstract fun downloadDao(): DownloadDao
    abstract fun watchedEpisodeDao(): WatchedEpisodeDao

    companion object {
        @Volatile
        private var INSTANCE: KDramaDatabase? = null

        fun getInstance(context: Context): KDramaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KDramaDatabase::class.java,
                    "kdrama_world.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
