package com.example.data.model

import androidx.annotation.DrawableRes

enum class WatchlistStatus(val storageKey: String, val label: String) {
    WATCHING("WATCHING", "Watching"),
    PLAN_TO_WATCH("PLAN_TO_WATCH", "Plan to Watch"),
    COMPLETED("COMPLETED", "Completed");

    companion object {
        fun fromKey(key: String?): WatchlistStatus? = entries.find { it.storageKey == key }
    }
}

enum class DownloadStatus(val storageKey: String) {
    QUEUED("QUEUED"),
    DOWNLOADING("DOWNLOADING"),
    PAUSED("PAUSED"),
    COMPLETED("COMPLETED");

    companion object {
        fun fromKey(key: String?): DownloadStatus =
            entries.find { it.storageKey == key } ?: QUEUED
    }
}

enum class VideoQuality(
    val label: String,
    val badge: String,
    val description: String,
    val sizePerEpisodeMb: Int
) {
    LOW_360P("360p Data Saver", "360p", "Best for slow mobile data", 185),
    SD_480P("480p Standard", "480p", "Balanced crisp viewing", 340),
    HD_720P("720p HD", "720p HD", "Sharp mobile screen quality", 680),
    FULL_HD_1080P("1080p Full HD", "1080p", "Cinema-grade clarity & color", 1280),
    ULTRA_4K("4K HDR10+", "4K HDR", "Ultra vivid premium detail", 2450)
}

enum class AudioVariety(
    val label: String,
    val shortCode: String,
    val description: String,
    val extraSizeMb: Int
) {
    HINDI_DUB("Hindi Dubbed", "HI DUB", "Studio Hindi voice track • हिन्दी डब्ड", 65),
    KOR_HI_SUB("Korean + Hindi Sub", "KO • HI", "Original Korean with Hindi captions", 0),
    KOR_EN_SUB("Korean + English Sub", "KO • EN", "Original audio with EN captions", 0),
    ENGLISH_DUB("English Dubbed", "EN DUB", "English voice track + captions", 60),
    KOR_DUAL_SUB("Korean + Dual Sub (EN/HI)", "DUAL SUB", "Original Korean + EN & HI subs", 12)
}

data class CastMember(
    val name: String,
    val role: String,
    val initials: String
)

data class StreamingPlatform(
    val name: String,
    val regionNote: String,
    val officialUrl: String,
    val badgeColorHex: Long
)

data class Episode(
    val number: Int,
    val title: String,
    val airDate: String,
    val durationMinutes: Int,
    val summary: String,
    val isNew: Boolean = false
)

data class KDrama(
    val id: String,
    val title: String,
    val koreanTitle: String,
    val releaseDate: String,
    val releaseYear: Int,
    val sortOrder: Int,
    val rating: Double,
    val totalEpisodes: Int,
    val airingStatus: String,
    val nextEpisodeLabel: String?,
    val nextEpisodeAirDay: String?,
    val genres: List<String>,
    val synopsis: String,
    val cast: List<CastMember>,
    val platforms: List<StreamingPlatform>,
    val episodes: List<Episode>,
    @DrawableRes val posterResId: Int,
    val posterTintHex: Long,
    val audioLanguages: List<String> = listOf("Korean", "English Sub", "Hindi Sub"),
    val isFeatured: Boolean = false,
    val isNewRelease: Boolean = false
) {
    val hasHindiDub: Boolean
        get() = audioLanguages.any { it.equals("Hindi Dubbed", ignoreCase = true) }
}

enum class AppTab(val route: String, val label: String) {
    HOME("home", "Home"),
    SEARCH("search", "Search"),
    WATCHLIST("watchlist", "Watchlist"),
    DOWNLOADS("downloads", "Downloads")
}

enum class SearchSortOption(val label: String) {
    NEWEST("Newest"),
    HIGHEST_RATED("Top Rated"),
    EPISODES("Most Episodes")
}
