package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.EpisodeDownloadEntity
import com.example.data.model.DownloadStatus
import com.example.data.model.KDrama
import com.example.ui.KDramaUiState
import com.example.ui.components.DramaPosterImage
import com.example.ui.components.EmptyStateView
import com.example.ui.components.formatStorageMb
import com.example.ui.theme.MintCompleted
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SakuraPinkBright

@Composable
fun DownloadsScreen(
    uiState: KDramaUiState,
    onFilterChange: (DownloadStatus?) -> Unit,
    onPause: (String) -> Unit,
    onResume: (EpisodeDownloadEntity) -> Unit,
    onDelete: (EpisodeDownloadEntity) -> Unit,
    onClearAll: () -> Unit,
    onPlayOffline: (EpisodeDownloadEntity) -> Unit,
    onOpenDrama: (KDrama) -> Unit,
    modifier: Modifier = Modifier
) {
    val allDownloads = uiState.downloadsList
    val filtered = allDownloads.filter { item ->
        when (uiState.downloadFilter) {
            null -> true
            DownloadStatus.COMPLETED -> item.status == DownloadStatus.COMPLETED.storageKey
            else -> item.status != DownloadStatus.COMPLETED.storageKey
        }
    }
    val completedCount = allDownloads.count { it.status == DownloadStatus.COMPLETED.storageKey }
    val activeCount = allDownloads.count { it.status != DownloadStatus.COMPLETED.storageKey }
    val totalStorageMb = uiState.totalDownloadedMb
    val storageCapMb = 16_384 // 16 GB app quota visual bar
    val storageFraction = (totalStorageMb.toFloat() / storageCapMb).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.nav_downloads),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Offline packs • Multi-quality & audio",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (allDownloads.isNotEmpty()) {
                    TextButton(
                        onClick = onClearAll,
                        modifier = Modifier.testTag("clear_downloads_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear all downloads",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Clear",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Storage Summary Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(
                        1.dp,
                        SakuraPink.copy(alpha = 0.25f),
                        RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    SakuraPink.copy(alpha = 0.14f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(SakuraPink.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SdStorage,
                                    contentDescription = null,
                                    tint = SakuraPinkBright,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Offline Storage",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$completedCount saved • $activeCount active",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = formatStorageMb(totalStorageMb),
                            style = MaterialTheme.typography.titleLarge,
                            color = SakuraPinkBright
                        )
                    }

                    LinearProgressIndicator(
                        progress = { if (totalStorageMb == 0) 0f else storageFraction.coerceAtLeast(0.03f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = SakuraPink,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round
                    )

                    Text(
                        text = stringResource(R.string.download_offline_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.downloadFilter == null,
                        onClick = { onFilterChange(null) },
                        label = { Text("All (${allDownloads.size})") },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SakuraPink,
                            selectedLabelColor = Color(0xFF280515),
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.downloadFilter == DownloadStatus.COMPLETED,
                        onClick = { onFilterChange(DownloadStatus.COMPLETED) },
                        label = { Text("Ready Offline ($completedCount)") },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MintCompleted,
                            selectedLabelColor = Color(0xFF0A241A),
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.downloadFilter == DownloadStatus.DOWNLOADING,
                        onClick = { onFilterChange(DownloadStatus.DOWNLOADING) },
                        label = { Text("In Progress ($activeCount)") },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                            selectedLabelColor = Color(0xFF21123B),
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Downloading,
                    title = stringResource(R.string.downloads_empty_title),
                    subtitle = stringResource(R.string.downloads_empty_subtitle)
                )
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val drama = uiState.dramas.find { it.id == item.dramaId }
                DownloadItemCard(
                    item = item,
                    drama = drama,
                    onPause = { onPause(item.id) },
                    onResume = { onResume(item) },
                    onDelete = { onDelete(item) },
                    onPlayOffline = { onPlayOffline(item) },
                    onOpenDrama = { drama?.let(onOpenDrama) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun DownloadItemCard(
    item: EpisodeDownloadEntity,
    drama: KDrama?,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onDelete: () -> Unit,
    onPlayOffline: () -> Unit,
    onOpenDrama: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = item.status == DownloadStatus.COMPLETED.storageKey
    val isDownloading = item.status == DownloadStatus.DOWNLOADING.storageKey
    val isPaused = item.status == DownloadStatus.PAUSED.storageKey

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable {
                if (isCompleted) onPlayOffline() else onOpenDrama()
            }
            .testTag("download_card_${item.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (drama != null) {
                    DramaPosterImage(
                        resId = drama.posterResId,
                        contentDescription = drama.title,
                        modifier = Modifier
                            .width(64.dp)
                            .height(86.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.dramaTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Ep ${item.episodeNumber} • ${item.episodeTitle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SakuraPink.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = item.qualityBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = SakuraPinkBright,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = item.audioShortCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = formatStorageMb(item.estimatedSizeMb),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.DownloadDone,
                                contentDescription = null,
                                tint = MintCompleted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Saved offline • Tap to watch preview",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintCompleted
                            )
                        } else if (isDownloading) {
                            Text(
                                text = "Downloading… ${item.progressPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = SakuraPinkBright
                            )
                        } else if (isPaused) {
                            Text(
                                text = "Paused at ${item.progressPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Action controls (48dp touch targets!)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCompleted) {
                        IconButton(
                            onClick = onPlayOffline,
                            modifier = Modifier
                                .background(SakuraPink.copy(alpha = 0.2f), CircleShape)
                                .testTag("play_offline_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Open offline player",
                                tint = SakuraPinkBright
                            )
                        }
                    } else if (isDownloading) {
                        IconButton(
                            onClick = onPause,
                            modifier = Modifier.testTag("pause_download_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = "Pause download",
                                tint = SakuraPinkBright
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onResume,
                            modifier = Modifier.testTag("resume_download_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Resume download",
                                tint = MintCompleted
                            )
                        }
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_download_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete download",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!isCompleted) {
                LinearProgressIndicator(
                    progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (isPaused) MaterialTheme.colorScheme.onSurfaceVariant else SakuraPink,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MintCompleted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${item.qualityLabel} • ${item.audioVariety}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
