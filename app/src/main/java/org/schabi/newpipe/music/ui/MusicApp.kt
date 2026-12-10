package org.schabi.newpipe.music.ui

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.schabi.newpipe.music.model.MusicTab
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.ui.components.DynamicAuroraCanvas
import org.schabi.newpipe.music.ui.components.FloatingMiniPlayer
import org.schabi.newpipe.music.ui.components.FloatingNavDock
import org.schabi.newpipe.music.ui.components.GlassNavRail
import org.schabi.newpipe.music.ui.screens.AddToPlaylistSheet
import org.schabi.newpipe.music.ui.screens.ArtistScreen
import org.schabi.newpipe.music.ui.screens.AudioControlsSheet
import org.schabi.newpipe.music.ui.screens.DiscoverScreen
import org.schabi.newpipe.music.ui.screens.EqualizerSheet
import org.schabi.newpipe.music.ui.screens.ExploreScreen
import org.schabi.newpipe.music.ui.screens.LibraryScreen
import org.schabi.newpipe.music.ui.screens.NowPlayingSheet
import org.schabi.newpipe.music.ui.screens.SearchScreen
import org.schabi.newpipe.music.ui.screens.SettingsSheet
import org.schabi.newpipe.music.ui.theme.DynamicPalette
import org.schabi.newpipe.music.ui.theme.DynamicPaletteExtractor
import org.schabi.newpipe.music.ui.theme.MusicTheme
import org.schabi.newpipe.music.viewmodel.MusicViewModel

