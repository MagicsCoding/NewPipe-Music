package org.schabi.newpipe.music.player

import android.content.Context
import android.media.audiofx.Equalizer
import android.util.Log
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.PlaybackParameters
import com.google.android.exoplayer2.Player as ExoPlayerConst
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.schabi.newpipe.extractor.Image
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.extractor.stream.StreamType
import org.schabi.newpipe.music.model.EqualizerBandState
import org.schabi.newpipe.music.model.EqualizerUiState
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.model.PlaybackMode
import org.schabi.newpipe.music.model.PlaybackProgress
import org.schabi.newpipe.music.model.PlayerUiState
import org.schabi.newpipe.player.Player
import org.schabi.newpipe.player.PlayerService
import org.schabi.newpipe.player.PlayerType
import org.schabi.newpipe.player.event.PlayerServiceExtendedEventListener
import org.schabi.newpipe.player.helper.PlayerHolder
import org.schabi.newpipe.player.playqueue.PlayQueue
import org.schabi.newpipe.player.playqueue.PlayQueueItem
import org.schabi.newpipe.player.playqueue.SinglePlayQueue
import org.schabi.newpipe.util.NavigationHelper

class MusicPlayerBridge(private val context: Context) {

    private val playerHolder = PlayerHolder.getInstance()
    private var activePlayer: Player? = null
    private var equalizer: Equalizer? = null
    private var boundSessionId: Int = 0

    private val _playerState = MutableStateFlow(PlayerUiState())
    val playerState: StateFlow<PlayerUiState> = _playerState.asStateFlow()

    private val _playbackProgress = MutableStateFlow(PlaybackProgress())
    val playbackProgress: StateFlow<PlaybackProgress> = _playbackProgress.asStateFlow()

    private val _equalizerState = MutableStateFlow(EqualizerUiState())
    val equalizerState: StateFlow<EqualizerUiState> = _equalizerState.asStateFlow()

    private val listener = object : PlayerServiceExtendedEventListener {
        override fun onServiceConnected(playerService: PlayerService) {
            _playerState.update { it.copy(isConnected = true) }
        }

        override fun onPlayerConnected(player: Player, playAfterConnect: Boolean) {
            activePlayer = player
            syncFromPlayer(player)
            attachEqualizer(player.exoPlayer?.audioSessionId ?: 0)
        }

        override fun onPlayerDisconnected() {
            activePlayer = null
            releaseEqualizer()
            _playerState.update { it.copy(isConnected = false, isPlaying = false) }
        }

        override fun onServiceDisconnected() {
            activePlayer = null
            releaseEqualizer()
            _playerState.update { it.copy(isConnected = false, isPlaying = false) }
        }

        override fun onQueueUpdate(queue: PlayQueue?) {
            if (queue == null) return
            val tracks = queue.streams.map { it.toMusicTrack() }
            _playerState.update {
                it.copy(
                    queue = tracks,
                    queueIndex = queue.index
                )
            }
        }

        override fun onPlaybackUpdate(
            state: Int,
            repeatMode: Int,
            shuffled: Boolean,
            parameters: PlaybackParameters?
        ) {
            val isBuffering = state == ExoPlayerConst.STATE_BUFFERING
            val isPlaying = activePlayer?.isPlaying == true
            val playerType = activePlayer?.playerType
            val mode = if (playerType == PlayerType.MAIN) PlaybackMode.VIDEO else PlaybackMode.SONG

            _playerState.update {
                it.copy(
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    repeatMode = repeatMode,
                    isShuffled = shuffled,
                    playbackMode = mode,
                    playbackSpeed = parameters?.speed ?: activePlayer?.playbackSpeed ?: it.playbackSpeed,
                    playbackPitch = parameters?.pitch ?: activePlayer?.playbackPitch ?: it.playbackPitch,
                    skipSilence = activePlayer?.playbackSkipSilence ?: it.skipSilence
                )
            }
            activePlayer?.exoPlayer?.audioSessionId?.let { sessionId ->
                if (sessionId != 0 && sessionId != boundSessionId) {
                    attachEqualizer(sessionId)
                }
            }
        }

        override fun onProgressUpdate(currentProgress: Int, duration: Int, bufferPercent: Int) {
            _playbackProgress.value = PlaybackProgress(
                positionMs = currentProgress.toLong(),
                durationMs = duration.toLong().coerceAtLeast(0L),
                bufferPercent = bufferPercent
            )
        }

        override fun onMetadataUpdate(info: StreamInfo?, queue: PlayQueue?) {
            val currentItem = queue?.item ?: activePlayer?.currentItem
            val track = when {
                info != null -> MusicTrack(
                    url = info.url,
                    title = info.name.orEmpty(),
                    artist = info.uploaderName.orEmpty(),
                    artistUrl = info.uploaderUrl,
                    thumbnailUrl = info.thumbnails.maxByOrNull { it.width }?.url,
                    durationSeconds = info.duration,
                    serviceId = info.serviceId
                )

                currentItem != null -> currentItem.toMusicTrack()

                else -> null
            }
            _playerState.update { state ->
                state.copy(
                    currentTrack = track ?: state.currentTrack,
                    queue = queue?.streams?.map { it.toMusicTrack() } ?: state.queue,
                    queueIndex = queue?.index ?: state.queueIndex
                )
            }
        }

        override fun onServiceStopped() {
            activePlayer = null
            releaseEqualizer()
            _playerState.value = PlayerUiState()
            _playbackProgress.value = PlaybackProgress()
        }

        override fun onViewCreated() = Unit
        override fun onFullscreenStateChanged(fullscreen: Boolean) = Unit
        override fun onScreenRotationButtonClicked() = Unit
        override fun onMoreOptionsLongClicked() = Unit
        override fun onPlayerError(error: PlaybackException?, isCatchableException: Boolean) = Unit
        override fun hideSystemUiIfNeeded() = Unit
    }

