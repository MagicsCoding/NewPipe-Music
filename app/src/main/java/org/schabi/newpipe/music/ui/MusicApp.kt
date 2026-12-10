package org.schabi.newpipe.music.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.schabi.newpipe.music.model.MusicTab
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.ui.components.AmbientBackdrop
import org.schabi.newpipe.music.ui.components.FloatingMiniPlayer
import org.schabi.newpipe.music.ui.components.FloatingNavDock
import org.schabi.newpipe.music.ui.screens.ArtistScreen
import org.schabi.newpipe.music.ui.screens.EqualizerSheet
import org.schabi.newpipe.music.ui.screens.ExploreScreen
import org.schabi.newpipe.music.ui.screens.HomeScreen
import org.schabi.newpipe.music.ui.screens.LibraryScreen
import org.schabi.newpipe.music.ui.screens.NowPlayingSheet
import org.schabi.newpipe.music.ui.screens.SearchScreen
import org.schabi.newpipe.music.ui.screens.SettingsSheet
import org.schabi.newpipe.music.ui.theme.MusicTheme
import org.schabi.newpipe.music.ui.theme.ambientAccentFor
import org.schabi.newpipe.music.viewmodel.MusicViewModel

@Composable
fun MusicApp(
    viewModel: MusicViewModel,
    onDownloadTrack: (MusicTrack) -> Unit
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val homeState by viewModel.homeState.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    val collectionDetail by viewModel.collectionDetail.collectAsState()
    val artistDetail by viewModel.artistDetail.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    val relatedTracks by viewModel.relatedTracks.collectAsState()
    val isNowPlayingExpanded by viewModel.isNowPlayingExpanded.collectAsState()
    val isEqualizerOpen by viewModel.isEqualizerOpen.collectAsState()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsState()

    val activeTrack = playerState.currentTrack
    val dynamicAccent = ambientAccentFor(activeTrack?.title ?: activeTrack?.artist)
    val bottomOverlayPadding = if (activeTrack != null) 180.dp else 104.dp

    BackHandler(
        enabled = isNowPlayingExpanded ||
            artistDetail.detail != null ||
            searchState.isOpen ||
            collectionDetail.collection != null
    ) {
        when {
            isNowPlayingExpanded -> viewModel.setNowPlayingExpanded(false)
            artistDetail.detail != null -> viewModel.closeArtist()
            searchState.isOpen -> viewModel.closeSearch()
            collectionDetail.collection != null -> viewModel.closeCollection()
        }
    }

    MusicTheme(accentColor = dynamicAccent) {
        Box(modifier = Modifier.fillMaxSize()) {
            AmbientBackdrop(accentColor = dynamicAccent)

            val activeUrl = activeTrack?.url
            when (selectedTab) {
                MusicTab.HOME -> HomeScreen(
                    homeState = homeState,
                    activeTrackUrl = activeUrl,
                    bottomContentPadding = bottomOverlayPadding,
                    onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                    onCollectionClick = { collection ->
                        viewModel.selectTab(MusicTab.LIBRARY)
                        viewModel.openCollection(collection)
                    },
                    onMoodClick = { mood -> viewModel.openMood(mood) },
                    onDownloadTrack = onDownloadTrack,
                    onOpenEqualizer = { viewModel.setEqualizerOpen(true) },
                    onOpenSettings = { viewModel.setSettingsOpen(true) }
                )

                MusicTab.EXPLORE -> ExploreScreen(
                    homeState = homeState,
                    activeTrackUrl = activeUrl,
                    bottomContentPadding = bottomOverlayPadding,
                    onMoodClick = { mood -> viewModel.openMood(mood) },
                    onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                    onDownloadTrack = onDownloadTrack
                )

                MusicTab.LIBRARY -> LibraryScreen(
                    homeState = homeState,
                    collectionDetail = collectionDetail,
                    activeTrackUrl = activeUrl,
                    bottomContentPadding = bottomOverlayPadding,
                    onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                    onPlayShuffled = { tracks -> viewModel.playShuffled(tracks) },
                    onCollectionClick = { collection -> viewModel.openCollection(collection) },
                    onCloseCollection = { viewModel.closeCollection() },
                    onArtistClick = { artist -> viewModel.openArtist(artist) },
                    onDownloadTrack = onDownloadTrack
                )
            }

            AnimatedVisibility(
                visible = searchState.isOpen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                SearchScreen(
                    searchState = searchState,
                    activeTrackUrl = activeUrl,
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
                        viewModel.closeSearch()
                        viewModel.openArtist(artist)
                    },
                    onDownloadTrack = onDownloadTrack
                )
            }

            AnimatedVisibility(
                visible = artistDetail.detail != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 6 })
            ) {
                ArtistScreen(
                    artistState = artistDetail,
                    activeTrackUrl = activeUrl,
                    bottomContentPadding = bottomOverlayPadding,
                    onBack = { viewModel.closeArtist() },
                    onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                    onPlayShuffled = { tracks -> viewModel.playShuffled(tracks) },
                    onDownloadTrack = onDownloadTrack
                )
            }

            // Floating Glass Mini-Player + Floating Pill Bottom Dock
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .then(
                        if (searchState.isOpen) {
                            Modifier
                                .navigationBarsPadding()
                                .padding(bottom = 10.dp)
                        } else {
                            Modifier
                        }
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FloatingMiniPlayer(
                    playerState = playerState,
                    accentColor = dynamicAccent,
                    onExpand = { viewModel.setNowPlayingExpanded(true) },
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onSkipNext = { viewModel.skipNext() }
                )
                if (!searchState.isOpen) {
                    FloatingNavDock(
                        selectedTab = selectedTab,
                        isSearchOpen = searchState.isOpen,
                        onSelectTab = { tab ->
                            viewModel.closeArtist()
                            viewModel.closeSearch()
                            viewModel.selectTab(tab)
                        },
                        onOpenSearch = { viewModel.openSearch() }
                    )
                }
            }

            AnimatedVisibility(
                visible = isNowPlayingExpanded && activeTrack != null,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                NowPlayingSheet(
                    playerState = playerState,
                    relatedTracks = relatedTracks,
                    accentColor = dynamicAccent,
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
                    onOpenArtist = { track ->
                        val artistUrl = track.artistUrl
                        if (!artistUrl.isNullOrBlank()) {
                            viewModel.setNowPlayingExpanded(false)
                            viewModel.openArtistByUrl(track.serviceId, artistUrl, track.artist)
                        }
                    },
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

            if (isSettingsOpen) {
                SettingsSheet(
                    onDismiss = { viewModel.setSettingsOpen(false) },
                    onRefreshLibrary = { viewModel.refreshAll() },
                    onOpenEqualizer = { viewModel.setEqualizerOpen(true) },
                    onClearHistory = { viewModel.clearListeningHistory() }
                )
            }
        }
    }
}
