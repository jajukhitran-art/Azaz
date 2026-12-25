package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppTab
import com.example.data.model.KDrama
import com.example.data.model.WatchlistStatus
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.KDramaViewModel
import com.example.ui.components.DownloadQualitySheet
import com.example.ui.components.OfflinePlayerSheet
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.DramaDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.KDramaWorldTheme
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.VelvetSurface

class MainActivity : ComponentActivity() {
    private val viewModel: KDramaViewModel by viewModels { KDramaViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialDramaId = intent?.getStringExtra(ReminderNotificationHelper.EXTRA_DRAMA_ID)
        if (!initialDramaId.isNullOrBlank()) {
            viewModel.openDramaDetail(initialDramaId)
        }

        setContent {
            KDramaWorldTheme {
                KDramaWorldApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun KDramaWorldApp(viewModel: KDramaViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingReminderDrama by remember { mutableStateOf<KDrama?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingReminderDrama
        pendingReminderDrama = null
        if (target != null) {
            viewModel.toggleReminder(target, hasPermission = granted)
        }
    }

    val onToggleReminderWithPermission: (KDrama) -> Unit = { drama ->
        val alreadyEnabled = uiState.remindersMap[drama.id]?.enabled == true
        if (alreadyEnabled) {
            viewModel.toggleReminder(drama, hasPermission = true)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderNotificationHelper.hasNotificationPermission(context)
        ) {
            pendingReminderDrama = drama
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.toggleReminder(drama, hasPermission = true)
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val activeDrama = uiState.selectedDrama

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (activeDrama == null) {
                NavigationBar(
                    containerColor = VelvetSurface,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = uiState.selectedTab == tab
                        val icon = when (tab) {
                            AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                            AppTab.SEARCH -> if (selected) Icons.Rounded.Search else Icons.Outlined.Search
                            AppTab.WATCHLIST -> if (selected) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder
                            AppTab.DOWNLOADS -> if (selected) Icons.Rounded.Download else Icons.Outlined.Download
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                if (tab == AppTab.DOWNLOADS && uiState.activeDownloadCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = SakuraPink,
                                                contentColor = Color(0xFF280515)
                                            ) {
                                                Text(uiState.activeDownloadCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(icon, contentDescription = tab.label)
                                }
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF280515),
                                selectedTextColor = SakuraPink,
                                indicatorColor = SakuraPink,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (activeDrama != null) {
                DramaDetailScreen(
                    drama = activeDrama,
                    uiState = uiState,
                    onBack = viewModel::closeDramaDetail,
                    onSetWatchlistStatus = { status ->
                        viewModel.setWatchlistStatus(activeDrama, status)
                    },
                    onToggleReminder = { onToggleReminderWithPermission(activeDrama) },
                    onOpenDownloadSheet = { ep, variety ->
                        viewModel.openDownloadSheet(activeDrama, ep, variety)
                    },
                    onToggleEpisodeWatched = { ep -> viewModel.toggleEpisodeWatched(activeDrama, ep) },
                    onPlayOffline = viewModel::openOfflinePlayer
                )
            } else {
                AnimatedContent(
                    targetState = uiState.selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tab_content",
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) { tab ->
                    when (tab) {
                        AppTab.HOME -> HomeScreen(
                            uiState = uiState,
                            onSelectGenre = viewModel::selectHomeGenre,
                            onDramaClick = { viewModel.openDramaDetail(it.id) },
                            onToggleReminder = onToggleReminderWithPermission,
                            onQuickWatchlistToggle = { drama ->
                                val current = WatchlistStatus.fromKey(uiState.watchlistMap[drama.id]?.status)
                                val next = if (current == null) WatchlistStatus.PLAN_TO_WATCH else null
                                viewModel.setWatchlistStatus(drama, next)
                            }
                        )
                        AppTab.SEARCH -> SearchScreen(
                            uiState = uiState,
                            onQueryChange = viewModel::updateSearchQuery,
                            onGenreChange = viewModel::updateSearchGenre,
                            onPlatformChange = viewModel::updateSearchPlatform,
                            onLanguageChange = viewModel::updateSearchLanguage,
                            onSortChange = viewModel::updateSearchSort,
                            onDramaClick = { viewModel.openDramaDetail(it.id) }
                        )
                        AppTab.WATCHLIST -> WatchlistScreen(
                            uiState = uiState,
                            onFilterChange = viewModel::setWatchlistFilter,
                            onDramaClick = { viewModel.openDramaDetail(it.id) },
                            onStatusChange = { drama, status ->
                                viewModel.setWatchlistStatus(drama, status)
                            },
                            onIncrementEpisode = viewModel::incrementWatchedEpisode
                        )
                        AppTab.DOWNLOADS -> DownloadsScreen(
                            uiState = uiState,
                            onFilterChange = viewModel::setDownloadFilter,
                            onPause = viewModel::pauseDownload,
                            onResume = viewModel::resumeDownload,
                            onDelete = viewModel::deleteDownload,
                            onClearAll = viewModel::clearAllDownloads,
                            onPlayOffline = viewModel::openOfflinePlayer,
                            onOpenDrama = { viewModel.openDramaDetail(it.id) }
                        )
                    }
                }
            }
        }
    }

    // Download Quality & Variety Sheet
    val target = uiState.downloadSheetTarget
    if (target != null) {
        DownloadQualitySheet(
            drama = target.drama,
            preselectedEpisode = target.selectedEpisode,
            preselectedVariety = target.preselectedVariety,
            onDismiss = viewModel::closeDownloadSheet,
            onConfirmDownload = { eps, quality, variety ->
                viewModel.startDownload(target.drama, eps, quality, variety)
            }
        )
    }

    // Offline Episode Player Sheet
    val playerDownload = uiState.activeOfflinePlayer
    if (playerDownload != null) {
        val playerDrama = uiState.dramas.find { it.id == playerDownload.dramaId }
        OfflinePlayerSheet(
            download = playerDownload,
            drama = playerDrama,
            onDismiss = viewModel::closeOfflinePlayer
        )
    }
}