    fun bindIfNeeded() {
        playerHolder.setListener(listener)
        playerHolder.tryBindIfNeeded(context)
        activePlayer?.let { syncFromPlayer(it) }
    }

    fun unbind() {
        playerHolder.setListener(null)
    }

    fun playTracks(tracks: List<MusicTrack>, startIndex: Int = 0) {
        if (tracks.isEmpty()) return
        val items = tracks.map { it.toStreamInfoItem() }
        val playQueue = SinglePlayQueue(items, startIndex.coerceIn(0, items.lastIndex))
        playerHolder.setListener(listener)
        NavigationHelper.playOnBackgroundPlayer(context, playQueue, true)
    }

    fun playSingleTrack(track: MusicTrack) {
        val queue = SinglePlayQueue(track.toStreamInfoItem())
        playerHolder.setListener(listener)
        NavigationHelper.playOnBackgroundPlayer(context, queue, true)
    }

    private fun MusicTrack.toStreamInfoItem(): StreamInfoItem {
        rawItem?.let { return it }
        return StreamInfoItem(
            serviceId,
            url,
            title,
            if (isLive) StreamType.AUDIO_LIVE_STREAM else StreamType.AUDIO_STREAM
        ).apply {
            uploaderName = artist
            uploaderUrl = this@toStreamInfoItem.artistUrl
            duration = durationSeconds
            thumbnailUrl?.let { url ->
                thumbnails = listOf(Image(url, Image.HEIGHT_UNKNOWN, Image.WIDTH_UNKNOWN, Image.ResolutionLevel.UNKNOWN))
            }
        }
    }

    fun togglePlayPause() {
        activePlayer?.playPause()
    }

    fun pause() {
        activePlayer?.pause()
    }

    fun setPlaybackParameters(speed: Float, pitch: Float, skipSilence: Boolean) {
        activePlayer?.setPlaybackParameters(speed, pitch, skipSilence)
        _playerState.update {
            it.copy(
                playbackSpeed = speed,
                playbackPitch = pitch,
                skipSilence = skipSilence
            )
        }
    }

    fun skipNext() {
        activePlayer?.playNext()
    }

    fun skipPrevious() {
        activePlayer?.playPrevious()
    }

    fun seekTo(positionMs: Long) {
        activePlayer?.seekTo(positionMs)
    }

    fun toggleShuffle() {
        activePlayer?.toggleShuffleModeEnabled()
    }

    fun cycleRepeatMode() {
        activePlayer?.cycleNextRepeatMode()
    }

    fun skipToQueueIndex(index: Int) {
        val queue = activePlayer?.playQueue ?: return
        if (index in 0 until queue.size()) {
            activePlayer?.selectQueueItem(queue.getItem(index))
        }
    }

