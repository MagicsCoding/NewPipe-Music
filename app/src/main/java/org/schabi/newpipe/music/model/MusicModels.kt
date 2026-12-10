package org.schabi.newpipe.music.model

import androidx.compose.runtime.Immutable
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.stream.StreamInfoItem

object MusicBrand {
    const val APP_NAME = "NewPipe Music"
}

enum class MusicServiceSource(val label: String, val serviceId: Int) {
    YOUTUBE("YouTube", ServiceList.YouTube.serviceId),
    SOUNDCLOUD("SoundCloud", ServiceList.SoundCloud.serviceId),
    BANDCAMP("Bandcamp", ServiceList.Bandcamp.serviceId)
}

enum class MusicTab(val label: String) {
    DISCOVER("Discover"),
    CHARTS("Charts"),
    LIBRARY("Library")
}

enum class LibraryFilter(val label: String) {
    ALL("All"),
    PLAYLISTS("Playlists"),
    ARTISTS("Artists"),
    HISTORY("History")
}

enum class PlaybackMode {
    SONG,
    VIDEO
}

enum class SearchFilter(val label: String, val contentFilter: String) {
    ALL("All", "music_songs"),
    SONGS("Songs", "music_songs"),
    VIDEOS("Videos", "music_videos"),
    ALBUMS("Albums", "music_albums"),
    PLAYLISTS("Playlists", "music_playlists"),
    ARTISTS("Artists", "music_artists"),
    YOUTUBE("YouTube", "videos")
}

@Immutable
data class MusicTrack(
    val url: String,
    val title: String,
    val artist: String,
    val artistUrl: String? = null,
    val thumbnailUrl: String? = null,
    val durationSeconds: Long = -1L,
    val serviceId: Int = 0,
    val isLive: Boolean = false,
    val rawItem: StreamInfoItem? = null
)

@Immutable
data class MusicCollection(
    val url: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String? = null,
    val streamCount: Long = -1L,
    val serviceId: Int = 0,
    val isLocalPlaylist: Boolean = false,
    val localPlaylistId: Long = -1L
)

@Immutable
data class MusicArtist(
    val url: String,
    val name: String,
    val thumbnailUrl: String? = null,
    val subscriberCount: Long = -1L,
    val serviceId: Int = 0
)

@Immutable
data class ArtistDetailData(
    val artist: MusicArtist,
    val bannerUrl: String? = null,
    val description: String = "",
    val tracks: List<MusicTrack> = emptyList(),
    val isSubscribed: Boolean = false
)

@Immutable
data class LyricLine(
    val startMs: Long,
    val text: String
)

@Immutable
data class LyricsUiState(
    val isLoading: Boolean = false,
    val lines: List<LyricLine> = emptyList(),
    val languageLabel: String? = null
)

@Immutable
data class MoodGenreChip(
    val title: String,
    val query: String,
    val accentHex: Long
)

@Immutable
data class EqualizerBandState(
    val bandIndex: Short,
    val centerFreqHz: Int,
    val currentLevelMb: Short,
    val minLevelMb: Short,
    val maxLevelMb: Short
)

@Immutable
data class EqualizerUiState(
    val isSupported: Boolean = false,
    val isEnabled: Boolean = false,
    val presets: List<String> = emptyList(),
    val selectedPresetIndex: Short = -1,
    val bands: List<EqualizerBandState> = emptyList()
)

@Immutable
data class PlaybackProgress(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferPercent: Int = 0
)

@Immutable
data class PlayerUiState(
    val isConnected: Boolean = false,
    val currentTrack: MusicTrack? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val repeatMode: Int = 0,
    val isShuffled: Boolean = false,
    val playbackMode: PlaybackMode = PlaybackMode.SONG,
    val queue: List<MusicTrack> = emptyList(),
    val queueIndex: Int = 0,
    val audioSessionId: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val playbackPitch: Float = 1.0f,
    val skipSilence: Boolean = false
)
