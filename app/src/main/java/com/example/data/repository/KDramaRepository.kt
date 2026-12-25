package com.example.data.repository

import android.content.Context
import com.example.data.local.DownloadDao
import com.example.data.local.EpisodeDownloadEntity
import com.example.data.local.EpisodeReminderEntity
import com.example.data.local.ReminderDao
import com.example.data.local.WatchedEpisodeDao
import com.example.data.local.WatchedEpisodeEntity
import com.example.data.local.WatchlistDao
import com.example.data.local.WatchlistEntryEntity
import com.example.data.model.AudioVariety
import com.example.data.model.DownloadStatus
import com.example.data.model.Episode
import com.example.data.model.KDrama
import com.example.data.model.VideoQuality
import com.example.data.model.WatchlistStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

class KDramaRepository(
    private val context: Context,
    private val watchlistDao: WatchlistDao,
    private val reminderDao: ReminderDao,
    private val downloadDao: DownloadDao,
    private val watchedEpisodeDao: WatchedEpisodeDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()

    val watchlistFlow: Flow<List<WatchlistEntryEntity>> = watchlistDao.observeAll()
    val remindersFlow: Flow<List<EpisodeReminderEntity>> = reminderDao.observeAll()
    val downloadsFlow: Flow<List<EpisodeDownloadEntity>> = downloadDao.observeAll()
    val watchedEpisodesFlow: Flow<List<WatchedEpisodeEntity>> = watchedEpisodeDao.observeAll()

    suspend fun setWatchlistStatus(dramaId: String, status: WatchlistStatus?, totalEpisodes: Int) {
        if (status == null) {
            watchlistDao.deleteById(dramaId)
            return
        }
        val existing = watchlistDao.getById(dramaId)
        val watchedCount = when (status) {
            WatchlistStatus.COMPLETED -> totalEpisodes
            else -> existing?.watchedEpisodesCount ?: 0
        }
        watchlistDao.upsert(
            WatchlistEntryEntity(
                dramaId = dramaId,
                status = status.storageKey,
                watchedEpisodesCount = watchedCount,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun incrementWatchedEpisode(dramaId: String, totalEpisodes: Int) {
        val existing = watchlistDao.getById(dramaId) ?: return
        val nextCount = (existing.watchedEpisodesCount + 1).coerceAtMost(totalEpisodes)
        val nextStatus = if (nextCount >= totalEpisodes) {
            WatchlistStatus.COMPLETED.storageKey
        } else {
            existing.status
        }
        watchlistDao.upsert(
            existing.copy(
                watchedEpisodesCount = nextCount,
                status = nextStatus,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleEpisodeWatched(dramaId: String, episodeNumber: Int, isCurrentlyWatched: Boolean, totalEpisodes: Int) {
        val id = "${dramaId}_ep_$episodeNumber"
        if (isCurrentlyWatched) {
            watchedEpisodeDao.deleteById(id)
        } else {
            watchedEpisodeDao.upsert(
                WatchedEpisodeEntity(
                    id = id,
                    dramaId = dramaId,
                    episodeNumber = episodeNumber
                )
            )
        }
        val existing = watchlistDao.getById(dramaId)
        val count = watchedEpisodeDao.countForDrama(dramaId)
        if (existing != null) {
            val status = if (count >= totalEpisodes) WatchlistStatus.COMPLETED.storageKey else existing.status
            watchlistDao.upsert(
                existing.copy(
                    watchedEpisodesCount = count.coerceAtMost(totalEpisodes),
                    status = status,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun saveReminder(drama: KDrama, enabled: Boolean) {
        if (!enabled) {
            reminderDao.deleteById(drama.id)
            return
        }
        reminderDao.upsert(
            EpisodeReminderEntity(
                dramaId = drama.id,
                dramaTitle = drama.title,
                nextEpisodeLabel = drama.nextEpisodeLabel ?: "Next New Episode",
                airScheduleText = drama.nextEpisodeAirDay ?: "Weekly Release",
                enabled = true,
                scheduledAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun queueEpisodeDownload(
        drama: KDrama,
        episode: Episode,
        quality: VideoQuality,
        variety: AudioVariety
    ): EpisodeDownloadEntity {
        val id = buildDownloadId(drama.id, episode.number)
        val totalSizeMb = quality.sizePerEpisodeMb + variety.extraSizeMb
        val entity = EpisodeDownloadEntity(
            id = id,
            dramaId = drama.id,
            dramaTitle = drama.title,
            episodeNumber = episode.number,
            episodeTitle = episode.title,
            durationMinutes = episode.durationMinutes,
            qualityLabel = quality.label,
            qualityBadge = quality.badge,
            audioVariety = variety.label,
            audioShortCode = variety.shortCode,
            estimatedSizeMb = totalSizeMb,
            progressPercent = 0,
            status = DownloadStatus.DOWNLOADING.storageKey,
            localFilePath = null,
            updatedAtMillis = System.currentTimeMillis()
        )
        downloadDao.upsert(entity)
        startOrResumeWorker(entity, drama, episode)
        return entity
    }

    suspend fun pauseDownload(downloadId: String) {
        activeJobs.remove(downloadId)?.cancel()
        val existing = downloadDao.getById(downloadId) ?: return
        if (existing.status != DownloadStatus.COMPLETED.storageKey) {
            downloadDao.updateProgress(
                id = downloadId,
                progress = existing.progressPercent,
                status = DownloadStatus.PAUSED.storageKey,
                localPath = existing.localFilePath
            )
        }
    }

    suspend fun resumeDownload(downloadId: String, drama: KDrama?, episode: Episode?) {
        val existing = downloadDao.getById(downloadId) ?: return
        if (existing.status == DownloadStatus.COMPLETED.storageKey) return
        downloadDao.updateProgress(
            id = downloadId,
            progress = existing.progressPercent,
            status = DownloadStatus.DOWNLOADING.storageKey,
            localPath = existing.localFilePath
        )
        startOrResumeWorker(existing.copy(status = DownloadStatus.DOWNLOADING.storageKey), drama, episode)
    }

    suspend fun deleteDownload(downloadId: String) {
        activeJobs.remove(downloadId)?.cancel()
        val existing = downloadDao.getById(downloadId)
        if (existing?.localFilePath != null) {
            runCatching { File(existing.localFilePath).delete() }
        }
        downloadDao.deleteById(downloadId)
    }

    suspend fun clearAllDownloads() {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
        val offlineDir = File(context.filesDir, "offline_episodes")
        if (offlineDir.exists()) {
            offlineDir.deleteRecursively()
        }
        downloadDao.clearAll()
    }

    private fun startOrResumeWorker(
        entity: EpisodeDownloadEntity,
        drama: KDrama?,
        episode: Episode?
    ) {
        activeJobs.remove(entity.id)?.cancel()
        val job = scope.launch {
            var progress = entity.progressPercent
            while (progress < 100) {
                delay(280L)
                val step = when (entity.qualityBadge) {
                    "360p" -> 20
                    "480p" -> 16
                    "720p HD" -> 12
                    "1080p" -> 9
                    else -> 7
                }
                progress = (progress + step).coerceAtMost(100)
                if (progress < 100) {
                    downloadDao.updateProgress(
                        id = entity.id,
                        progress = progress,
                        status = DownloadStatus.DOWNLOADING.storageKey,
                        localPath = null
                    )
                }
            }
            val savedPath = writeOfflinePackage(entity, drama, episode)
            downloadDao.updateProgress(
                id = entity.id,
                progress = 100,
                status = DownloadStatus.COMPLETED.storageKey,
                localPath = savedPath
            )
            activeJobs.remove(entity.id)
        }
        activeJobs[entity.id] = job
    }

    private fun writeOfflinePackage(
        entity: EpisodeDownloadEntity,
        drama: KDrama?,
        episode: Episode?
    ): String {
        val dir = File(context.filesDir, "offline_episodes")
        if (!dir.exists()) dir.mkdirs()
        val outFile = File(dir, "${entity.id}.json")
        val payload = JSONObject().apply {
            put("id", entity.id)
            put("dramaId", entity.dramaId)
            put("dramaTitle", entity.dramaTitle)
            put("episodeNumber", entity.episodeNumber)
            put("episodeTitle", entity.episodeTitle)
            put("durationMinutes", entity.durationMinutes)
            put("quality", entity.qualityLabel)
            put("audioVariety", entity.audioVariety)
            put("estimatedSizeMb", entity.estimatedSizeMb)
            put("summary", episode?.summary ?: drama?.synopsis ?: "")
            put("savedAt", System.currentTimeMillis())
        }
        outFile.writeText(payload.toString(2))
        return outFile.absolutePath
    }

    companion object {
        fun buildDownloadId(dramaId: String, episodeNumber: Int): String =
            "${dramaId}_ep_$episodeNumber"
    }
}
