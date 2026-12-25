package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.KDramaApplication
import com.example.data.catalog.KDramaCatalog
import com.example.data.local.EpisodeDownloadEntity
import com.example.data.local.EpisodeReminderEntity
import com.example.data.local.WatchlistEntryEntity
import com.example.data.model.AppTab
import com.example.data.model.AudioVariety
import com.example.data.model.DownloadStatus
import com.example.data.model.Episode
import com.example.data.model.KDrama
import com.example.data.model.SearchSortOption
import com.example.data.model.VideoQuality
import com.example.data.model.WatchlistStatus
import com.example.data.repository.KDramaRepository
import com.example.notifications.ReminderNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KDramaUiState(
    val selectedTab: AppTab = AppTab.HOME,
    val selectedHomeGenre: String = "All",
    val selectedDramaId: String? = null,
    val searchQuery: String = "",
    val searchGenre: String = "All",
    val searchPlatform: String = "All",
    val searchLanguage: String = "All",
    val searchSort: SearchSortOption = SearchSortOption.NEWEST,
    val watchlistFilter: WatchlistStatus? = null,
    val downloadFilter: DownloadStatus? = null,
    val dramas: List<KDrama> = KDramaCatalog.dramas,
    val watchlistMap: Map<String, WatchlistEntryEntity> = emptyMap(),
    val remindersMap: Map<String, EpisodeReminderEntity> = emptyMap(),
    val downloadsList: List<EpisodeDownloadEntity> = emptyList(),
    val watchedEpisodeKeys: Set<String> = emptySet(),
    val downloadSheetTarget: DownloadSheetTarget? = null,
    val activeOfflinePlayer: EpisodeDownloadEntity? = null,
    val toastMessage: String? = null
) {
    val selectedDrama: KDrama?
        get() = selectedDramaId?.let { id -> dramas.find { it.id == id } }

    val downloadsMap: Map<String, EpisodeDownloadEntity>
        get() = downloadsList.associateBy { it.id }

    val totalDownloadedMb: Int
        get() = downloadsList
            .filter { it.status == DownloadStatus.COMPLETED.storageKey }
            .sumOf { it.estimatedSizeMb }

    val activeDownloadCount: Int
        get() = downloadsList.count { it.status == DownloadStatus.DOWNLOADING.storageKey }

    val filteredHomeDramas: List<KDrama>
        get() {
            val base = when (selectedHomeGenre) {
                "All" -> dramas
                "Hindi Dubbed" -> dramas.filter { it.hasHindiDub }
                else -> dramas.filter { it.genres.contains(selectedHomeGenre) }
            }
            return base.sortedByDescending { it.sortOrder }
        }

    val hindiDubbedDramas: List<KDrama>
        get() = dramas.filter { it.hasHindiDub }.sortedByDescending { it.sortOrder }

    val airingDramas: List<KDrama>
        get() = dramas.filter { it.nextEpisodeLabel != null }

    val searchResults: List<KDrama>
        get() {
            val q = searchQuery.trim().lowercase()
            return dramas.filter { drama ->
                val matchesQuery = q.isEmpty() ||
                    drama.title.lowercase().contains(q) ||
                    drama.koreanTitle.lowercase().contains(q) ||
                    drama.genres.any { it.lowercase().contains(q) } ||
                    drama.cast.any { it.name.lowercase().contains(q) || it.role.lowercase().contains(q) } ||
                    drama.platforms.any { it.name.lowercase().contains(q) } ||
                    drama.audioLanguages.any { it.lowercase().contains(q) } ||
                    ((q.contains("hindi") || q.contains("dub") || q.contains("हिन्दी")) && drama.hasHindiDub)
                val matchesGenre = searchGenre == "All" || drama.genres.contains(searchGenre)
                val matchesPlatform = searchPlatform == "All" ||
                    drama.platforms.any { it.name.equals(searchPlatform, ignoreCase = true) }
                val matchesLanguage = searchLanguage == "All" ||
                    drama.audioLanguages.any { it.equals(searchLanguage, ignoreCase = true) }
                matchesQuery && matchesGenre && matchesPlatform && matchesLanguage
            }.let { list ->
                when (searchSort) {
                    SearchSortOption.NEWEST -> list.sortedByDescending { it.sortOrder }
                    SearchSortOption.HIGHEST_RATED -> list.sortedByDescending { it.rating }
                    SearchSortOption.EPISODES -> list.sortedByDescending { it.totalEpisodes }
                }
            }
        }
}

