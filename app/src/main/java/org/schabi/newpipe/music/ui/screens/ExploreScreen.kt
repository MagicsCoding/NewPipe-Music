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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.schabi.newpipe.music.model.MoodGenreChip
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.ui.components.TrackRow
import org.schabi.newpipe.music.ui.theme.SurfaceElevated
import org.schabi.newpipe.music.ui.theme.TextSecondary
import org.schabi.newpipe.music.viewmodel.MusicHomeUiState

@Composable
fun ExploreScreen(
    homeState: MusicHomeUiState,
    activeTrackUrl: String?,
    onMoodClick: (MoodGenreChip) -> Unit,
    onTrackClick: (MusicTrack, List<MusicTrack>) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            SectionHeader(title = "Moods & genres")
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                homeState.moods.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { mood ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceElevated)
                                    .clickable { onMoodClick(mood) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(6.dp)
                                        .height(54.dp)
                                        .background(Color(mood.accentHex))
                                )
                                Text(
                                    text = mood.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(start = 16.dp, end = 12.dp)
                                )
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (homeState.trendingMusic.isNotEmpty()) {
            item {
                SectionHeader(title = "Top charts")
            }
            itemsIndexed(homeState.trendingMusic, key = { index, item -> "chart_${index}_${item.url}" }) { index, track ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 16.dp).width(28.dp)
                    )
                    TrackRow(
                        track = track,
                        isActive = track.url == activeTrackUrl,
                        onClick = { onTrackClick(track, homeState.trendingMusic) },
                        onDownloadClick = { onDownloadTrack(track) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
