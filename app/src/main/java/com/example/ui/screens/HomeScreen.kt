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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.KDramaCatalog
import com.example.data.model.KDrama
import com.example.data.model.WatchlistStatus
import com.example.ui.KDramaUiState
import com.example.ui.components.DramaPosterCard
import com.example.ui.components.DramaPosterImage
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.AmberReminder
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SakuraPinkBright

@Composable
fun HomeScreen(
    uiState: KDramaUiState,
    onSelectGenre: (String) -> Unit,
    onDramaClick: (KDrama) -> Unit,
    onToggleReminder: (KDrama) -> Unit,
    onQuickWatchlistToggle: (KDrama) -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredList = remember(uiState.dramas) { uiState.dramas.filter { it.isFeatured } }
    var featuredIndex by remember { mutableIntStateOf(0) }
    val heroDrama = featuredList.getOrElse(featuredIndex) { uiState.dramas.first() }
    val heroHasReminder = uiState.remindersMap[heroDrama.id]?.enabled == true
    val heroWatchStatus = WatchlistStatus.fromKey(uiState.watchlistMap[heroDrama.id]?.status)
    val dramaRows = remember(uiState.filteredHomeDramas) { uiState.filteredHomeDramas.chunked(2) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A0A1B),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                Brush.linearGradient(listOf(SakuraPink, Color(0xFFFF9EC3))),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF280515),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "New releases • Offline packs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val activeReminders = uiState.remindersMap.values.count { it.enabled }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                    modifier = Modifier.border(
                        1.dp,
                        SakuraPink.copy(alpha = 0.35f),
                        RoundedCornerShape(50)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (activeReminders > 0) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = if (activeReminders > 0) AmberReminder else SakuraPinkBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$activeReminders Alerts",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Featured Hero Banner
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 11f)
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            1.dp,
                            SakuraPink.copy(alpha = 0.35f),
                            RoundedCornerShape(24.dp)
                        )
                        .clickable { onDramaClick(heroDrama) }
                        .testTag("hero_featured_card")
                ) {
                    DramaPosterImage(
                        resId = R.drawable.img_hero_seoul_night_1798236301484,
                        contentDescription = heroDrama.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Velvet pink-dark gradient scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF140814).copy(alpha = 0.2f),
                                        Color(0xFF140814).copy(alpha = 0.55f),
                                        Color(0xFF0E0810).copy(alpha = 0.96f)
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadgePill(
                                text = stringResource(R.string.hero_badge_new),
                                containerColor = SakuraPink,
                                contentColor = Color(0xFF280515)
                            )
                            if (heroDrama.hasHindiDub) {
                                StatusBadgePill(
                                    text = "HINDI DUB",
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color(0xFF2E1111)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = AmberReminder,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${heroDrama.rating} • ${heroDrama.releaseDate}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = heroDrama.koreanTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = SakuraPinkBright
                        )
                        Text(
                            text = heroDrama.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = heroDrama.genres.joinToString(" • ") + "  |  ${heroDrama.totalEpisodes} Episodes",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onDramaClick(heroDrama) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SakuraPink,
                                    contentColor = Color(0xFF280515)
                                ),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("hero_explore_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.hero_watch_details),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                IconButton(
                                    onClick = { onQuickWatchlistToggle(heroDrama) },
                                    modifier = Modifier.testTag("hero_watchlist_button")
                                ) {
                                    Icon(
                                        imageVector = if (heroWatchStatus != null) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkAdd,
                                        contentDescription = "Save to Watchlist",
                                        tint = if (heroWatchStatus != null) SakuraPinkBright else Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                IconButton(
                                    onClick = { onToggleReminder(heroDrama) },
                                    modifier = Modifier.testTag("hero_reminder_button")
                                ) {
                                    Icon(
                                        imageVector = if (heroHasReminder) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                        contentDescription = stringResource(R.string.cd_toggle_reminder),
                                        tint = if (heroHasReminder) AmberReminder else Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Featured dot switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    featuredList.forEachIndexed { idx, _ ->
                        val selected = idx == featuredIndex
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(6.dp)
                                .width(if (selected) 24.dp else 8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) SakuraPink else MaterialTheme.colorScheme.outline)
                                .clickable { featuredIndex = idx }
                        )
                    }
                }
            }
        }

        // Airing & Episode Reminder Schedule
        if (uiState.airingDramas.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.section_airing_schedule),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Tap bell for alerts",
                            style = MaterialTheme.typography.labelMedium,
                            color = SakuraPinkBright
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.airingDramas, key = { it.id }) { drama ->
                            val hasReminder = uiState.remindersMap[drama.id]?.enabled == true
                            AiringReminderCard(
                                drama = drama,
                                hasReminder = hasReminder,
                                onCardClick = { onDramaClick(drama) },
                                onBellClick = { onToggleReminder(drama) }
                            )
                        }
                    }
                }
            }
        }

        // Hindi Dubbed Showcase
        if (uiState.hindiDubbedDramas.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Hindi Dubbed",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            StatusBadgePill(
                                text = "हिन्दी डब्ड",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = "See all",
                            style = MaterialTheme.typography.labelLarge,
                            color = SakuraPinkBright,
                            modifier = Modifier
                                .clickable { onSelectGenre("Hindi Dubbed") }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("home_hindi_see_all")
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.hindiDubbedDramas, key = { "hi_${it.id}" }) { drama ->
                            DramaPosterCard(
                                drama = drama,
                                watchlistStatus = WatchlistStatus.fromKey(uiState.watchlistMap[drama.id]?.status),
                                hasReminder = uiState.remindersMap[drama.id]?.enabled == true,
                                onClick = { onDramaClick(drama) },
                                modifier = Modifier.width(152.dp)
                            )
                        }
                    }
                }
            }
        }

        // Genre Filter Chips
        item {
            val homeChips = remember {
                listOf("All", "Hindi Dubbed") + KDramaCatalog.allGenres.filter { it != "All" }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.section_new_releases),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(homeChips) { genre ->
                        val selected = uiState.selectedHomeGenre == genre
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectGenre(genre) },
                            label = { Text(genre) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SakuraPink,
                                selectedLabelColor = Color(0xFF280515),
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = SakuraPink
                            ),
                            modifier = Modifier.testTag("home_genre_chip_$genre")
                        )
                    }
                }
            }
        }

        // 2-Column Drama Grid
        items(dramaRows) { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { drama ->
                    DramaPosterCard(
                        drama = drama,
                        watchlistStatus = WatchlistStatus.fromKey(uiState.watchlistMap[drama.id]?.status),
                        hasReminder = uiState.remindersMap[drama.id]?.enabled == true,
                        onClick = { onDramaClick(drama) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AiringReminderCard(
    drama: KDrama,
    hasReminder: Boolean,
    onCardClick: () -> Unit,
    onBellClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(268.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(
                1.dp,
                if (hasReminder) AmberReminder.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onCardClick),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DramaPosterImage(
                resId = drama.posterResId,
                contentDescription = drama.title,
                modifier = Modifier
                    .width(56.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = drama.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = drama.nextEpisodeLabel ?: "New Episode Soon",
                    style = MaterialTheme.typography.bodySmall,
                    color = SakuraPinkBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = drama.nextEpisodeAirDay ?: drama.releaseDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onBellClick,
                modifier = Modifier
                    .background(
                        if (hasReminder) AmberReminder.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        CircleShape
                    )
                    .testTag("airing_bell_${drama.id}")
            ) {
                Icon(
                    imageVector = if (hasReminder) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                    contentDescription = stringResource(R.string.cd_toggle_reminder),
                    tint = if (hasReminder) AmberReminder else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
