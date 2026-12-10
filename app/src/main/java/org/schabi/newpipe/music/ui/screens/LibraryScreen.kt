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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.schabi.newpipe.music.model.LibraryFilter
import org.schabi.newpipe.music.model.MusicArtist
import org.schabi.newpipe.music.model.MusicCollection
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.ui.components.CollectionCard
import org.schabi.newpipe.music.ui.components.GlassContainer
import org.schabi.newpipe.music.ui.components.GlassIconButton
import org.schabi.newpipe.music.ui.components.SectionHeader
import org.schabi.newpipe.music.ui.components.TrackRow
import org.schabi.newpipe.music.ui.icons.MusicIcons
import org.schabi.newpipe.music.ui.theme.GlassBorder
import org.schabi.newpipe.music.ui.theme.GlassBorderSubtle
import org.schabi.newpipe.music.ui.theme.GlassFill
import org.schabi.newpipe.music.ui.theme.GlassFillStrong
import org.schabi.newpipe.music.ui.theme.SurfaceElevated
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary
import org.schabi.newpipe.music.viewmodel.MusicCollectionDetailState
import org.schabi.newpipe.music.viewmodel.MusicHomeUiState

@Composable
fun LibraryScreen(
    homeState: MusicHomeUiState,
    collectionDetail: MusicCollectionDetailState,
    activeTrackUrl: String?,
    bottomContentPadding: Dp,
    onTrackClick: (MusicTrack, List<MusicTrack>) -> Unit,
    onPlayShuffled: (List<MusicTrack>) -> Unit,
    onCollectionClick: (MusicCollection) -> Unit,
    onCloseCollection: () -> Unit,
    onArtistClick: (MusicArtist) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    if (collectionDetail.collection != null) {
        CollectionDetailView(
            detail = collectionDetail,
            activeTrackUrl = activeTrackUrl,
            bottomContentPadding = bottomContentPadding,
            onBack = onCloseCollection,
            onTrackClick = onTrackClick,
            onPlayShuffled = onPlayShuffled,
            onDownloadTrack = onDownloadTrack,
            modifier = modifier
        )
        return
    }

    var selectedFilter by remember { mutableStateOf(LibraryFilter.ALL) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = bottomContentPadding)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
                Text(
                    text = "Your artists, playlists & history",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(LibraryFilter.entries) { filter ->
                    val selected = selectedFilter == filter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else GlassFill)
                            .border(
                                1.dp,
                                if (selected) Color.Transparent else GlassBorderSubtle,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedFilter = filter }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        val showArtists = selectedFilter == LibraryFilter.ALL || selectedFilter == LibraryFilter.ARTISTS
        val showPlaylists = selectedFilter == LibraryFilter.ALL || selectedFilter == LibraryFilter.PLAYLISTS
        val showHistory = selectedFilter == LibraryFilter.ALL || selectedFilter == LibraryFilter.HISTORY

        if (showArtists && homeState.subscribedArtists.isNotEmpty()) {
            item {
                SectionHeader(title = "Artists")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(
                        homeState.subscribedArtists,
                        key = { index, item -> "artist_${index}_${item.url}" }
                    ) { _, artist ->
                        Column(
                            modifier = Modifier
                                .width(86.dp)
                                .clickable { onArtistClick(artist) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceElevated)
                                    .border(1.5.dp, GlassBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!artist.thumbnailUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = artist.thumbnailUrl,
                                        contentDescription = artist.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.matchParentSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = MusicIcons.Person,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = artist.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        if (showPlaylists && homeState.localPlaylists.isNotEmpty()) {
            item {
                SectionHeader(title = "Local playlists")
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

        if (showHistory) {
            item {
                SectionHeader(title = "Recent activity")
            }

            if (homeState.listenAgain.isEmpty()) {
                item {
                    GlassContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Your local listening history, playlists, and followed artists will appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(
                    homeState.listenAgain,
                    key = { index, item -> "recent_${index}_${item.url}" }
                ) { _, track ->
                    TrackRow(
                        track = track,
                        isActive = track.url == activeTrackUrl,
                        onClick = { onTrackClick(track, homeState.listenAgain) },
                        onDownloadClick = { onDownloadTrack(track) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionDetailView(
    detail: MusicCollectionDetailState,
    activeTrackUrl: String?,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onTrackClick: (MusicTrack, List<MusicTrack>) -> Unit,
    onPlayShuffled: (List<MusicTrack>) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    val collection = detail.collection ?: return
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = bottomContentPadding)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(
                    icon = MusicIcons.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = collection.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlassContainer(
                    shape = RoundedCornerShape(22.dp),
                    backgroundColor = SurfaceElevated,
                    borderColor = GlassBorder,
                    modifier = Modifier.size(196.dp)
                ) {
                    if (!collection.thumbnailUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = collection.thumbnailUrl,
                            contentDescription = collection.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    } else {
                        Icon(
                            imageVector = MusicIcons.LibraryMusic,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(56.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = collection.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = collection.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                if (detail.tracks.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onTrackClick(detail.tracks.first(), detail.tracks) },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(imageVector = MusicIcons.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play all", fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(GlassFillStrong)
                                .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                                .clickable { onPlayShuffled(detail.tracks) }
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = MusicIcons.Shuffle,
                                    contentDescription = null,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Shuffle",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (detail.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        } else {
            itemsIndexed(
                detail.tracks,
                key = { index, item -> "detail_${index}_${item.url}" }
            ) { _, track ->
                TrackRow(
                    track = track,
                    isActive = track.url == activeTrackUrl,
                    onClick = { onTrackClick(track, detail.tracks) },
                    onDownloadClick = { onDownloadTrack(track) }
                )
            }
        }
    }
}
