package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.WatchlistEntryEntity
import com.example.data.model.KDrama
import com.example.data.model.WatchlistStatus
import com.example.ui.KDramaUiState
import com.example.ui.components.DramaPosterImage
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AmberReminder
import com.example.ui.theme.MintCompleted
import com.example.ui.theme.SakuraPink

@Composable
fun WatchlistScreen(
    uiState: KDramaUiState,
    onFilterChange: (WatchlistStatus?) -> Unit,
    onDramaClick: (KDrama) -> Unit,
    onStatusChange: (KDrama, WatchlistStatus?) -> Unit,
    onIncrementEpisode: (KDrama) -> Unit,
    modifier: Modifier = Modifier
) {
    val allEntries = uiState.watchlistMap.values.sortedByDescending { it.updatedAtMillis }
    val filteredEntries = allEntries.filter { entry ->
        uiState.watchlistFilter == null || entry.status == uiState.watchlistFilter.storageKey
    }

    val watchingCount = allEntries.count { it.status == WatchlistStatus.WATCHING.storageKey }
    val planCount = allEntries.count { it.status == WatchlistStatus.PLAN_TO_WATCH.storageKey }
    val completedCount = allEntries.count { it.status == WatchlistStatus.COMPLETED.storageKey }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.nav_watchlist),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${allEntries.size} saved • Track your episodes & progress",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.watchlistFilter == null,
                        onClick = { onFilterChange(null) },
                        label = { Text("All (${allEntries.size})") },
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
                        selected = uiState.watchlistFilter == WatchlistStatus.WATCHING,
                        onClick = { onFilterChange(WatchlistStatus.WATCHING) },
                        label = { Text("Watching ($watchingCount)") },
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
                        selected = uiState.watchlistFilter == WatchlistStatus.PLAN_TO_WATCH,
                        onClick = { onFilterChange(WatchlistStatus.PLAN_TO_WATCH) },
                        label = { Text("Plan ($planCount)") },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                            selectedLabelColor = Color(0xFF21123B),
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.watchlistFilter == WatchlistStatus.COMPLETED,
                        onClick = { onFilterChange(WatchlistStatus.COMPLETED) },
                        label = { Text("Completed ($completedCount)") },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MintCompleted,
                            selectedLabelColor = Color(0xFF0A241A),
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    )
                }
            }
        }

        if (filteredEntries.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.BookmarkBorder,
                    title = stringResource(R.string.watchlist_empty_title),
                    subtitle = stringResource(R.string.watchlist_empty_subtitle)
                )
            }
        } else {
            items(filteredEntries, key = { it.dramaId }) { entry ->
                val drama = uiState.dramas.find { it.id == entry.dramaId }
                if (drama != null) {
                    WatchlistDramaRow(
                        drama = drama,
                        entry = entry,
                        hasReminder = uiState.remindersMap[drama.id]?.enabled == true,
                        onClick = { onDramaClick(drama) },
                        onStatusChange = { status -> onStatusChange(drama, status) },
                        onIncrementEpisode = { onIncrementEpisode(drama) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WatchlistDramaRow(
    drama: KDrama,
    entry: WatchlistEntryEntity,
    hasReminder: Boolean,
    onClick: () -> Unit,
    onStatusChange: (WatchlistStatus?) -> Unit,
    onIncrementEpisode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = WatchlistStatus.fromKey(entry.status) ?: WatchlistStatus.PLAN_TO_WATCH
    val progress = (entry.watchedEpisodesCount.toFloat() / drama.totalEpisodes.coerceAtLeast(1))
        .coerceIn(0f, 1f)
    val accentColor = when (status) {
        WatchlistStatus.WATCHING -> SakuraPink
        WatchlistStatus.COMPLETED -> MintCompleted
        WatchlistStatus.PLAN_TO_WATCH -> MaterialTheme.colorScheme.tertiary
    }
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("watchlist_item_${drama.id}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DramaPosterImage(
                resId = drama.posterResId,
                contentDescription = drama.title,
                modifier = Modifier
                    .width(74.dp)
                    .height(102.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = drama.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (hasReminder) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Reminder active",
                            tint = AmberReminder,
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(16.dp)
                        )
                    }
                }

                Box {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor.copy(alpha = 0.18f),
                        modifier = Modifier.clickable { menuExpanded = true }
                    ) {
                        Text(
                            text = "${status.label} ▾",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        WatchlistStatus.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    menuExpanded = false
                                    onStatusChange(option)
                                },
                                leadingIcon = {
                                    if (option == status) {
                                        Icon(Icons.Rounded.CheckCircle, null, tint = SakuraPink)
                                    }
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Remove", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                menuExpanded = false
                                onStatusChange(null)
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error)
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Ep ${entry.watchedEpisodesCount} / ${drama.totalEpisodes}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (entry.watchedEpisodesCount < drama.totalEpisodes) {
                        TextButton(
                            onClick = onIncrementEpisode,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("watchlist_plus_ep_${drama.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Mark next episode watched",
                                tint = SakuraPink,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "1 Ep",
                                style = MaterialTheme.typography.labelMedium,
                                color = SakuraPink
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}