    fun setPlaybackMode(mode: PlaybackMode) {
        val player = activePlayer ?: return
        val queue = player.playQueue ?: return
        when (mode) {
            PlaybackMode.SONG -> {
                if (player.playerType != PlayerType.AUDIO) {
                    NavigationHelper.playOnBackgroundPlayer(context, queue, true)
                }
            }

            PlaybackMode.VIDEO -> {
                if (player.playerType != PlayerType.MAIN) {
                    NavigationHelper.playOnMainPlayer(context, queue, true)
                }
            }
        }
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        runCatching {
            equalizer?.enabled = enabled
            refreshEqualizerState()
        }.onFailure { Log.w(TAG, "Failed to toggle equalizer", it) }
    }

    fun selectEqualizerPreset(presetIndex: Short) {
        runCatching {
            equalizer?.usePreset(presetIndex)
            refreshEqualizerState()
        }.onFailure { Log.w(TAG, "Failed to select equalizer preset", it) }
    }

    fun setEqualizerBandLevel(bandIndex: Short, levelMb: Short) {
        runCatching {
            equalizer?.setBandLevel(bandIndex, levelMb)
            refreshEqualizerState()
        }.onFailure { Log.w(TAG, "Failed to set equalizer band", it) }
    }

    private fun syncFromPlayer(player: Player) {
        val queue = player.playQueue
        val current = player.currentItem?.toMusicTrack()
        _playerState.update {
            it.copy(
                isConnected = true,
                currentTrack = current ?: it.currentTrack,
                isPlaying = player.isPlaying,
                queue = queue?.streams?.map { item -> item.toMusicTrack() } ?: emptyList(),
                queueIndex = queue?.index ?: 0,
                playbackMode = if (player.playerType == PlayerType.MAIN) PlaybackMode.VIDEO else PlaybackMode.SONG,
                audioSessionId = player.exoPlayer?.audioSessionId ?: 0,
                playbackSpeed = player.playbackSpeed,
                playbackPitch = player.playbackPitch,
                skipSilence = player.playbackSkipSilence
            )
        }
    }

    private fun attachEqualizer(sessionId: Int) {
        if (sessionId == 0 || sessionId == boundSessionId) return
        releaseEqualizer()
        runCatching {
            val eq = Equalizer(0, sessionId)
            equalizer = eq
            boundSessionId = sessionId
            refreshEqualizerState()
        }.onFailure {
            Log.w(TAG, "Equalizer unavailable for session $sessionId", it)
            _equalizerState.value = EqualizerUiState(isSupported = false)
        }
    }

    private fun refreshEqualizerState() {
        val eq = equalizer ?: run {
            _equalizerState.value = EqualizerUiState(isSupported = false)
            return
        }
        val numBands = eq.numberOfBands
        val range = eq.bandLevelRange
        val minLevel = range.getOrNull(0) ?: (-1500).toShort()
        val maxLevel = range.getOrNull(1) ?: 1500.toShort()

        val bands = (0 until numBands).map { i ->
            val band = i.toShort()
            EqualizerBandState(
                bandIndex = band,
                centerFreqHz = eq.getCenterFreq(band) / 1000,
                currentLevelMb = eq.getBandLevel(band),
                minLevelMb = minLevel,
                maxLevelMb = maxLevel
            )
        }
        val presets = (0 until eq.numberOfPresets).map { i ->
            eq.getPresetName(i.toShort())
        }
        _equalizerState.value = EqualizerUiState(
            isSupported = true,
            isEnabled = eq.enabled,
            presets = presets,
            selectedPresetIndex = runCatching { eq.currentPreset }.getOrDefault((-1).toShort()),
            bands = bands
        )
    }

    fun releaseEqualizer() {
        runCatching { equalizer?.release() }
        equalizer = null
        boundSessionId = 0
    }

    private fun PlayQueueItem.toMusicTrack(): MusicTrack = MusicTrack(
        url = url,
        title = title,
        artist = uploader,
        artistUrl = uploaderUrl,
        thumbnailUrl = thumbnails.maxByOrNull { it.width }?.url,
        durationSeconds = duration,
        serviceId = serviceId
    )

    companion object {
        private const val TAG = "MusicPlayerBridge"
    }
}
