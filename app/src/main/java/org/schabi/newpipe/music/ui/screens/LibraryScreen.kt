package org.schabi.newpipe.music.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.schabi.newpipe.music.model.MusicArtist
import org.schabi.newpipe.music.model.MusicCollection
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.ui.components.CollectionCard
import org.schabi.newpipe.music.ui.components.TrackRow
import org.schabi.newpipe.music.ui.icons.MusicIcons
import org.schabi.newpipe.music.ui.theme.SurfaceElevated
import org.schabi.newpipe.music.ui.theme.TextSecondary
import org.schabi.newpipe.music.viewmodel.MusicCollectionDetailState
import org.schabi.newpipe.music.viewmodel.MusicHomeUiState

@Composable
fun LibraryScreen(
    homeState: MusicHomeUiState,
    collectionDetail: MusicCollectionDetailState,
    activeTrackUrl: String?,
    onTrackClick: (MusicTrack, List<MusicTrack>) -> Unit,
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
            onBack = onCloseCollection,
            onTrackClick = onTrackClick,
            onDownloadTrack = onDownloadTrack,
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        if (homeState.subscribedArtists.isNotEmpty()) {
            item {
                SectionHeader(title = "Artists")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(homeState.subscribedArtists, key = { index, item -> "artist_${index}_${item.url}" }) { _, artist ->
                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .clickable { onArtistClick(artist) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceElevated),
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
                                        imageVector = MusicIcons.MusicNote,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = artist.name,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (homeState.localPlaylists.isNotEmpty()) {
            item {
                SectionHeader(title = "Local playlists")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(homeState.localPlaylists, key = { index, item -> "playlist_${index}_${item.url}" }) { _, playlist ->
                        CollectionCard(
                            collection = playlist,
                            onClick = { onCollectionClick(playlist) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        item {
            SectionHeader(title = "Recent activity")
        }

        if (homeState.listenAgain.isEmpty()) {
            item {
                Text(
                    text = "Your local listening history, playlists, and followed artists will appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        } else {
            itemsIndexed(homeState.listenAgain, key = { index, item -> "recent_${index}_${item.url}" }) { _, track ->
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

@Composable
private fun CollectionDetailView(
    detail: MusicCollectionDetailState,
    activeTrackUrl: String?,
    onBack: () -> Unit,
    onTrackClick: (MusicTrack, List<MusicTrack>) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    val collection = detail.collection ?: return
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = MusicIcons.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = collection.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceElevated),
                    contentAlignment = Alignment.Center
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
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = collection.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                if (detail.tracks.isNotEmpty()) {
                    Button(
                        onClick = { onTrackClick(detail.tracks.first(), detail.tracks) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(imageVector = MusicIcons.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play all")
                    }
                }
            }
        }

        if (detail.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        } else {
            itemsIndexed(detail.tracks, key = { index, item -> "detail_${index}_${item.url}" }) { _, track ->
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
