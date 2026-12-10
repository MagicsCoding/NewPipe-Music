package org.schabi.newpipe.music.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import kotlinx.coroutines.flow.StateFlow
import org.schabi.newpipe.music.model.MusicCollection
import org.schabi.newpipe.music.model.MusicTab
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.model.PlaybackProgress
import org.schabi.newpipe.music.model.PlayerUiState
import org.schabi.newpipe.music.ui.icons.MusicIcons
import org.schabi.newpipe.music.ui.theme.DynamicPalette
import org.schabi.newpipe.music.ui.theme.GlassBorder
import org.schabi.newpipe.music.ui.theme.GlassBorderSubtle
import org.schabi.newpipe.music.ui.theme.GlassDockBg
import org.schabi.newpipe.music.ui.theme.GlassFill
import org.schabi.newpipe.music.ui.theme.GlassFillStrong
import org.schabi.newpipe.music.ui.theme.ObsidianBg
import org.schabi.newpipe.music.ui.theme.SurfaceElevated
import org.schabi.newpipe.music.ui.theme.SurfaceHighlight
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary

@Composable
fun SmoothArtwork(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    sizePx: Int = 320,
    fallbackIcon: ImageVector = MusicIcons.MusicNote,
    fallbackIconSize: Dp = 24.dp
) {
    if (!url.isNullOrBlank()) {
        val context = LocalContext.current
        val request = remember(url, sizePx) {
            ImageRequest.Builder(context)
                .data(url)
                .size(sizePx)
                .crossfade(220)
                .build()
        }
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(fallbackIconSize)
            )
        }
    }
}

@Composable
fun DiscoverLoadingSkeleton(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shimmerX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            GlassFill,
            GlassFillStrong,
            GlassFill
        ),
        start = Offset(shimmerX - 300f, 0f),
        end = Offset(shimmerX, 300f)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .width(160.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(shimmerBrush)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(shimmerBrush)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .width(78.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(shimmerBrush)
                )
            }
        }
        repeat(5) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(shimmerBrush)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(shimmerBrush)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(shimmerBrush)
                    )
                }
            }
        }
    }
}

@Composable
fun DynamicAuroraCanvas(
    palette: DynamicPalette,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedPrimary by animateColorAsState(
        targetValue = palette.primary,
        animationSpec = tween(durationMillis = 800),
        label = "auroraPrimary"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = palette.secondary,
        animationSpec = tween(durationMillis = 800),
        label = "auroraSecondary"
    )
    val animatedBg by animateColorAsState(
        targetValue = palette.deepBg,
        animationSpec = tween(durationMillis = 800),
        label = "auroraBg"
    )

    val drift = rememberInfiniteTransition(label = "auroraDrift")
    val phase by drift.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraPhase"
    )
    val intensity by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.58f,
        animationSpec = tween(durationMillis = 600),
        label = "auroraIntensity"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = animatedBg)

        val orb1Center = Offset(
            x = size.width * (0.22f + 0.16f * phase),
            y = size.height * (0.14f + 0.08f * (1f - phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animatedPrimary.copy(alpha = 0.34f * intensity),
                    animatedPrimary.copy(alpha = 0.10f * intensity),
                    Color.Transparent
                ),
                center = orb1Center,
                radius = size.maxDimension * 0.62f
            ),
            radius = size.maxDimension * 0.62f,
            center = orb1Center
        )

        val orb2Center = Offset(
            x = size.width * (0.82f - 0.14f * phase),
            y = size.height * (0.68f - 0.10f * phase)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animatedSecondary.copy(alpha = 0.24f * intensity),
                    animatedSecondary.copy(alpha = 0.06f * intensity),
                    Color.Transparent
                ),
                center = orb2Center,
                radius = size.maxDimension * 0.55f
            ),
            radius = size.maxDimension * 0.55f,
            center = orb2Center
        )
    }
}

