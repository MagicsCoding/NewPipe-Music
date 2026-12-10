package org.schabi.newpipe.music.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.schabi.newpipe.music.data.MusicRepository
import org.schabi.newpipe.music.data.SearchResults
import org.schabi.newpipe.music.model.ArtistDetailData
import org.schabi.newpipe.music.model.EqualizerUiState
import org.schabi.newpipe.music.model.MoodGenreChip
import org.schabi.newpipe.music.model.MusicArtist
import org.schabi.newpipe.music.model.MusicCollection
import org.schabi.newpipe.music.model.MusicTab
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.model.PlaybackMode
import org.schabi.newpipe.music.model.PlayerUiState
import org.schabi.newpipe.music.model.SearchFilter
import org.schabi.newpipe.music.player.MusicPlayerBridge

data class MusicHomeUiState(
    val isLoading: Boolean = true,
    val listenAgain: List<MusicTrack> = emptyList(),
    val trendingMusic: List<MusicTrack> = emptyList(),
    val localPlaylists: List<MusicCollection> = emptyList(),
    val subscribedArtists: List<MusicArtist> = emptyList(),
    val moods: List<MoodGenreChip> = emptyList(),
    val errorMessage: String? = null
)

data class MusicSearchUiState(
    val isOpen: Boolean = false,
    val query: String = "",
    val filter: SearchFilter = SearchFilter.SONGS,
    val isLoading: Boolean = false,
    val suggestions: List<String> = emptyList(),
    val recentQueries: List<String> = emptyList(),
    val results: SearchResults = SearchResults()
)

data class MusicCollectionDetailState(
    val collection: MusicCollection? = null,
    val tracks: List<MusicTrack> = emptyList(),
    val isLoading: Boolean = false
)

