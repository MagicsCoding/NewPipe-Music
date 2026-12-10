package org.schabi.newpipe.music.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Calendar
import org.schabi.newpipe.music.model.MoodGenreChip
import org.schabi.newpipe.music.model.MusicBrand
import org.schabi.newpipe.music.model.MusicCollection
import org.schabi.newpipe.music.model.MusicServiceSource
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.ui.components.CollectionCard
import org.schabi.newpipe.music.ui.components.DiscoverLoadingSkeleton
import org.schabi.newpipe.music.ui.components.FeaturedTrackHeroCard
import org.schabi.newpipe.music.ui.components.GlassContainer
import org.schabi.newpipe.music.ui.components.GlassIconButton
import org.schabi.newpipe.music.ui.components.InlineSearchPill
import org.schabi.newpipe.music.ui.components.QuickPickCard
import org.schabi.newpipe.music.ui.components.SectionHeader
import org.schabi.newpipe.music.ui.components.TrackRow
import org.schabi.newpipe.music.ui.icons.MusicIcons
import org.schabi.newpipe.music.ui.theme.GlassBorderSubtle
import org.schabi.newpipe.music.ui.theme.GlassFill
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary
import org.schabi.newpipe.music.viewmodel.MusicHomeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    homeState: MusicHomeUiState,
    selectedService: MusicServiceSource,
    activeTrackUrl: String?,
    accentColor: Color,
    isLandscape: Boolean,
    bottomContentPadding: Dp,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onSelectService: (MusicServiceSource) -> Unit,
    onTrackClick: (MusicTrack, List<MusicTrack>) -> Unit,
    onCollectionClick: (MusicCollection) -> Unit,
    onMoodClick: (MoodGenreChip) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    if (homeState.isLoading && homeState.trendingMusic.isEmpty() && homeState.listenAgain.isEmpty()) {
        DiscoverLoadingSkeleton(modifier = modifier)
        return
    }

    val featuredTrack = homeState.trendingMusic.firstOrNull() ?: homeState.listenAgain.firstOrNull()
    val discoverTracks = if (homeState.trendingMusic.size > 1) {
        homeState.trendingMusic.drop(1).take(24)
    } else {
        homeState.trendingMusic
    }

    PullToRefreshBox(
        isRefreshing = homeState.isLoading,
        onRefresh = onRefresh,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomContentPadding)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Discover",
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "$greeting â€¢ ${MusicBrand.APP_NAME}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    if (!isLandscape) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassIconButton(
                                icon = MusicIcons.Equalizer,
                                contentDescription = "Equalizer",
                                onClick = onOpenEqualizer
                            )
                            GlassIconButton(
                                icon = MusicIcons.Settings,
                                contentDescription = "Settings",
                                onClick = onOpenSettings
                            )
                        }
                    }
                }
            }

            // Inline Search Pill + Multi-Service Source Switcher
            item {
                if (!isLandscape) {
                    InlineSearchPill(
                        onClick = onOpenSearch,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(MusicServiceSource.entries) { service ->
                        val isSelected = selectedService == service
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else GlassFill)
                                .border(
                                    1.dp,
                                    if (isSelected) Color.Transparent else GlassBorderSubtle,
                                    RoundedCornerShape(18.dp)
                                )
                                .clickable { onSelectService(service) }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = service.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Featured Hero + Listen Again (side-by-side in Landscape, stacked in Portrait)
            if (featuredTrack != null) {
                item {
                    if (isLandscape && homeState.listenAgain.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            FeaturedTrackHeroCard(
                                track = featuredTrack,
                                accentColor = accentColor,
                                onPlayClick = {
                                    val list = homeState.trendingMusic.ifEmpty { homeState.listenAgain }
                                    onTrackClick(featuredTrack, list)
                                },
                                onDownloadClick = { onDownloadTrack(featuredTrack) },
                                modifier = Modifier.weight(1.1f)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                homeState.listenAgain.take(4).chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { track ->
                                            QuickPickCard(
                                                track = track,
                                                isActive = track.url == activeTrackUrl,
                                                onClick = { onTrackClick(track, homeState.listenAgain) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        FeaturedTrackHeroCard(
                            track = featuredTrack,
                            accentColor = accentColor,
                            onPlayClick = {
                                val list = homeState.trendingMusic.ifEmpty { homeState.listenAgain }
                                onTrackClick(featuredTrack, list)
                            },
                            onDownloadClick = { onDownloadTrack(featuredTrack) },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(homeState.moods) { mood ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(GlassFill)
                                .border(1.dp, GlassBorderSubtle, RoundedCornerShape(20.dp))
                                .clickable { onMoodClick(mood) }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(mood.accentHex))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = mood.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (!isLandscape && homeState.listenAgain.isNotEmpty()) {
                item {
                    SectionHeader(title = "Listen again", subtitle = "Jump right back in")
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        homeState.listenAgain.take(6).chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { track ->
                                    QuickPickCard(
                                        track = track,
                                        isActive = track.url == activeTrackUrl,
                                        onClick = { onTrackClick(track, homeState.listenAgain) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }

            if (homeState.localPlaylists.isNotEmpty()) {
                item {
                    SectionHeader(title = "Your playlists")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        itemsIndexed(
                            homeState.localPlaylists,
                            key = { index, item -> "playlist_${index}_${item.url}" }
                        ) { _, playlist ->
                            CollectionCard(
                                collection = playlist,
                                onClick = { onCollectionClick(playlist) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }

            if (discoverTracks.isNotEmpty()) {
                item {
                    SectionHeader(title = "Fresh picks & trending", subtitle = "Play instantly")
                }
                if (isLandscape) {
                    itemsIndexed(
                        discoverTracks.chunked(2),
                        key = { index, pair -> "row_${index}_${pair.first().url}" }
                    ) { _, pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { track ->
                                TrackRow(
                                    track = track,
                                    isActive = track.url == activeTrackUrl,
                                    onClick = { onTrackClick(track, homeState.trendingMusic) },
                                    onDownloadClick = { onDownloadTrack(track) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        discoverTracks,
                        key = { index, item -> "trending_${index}_${item.url}" }
                    ) { _, track ->
                        TrackRow(
                            track = track,
                            isActive = track.url == activeTrackUrl,
                            onClick = { onTrackClick(track, homeState.trendingMusic) },
                            onDownloadClick = { onDownloadTrack(track) }
                        )
                    }
                }
            } else if (!homeState.isLoading) {
                item {
                    GlassContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "Tap a mood pill above or use Search to discover songs, albums, and artists.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }
        }
    }
}
