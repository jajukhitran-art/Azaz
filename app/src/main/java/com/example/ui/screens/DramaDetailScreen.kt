package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.EpisodeDownloadEntity
import com.example.data.model.AudioVariety
import com.example.data.model.CastMember
import com.example.data.model.DownloadStatus
import com.example.data.model.Episode
import com.example.data.model.KDrama
import com.example.data.model.StreamingPlatform
import com.example.data.model.WatchlistStatus
import com.example.data.repository.KDramaRepository
import com.example.ui.KDramaUiState
import com.example.ui.components.DramaPosterImage
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.AmberReminder
import com.example.ui.theme.MintCompleted
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SakuraPinkBright

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DramaDetailScreen(
    drama: KDrama,
    uiState: KDramaUiState,
    onBack: () -> Unit,
    onSetWatchlistStatus: (WatchlistStatus?) -> Unit,
    onToggleReminder: () -> Unit,
    onOpenDownloadSheet: (Episode?, AudioVariety?) -> Unit,
    onToggleEpisodeWatched: (Episode) -> Unit,
    onPlayOffline: (EpisodeDownloadEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val watchEntry = uiState.watchlistMap[drama.id]
    val watchStatus = WatchlistStatus.fromKey(watchEntry?.status)
    val hasReminder = uiState.remindersMap[drama.id]?.enabled == true
    var showWatchlistSheet by remember { mutableStateOf(false) }
    var expandStory by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Backdrop Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 4.2f)
                ) {
                    DramaPosterImage(
                        resId = drama.posterResId,
                        contentDescription = drama.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0E0810).copy(alpha = 0.72f),
                                        Color.Transparent,
                                        Color(0xFF0E0810).copy(alpha = 0.78f),
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                    )

                    // Top Navigation Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("detail_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = Color.White
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f)
                        ) {
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Check out ${drama.title} (${drama.koreanTitle}) on K-Drama World!\nWatch on: ${drama.platforms.joinToString { it.name }}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share K-Drama"))
                                },
                                modifier = Modifier.testTag("detail_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(R.string.cd_share),
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    // Bottom Title Overlay
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadgePill(
                                text = drama.airingStatus.uppercase(),
                                containerColor = if (drama.airingStatus == "Airing") SakuraPink else MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = if (drama.airingStatus == "Airing") Color(0xFF280515) else Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.6f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, null, tint = AmberReminder, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = String.format("%.1f", drama.rating),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = "${drama.releaseDate} • ${drama.totalEpisodes} Eps",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        Text(
                            text = drama.koreanTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = SakuraPinkBright
                        )
                        Text(
                            text = drama.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(drama.genres) { genre ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SakuraPink.copy(alpha = 0.16f),
                                    modifier = Modifier.border(
                                        1.dp,
                                        SakuraPink.copy(alpha = 0.35f),
                                        RoundedCornerShape(50)
                                    )
                                ) {
                                    Text(
                                        text = genre,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SakuraPinkBright,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary Action Buttons: Watchlist / Reminder / Download
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showWatchlistSheet = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (watchStatus != null) MaterialTheme.colorScheme.primaryContainer else SakuraPink,
                            contentColor = if (watchStatus != null) MaterialTheme.colorScheme.onPrimaryContainer else Color(0xFF280515)
                        ),
                        modifier = Modifier
                            .weight(1.35f)
                            .height(50.dp)
                            .testTag("detail_watchlist_button")
                    ) {
                        Icon(
                            imageVector = if (watchStatus != null) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = watchStatus?.label ?: stringResource(R.string.watchlist_status_none),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FilledTonalButton(
                        onClick = onToggleReminder,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(50.dp)
                            .testTag("detail_reminder_button")
                    ) {
                        Icon(
                            imageVector = if (hasReminder) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = if (hasReminder) AmberReminder else SakuraPinkBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (hasReminder) stringResource(R.string.detail_reminded) else stringResource(R.string.detail_reminder),
                            color = if (hasReminder) AmberReminder else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onOpenDownloadSheet(
                                null,
                                if (drama.hasHindiDub) AudioVariety.HINDI_DUB else AudioVariety.KOR_EN_SUB
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("detail_download_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Download episodes",
                            tint = SakuraPinkBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Storyline
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.detail_story),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = drama.synopsis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expandStory) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (expandStory) "Show less" else "Read more",
                        style = MaterialTheme.typography.labelLarge,
                        color = SakuraPinkBright,
                        modifier = Modifier
                            .clickable { expandStory = !expandStory }
                            .padding(vertical = 2.dp)
                    )
                }
            }

            // Audio & Subtitle Varieties (Hindi Dubbed highlight)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Audio & Subtitles",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (drama.hasHindiDub) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .clickable { onOpenDownloadSheet(null, AudioVariety.HINDI_DUB) }
                                    .testTag("detail_download_hindi_dub_button")
                            ) {
                                Text(
                                    text = "Download Hindi Dub",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(drama.audioLanguages) { lang ->
                            val isHindi = lang.equals("Hindi Dubbed", ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isHindi) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.border(
                                    1.dp,
                                    if (isHindi) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(50)
                                )
                            ) {
                                Text(
                                    text = if (isHindi) "Hindi Dubbed • हिन्दी" else lang,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isHindi) Color(0xFF2E1111) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Where to Watch
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.detail_where_to_watch),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(drama.platforms) { platform ->
                            PlatformCard(platform = platform)
                        }
                    }
                }
            }

            // Cast & Characters
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.detail_cast),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(drama.cast) { member ->
                            CastCard(member = member)
                        }
                    }
                }
            }

            // Episodes header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(R.string.detail_episodes)} (${drama.episodes.size}/${drama.totalEpisodes})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Quality & Audio",
                        style = MaterialTheme.typography.labelLarge,
                        color = SakuraPinkBright,
                        modifier = Modifier
                            .clickable {
                                onOpenDownloadSheet(
                                    null,
                                    if (drama.hasHindiDub) AudioVariety.HINDI_DUB else AudioVariety.KOR_EN_SUB
                                )
                            }
                            .padding(4.dp)
                    )
                }
            }

            // Episode list
            items(drama.episodes, key = { it.number }) { episode ->
                val watchKey = "${drama.id}_ep_${episode.number}"
                val isWatched = uiState.watchedEpisodeKeys.contains(watchKey)
                val downloadId = KDramaRepository.buildDownloadId(drama.id, episode.number)
                val downloadEntry = uiState.downloadsMap[downloadId]

                EpisodeRowCard(
                    episode = episode,
                    isWatched = isWatched,
                    download = downloadEntry,
                    onToggleWatched = { onToggleEpisodeWatched(episode) },
                    onDownloadClick = {
                        if (downloadEntry?.status == DownloadStatus.COMPLETED.storageKey) {
                            onPlayOffline(downloadEntry)
                        } else {
                            onOpenDownloadSheet(
                                episode,
                                if (drama.hasHindiDub) AudioVariety.HINDI_DUB else AudioVariety.KOR_EN_SUB
                            )
                        }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    if (showWatchlistSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showWatchlistSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Update Watchlist",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = drama.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SakuraPinkBright
                )
                Spacer(modifier = Modifier.height(4.dp))

                WatchlistStatus.entries.forEach { option ->
                    val selected = watchStatus == option
                    val tint = when (option) {
                        WatchlistStatus.WATCHING -> SakuraPink
                        WatchlistStatus.COMPLETED -> MintCompleted
                        WatchlistStatus.PLAN_TO_WATCH -> MaterialTheme.colorScheme.tertiary
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                1.dp,
                                if (selected) tint else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                onSetWatchlistStatus(option)
                                showWatchlistSheet = false
                            }
                            .testTag("watchlist_option_${option.storageKey}"),
                        color = if (selected) tint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) tint else MaterialTheme.colorScheme.onSurface
                            )
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = tint)
                            }
                        }
                    }
                }

                if (watchStatus != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSetWatchlistStatus(null)
                                showWatchlistSheet = false
                            },
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                text = "Remove from Watchlist",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformCard(platform: StreamingPlatform) {
    val context = LocalContext.current
    val badgeColor = Color(platform.badgeColorHex)
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .clickable {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(platform.officialUrl)))
                }
            },
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(badgeColor, CircleShape)
            )
            Column {
                Text(
                    text = platform.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = platform.regionNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = "Open ${platform.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun CastCard(member: CastMember) {
    Surface(
        modifier = Modifier.width(126.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(SakuraPink.copy(alpha = 0.85f), MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f))
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.initials,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF1F0612)
                )
            }
            Text(
                text = member.name,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = member.role,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EpisodeRowCard(
    episode: Episode,
    isWatched: Boolean,
    download: EpisodeDownloadEntity?,
    onToggleWatched: () -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDownloaded = download?.status == DownloadStatus.COMPLETED.storageKey
    val isDownloading = download?.status == DownloadStatus.DOWNLOADING.storageKey

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onToggleWatched,
                modifier = Modifier.testTag("ep_watch_toggle_${episode.number}")
            ) {
                Icon(
                    imageVector = if (isWatched) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (isWatched) "Mark unwatched" else "Mark watched",
                    tint = if (isWatched) MintCompleted else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Ep ${episode.number} • ${episode.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (episode.isNew) {
                        StatusBadgePill(
                            text = "NEW",
                            containerColor = SakuraPink,
                            contentColor = Color(0xFF280515)
                        )
                    }
                }
                Text(
                    text = "${episode.airDate}  •  ${episode.durationMinutes} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = SakuraPinkBright
                )
                Text(
                    text = episode.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (isDownloaded && download != null) {
                    Text(
                        text = "Offline ready • ${download.qualityBadge} • ${download.audioShortCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MintCompleted
                    )
                }
            }

            IconButton(
                onClick = onDownloadClick,
                modifier = Modifier
                    .background(
                        when {
                            isDownloaded -> MintCompleted.copy(alpha = 0.16f)
                            isDownloading -> SakuraPink.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        CircleShape
                    )
                    .testTag("ep_download_button_${episode.number}")
            ) {
                when {
                    isDownloading -> {
                        CircularProgressIndicator(
                            progress = { (download.progressPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.size(22.dp),
                            color = SakuraPink,
                            strokeWidth = 2.5.dp
                        )
                    }
                    isDownloaded -> {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Open offline episode",
                            tint = MintCompleted
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Download episode",
                            tint = SakuraPinkBright
                        )
                    }
                }
            }
        }
    }
}
