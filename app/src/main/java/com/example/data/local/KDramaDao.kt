package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist_entries ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<WatchlistEntryEntity>>

    @Query("SELECT * FROM watchlist_entries WHERE dramaId = :dramaId LIMIT 1")
    suspend fun getById(dramaId: String): WatchlistEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WatchlistEntryEntity)

    @Query("DELETE FROM watchlist_entries WHERE dramaId = :dramaId")
    suspend fun deleteById(dramaId: String)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM episode_reminders ORDER BY scheduledAtMillis DESC")
    fun observeAll(): Flow<List<EpisodeReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(reminder: EpisodeReminderEntity)

    @Query("DELETE FROM episode_reminders WHERE dramaId = :dramaId")
    suspend fun deleteById(dramaId: String)
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM episode_downloads ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<EpisodeDownloadEntity>>

    @Query("SELECT * FROM episode_downloads WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): EpisodeDownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(download: EpisodeDownloadEntity)

    @Query("UPDATE episode_downloads SET progressPercent = :progress, status = :status, localFilePath = :localPath, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateProgress(
        id: String,
        progress: Int,
        status: String,
        localPath: String?,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM episode_downloads WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM episode_downloads")
    suspend fun clearAll()
}

@Dao
interface WatchedEpisodeDao {
    @Query("SELECT * FROM watched_episodes")
    fun observeAll(): Flow<List<WatchedEpisodeEntity>>

    @Query("SELECT COUNT(*) FROM watched_episodes WHERE dramaId = :dramaId")
    suspend fun countForDrama(dramaId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WatchedEpisodeEntity)

    @Query("DELETE FROM watched_episodes WHERE id = :id")
    suspend fun deleteById(id: String)
}
