package org.schabi.newpipe.music.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.schabi.newpipe.music.model.MusicTab
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.ui.components.MiniPlayerBar
import org.schabi.newpipe.music.ui.icons.MusicIcons
import org.schabi.newpipe.music.ui.screens.EqualizerSheet
import org.schabi.newpipe.music.ui.screens.ExploreScreen
import org.schabi.newpipe.music.ui.screens.HomeScreen
import org.schabi.newpipe.music.ui.screens.LibraryScreen
import org.schabi.newpipe.music.ui.screens.NowPlayingSheet
import org.schabi.newpipe.music.ui.screens.SearchScreen
import org.schabi.newpipe.music.ui.theme.AmoledBlack
import org.schabi.newpipe.music.ui.theme.MusicTheme
import org.schabi.newpipe.music.ui.theme.SurfaceDark
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary
import org.schabi.newpipe.music.viewmodel.MusicViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicApp(
    viewModel: MusicViewModel,
    onDownloadTrack: (MusicTrack) -> Unit,
    onOpenChannel: (Int, String, String) -> Unit
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val homeState by viewModel.homeState.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    val collectionDetail by viewModel.collectionDetail.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    val relatedTracks by viewModel.relatedTracks.collectAsState()
    val isNowPlayingExpanded by viewModel.isNowPlayingExpanded.collectAsState()
    val isEqualizerOpen by viewModel.isEqualizerOpen.collectAsState()

    BackHandler(enabled = isNowPlayingExpanded || searchState.isOpen || collectionDetail.collection != null) {
        when {
            isNowPlayingExpanded -> viewModel.setNowPlayingExpanded(false)
            searchState.isOpen -> viewModel.closeSearch()
            collectionDetail.collection != null -> viewModel.closeCollection()
        }
    }

    MusicTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = AmoledBlack,
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = AmoledBlack,
                            titleContentColor = TextPrimary
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = MusicIcons.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Music",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { viewModel.setEqualizerOpen(true) }) {
                                Icon(
                                    imageVector = MusicIcons.Equalizer,
                                    contentDescription = "Equalizer",
                                    tint = TextPrimary
                                )
                            }
                            IconButton(onClick = { viewModel.openSearch() }) {
                                Icon(
                                    imageVector = MusicIcons.Search,
                                    contentDescription = "Search",
                                    tint = TextPrimary
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    Column {
                        MiniPlayerBar(
                            playerState = playerState,
                            onExpand = { viewModel.setNowPlayingExpanded(true) },
                            onTogglePlayPause = { viewModel.togglePlayPause() },
                            onSkipNext = { viewModel.skipNext() }
                        )
                        NavigationBar(containerColor = SurfaceDark) {
                            MusicTab.entries.forEach { tab ->
                                val icon = when (tab) {
                                    MusicTab.HOME -> MusicIcons.Home
                                    MusicTab.EXPLORE -> MusicIcons.Explore
                                    MusicTab.LIBRARY -> MusicIcons.LibraryMusic
                                }
                                NavigationBarItem(
                                    selected = selectedTab == tab && !searchState.isOpen,
                                    onClick = {
                                        viewModel.closeSearch()
                                        viewModel.selectTab(tab)
                                    },
                                    icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TextPrimary,
                                        selectedTextColor = TextPrimary,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                val activeUrl = playerState.currentTrack?.url
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedTab) {
                        MusicTab.HOME -> HomeScreen(
                            homeState = homeState,
                            activeTrackUrl = activeUrl,
                            onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                            onCollectionClick = { collection ->
                                viewModel.selectTab(MusicTab.LIBRARY)
                                viewModel.openCollection(collection)
                            },
                            onMoodClick = { mood -> viewModel.openMood(mood) },
                            onDownloadTrack = onDownloadTrack
                        )

                        MusicTab.EXPLORE -> ExploreScreen(
                            homeState = homeState,
                            activeTrackUrl = activeUrl,
                            onMoodClick = { mood -> viewModel.openMood(mood) },
                            onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                            onDownloadTrack = onDownloadTrack
                        )

                        MusicTab.LIBRARY -> LibraryScreen(
                            homeState = homeState,
                            collectionDetail = collectionDetail,
                            activeTrackUrl = activeUrl,
                            onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                            onCollectionClick = { collection -> viewModel.openCollection(collection) },
                            onCloseCollection = { viewModel.closeCollection() },
                            onArtistClick = { artist ->
                                onOpenChannel(artist.serviceId, artist.url, artist.name)
                            },
                            onDownloadTrack = onDownloadTrack
                        )
                    }
                }
            }

            if (searchState.isOpen) {
                SearchScreen(
                    searchState = searchState,
                    activeTrackUrl = playerState.currentTrack?.url,
                    onQueryChange = { viewModel.updateSearchQuery(it) },
                    onSearchSubmit = { viewModel.executeSearch() },
                    onFilterSelect = { viewModel.selectSearchFilter(it) },
                    onClose = { viewModel.closeSearch() },
                    onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                    onCollectionClick = { collection ->
                        viewModel.closeSearch()
                        viewModel.selectTab(MusicTab.LIBRARY)
                        viewModel.openCollection(collection)
                    },
                    onArtistClick = { artist ->
                        onOpenChannel(artist.serviceId, artist.url, artist.name)
                    },
                    onDownloadTrack = onDownloadTrack
                )
            }

            AnimatedVisibility(
                visible = isNowPlayingExpanded && playerState.currentTrack != null,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                NowPlayingSheet(
                    playerState = playerState,
                    relatedTracks = relatedTracks,
                    onCollapse = { viewModel.setNowPlayingExpanded(false) },
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onSkipNext = { viewModel.skipNext() },
                    onSkipPrevious = { viewModel.skipPrevious() },
                    onSeekTo = { viewModel.seekTo(it) },
                    onToggleShuffle = { viewModel.toggleShuffle() },
                    onCycleRepeat = { viewModel.cycleRepeatMode() },
                    onSelectPlaybackMode = { viewModel.setPlaybackMode(it) },
                    onSelectQueueIndex = { viewModel.skipToQueueIndex(it) },
                    onPlayRelatedTrack = { track -> viewModel.playTrack(track, relatedTracks) },
                    onOpenEqualizer = { viewModel.setEqualizerOpen(true) },
                    onDownloadTrack = onDownloadTrack
                )
            }

            if (isEqualizerOpen) {
                EqualizerSheet(
                    state = viewModel.equalizerState.collectAsState().value,
                    onDismiss = { viewModel.setEqualizerOpen(false) },
                    onToggleEnabled = { viewModel.setEqualizerEnabled(it) },
                    onSelectPreset = { viewModel.selectEqualizerPreset(it) },
                    onBandLevelChange = { band, level -> viewModel.setEqualizerBandLevel(band, level) }
                )
            }
        }
    }
}
