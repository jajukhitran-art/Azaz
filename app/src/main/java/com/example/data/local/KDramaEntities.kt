package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watchlist_entries")
data class WatchlistEntryEntity(
    @PrimaryKey val dramaId: String,
    val status: String,
    val watchedEpisodesCount: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "episode_reminders")
data class EpisodeReminderEntity(
    @PrimaryKey val dramaId: String,
    val dramaTitle: String,
    val nextEpisodeLabel: String,
    val airScheduleText: String,
    val enabled: Boolean = true,
    val scheduledAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "episode_downloads")
data class EpisodeDownloadEntity(
    @PrimaryKey val id: String,
    val dramaId: String,
    val dramaTitle: String,
    val episodeNumber: Int,
    val episodeTitle: String,
    val durationMinutes: Int,
    val qualityLabel: String,
    val qualityBadge: String,
    val audioVariety: String,
    val audioShortCode: String,
    val estimatedSizeMb: Int,
    val progressPercent: Int,
    val status: String,
    val localFilePath: String?,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "watched_episodes")
data class WatchedEpisodeEntity(
    @PrimaryKey val id: String,
    val dramaId: String,
    val episodeNumber: Int,
    val watchedAtMillis: Long = System.currentTimeMillis()
)