@Composable
fun AnimatedEqualizerBars(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "eqBars")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 540, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )

    Row(
        modifier = modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val heights = if (isPlaying) listOf(bar1, bar2, bar3) else listOf(0.35f, 0.55f, 0.35f)
        heights.forEach { frac ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(frac)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun InlineSearchPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(GlassFill)
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = MusicIcons.Search,
            contentDescription = "Search",
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = "Search songs, artists, moods...",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
fun GlassContainer(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    backgroundColor: Color = GlassFill,
    borderColor: Color = GlassBorderSubtle,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = shape),
        content = content
    )
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    tint: Color = TextPrimary
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(GlassFill)
            .border(1.dp, GlassBorderSubtle, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun QuickPickCard(
    track: MusicTrack,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassContainer(
        shape = RoundedCornerShape(14.dp),
        backgroundColor = if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else GlassFill,
        borderColor = if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else GlassBorderSubtle,
        modifier = modifier
            .height(60.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmoothArtwork(
                url = track.thumbnailUrl,
                contentDescription = track.title,
                sizePx = 180,
                fallbackIconSize = 22.dp,
                modifier = Modifier
                    .size(60.dp)
                    .background(SurfaceElevated)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isActive) MaterialTheme.colorScheme.primary else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = track.artist.ifBlank { "Unknown Artist" },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TrackRow(
    track: MusicTrack,
    onClick: () -> Unit,
    onDownloadClick: (() -> Unit)? = null,
    isActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .clip(shape)
            .background(
                if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent
            )
            .then(
                if (isActive) {
                    Modifier.border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            SmoothArtwork(
                url = track.thumbnailUrl,
                contentDescription = track.title,
                sizePx = 180,
                modifier = Modifier.matchParentSize()
            )
            if (isActive) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = MusicIcons.Equalizer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isActive) MaterialTheme.colorScheme.primary else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            val subtitle = remember(track.artist, track.durationSeconds) {
                buildString {
                    append(track.artist.ifBlank { "Unknown Artist" })
                    if (track.durationSeconds > 0) {
                        append(" • ")
                        append(formatDuration(track.durationSeconds))
                    }
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (onDownloadClick != null) {
            IconButton(onClick = onDownloadClick) {
                Icon(
                    imageVector = MusicIcons.Download,
                    contentDescription = "Download",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CollectionCard(
    collection: MusicCollection,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(156.dp)
            .clickable(onClick = onClick)
    ) {
        GlassContainer(
            shape = RoundedCornerShape(16.dp),
            backgroundColor = SurfaceElevated,
            borderColor = GlassBorderSubtle,
            modifier = Modifier.size(156.dp)
        ) {
            SmoothArtwork(
                url = collection.thumbnailUrl,
                contentDescription = collection.title,
                sizePx = 360,
                fallbackIcon = MusicIcons.LibraryMusic,
                fallbackIconSize = 44.dp,
                modifier = Modifier.matchParentSize()
            )
            if (collection.streamCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(1.dp, GlassBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${collection.streamCount} tracks",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = collection.title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = collection.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FloatingMiniPlayer(
    playerState: PlayerUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    palette: DynamicPalette,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = playerState.currentTrack ?: return
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(22.dp)
    var swipeOffsetX by remember { mutableFloatStateOf(0f) }

    Surface(
        color = Color.Transparent,
        shape = shape,
        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f)),
        shadowElevation = 12.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .graphicsLayer { translationX = swipeOffsetX * 0.35f }
            .pointerInput(track.url) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        when {
                            swipeOffsetX < -110f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSkipNext()
                            }

                            swipeOffsetX > 110f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSkipPrevious()
                            }
                        }
                        swipeOffsetX = 0f
                    },
                    onDragCancel = { swipeOffsetX = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        swipeOffsetX = (swipeOffsetX + dragAmount).coerceIn(-220f, 220f)
                    }
                )
            }
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        palette.primary.copy(alpha = 0.36f),
                        palette.secondary.copy(alpha = 0.22f),
                        GlassDockBg
                    )
                )
            )
            .clickable(onClick = onExpand)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceHighlight),
                    contentAlignment = Alignment.Center
                ) {
                    SmoothArtwork(
                        url = track.thumbnailUrl,
                        contentDescription = track.title,
                        sizePx = 160,
                        modifier = Modifier.matchParentSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AnimatedEqualizerBars(
                            isPlaying = playerState.isPlaying,
                            color = palette.primary
                        )
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = track.artist.ifBlank { "Unknown Artist" },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTogglePlayPause()
                    }
                ) {
                    Icon(
                        imageVector = if (playerState.isPlaying) MusicIcons.Pause else MusicIcons.PlayArrow,
                        contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                        tint = TextPrimary
                    )
                }
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSkipNext()
                    }
                ) {
                    Icon(
                        imageVector = MusicIcons.SkipNext,
                        contentDescription = "Next",
                        tint = TextPrimary
                    )
                }
            }

            MiniPlayerProgressBar(
                progressFlow = progressFlow,
                accentColor = palette.primary
            )
        }
    }
}