@Composable
fun MusicApp(
    viewModel: MusicViewModel,
    onDownloadTrack: (MusicTrack) -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE ||
        configuration.screenWidthDp >= 640

    val selectedTab by viewModel.selectedTab.collectAsState()
    val selectedService by viewModel.selectedService.collectAsState()
    val homeState by viewModel.homeState.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    val collectionDetail by viewModel.collectionDetail.collectAsState()
    val artistDetail by viewModel.artistDetail.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    val relatedTracks by viewModel.relatedTracks.collectAsState()
    val lyricsState by viewModel.lyricsState.collectAsState()
    val sleepTimerRemainingSec by viewModel.sleepTimerRemainingSec.collectAsState()
    val isNowPlayingExpanded by viewModel.isNowPlayingExpanded.collectAsState()
    val isEqualizerOpen by viewModel.isEqualizerOpen.collectAsState()
    val isAudioControlsOpen by viewModel.isAudioControlsOpen.collectAsState()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsState()
    val playlistPickerTrack by viewModel.playlistPickerTrack.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val discoverListState = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val activeTrack = playerState.currentTrack
    val context = LocalContext.current
    var dynamicPalette by remember { mutableStateOf(DynamicPalette()) }

    LaunchedEffect(activeTrack?.thumbnailUrl, activeTrack?.title) {
        dynamicPalette = DynamicPaletteExtractor.extract(
            context = context,
            imageUrl = activeTrack?.thumbnailUrl,
            fallbackSeed = activeTrack?.title ?: activeTrack?.artist
        )
    }

    val dynamicAccent = dynamicPalette.primary
    val bottomOverlayPadding = when {
        isLandscape && activeTrack != null -> 104.dp
        isLandscape -> 28.dp
        activeTrack != null -> 180.dp
        else -> 104.dp
    }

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

    MusicTheme(palette = dynamicPalette) {
        Box(modifier = Modifier.fillMaxSize()) {
            DynamicAuroraCanvas(
                palette = dynamicPalette,
                isPlaying = playerState.isPlaying
            )

            Row(modifier = Modifier.fillMaxSize()) {
                if (isLandscape) {
                    GlassNavRail(
                        selectedTab = selectedTab,
                        isSearchOpen = searchState.isOpen,
                        onSelectTab = { tab ->
                            viewModel.closeArtist()
                            viewModel.closeSearch()
                            viewModel.selectTab(tab)
                        },
                        onOpenSearch = { viewModel.openSearch() },
                        onOpenEqualizer = { viewModel.setEqualizerOpen(true) },
                        onOpenSettings = { viewModel.setSettingsOpen(true) }
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    val activeUrl = activeTrack?.url
                    Crossfade(
                        targetState = selectedTab,
                        animationSpec = tween(durationMillis = 220),
                        label = "tabCrossfade"
                    ) { tab ->
                        when (tab) {
                            MusicTab.DISCOVER -> DiscoverScreen(
                                homeState = homeState,
                                selectedService = selectedService,
                                activeTrackUrl = activeUrl,
                                accentColor = dynamicAccent,
                                isLandscape = isLandscape,
                                bottomContentPadding = bottomOverlayPadding,
                                onRefresh = { viewModel.refreshAll() },
                                onOpenSearch = { viewModel.openSearch() },
                                onSelectService = { viewModel.selectService(it) },
                                onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                                onCollectionClick = { collection ->
                                    viewModel.selectTab(MusicTab.LIBRARY)
                                    viewModel.openCollection(collection)
                                },
                                onMoodClick = { mood -> viewModel.openMood(mood) },
                                onDownloadTrack = onDownloadTrack,
                                onOpenEqualizer = { viewModel.setEqualizerOpen(true) },
                                onOpenSettings = { viewModel.setSettingsOpen(true) },
                                listState = discoverListState
                            )

                            MusicTab.CHARTS -> ExploreScreen(
                                homeState = homeState,
                                activeTrackUrl = activeUrl,
                                isLandscape = isLandscape,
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
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = searchState.isOpen,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        SearchScreen(
                            searchState = searchState,
                            selectedService = selectedService,
                            moods = homeState.moods,
                            activeTrackUrl = activeUrl,
                            accentColor = dynamicAccent,
                            isLandscape = isLandscape,
                            onSelectService = { viewModel.selectService(it) },
                            onQueryChange = { viewModel.updateSearchQuery(it) },
                            onSearchSubmit = { viewModel.executeSearch() },
                            onSuggestionClick = { suggestion -> viewModel.executeSearch(suggestion) },
                            onFilterSelect = { viewModel.selectSearchFilter(it) },
                            onMoodClick = { mood -> viewModel.openMood(mood) },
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

                    androidx.compose.animation.AnimatedVisibility(
                        visible = artistDetail.detail != null,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 }),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 6 })
                    ) {
                        ArtistScreen(
                            artistState = artistDetail,
                            activeTrackUrl = activeUrl,
                            bottomContentPadding = bottomOverlayPadding,
                            onBack = { viewModel.closeArtist() },
                            onToggleFollow = { viewModel.toggleArtistSubscription() },
                            onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                            onPlayShuffled = { tracks -> viewModel.playShuffled(tracks) },
                            onDownloadTrack = onDownloadTrack
                        )
                    }

                    // Bottom Overlay: Floating Mini-Player + (in Portrait) Floating Pill Dock
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .then(
                                if (isLandscape || searchState.isOpen) {
                                    Modifier
                                        .navigationBarsPadding()
                                        .padding(bottom = 10.dp)
                                } else {
                                    Modifier
                                }
                            ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        androidx.compose.animation.AnimatedVisibility(
                            visible = activeTrack != null,
                            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
                        ) {
                            FloatingMiniPlayer(
                                playerState = playerState,
                                progressFlow = viewModel.playbackProgress,
                                palette = dynamicPalette,
                                onExpand = { viewModel.setNowPlayingExpanded(true) },
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onSkipNext = { viewModel.skipNext() },
                                onSkipPrevious = { viewModel.skipPrevious() }
                            )
                        }
                        if (!isLandscape && !searchState.isOpen) {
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
                }
            }

            AnimatedVisibility(
                visible = isNowPlayingExpanded && activeTrack != null,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                NowPlayingSheet(
                    playerState = playerState,
                    progressFlow = viewModel.playbackProgress,
                    relatedTracks = relatedTracks,
                    lyricsState = lyricsState,
                    sleepTimerRemainingSec = sleepTimerRemainingSec,
                    palette = dynamicPalette,
                    isLandscape = isLandscape,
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
                    onOpenAudioControls = { viewModel.setAudioControlsOpen(true) },
                    onAddToPlaylist = { track -> viewModel.openPlaylistPicker(track) },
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

            if (isAudioControlsOpen) {
                AudioControlsSheet(
                    playerState = playerState,
                    sleepTimerRemainingSec = sleepTimerRemainingSec,
                    onDismiss = { viewModel.setAudioControlsOpen(false) },
                    onUpdatePlaybackParams = { speed, pitch, skipSilence ->
                        viewModel.setPlaybackParameters(speed, pitch, skipSilence)
                    },
                    onSetSleepTimerMinutes = { minutes -> viewModel.setSleepTimerMinutes(minutes) }
                )
            }

            playlistPickerTrack?.let { track ->
                AddToPlaylistSheet(
                    track = track,
                    playlists = homeState.localPlaylists,
                    onDismiss = { viewModel.closePlaylistPicker() },
                    onSelectPlaylist = { playlistId, item -> viewModel.addTrackToPlaylist(playlistId, item) },
                    onCreatePlaylist = { name, item -> viewModel.createPlaylistAndAddTrack(name, item) }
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
