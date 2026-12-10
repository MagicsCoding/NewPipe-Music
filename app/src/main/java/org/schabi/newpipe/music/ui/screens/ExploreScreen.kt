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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.schabi.newpipe.music.model.MoodGenreChip
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.ui.components.SectionHeader
import org.schabi.newpipe.music.ui.components.TrackRow
import org.schabi.newpipe.music.ui.theme.GlassBorderSubtle
import org.schabi.newpipe.music.ui.theme.SurfaceElevated
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary
import org.schabi.newpipe.music.viewmodel.MusicHomeUiState

@Composable
fun ExploreScreen(
    homeState: MusicHomeUiState,
    activeTrackUrl: String?,
    isLandscape: Boolean,
    bottomContentPadding: Dp,
    onMoodClick: (MoodGenreChip) -> Unit,
    onTrackClick: (MusicTrack, List<MusicTrack>) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    val moodColumns = if (isLandscape) 4 else 2

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = bottomContentPadding)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text(
                    text = "Charts & Moods",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
                Text(
                    text = "Browse vibes, genres & top hits",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        item {
            SectionHeader(title = "Moods & genres")
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                homeState.moods.chunked(moodColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { mood ->
                            val moodColor = Color(mood.accentHex)
                            val shape = RoundedCornerShape(16.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .clip(shape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                moodColor.copy(alpha = 0.45f),
                                                SurfaceElevated.copy(alpha = 0.85f)
                                            )
                                        )
                                    )
                                    .border(1.dp, GlassBorderSubtle, shape)
                                    .clickable { onMoodClick(mood) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = mood.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.align(Alignment.BottomStart)
                                )
                            }
                        }
                        repeat(moodColumns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (homeState.trendingMusic.isNotEmpty()) {
            item {
                SectionHeader(title = "Top charts", subtitle = "Most popular tracks")
            }
            if (isLandscape) {
                val indexedTracks = homeState.trendingMusic.withIndex().toList()
                itemsIndexed(
                    indexedTracks.chunked(2),
                    key = { rowIdx, pair -> "chart_row_${rowIdx}_${pair.first().value.url}" }
                ) { _, pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { indexed ->
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "%02d".format(indexed.index + 1),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (indexed.index < 3) MaterialTheme.colorScheme.primary else TextSecondary,
                                    modifier = Modifier
                                        .padding(start = 12.dp)
                                        .width(28.dp)
                                )
                                TrackRow(
                                    track = indexed.value,
                                    isActive = indexed.value.url == activeTrackUrl,
                                    onClick = { onTrackClick(indexed.value, homeState.trendingMusic) },
                                    onDownloadClick = { onDownloadTrack(indexed.value) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                itemsIndexed(
                    homeState.trendingMusic,
                    key = { index, item -> "chart_${index}_${item.url}" }
                ) { index, track ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "%02d".format(index + 1),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (index < 3) MaterialTheme.colorScheme.primary else TextSecondary,
                            modifier = Modifier
                                .padding(start = 18.dp)
                                .width(30.dp)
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
}