data class MusicArtistDetailState(
    val detail: ArtistDetailData? = null,
    val isLoading: Boolean = false
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository(application)
    private val playerBridge = MusicPlayerBridge(application)

    private val _selectedTab = MutableStateFlow(MusicTab.DISCOVER)
    val selectedTab: StateFlow<MusicTab> = _selectedTab.asStateFlow()

    private val _homeState = MutableStateFlow(
        MusicHomeUiState(moods = repository.getMoodAndGenreChips())
    )
    val homeState: StateFlow<MusicHomeUiState> = _homeState.asStateFlow()

    private val _searchState = MutableStateFlow(MusicSearchUiState())
    val searchState: StateFlow<MusicSearchUiState> = _searchState.asStateFlow()

    private val _collectionDetail = MutableStateFlow(MusicCollectionDetailState())
    val collectionDetail: StateFlow<MusicCollectionDetailState> = _collectionDetail.asStateFlow()

    private val _artistDetail = MutableStateFlow(MusicArtistDetailState())
    val artistDetail: StateFlow<MusicArtistDetailState> = _artistDetail.asStateFlow()

    private val _relatedTracks = MutableStateFlow<List<MusicTrack>>(emptyList())
    val relatedTracks: StateFlow<List<MusicTrack>> = _relatedTracks.asStateFlow()

    private val _isNowPlayingExpanded = MutableStateFlow(false)
    val isNowPlayingExpanded: StateFlow<Boolean> = _isNowPlayingExpanded.asStateFlow()

    private val _isEqualizerOpen = MutableStateFlow(false)
    val isEqualizerOpen: StateFlow<Boolean> = _isEqualizerOpen.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    val playerState: StateFlow<PlayerUiState> = playerBridge.playerState
    val equalizerState: StateFlow<EqualizerUiState> = playerBridge.equalizerState

    private var suggestionJob: Job? = null
    private var searchJob: Job? = null
    private var relatedJob: Job? = null

    init {
        refreshAll()
        viewModelScope.launch {
            playerState
                .map { it.currentTrack }
                .distinctUntilChangedBy { it?.url }
                .collect { track ->
                    if (track != null) {
                        loadRelatedRadio(track)
                    } else {
                        _relatedTracks.value = emptyList()
                    }
                }
        }
    }

    fun bindPlayer() {
        playerBridge.bindIfNeeded()
    }

    fun unbindPlayer() {
        playerBridge.unbind()
    }

    fun selectTab(tab: MusicTab) {
        _selectedTab.value = tab
    }

    fun refreshAll() {
        viewModelScope.launch {
            _homeState.update { it.copy(isLoading = true, errorMessage = null) }
            coroutineScope {
                val listenAgainDeferred = async { repository.getLocalListenAgain() }
                val playlistsDeferred = async { repository.getLocalPlaylists() }
                val artistsDeferred = async { repository.getSubscribedArtists() }
                val trendingDeferred = async { repository.getTrendingMusic() }

                _homeState.update {
                    it.copy(
                        isLoading = false,
                        listenAgain = listenAgainDeferred.await(),
                        localPlaylists = playlistsDeferred.await(),
                        subscribedArtists = artistsDeferred.await(),
                        trendingMusic = trendingDeferred.await()
                    )
                }
            }
        }
    }

    fun openSearch() {
        _searchState.update { it.copy(isOpen = true) }
        viewModelScope.launch {
            val recent = repository.getRecentSearchQueries()
            _searchState.update { it.copy(recentQueries = recent) }
        }
    }

    fun closeSearch() {
        suggestionJob?.cancel()
        searchJob?.cancel()
        _searchState.update { it.copy(isOpen = false) }
    }

    fun updateSearchQuery(query: String) {
        _searchState.update { it.copy(query = query) }
        suggestionJob?.cancel()
        searchJob?.cancel()

        if (query.isBlank()) {
            _searchState.update {
                it.copy(
                    isLoading = false,
                    suggestions = emptyList(),
                    results = SearchResults()
                )
            }
            return
        }

        // Stage 1: Fast cascading autocomplete suggestions
        suggestionJob = viewModelScope.launch {
            delay(160L)
            val suggestions = repository.getSearchSuggestions(query)
            _searchState.update { it.copy(suggestions = suggestions) }
        }

        // Stage 2: Automatic live search without pressing Enter
        searchJob = viewModelScope.launch {
            delay(420L)
            _searchState.update { it.copy(isLoading = true) }
            val results = repository.searchMusic(query, _searchState.value.filter)
            _searchState.update { it.copy(isLoading = false, results = results) }
        }
    }

    fun selectSearchFilter(filter: SearchFilter) {
        _searchState.update { it.copy(filter = filter) }
        if (_searchState.value.query.isNotBlank()) {
            executeSearch()
        }
    }

    fun executeSearch(explicitQuery: String? = null) {
        val query = explicitQuery ?: _searchState.value.query
        if (query.isBlank()) return
        if (explicitQuery != null) {
            _searchState.update { it.copy(query = explicitQuery, isOpen = true) }
        }
        suggestionJob?.cancel()
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _searchState.update { it.copy(isLoading = true, suggestions = emptyList()) }
            repository.saveSearchQuery(query)
            val results = repository.searchMusic(query, _searchState.value.filter)
            val recent = repository.getRecentSearchQueries()
            _searchState.update {
                it.copy(
                    isLoading = false,
                    results = results,
                    recentQueries = recent
                )
            }
        }
    }

    fun openMood(mood: MoodGenreChip) {
        _searchState.update {
            it.copy(
                isOpen = true,
                query = mood.query,
                filter = SearchFilter.SONGS
            )
        }
        executeSearch(mood.query)
    }

    fun openCollection(collection: MusicCollection) {
        viewModelScope.launch {
            _collectionDetail.value = MusicCollectionDetailState(
                collection = collection,
                isLoading = true
            )
            val tracks = if (collection.isLocalPlaylist) {
                repository.getLocalPlaylistTracks(collection.localPlaylistId)
            } else {
                repository.getRemotePlaylistTracks(collection.url, collection.serviceId)
            }
            _collectionDetail.value = MusicCollectionDetailState(
                collection = collection,
                tracks = tracks,
                isLoading = false
            )
        }
    }

    fun closeCollection() {
        _collectionDetail.value = MusicCollectionDetailState()
    }

    fun openArtist(artist: MusicArtist) {
        viewModelScope.launch {
            _artistDetail.value = MusicArtistDetailState(
                detail = ArtistDetailData(artist = artist),
                isLoading = true
            )
            val data = repository.getArtistDetail(artist)
            _artistDetail.value = MusicArtistDetailState(
                detail = data,
                isLoading = false
            )
        }
    }

    fun openArtistByUrl(serviceId: Int, url: String, name: String) {
        if (url.isBlank()) return
        openArtist(MusicArtist(url = url, name = name, serviceId = serviceId))
    }

    fun closeArtist() {
        _artistDetail.value = MusicArtistDetailState()
    }

    fun playShuffled(tracks: List<MusicTrack>) {
        if (tracks.isEmpty()) return
        val shuffled = tracks.shuffled()
        playerBridge.playTracks(shuffled, 0)
    }

    fun setSettingsOpen(open: Boolean) {
        _isSettingsOpen.value = open
    }

    fun clearListeningHistory() {
        viewModelScope.launch {
            if (repository.clearListeningHistory()) {
                _homeState.update { it.copy(listenAgain = emptyList()) }
            }
        }
    }

    fun playTrack(track: MusicTrack, contextList: List<MusicTrack> = emptyList()) {
        if (contextList.isNotEmpty()) {
            val idx = contextList.indexOfFirst { it.url == track.url }.coerceAtLeast(0)
            playerBridge.playTracks(contextList, idx)
        } else {
            playerBridge.playSingleTrack(track)
        }
        loadRelatedRadio(track)
    }

    private fun loadRelatedRadio(track: MusicTrack) {
        relatedJob?.cancel()
        relatedJob = viewModelScope.launch {
            _relatedTracks.value = repository.getRelatedRadioTracks(track.url, track.serviceId)
        }
    }

    fun setNowPlayingExpanded(expanded: Boolean) {
        _isNowPlayingExpanded.value = expanded
    }

    fun setEqualizerOpen(open: Boolean) {
        _isEqualizerOpen.value = open
    }

    fun togglePlayPause() = playerBridge.togglePlayPause()
    fun skipNext() = playerBridge.skipNext()
    fun skipPrevious() = playerBridge.skipPrevious()
    fun seekTo(positionMs: Long) = playerBridge.seekTo(positionMs)
    fun toggleShuffle() = playerBridge.toggleShuffle()
    fun cycleRepeatMode() = playerBridge.cycleRepeatMode()
    fun skipToQueueIndex(index: Int) = playerBridge.skipToQueueIndex(index)
    fun setPlaybackMode(mode: PlaybackMode) = playerBridge.setPlaybackMode(mode)

    fun setEqualizerEnabled(enabled: Boolean) = playerBridge.setEqualizerEnabled(enabled)
    fun selectEqualizerPreset(index: Short) = playerBridge.selectEqualizerPreset(index)
    fun setEqualizerBandLevel(bandIndex: Short, levelMb: Short) = playerBridge.setEqualizerBandLevel(bandIndex, levelMb)

    override fun onCleared() {
        super.onCleared()
        playerBridge.unbind()
        playerBridge.releaseEqualizer()
    }
}
