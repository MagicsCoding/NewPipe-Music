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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.schabi.newpipe.music.model.MusicArtist
import org.schabi.newpipe.music.model.MusicCollection
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.model.SearchFilter
import org.schabi.newpipe.music.ui.components.TrackRow
import org.schabi.newpipe.music.ui.icons.MusicIcons
import org.schabi.newpipe.music.ui.theme.AmoledBlack
import org.schabi.newpipe.music.ui.theme.SurfaceElevated
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary
import org.schabi.newpipe.music.viewmodel.MusicSearchUiState

@Composable
fun SearchScreen(
    searchState: MusicSearchUiState,
    activeTrackUrl: String?,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onFilterSelect: (SearchFilter) -> Unit,
    onClose: () -> Unit,
    onTrackClick: (MusicTrack, List<MusicTrack>) -> Unit,
    onCollectionClick: (MusicCollection) -> Unit,
    onArtistClick: (MusicArtist) -> Unit,
    onDownloadTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(imageVector = MusicIcons.ArrowBack, contentDescription = "Back")
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(SurfaceElevated)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchState.query.isEmpty()) {
                    Text(
                        text = "Search songs, artists, albums...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                BasicTextField(
                    value = searchState.query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (searchState.query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(imageVector = MusicIcons.Close, contentDescription = "Clear")
                }
            } else {
                IconButton(onClick = onSearchSubmit) {
                    Icon(imageVector = MusicIcons.Search, contentDescription = "Search")
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SearchFilter.entries.filter { it != SearchFilter.ALL }) { filter ->
                val selected = searchState.filter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onFilterSelect(filter) },
                    label = { Text(filter.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = TextPrimary
                    )
                )
            }
        }

        if (searchState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            itemsIndexed(searchState.results.artists, key = { index, item -> "artist_${index}_${item.url}" }) { _, artist ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onArtistClick(artist) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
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
                            Icon(imageVector = MusicIcons.MusicNote, contentDescription = null, tint = TextSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = artist.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = "Artist", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            itemsIndexed(searchState.results.collections, key = { index, item -> "col_${index}_${item.url}" }) { _, collection ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCollectionClick(collection) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(6.dp))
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
                            Icon(imageVector = MusicIcons.LibraryMusic, contentDescription = null, tint = TextSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = collection.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = collection.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                    }
                }
            }

            itemsIndexed(searchState.results.tracks, key = { index, item -> "track_${index}_${item.url}" }) { _, track ->
                TrackRow(
                    track = track,
                    isActive = track.url == activeTrackUrl,
                    onClick = { onTrackClick(track, searchState.results.tracks) },
                    onDownloadClick = { onDownloadTrack(track) }
                )
            }
        }
    }
}
