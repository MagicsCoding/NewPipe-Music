package org.schabi.newpipe.music.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.schabi.newpipe.music.model.MoodGenreChip
import org.schabi.newpipe.music.model.MusicArtist
import org.schabi.newpipe.music.model.MusicCollection
import org.schabi.newpipe.music.model.MusicServiceSource
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.model.SearchFilter
import org.schabi.newpipe.music.ui.components.FeaturedTrackHeroCard
import org.schabi.newpipe.music.ui.components.GlassIconButton
import org.schabi.newpipe.music.ui.components.SectionHeader
import org.schabi.newpipe.music.ui.components.TrackRow
import org.schabi.newpipe.music.ui.icons.MusicIcons
import org.schabi.newpipe.music.ui.theme.GlassBorder
import org.schabi.newpipe.music.ui.theme.GlassBorderSubtle
import org.schabi.newpipe.music.ui.theme.GlassFill
import org.schabi.newpipe.music.ui.theme.ObsidianBg
import org.schabi.newpipe.music.ui.theme.SurfaceElevated
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary
import org.schabi.newpipe.music.viewmodel.MusicSearchUiState

@Composable
fun SearchScreen(
    searchState: MusicSearchUiState,
    selectedService: MusicServiceSource,
    moods: List<MoodGenreChip>,
    activeTrackUrl: String?,
    accentColor: Color,
    isLandscape: Boolean,
    onSelectService: (MusicServiceSource) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onFilterSelect: (SearchFilter) -> Unit,
    onMoodClick: (MoodGenreChip) -> Unit,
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
            .background(ObsidianBg.copy(alpha = 0.96f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Glass Search Bar with live progress indicator (auto-searches without Enter)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassIconButton(
                icon = MusicIcons.ArrowBack,
                contentDescription = "Back",
                onClick = onClose
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(GlassFill)
                    .border(1.dp, GlassBorder, RoundedCornerShape(23.dp))
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchState.query.isEmpty()) {
                        Text(
                            text = "Type to search instantly...",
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

                if (searchState.isLoading) {
                    CircularProgressIndicator(
                        color = accentColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(18.dp)
                    )
                }

                if (searchState.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = MusicIcons.Close,
                            contentDescription = "Clear",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    IconButton(onClick = onSearchSubmit) {
                        Icon(
                            imageVector = MusicIcons.Search,
                            contentDescription = "Search",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Source Switcher + Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MusicServiceSource.entries) { service ->
                val selected = selectedService == service
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) accentColor.copy(alpha = 0.35f) else GlassFill)
                        .border(
                            1.dp,
                            if (selected) accentColor else GlassBorderSubtle,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { onSelectService(service) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = service.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
            }
            if (selectedService == MusicServiceSource.YOUTUBE) {
                items(SearchFilter.entries.filter { it != SearchFilter.ALL }) { filter ->
                    val selected = searchState.filter == filter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else GlassFill)
                            .border(
                                1.dp,
                                if (selected) Color.Transparent else GlassBorderSubtle,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { onFilterSelect(filter) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Cascade Stage 1: Instant Live Suggestions Row
        AnimatedVisibility(
            visible = searchState.suggestions.isNotEmpty() && searchState.query.isNotBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(
                    searchState.suggestions,
                    key = { index, text -> "sug_${index}_$text" }
                ) { _, suggestion ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceElevated.copy(alpha = 0.85f))
                            .border(1.dp, GlassBorderSubtle, RoundedCornerShape(16.dp))
                            .clickable { onSuggestionClick(suggestion) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = MusicIcons.Search,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        val hasResults = searchState.results.artists.isNotEmpty() ||
            searchState.results.collections.isNotEmpty() ||
            searchState.results.tracks.isNotEmpty()

        // Empty query state: Recent searches + Moods
        if (searchState.query.isBlank()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                if (searchState.recentQueries.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Recent searches")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(
                                searchState.recentQueries,
                                key = { index, q -> "recent_q_${index}_$q" }
                            ) { _, recentQuery ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(GlassFill)
                                        .border(1.dp, GlassBorderSubtle, RoundedCornerShape(18.dp))
                                        .clickable { onSuggestionClick(recentQuery) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = recentQuery,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }

                item {
                    SectionHeader(title = "Browse by mood")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(moods) { mood ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(GlassFill)
                                    .border(1.dp, GlassBorderSubtle, RoundedCornerShape(18.dp))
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
                }
            }
            return
        }

        if (!hasResults && !searchState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Searching as you type for \"${searchState.query}\"...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            return
        }

        // Cascade Stage 2: Top Result -> Tracks -> Artists -> Albums & Playlists
        val topTrack = searchState.results.tracks.firstOrNull()
        val remainingTracks = if (searchState.results.tracks.size > 1) {
            searchState.results.tracks.drop(1)
        } else {
            emptyList()
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            if (topTrack != null) {
                item {
                    SectionHeader(title = "Top result")
                    FeaturedTrackHeroCard(
                        track = topTrack,
                        accentColor = accentColor,
                        onPlayClick = { onTrackClick(topTrack, searchState.results.tracks) },
                        onDownloadClick = { onDownloadTrack(topTrack) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            if (remainingTracks.isNotEmpty()) {
                item {
                    SectionHeader(title = "Songs")
                }
                if (isLandscape) {
                    itemsIndexed(
                        remainingTracks.chunked(2),
                        key = { index, pair -> "s_row_${index}_${pair.first().url}" }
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
                                    onClick = { onTrackClick(track, searchState.results.tracks) },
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
                        remainingTracks,
                        key = { index, item -> "track_${index}_${item.url}" }
                    ) { _, track ->
                        TrackRow(
                            track = track,
                            isActive = track.url == activeTrackUrl,
                            onClick = { onTrackClick(track, searchState.results.tracks) },
                            onDownloadClick = { onDownloadTrack(track) }
                        )
                    }
                }
            }

            if (searchState.results.artists.isNotEmpty()) {
                item {
                    SectionHeader(title = "Artists")
                }
                itemsIndexed(
                    searchState.results.artists,
                    key = { index, item -> "artist_${index}_${item.url}" }
                ) { _, artist ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onArtistClick(artist) }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(SurfaceElevated)
                                .border(1.dp, GlassBorderSubtle, CircleShape),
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
                                    tint = TextSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = artist.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Artist",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            if (searchState.results.collections.isNotEmpty()) {
                item {
                    SectionHeader(title = "Albums & Playlists")
                }
                itemsIndexed(
                    searchState.results.collections,
                    key = { index, item -> "col_${index}_${item.url}" }
                ) { _, collection ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCollectionClick(collection) }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceElevated)
                                .border(1.dp, GlassBorderSubtle, RoundedCornerShape(10.dp)),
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
                                    tint = TextSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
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
                }
            }
        }
    }
}