@Composable
private fun MiniPlayerProgressBar(
    progressFlow: StateFlow<PlaybackProgress>,
    accentColor: Color
) {
    val progressState by progressFlow.collectAsState()
    val fraction = if (progressState.durationMs > 0L) {
        (progressState.positionMs.toFloat() / progressState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier
            .fillMaxWidth()
            .height(2.5.dp),
        color = accentColor,
        trackColor = Color.White.copy(alpha = 0.1f)
    )
}

@Composable
fun FloatingNavDock(
    selectedTab: MusicTab,
    isSearchOpen: Boolean,
    onSelectTab: (MusicTab) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = GlassDockBg,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, GlassBorder),
            shadowElevation = 12.dp,
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MusicTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab && !isSearchOpen
                    val icon = when (tab) {
                        MusicTab.DISCOVER -> MusicIcons.Explore
                        MusicTab.CHARTS -> MusicIcons.MusicNote
                        MusicTab.LIBRARY -> MusicIcons.LibraryMusic
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (isSelected) GlassFillStrong else Color.Transparent)
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) TextPrimary else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        Surface(
            color = GlassDockBg,
            shape = CircleShape,
            border = BorderStroke(1.dp, GlassBorder),
            shadowElevation = 12.dp,
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenSearch)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = MusicIcons.Search,
                    contentDescription = "Search",
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun GlassNavRail(
    selectedTab: MusicTab,
    isSearchOpen: Boolean,
    onSelectTab: (MusicTab) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = GlassDockBg,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, GlassBorder),
        shadowElevation = 12.dp,
        modifier = modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
            .width(76.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassIconButton(
                    icon = MusicIcons.Search,
                    contentDescription = "Search",
                    onClick = onOpenSearch,
                    tint = if (isSearchOpen) MaterialTheme.colorScheme.primary else TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                MusicTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab && !isSearchOpen
                    val icon = when (tab) {
                        MusicTab.DISCOVER -> MusicIcons.Explore
                        MusicTab.CHARTS -> MusicIcons.MusicNote
                        MusicTab.LIBRARY -> MusicIcons.LibraryMusic
                    }
                    Column(
                        modifier = Modifier
                            .width(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) GlassFillStrong else Color.Transparent)
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) TextPrimary else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassIconButton(
                    icon = MusicIcons.Equalizer,
                    contentDescription = "Equalizer",
                    onClick = onOpenEqualizer,
                    size = 38.dp
                )
                GlassIconButton(
                    icon = MusicIcons.Settings,
                    contentDescription = "Settings",
                    onClick = onOpenSettings,
                    size = 38.dp
                )
            }
        }
    }
}

@Composable
fun FeaturedTrackHeroCard(
    track: MusicTrack,
    accentColor: Color,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(shape)
            .background(SurfaceElevated)
            .border(1.dp, GlassBorder, shape)
            .clickable(onClick = onPlayClick)
    ) {
        SmoothArtwork(
            url = track.thumbnailUrl,
            contentDescription = track.title,
            sizePx = 640,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.92f),
                            ObsidianBg.copy(alpha = 0.68f),
                            accentColor.copy(alpha = 0.25f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.26f))
                        .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "FEATURED DISCOVERY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = track.artist.ifBlank { "Unknown Artist" },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(TextPrimary)
                            .clickable(onClick = onPlayClick)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = MusicIcons.PlayArrow,
                            contentDescription = "Play",
                            tint = ObsidianBg,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Play now",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianBg
                        )
                    }
                    GlassIconButton(
                        icon = MusicIcons.Download,
                        contentDescription = "Download",
                        onClick = onDownloadClick,
                        size = 36.dp
                    )
                }
            }
        }
    }
}

fun formatDuration(seconds: Long): String {
    if (seconds <= 0L) return "0:00"
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, secs)
    } else {
        "%d:%02d".format(minutes, secs)
    }
}

fun formatDurationMs(ms: Long): String = formatDuration(ms / 1000L)

fun formatSubscriberCount(count: Long): String = when {
    count >= 1_000_000L -> "%.1fM subscribers".format(count / 1_000_000.0)
    count >= 1_000L -> "%.1fK subscribers".format(count / 1_000.0)
    count > 0L -> "$count subscribers"
    else -> "Artist"
}