data class DownloadSheetTarget(
    val drama: KDrama,
    val selectedEpisode: Episode? = null,
    val preselectedVariety: AudioVariety? = null
)

private data class LocalNavState(
    val selectedTab: AppTab = AppTab.HOME,
    val selectedHomeGenre: String = "All",
    val selectedDramaId: String? = null,
    val searchQuery: String = "",
    val searchGenre: String = "All",
    val searchPlatform: String = "All",
    val searchLanguage: String = "All",
    val searchSort: SearchSortOption = SearchSortOption.NEWEST,
    val watchlistFilter: WatchlistStatus? = null,
    val downloadFilter: DownloadStatus? = null,
    val downloadSheetTarget: DownloadSheetTarget? = null,
    val activeOfflinePlayer: EpisodeDownloadEntity? = null,
    val toastMessage: String? = null
)

class KDramaViewModel(
    application: Application,
    private val repository: KDramaRepository
) : AndroidViewModel(application) {

    private val navState = MutableStateFlow(LocalNavState())

    val uiState: StateFlow<KDramaUiState> = combine(
        navState,
        repository.watchlistFlow,
        repository.remindersFlow,
        repository.downloadsFlow,
        repository.watchedEpisodesFlow
    ) { nav, watchlist, reminders, downloads, watched ->
        KDramaUiState(
            selectedTab = nav.selectedTab,
            selectedHomeGenre = nav.selectedHomeGenre,
            selectedDramaId = nav.selectedDramaId,
            searchQuery = nav.searchQuery,
            searchGenre = nav.searchGenre,
            searchPlatform = nav.searchPlatform,
            searchLanguage = nav.searchLanguage,
            searchSort = nav.searchSort,
            watchlistFilter = nav.watchlistFilter,
            downloadFilter = nav.downloadFilter,
            dramas = KDramaCatalog.dramas,
            watchlistMap = watchlist.associateBy { it.dramaId },
            remindersMap = reminders.associateBy { it.dramaId },
            downloadsList = downloads,
            watchedEpisodeKeys = watched.map { it.id }.toSet(),
            downloadSheetTarget = nav.downloadSheetTarget,
            activeOfflinePlayer = nav.activeOfflinePlayer,
            toastMessage = nav.toastMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KDramaUiState()
    )

    fun selectTab(tab: AppTab) {
        navState.value = navState.value.copy(selectedTab = tab, selectedDramaId = null)
    }

    fun selectHomeGenre(genre: String) {
        navState.value = navState.value.copy(selectedHomeGenre = genre)
    }

    fun openDramaDetail(dramaId: String) {
        navState.value = navState.value.copy(selectedDramaId = dramaId)
    }

    fun closeDramaDetail() {
        navState.value = navState.value.copy(selectedDramaId = null)
    }

    fun updateSearchQuery(query: String) {
        navState.value = navState.value.copy(searchQuery = query)
    }

    fun updateSearchGenre(genre: String) {
        navState.value = navState.value.copy(searchGenre = genre)
    }

    fun updateSearchPlatform(platform: String) {
        navState.value = navState.value.copy(searchPlatform = platform)
    }

    fun updateSearchLanguage(language: String) {
        navState.value = navState.value.copy(searchLanguage = language)
    }

    fun updateSearchSort(sort: SearchSortOption) {
        navState.value = navState.value.copy(searchSort = sort)
    }

    fun setWatchlistFilter(status: WatchlistStatus?) {
        navState.value = navState.value.copy(watchlistFilter = status)
    }

    fun setDownloadFilter(status: DownloadStatus?) {
        navState.value = navState.value.copy(downloadFilter = status)
    }

    fun openDownloadSheet(
        drama: KDrama,
        episode: Episode? = null,
        preselectedVariety: AudioVariety? = null
    ) {
        navState.value = navState.value.copy(
            downloadSheetTarget = DownloadSheetTarget(drama, episode, preselectedVariety)
        )
    }

    fun closeDownloadSheet() {
        navState.value = navState.value.copy(downloadSheetTarget = null)
    }

    fun openOfflinePlayer(download: EpisodeDownloadEntity) {
        navState.value = navState.value.copy(activeOfflinePlayer = download)
    }

    fun closeOfflinePlayer() {
        navState.value = navState.value.copy(activeOfflinePlayer = null)
    }

    fun clearToast() {
        navState.value = navState.value.copy(toastMessage = null)
    }

    private fun postToast(message: String) {
        navState.value = navState.value.copy(toastMessage = message)
    }

    fun setWatchlistStatus(drama: KDrama, status: WatchlistStatus?) {
        viewModelScope.launch {
            repository.setWatchlistStatus(drama.id, status, drama.totalEpisodes)
            val msg = if (status == null) {
                "Removed ${drama.title} from Watchlist"
            } else {
                "Added to ${status.label}"
            }
            postToast(msg)
        }
    }

    fun incrementWatchedEpisode(drama: KDrama) {
        viewModelScope.launch {
            repository.incrementWatchedEpisode(drama.id, drama.totalEpisodes)
            postToast("Progress updated for ${drama.title}")
        }
    }

    fun toggleEpisodeWatched(drama: KDrama, episode: Episode) {
        val key = "${drama.id}_ep_${episode.number}"
        val currentlyWatched = uiState.value.watchedEpisodeKeys.contains(key)
        viewModelScope.launch {
            repository.toggleEpisodeWatched(drama.id, episode.number, currentlyWatched, drama.totalEpisodes)
        }
    }

    fun toggleReminder(drama: KDrama, hasPermission: Boolean) {
        val isEnabled = uiState.value.remindersMap[drama.id]?.enabled == true
        val nextEnabled = !isEnabled
        viewModelScope.launch {
            repository.saveReminder(drama, nextEnabled)
            val ctx = getApplication<Application>()
            val label = drama.nextEpisodeLabel ?: "Next Episode"
            if (nextEnabled) {
                if (hasPermission) {
                    ReminderNotificationHelper.showEpisodeNotification(
                        context = ctx,
                        dramaId = drama.id,
                        dramaTitle = drama.title,
                        episodeLabel = label,
                        isConfirmation = true
                    )
                    ReminderNotificationHelper.scheduleEpisodeReminder(
                        context = ctx,
                        dramaId = drama.id,
                        dramaTitle = drama.title,
                        episodeLabel = label,
                        delayMillis = 12_000L
                    )
                    postToast("Reminder set! Test alert arrives in ~12s")
                } else {
                    postToast("Reminder saved! Enable notifications to receive alerts")
                }
            } else {
                ReminderNotificationHelper.cancelEpisodeReminder(ctx, drama.id)
                postToast("Reminder turned off for ${drama.title}")
            }
        }
    }

    fun startDownload(
        drama: KDrama,
        episodes: List<Episode>,
        quality: VideoQuality,
        variety: AudioVariety
    ) {
        navState.value = navState.value.copy(downloadSheetTarget = null)
        viewModelScope.launch {
            episodes.forEach { ep ->
                repository.queueEpisodeDownload(drama, ep, quality, variety)
            }
            val label = if (episodes.size == 1) "Ep ${episodes.first().number}" else "${episodes.size} episodes"
            postToast("Downloading $label • ${quality.badge} (${variety.shortCode})")
        }
    }

    fun pauseDownload(downloadId: String) {
        viewModelScope.launch {
            repository.pauseDownload(downloadId)
        }
    }

    fun resumeDownload(download: EpisodeDownloadEntity) {
        val drama = KDramaCatalog.findById(download.dramaId)
        val ep = drama?.episodes?.find { it.number == download.episodeNumber }
        viewModelScope.launch {
            repository.resumeDownload(download.id, drama, ep)
        }
    }

    fun deleteDownload(download: EpisodeDownloadEntity) {
        viewModelScope.launch {
            repository.deleteDownload(download.id)
            postToast("Removed Ep ${download.episodeNumber} offline pack")
        }
    }

    fun clearAllDownloads() {
        viewModelScope.launch {
            repository.clearAllDownloads()
            postToast("Cleared all offline downloads")
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KDramaApplication
                KDramaViewModel(app, app.repository)
            }
        }
    }
}
