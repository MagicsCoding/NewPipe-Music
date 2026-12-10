package org.schabi.newpipe.music.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.model.PlaybackMode
import org.schabi.newpipe.music.model.PlayerUiState
import org.schabi.newpipe.music.ui.components.TrackRow
import org.schabi.newpipe.music.ui.components.formatDurationMs
import org.schabi.newpipe.music.ui.icons.MusicIcons
import org.schabi.newpipe.music.ui.theme.AmoledBlack
import org.schabi.newpipe.music.ui.theme.SurfaceDark
import org.schabi.newpipe.music.ui.theme.SurfaceElevated
import org.schabi.newpipe.music.ui.theme.SurfaceHighlight
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary

@Composable
fun NowPlayingSheet(
    playerState: PlayerUiState,
    relatedTracks: List<MusicTrack>,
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
    onOpenEqualizer: () -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    val track = playerState.currentTrack ?: return
    var selectedBottomTab by remember { mutableIntStateOf(0) }
    var isQueueExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                        SurfaceDark,
                        AmoledBlack
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top bar: Collapse, Song / Video Toggle, Equalizer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onCollapse) {
                Icon(
                    imageVector = MusicIcons.ExpandMore,
                    contentDescription = "Collapse",
                    tint = TextPrimary
                )
            }

            SongVideoToggle(
                mode = playerState.playbackMode,
                onSelect = onSelectPlaybackMode
            )

            IconButton(onClick = onOpenEqualizer) {
                Icon(
                    imageVector = MusicIcons.Equalizer,
                    contentDescription = "Equalizer",
                    tint = TextPrimary
                )
            }
        }

        if (!isQueueExpanded) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    if (!track.thumbnailUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = track.thumbnailUrl,
                            contentDescription = track.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    } else {
                        Icon(
                            imageVector = MusicIcons.MusicNote,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }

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
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onDownloadTrack(track) }) {
                            Icon(
                                imageVector = MusicIcons.Download,
                                contentDescription = "Download",
                                tint = TextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val duration = playerState.durationMs.coerceAtLeast(1L)
                    var draggingPosition by remember(track.url) { mutableStateOf<Float?>(null) }
                    val sliderValue = draggingPosition
                        ?: (playerState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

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
                            inactiveTrackColor = SurfaceHighlight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDurationMs(
                                draggingPosition?.let { (it * duration).toLong() } ?: playerState.positionMs
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = formatDurationMs(playerState.durationMs),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // Playback Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleShuffle) {
                        Icon(
                            imageVector = MusicIcons.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (playerState.isShuffled) MaterialTheme.colorScheme.primary else TextSecondary
                        )
                    }

                    IconButton(onClick = onSkipPrevious, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = MusicIcons.SkipPrevious,
                            contentDescription = "Previous",
                            tint = TextPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(TextPrimary)
                            .clickable(onClick = onTogglePlayPause),
                        contentAlignment = Alignment.Center
                    ) {
                        if (playerState.isBuffering) {
                            CircularProgressIndicator(
                                color = AmoledBlack,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (playerState.isPlaying) MusicIcons.Pause else MusicIcons.PlayArrow,
                                contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                                tint = AmoledBlack,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    IconButton(onClick = onSkipNext, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = MusicIcons.SkipNext,
                            contentDescription = "Next",
                            tint = TextPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    IconButton(onClick = onCycleRepeat) {
                        Icon(
                            imageVector = MusicIcons.Repeat,
                            contentDescription = "Repeat",
                            tint = if (playerState.repeatMode != 0) MaterialTheme.colorScheme.primary else TextSecondary
                        )
                    }
                }
            }
        }

        // Bottom Up Next / Related Drawer Header & List
        Surface(
            color = SurfaceElevated.copy(alpha = 0.7f),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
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
                        onClick = {
                            if (selectedBottomTab == 0) {
                                isQueueExpanded = !isQueueExpanded
                            } else {
                                selectedBottomTab = 0
                                isQueueExpanded = true
                            }
                        },
                        text = { Text("UP NEXT (${playerState.queue.size})") }
                    )
                    Tab(
                        selected = selectedBottomTab == 1,
                        onClick = {
                            if (selectedBottomTab == 1) {
                                isQueueExpanded = !isQueueExpanded
                            } else {
                                selectedBottomTab = 1
                                isQueueExpanded = true
                            }
                        },
                        text = { Text("RELATED") }
                    )
                }

                if (isQueueExpanded) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        if (selectedBottomTab == 0) {
                            itemsIndexed(playerState.queue) { index, qTrack ->
                                TrackRow(
                                    track = qTrack,
                                    isActive = index == playerState.queueIndex,
                                    onClick = { onSelectQueueIndex(index) }
                                )
                            }
                        } else {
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
private fun SongVideoToggle(
    mode: PlaybackMode,
    onSelect: (PlaybackMode) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceHighlight)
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
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) SurfaceElevated else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp),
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
