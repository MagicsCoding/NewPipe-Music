package org.schabi.newpipe.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import org.schabi.newpipe.music.model.MoodGenreChip
import org.schabi.newpipe.music.model.MusicCollection
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.ui.components.CollectionCard
import org.schabi.newpipe.music.ui.components.TrackRow
import org.schabi.newpipe.music.ui.components.TrackSquareCard
import org.schabi.newpipe.music.ui.theme.SurfaceElevated
import org.schabi.newpipe.music.ui.theme.TextSecondary
import org.schabi.newpipe.music.viewmodel.MusicHomeUiState

@Composable
fun HomeScreen(
    homeState: MusicHomeUiState,
    activeTrackUrl: String?,
    onTrackClick: (MusicTrack, List<MusicTrack>) -> Unit,
    onCollectionClick: (MusicCollection) -> Unit,
    onMoodClick: (MoodGenreChip) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    if (homeState.isLoading && homeState.trendingMusic.isEmpty() && homeState.listenAgain.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(homeState.moods) { mood ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceElevated)
                            .clickable { onMoodClick(mood) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = mood.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        if (homeState.listenAgain.isNotEmpty()) {
            item {
                SectionHeader(title = "Listen again")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(homeState.listenAgain, key = { index, item -> "listen_${index}_${item.url}" }) { _, track ->
                        TrackSquareCard(
                            track = track,
                            onClick = { onTrackClick(track, homeState.listenAgain) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        if (homeState.localPlaylists.isNotEmpty()) {
            item {
                SectionHeader(title = "Your playlists")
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
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        if (homeState.trendingMusic.isNotEmpty()) {
            item {
                SectionHeader(title = "Quick picks & charts")
            }
            itemsIndexed(homeState.trendingMusic.take(25), key = { index, item -> "trending_${index}_${item.url}" }) { _, track ->
                TrackRow(
                    track = track,
                    isActive = track.url == activeTrackUrl,
                    onClick = { onTrackClick(track, homeState.trendingMusic) },
                    onDownloadClick = { onDownloadTrack(track) }
                )
            }
        } else if (!homeState.isLoading) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Search for songs, artists, or tap a mood above to start listening.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 10.dp)
    )
}
