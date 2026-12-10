package org.schabi.newpipe.music.ui.screens

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.StateFlow
import org.schabi.newpipe.music.model.LyricsUiState
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.model.PlaybackMode
import org.schabi.newpipe.music.model.PlaybackProgress
import org.schabi.newpipe.music.model.PlayerUiState
import org.schabi.newpipe.music.ui.components.DynamicAuroraCanvas
import org.schabi.newpipe.music.ui.components.GlassIconButton
import org.schabi.newpipe.music.ui.components.SmoothArtwork
import org.schabi.newpipe.music.ui.components.TrackRow
import org.schabi.newpipe.music.ui.components.formatDurationMs
import org.schabi.newpipe.music.ui.icons.MusicIcons
import org.schabi.newpipe.music.ui.theme.DynamicPalette
import org.schabi.newpipe.music.ui.theme.GlassBorder
import org.schabi.newpipe.music.ui.theme.GlassDockBg
import org.schabi.newpipe.music.ui.theme.GlassFill
import org.schabi.newpipe.music.ui.theme.GlassFillStrong
import org.schabi.newpipe.music.ui.theme.ObsidianBg
import org.schabi.newpipe.music.ui.theme.SurfaceElevated
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary

@Composable
fun NowPlayingSheet(
    playerState: PlayerUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    relatedTracks: List<MusicTrack>,
    lyricsState: LyricsUiState,
    sleepTimerRemainingSec: Int?,
    palette: DynamicPalette,
    isLandscape: Boolean,
    onCollapse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSelectPlaybackMode: (PlaybackMode) -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onPlayRelatedTrack: (MusicTrack) -> Unit,
    onOpenArtist: (MusicTrack) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenAudioControls: () -> Unit,
    onAddToPlaylist: (MusicTrack) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    val track = playerState.currentTrack ?: return
    val accentColor = palette.primary
    var selectedBottomTab by remember { mutableIntStateOf(0) }
    var isQueueExpanded by remember { mutableStateOf(false) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val artScale by animateFloatAsState(
        targetValue = if (playerState.isPlaying) 1f else 0.9f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "artScale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { translationY = dragOffsetY.coerceAtLeast(0f) }
            .pointerInput(isQueueExpanded) {
                if (!isQueueExpanded) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragOffsetY > 180f) {
                                onCollapse()
                            }
                            dragOffsetY = 0f
                        },
                        onDragCancel = { dragOffsetY = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragOffsetY = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                        }
                    )
                }
            }
            .background(palette.deepBg)
    ) {
        DynamicAuroraCanvas(
            palette = palette,
            isPlaying = playerState.isPlaying
        )
        if (!track.thumbnailUrl.isNullOrBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SmoothArtwork(
                url = track.thumbnailUrl,
                contentDescription = null,
                sizePx = 120,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.28f }
                    .blur(48.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.deepBg.copy(alpha = 0.62f),
                            ObsidianBg.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        if (isLandscape) {
            LandscapeNowPlayingContent(
                track = track,
                playerState = playerState,
                progressFlow = progressFlow,
                relatedTracks = relatedTracks,
                lyricsState = lyricsState,
                sleepTimerRemainingSec = sleepTimerRemainingSec,
                accentColor = accentColor,
                artScale = artScale,
                selectedTab = selectedBottomTab,
                onSelectTab = { selectedBottomTab = it },
                onCollapse = onCollapse,
                onTogglePlayPause = onTogglePlayPause,
                onSkipNext = onSkipNext,
                onSkipPrevious = onSkipPrevious,
                onSeekTo = onSeekTo,
                onToggleShuffle = onToggleShuffle,
                onCycleRepeat = onCycleRepeat,
                onSelectPlaybackMode = onSelectPlaybackMode,
                onSelectQueueIndex = onSelectQueueIndex,
                onPlayRelatedTrack = onPlayRelatedTrack,
                onOpenArtist = onOpenArtist,
                onOpenEqualizer = onOpenEqualizer,
                onOpenAudioControls = onOpenAudioControls,
                onAddToPlaylist = onAddToPlaylist,
                onDownloadTrack = onDownloadTrack
            )
        } else {
            PortraitNowPlayingContent(
                track = track,
                playerState = playerState,
                progressFlow = progressFlow,
                relatedTracks = relatedTracks,
                lyricsState = lyricsState,
                sleepTimerRemainingSec = sleepTimerRemainingSec,
                accentColor = accentColor,
                artScale = artScale,
                selectedBottomTab = selectedBottomTab,
                isQueueExpanded = isQueueExpanded,
                onSelectBottomTab = { tab ->
                    if (selectedBottomTab == tab) {
                        isQueueExpanded = !isQueueExpanded
                    } else {
                        selectedBottomTab = tab
                        isQueueExpanded = true
                    }
                },
                onCollapse = onCollapse,
                onTogglePlayPause = onTogglePlayPause,
                onSkipNext = onSkipNext,
                onSkipPrevious = onSkipPrevious,
                onSeekTo = onSeekTo,
                onToggleShuffle = onToggleShuffle,
                onCycleRepeat = onCycleRepeat,
                onSelectPlaybackMode = onSelectPlaybackMode,
                onSelectQueueIndex = onSelectQueueIndex,
                onPlayRelatedTrack = onPlayRelatedTrack,
                onOpenArtist = onOpenArtist,
                onOpenEqualizer = onOpenEqualizer,
                onOpenAudioControls = onOpenAudioControls,
                onAddToPlaylist = onAddToPlaylist,
                onDownloadTrack = onDownloadTrack
            )
        }
    }
}

@Composable
private fun LandscapeNowPlayingContent(
    track: MusicTrack,
    playerState: PlayerUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    relatedTracks: List<MusicTrack>,
    lyricsState: LyricsUiState,
    sleepTimerRemainingSec: Int?,
    accentColor: Color,
    artScale: Float,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onCollapse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSelectPlaybackMode: (PlaybackMode) -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onPlayRelatedTrack: (MusicTrack) -> Unit,
    onOpenArtist: (MusicTrack) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenAudioControls: () -> Unit,
    onAddToPlaylist: (MusicTrack) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Left Pane: Top controls + Large Animated Artwork
        Column(
            modifier = Modifier
                .weight(0.44f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(
                    icon = MusicIcons.ExpandMore,
                    contentDescription = "Collapse",
                    onClick = onCollapse
                )
                SongVideoToggle(
                    mode = playerState.playbackMode,
                    onSelect = onSelectPlaybackMode
                )
                GlassIconButton(
                    icon = MusicIcons.Equalizer,
                    contentDescription = "Equalizer",
                    onClick = onOpenEqualizer
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp)
                    .aspectRatio(1f)
                    .graphicsLayer {
                        scaleX = artScale
                        scaleY = artScale
                    }
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = accentColor,
                        spotColor = accentColor
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, GlassBorder, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                SmoothArtwork(
                    url = track.thumbnailUrl,
                    contentDescription = track.title,
                    sizePx = 720,
                    fallbackIconSize = 64.dp,
                    modifier = Modifier.matchParentSize()
                )
            }
        }

        // Right Pane: Metadata + Scrubber + Controls + Live Queue/Related Panel
        Column(
            modifier = Modifier
                .weight(0.56f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TrackMetaAndScrubber(
                track = track,
                playerState = playerState,
                progressFlow = progressFlow,
                sleepTimerRemainingSec = sleepTimerRemainingSec,
                accentColor = accentColor,
                onSeekTo = onSeekTo,
                onOpenArtist = onOpenArtist,
                onOpenAudioControls = onOpenAudioControls,
                onAddToPlaylist = onAddToPlaylist,
                onDownloadTrack = onDownloadTrack
            )

            PlaybackControlsRow(
                playerState = playerState,
                accentColor = accentColor,
                onToggleShuffle = onToggleShuffle,
                onSkipPrevious = onSkipPrevious,
                onTogglePlayPause = onTogglePlayPause,
                onSkipNext = onSkipNext,
                onCycleRepeat = onCycleRepeat
            )

            Surface(
                color = GlassDockBg,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = TextPrimary
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { onSelectTab(0) },
                            text = { Text("UP NEXT (${playerState.queue.size})", fontWeight = FontWeight.SemiBold) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { onSelectTab(1) },
                            text = { Text("LYRICS", fontWeight = FontWeight.SemiBold) }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { onSelectTab(2) },
                            text = { Text("RELATED", fontWeight = FontWeight.SemiBold) }
                        )
                    }
                    when (selectedTab) {
                        0 -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            itemsIndexed(playerState.queue) { index, qTrack ->
                                TrackRow(
                                    track = qTrack,
                                    isActive = index == playerState.queueIndex,
                                    onClick = { onSelectQueueIndex(index) }
                                )
                            }
                        }

                        1 -> SyncedLyricsPanel(
                            lyricsState = lyricsState,
                            progressFlow = progressFlow,
                            accentColor = accentColor,
                            onSeekTo = onSeekTo,
                            modifier = Modifier.fillMaxSize()
                        )

                        else -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            itemsIndexed(relatedTracks) { _, rTrack ->
                                TrackRow(
                                    track = rTrack,
                                    isActive = rTrack.url == track.url,
                                    onClick = { onPlayRelatedTrack(rTrack) },
                                    onDownloadClick = { onDownloadTrack(rTrack) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortraitNowPlayingContent(
    track: MusicTrack,
    playerState: PlayerUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    relatedTracks: List<MusicTrack>,
    lyricsState: LyricsUiState,
    sleepTimerRemainingSec: Int?,
    accentColor: Color,
    artScale: Float,
    selectedBottomTab: Int,
    isQueueExpanded: Boolean,
    onSelectBottomTab: (Int) -> Unit,
    onCollapse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSelectPlaybackMode: (PlaybackMode) -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onPlayRelatedTrack: (MusicTrack) -> Unit,
    onOpenArtist: (MusicTrack) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenAudioControls: () -> Unit,
    onAddToPlaylist: (MusicTrack) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GlassIconButton(
                icon = MusicIcons.ExpandMore,
                contentDescription = "Collapse",
                onClick = onCollapse
            )

            SongVideoToggle(
                mode = playerState.playbackMode,
                onSelect = onSelectPlaybackMode
            )

            GlassIconButton(
                icon = MusicIcons.Equalizer,
                contentDescription = "Equalizer",
                onClick = onOpenEqualizer
            )
        }

        if (!isQueueExpanded) {
            var artSwipeX by remember(track.url) { mutableFloatStateOf(0f) }
            val haptic = LocalHapticFeedback.current
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = artScale
                            scaleY = artScale
                            translationX = artSwipeX * 0.4f
                        }
                        .pointerInput(track.url) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    when {
                                        artSwipeX < -120f -> {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSkipNext()
                                        }

                                        artSwipeX > 120f -> {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSkipPrevious()
                                        }
                                    }
                                    artSwipeX = 0f
                                },
                                onDragCancel = { artSwipeX = 0f },
                                onHorizontalDrag = { _, dragAmount ->
                                    artSwipeX = (artSwipeX + dragAmount).coerceIn(-240f, 240f)
                                }
                            )
                        }
                        .shadow(
                            elevation = 24.dp,
                            shape = RoundedCornerShape(26.dp),
                            ambientColor = accentColor,
                            spotColor = accentColor
                        )
                        .clip(RoundedCornerShape(26.dp))
                        .background(SurfaceElevated)
                        .border(1.5.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    SmoothArtwork(
                        url = track.thumbnailUrl,
                        contentDescription = track.title,
                        sizePx = 720,
                        fallbackIconSize = 72.dp,
                        modifier = Modifier.matchParentSize()
                    )
                }

                TrackMetaAndScrubber(
                    track = track,
                    playerState = playerState,
                    progressFlow = progressFlow,
                    sleepTimerRemainingSec = sleepTimerRemainingSec,
                    accentColor = accentColor,
                    onSeekTo = onSeekTo,
                    onOpenArtist = onOpenArtist,
                    onOpenAudioControls = onOpenAudioControls,
                    onAddToPlaylist = onAddToPlaylist,
                    onDownloadTrack = onDownloadTrack
                )

                PlaybackControlsRow(
                    playerState = playerState,
                    accentColor = accentColor,
                    onToggleShuffle = onToggleShuffle,
                    onSkipPrevious = onSkipPrevious,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onCycleRepeat = onCycleRepeat
                )
            }
        }

        Surface(
            color = GlassDockBg,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                TabRow(
                    selectedTabIndex = selectedBottomTab,
                    containerColor = Color.Transparent,
                    contentColor = TextPrimary
                ) {
                    Tab(
                        selected = selectedBottomTab == 0,
                        onClick = { onSelectBottomTab(0) },
                        text = { Text("UP NEXT (${playerState.queue.size})", fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = selectedBottomTab == 1,
                        onClick = { onSelectBottomTab(1) },
                        text = { Text("LYRICS", fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = selectedBottomTab == 2,
                        onClick = { onSelectBottomTab(2) },
                        text = { Text("RELATED", fontWeight = FontWeight.SemiBold) }
                    )
                }

                if (isQueueExpanded) {
                    when (selectedBottomTab) {
                        0 -> LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(420.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            itemsIndexed(playerState.queue) { index, qTrack ->
                                TrackRow(
                                    track = qTrack,
                                    isActive = index == playerState.queueIndex,
                                    onClick = { onSelectQueueIndex(index) }
                                )
                            }
                        }

                        1 -> SyncedLyricsPanel(
                            lyricsState = lyricsState,
                            progressFlow = progressFlow,
                            accentColor = accentColor,
                            onSeekTo = onSeekTo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(420.dp)
                        )

                        else -> LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(420.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            itemsIndexed(relatedTracks) { _, rTrack ->
                                TrackRow(
                                    track = rTrack,
                                    isActive = rTrack.url == track.url,
                                    onClick = { onPlayRelatedTrack(rTrack) },
                                    onDownloadClick = { onDownloadTrack(rTrack) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncedLyricsPanel(
    lyricsState: LyricsUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    accentColor: Color,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (lyricsState.isLoading) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = accentColor)
        }
        return
    }

    if (lyricsState.lines.isEmpty()) {
        Box(
            modifier = modifier.padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No synced lyrics / captions available for this track.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        return
    }

    val progress by progressFlow.collectAsState()
    val activeIndex = lyricsState.lines.indexOfLast { it.startMs <= progress.positionMs }
    val listState = rememberLazyListState()

    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0) {
            listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!lyricsState.languageLabel.isNullOrBlank()) {
            item {
                Text(
                    text = "Synced captions • ${lyricsState.languageLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
            }
        }
        itemsIndexed(
            lyricsState.lines,
            key = { index, line -> "lyric_${index}_${line.startMs}" }
        ) { index, line ->
            val isActive = index == activeIndex
            Text(
                text = line.text,
                fontSize = if (isActive) 22.sp else 16.sp,
                lineHeight = if (isActive) 28.sp else 22.sp,
                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (isActive) TextPrimary else TextSecondary.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSeekTo(line.startMs) }
                    .padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun TrackMetaAndScrubber(
    track: MusicTrack,
    playerState: PlayerUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    sleepTimerRemainingSec: Int?,
    accentColor: Color,
    onSeekTo: (Long) -> Unit,
    onOpenArtist: (MusicTrack) -> Unit,
    onOpenAudioControls: () -> Unit,
    onAddToPlaylist: (MusicTrack) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit
) {
    val hasActiveFx = sleepTimerRemainingSec != null ||
        playerState.playbackSpeed !in 0.98f..1.02f ||
        playerState.playbackPitch !in 0.98f..1.02f ||
        playerState.skipSilence

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = track.artist.ifBlank { "Unknown Artist" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(enabled = !track.artistUrl.isNullOrBlank()) {
                        onOpenArtist(track)
                    }
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassIconButton(
                    icon = MusicIcons.Timer,
                    contentDescription = "Audio FX and Sleep Timer",
                    onClick = onOpenAudioControls,
                    size = 38.dp,
                    tint = if (hasActiveFx) accentColor else TextPrimary
                )
                GlassIconButton(
                    icon = MusicIcons.PlaylistAdd,
                    contentDescription = "Add to playlist",
                    onClick = { onAddToPlaylist(track) },
                    size = 38.dp
                )
                GlassIconButton(
                    icon = MusicIcons.Download,
                    contentDescription = "Download",
                    onClick = { onDownloadTrack(track) },
                    size = 38.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        IsolatedTrackScrubber(
            trackUrl = track.url,
            progressFlow = progressFlow,
            onSeekTo = onSeekTo
        )
    }
}

@Composable
private fun IsolatedTrackScrubber(
    trackUrl: String,
    progressFlow: StateFlow<PlaybackProgress>,
    onSeekTo: (Long) -> Unit
) {
    val progress by progressFlow.collectAsState()
    val duration = progress.durationMs.coerceAtLeast(1L)
    var draggingPosition by remember(trackUrl) { mutableStateOf<Float?>(null) }
    val sliderValue = draggingPosition
        ?: (progress.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Slider(
        value = sliderValue,
        onValueChange = { draggingPosition = it },
        onValueChangeFinished = {
            draggingPosition?.let { fraction ->
                onSeekTo((fraction * duration).toLong())
            }
            draggingPosition = null
        },
        colors = SliderDefaults.colors(
            thumbColor = TextPrimary,
            activeTrackColor = TextPrimary,
            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = formatDurationMs(
                draggingPosition?.let { (it * duration).toLong() } ?: progress.positionMs
            ),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = formatDurationMs(progress.durationMs),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun PlaybackControlsRow(
    playerState: PlayerUiState,
    accentColor: Color,
    onToggleShuffle: () -> Unit,
    onSkipPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onCycleRepeat: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleShuffle) {
            Icon(
                imageVector = MusicIcons.Shuffle,
                contentDescription = "Shuffle",
                tint = if (playerState.isShuffled) accentColor else TextSecondary
            )
        }

        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSkipPrevious()
            },
            modifier = Modifier.size(52.dp)
        ) {
            Icon(
                imageVector = MusicIcons.SkipPrevious,
                contentDescription = "Previous",
                tint = TextPrimary,
                modifier = Modifier.size(36.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(68.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = accentColor,
                    spotColor = accentColor
                )
                .clip(CircleShape)
                .background(TextPrimary)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTogglePlayPause()
                },
            contentAlignment = Alignment.Center
        ) {
            if (playerState.isBuffering) {
                CircularProgressIndicator(
                    color = ObsidianBg,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                Icon(
                    imageVector = if (playerState.isPlaying) MusicIcons.Pause else MusicIcons.PlayArrow,
                    contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                    tint = ObsidianBg,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSkipNext()
            },
            modifier = Modifier.size(52.dp)
        ) {
            Icon(
                imageVector = MusicIcons.SkipNext,
                contentDescription = "Next",
                tint = TextPrimary,
                modifier = Modifier.size(36.dp)
            )
        }

        IconButton(onClick = onCycleRepeat) {
            Icon(
                imageVector = MusicIcons.Repeat,
                contentDescription = "Repeat",
                tint = if (playerState.repeatMode != 0) accentColor else TextSecondary
            )
        }
    }
}

@Composable
private fun SongVideoToggle(
    mode: PlaybackMode,
    onSelect: (PlaybackMode) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(GlassFill)
            .border(1.dp, GlassBorder, RoundedCornerShape(22.dp))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TogglePill(
            text = "Song",
            selected = mode == PlaybackMode.SONG,
            onClick = { onSelect(PlaybackMode.SONG) }
        )
        Spacer(modifier = Modifier.width(2.dp))
        TogglePill(
            text = "Video",
            selected = mode == PlaybackMode.VIDEO,
            onClick = { onSelect(PlaybackMode.VIDEO) }
        )
    }
}

@Composable
private fun TogglePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) GlassFillStrong else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) TextPrimary else TextSecondary
        )
    }
}
