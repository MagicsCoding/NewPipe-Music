package org.schabi.newpipe.music.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import org.schabi.newpipe.DownloaderImpl
import org.schabi.newpipe.NewPipeDatabase
import org.schabi.newpipe.database.stream.model.StreamEntity
import org.schabi.newpipe.database.subscription.SubscriptionEntity
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.channel.ChannelInfoItem
import org.schabi.newpipe.extractor.playlist.PlaylistInfoItem
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.extractor.stream.StreamType
import org.schabi.newpipe.local.history.HistoryRecordManager
import org.schabi.newpipe.local.playlist.LocalPlaylistManager
import org.schabi.newpipe.local.subscription.SubscriptionManager
import org.schabi.newpipe.music.model.ArtistDetailData
import org.schabi.newpipe.music.model.LyricLine
import org.schabi.newpipe.music.model.MoodGenreChip
import org.schabi.newpipe.music.model.MusicArtist
import org.schabi.newpipe.music.model.MusicCollection
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.model.SearchFilter
import org.schabi.newpipe.util.ExtractorHelper

data class SearchResults(
    val tracks: List<MusicTrack> = emptyList(),
    val collections: List<MusicCollection> = emptyList(),
    val artists: List<MusicArtist> = emptyList()
)

class MusicRepository(private val context: Context) {

    private val youtubeServiceId: Int = ServiceList.YouTube.serviceId
    private val historyManager by lazy { HistoryRecordManager(context) }
    private val localPlaylistManager by lazy { LocalPlaylistManager(NewPipeDatabase.getInstance(context)) }
    private val subscriptionManager by lazy { SubscriptionManager(context) }

    fun getMoodAndGenreChips(): List<MoodGenreChip> = listOf(
        MoodGenreChip("Chill", "chill music mix", 0xFF2D46B9),
        MoodGenreChip("Workout", "workout music mix", 0xFFE13300),
        MoodGenreChip("Focus", "focus study lo-fi beats", 0xFF1E3264),
        MoodGenreChip("Party", "party dance hits", 0xFF8D67AB),
        MoodGenreChip("Pop", "pop top hits", 0xFF148A08),
        MoodGenreChip("Hip-Hop", "hip hop rap hits", 0xFFBA5D07),
        MoodGenreChip("Thai Hits", "เพลงไทยฮิต", 0xFFAF2896),
        MoodGenreChip("Indie", "indie alternative music", 0xFF608108),
        MoodGenreChip("Sleep", "sleep ambient relaxing", 0xFF1E3264),
        MoodGenreChip("Rock", "rock classics hits", 0xFFD84000)
    )

    suspend fun getLocalListenAgain(): List<MusicTrack> = withContext(Dispatchers.IO) {
        val entries = runCatching {
            historyManager.getStreamHistorySortedById().firstOrError().await()
        }.getOrNull().orEmpty()

        entries.distinctBy { it.streamEntity.url }
            .take(20)
            .map { entry ->
                val stream = entry.streamEntity
                MusicTrack(
                    url = stream.url,
                    title = stream.title,
                    artist = stream.uploader.orEmpty(),
                    artistUrl = stream.uploaderUrl,
                    thumbnailUrl = stream.thumbnailUrl,
                    durationSeconds = stream.duration,
                    serviceId = stream.serviceId
                )
            }
    }

    suspend fun getLocalPlaylists(): List<MusicCollection> = withContext(Dispatchers.IO) {
        val playlists = runCatching {
            localPlaylistManager.getPlaylists().firstOrError().await()
        }.getOrNull().orEmpty()

        playlists.map { meta ->
            MusicCollection(
                url = "local://playlist/${meta.uid}",
                title = meta.orderingName.orEmpty(),
                subtitle = "${meta.streamCount} tracks",
                thumbnailUrl = meta.thumbnailUrl,
                streamCount = meta.streamCount,
                serviceId = youtubeServiceId,
                isLocalPlaylist = true,
                localPlaylistId = meta.uid
            )
        }
    }

    suspend fun createPlaylistWithTrack(name: String, track: MusicTrack): Boolean = withContext(Dispatchers.IO) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return@withContext false
        runCatching {
            localPlaylistManager.createPlaylist(trimmed, listOf(track.toStreamEntity()))
                .ignoreElement()
                .await()
            true
        }.getOrDefault(false)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, track: MusicTrack): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            localPlaylistManager.appendToPlaylist(playlistId, listOf(track.toStreamEntity()))
                .ignoreElement()
                .await()
            true
        }.getOrDefault(false)
    }

    suspend fun getLocalPlaylistTracks(playlistId: Long): List<MusicTrack> = withContext(Dispatchers.IO) {
        val entries = runCatching {
            localPlaylistManager.getPlaylistStreams(playlistId).firstOrError().await()
        }.getOrNull().orEmpty()

        entries.map { entry ->
            val stream = entry.streamEntity
            MusicTrack(
                url = stream.url,
                title = stream.title,
                artist = stream.uploader.orEmpty(),
                artistUrl = stream.uploaderUrl,
                thumbnailUrl = stream.thumbnailUrl,
                durationSeconds = stream.duration,
                serviceId = stream.serviceId
            )
        }
    }

    suspend fun getSubscribedArtists(): List<MusicArtist> = withContext(Dispatchers.IO) {
        val subs = runCatching {
            subscriptionManager.subscriptions().firstOrError().await()
        }.getOrNull().orEmpty()

        subs.map { sub ->
            MusicArtist(
                url = sub.url.orEmpty(),
                name = sub.name.orEmpty(),
                thumbnailUrl = sub.avatarUrl,
                subscriberCount = sub.subscriberCount ?: -1L,
                serviceId = sub.serviceId
            )
        }
    }

    suspend fun toggleArtistSubscription(
        artist: MusicArtist,
        description: String,
        currentlySubscribed: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        if (currentlySubscribed) {
            runCatching {
                subscriptionManager.deleteSubscription(artist.serviceId, artist.url).await()
                false
            }.getOrDefault(true)
        } else {
            runCatching {
                subscriptionManager.insertSubscription(
                    SubscriptionEntity(
                        serviceId = artist.serviceId,
                        url = artist.url,
                        name = artist.name,
                        avatarUrl = artist.thumbnailUrl,
                        subscriberCount = artist.subscriberCount,
                        description = description
                    )
                )
                true
            }.getOrDefault(false)
        }
    }

    suspend fun getTrendingMusic(serviceId: Int = youtubeServiceId): List<MusicTrack> = withContext(Dispatchers.IO) {
        val kioskUrl = runCatching {
            val service = NewPipe.getService(serviceId)
            val kioskList = service.kioskList
            val kioskId = if (kioskList.availableKiosks.contains("trending_music")) {
                "trending_music"
            } else {
                kioskList.defaultKioskId
            }
            kioskList.getListLinkHandlerFactoryByType(kioskId).fromId(kioskId).url
        }.getOrNull() ?: return@withContext emptyList()

        val kioskInfo = runCatching {
            ExtractorHelper.getKioskInfo(serviceId, kioskUrl, false).await()
        }.getOrNull() ?: return@withContext emptyList()

        kioskInfo.relatedItems
            .filterIsInstance<StreamInfoItem>()
            .map { it.toMusicTrack() }
    }

    suspend fun searchMusic(
        query: String,
        filter: SearchFilter = SearchFilter.SONGS,
        serviceId: Int = youtubeServiceId
    ): SearchResults = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext SearchResults()

        val contentFilters = if (serviceId == youtubeServiceId) {
            listOf(filter.contentFilter)
        } else {
            emptyList()
        }

        val searchInfo = runCatching {
            ExtractorHelper.searchFor(
                serviceId,
                query,
                contentFilters,
                ""
            ).await()
        }.getOrNull() ?: return@withContext SearchResults()

        val tracks = mutableListOf<MusicTrack>()
        val collections = mutableListOf<MusicCollection>()
        val artists = mutableListOf<MusicArtist>()

        for (item in searchInfo.relatedItems) {
            when (item) {
                is StreamInfoItem -> tracks.add(item.toMusicTrack())
                is PlaylistInfoItem -> collections.add(item.toMusicCollection())
                is ChannelInfoItem -> artists.add(item.toMusicArtist())
            }
        }

        SearchResults(tracks = tracks, collections = collections, artists = artists)
    }

    suspend fun getSearchSuggestions(
        query: String,
        serviceId: Int = youtubeServiceId
    ): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        runCatching {
            ExtractorHelper.suggestionsFor(serviceId, query).await()
        }.getOrNull().orEmpty().take(8)
    }

    suspend fun getRecentSearchQueries(): List<String> = withContext(Dispatchers.IO) {
        runCatching {
            historyManager.getRelatedSearches("", 10, 10).firstOrError().await()
        }.getOrNull().orEmpty()
    }

    suspend fun saveSearchQuery(query: String, serviceId: Int = youtubeServiceId) = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext
        runCatching {
            historyManager.onSearched(serviceId, trimmed).ignoreElement().await()
        }
    }

    suspend fun getRelatedRadioTracks(streamUrl: String, serviceId: Int = youtubeServiceId): List<MusicTrack> = withContext(Dispatchers.IO) {
        val streamInfo = runCatching {
            ExtractorHelper.getStreamInfo(serviceId, streamUrl, false).await()
        }.getOrNull() ?: return@withContext emptyList()

        streamInfo.relatedItems
            .filterIsInstance<StreamInfoItem>()
            .map { it.toMusicTrack() }
    }

    suspend fun getSyncedLyrics(
        streamUrl: String,
        serviceId: Int = youtubeServiceId
    ): Pair<String?, List<LyricLine>> = withContext(Dispatchers.IO) {
        val streamInfo = runCatching {
            ExtractorHelper.getStreamInfo(serviceId, streamUrl, false).await()
        }.getOrNull() ?: return@withContext null to emptyList()

        val subtitles = streamInfo.subtitles.orEmpty()
        if (subtitles.isEmpty()) return@withContext null to emptyList()

        val preferred = subtitles.firstOrNull { !it.isAutoGenerated } ?: subtitles.first()
        val rawBody = runCatching {
            DownloaderImpl.getInstance().get(preferred.content).responseBody()
        }.getOrNull().orEmpty()

        if (rawBody.isBlank()) return@withContext preferred.displayLanguageName to emptyList()

        val parsed = parseSubtitleBody(rawBody)
        preferred.displayLanguageName to parsed
    }

    suspend fun getRemotePlaylistTracks(playlistUrl: String, serviceId: Int = youtubeServiceId): List<MusicTrack> = withContext(Dispatchers.IO) {
        val playlistInfo = runCatching {
            ExtractorHelper.getPlaylistInfo(serviceId, playlistUrl, false).await()
        }.getOrNull() ?: return@withContext emptyList()

        playlistInfo.relatedItems
            .filterIsInstance<StreamInfoItem>()
            .map { it.toMusicTrack() }
    }

    suspend fun getArtistDetail(artist: MusicArtist): ArtistDetailData = withContext(Dispatchers.IO) {
        val subs = runCatching {
            subscriptionManager.subscriptions().firstOrError().await()
        }.getOrNull().orEmpty()
        val isSubscribed = subs.any { it.serviceId == artist.serviceId && it.url == artist.url }

        val channelInfo = runCatching {
            ExtractorHelper.getChannelInfo(artist.serviceId, artist.url, false).await()
        }.getOrNull() ?: return@withContext ArtistDetailData(
            artist = artist,
            isSubscribed = isSubscribed
        )

        val resolvedArtist = artist.copy(
            name = channelInfo.name.orEmpty().ifBlank { artist.name },
            thumbnailUrl = channelInfo.avatars.maxByOrNull { it.width }?.url ?: artist.thumbnailUrl,
            subscriberCount = channelInfo.subscriberCount
        )
        val bannerUrl = channelInfo.banners.maxByOrNull { it.width }?.url
        val firstTab = channelInfo.tabs.firstOrNull()
        val tracks = if (firstTab != null) {
            runCatching {
                ExtractorHelper.getChannelTab(artist.serviceId, firstTab, false).await()
                    .relatedItems
                    .filterIsInstance<StreamInfoItem>()
                    .map { it.toMusicTrack() }
            }.getOrNull().orEmpty()
        } else {
            emptyList()
        }

        ArtistDetailData(
            artist = resolvedArtist,
            bannerUrl = bannerUrl,
            description = channelInfo.description.orEmpty(),
            tracks = tracks,
            isSubscribed = isSubscribed
        )
    }

    suspend fun clearListeningHistory(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            historyManager.deleteWholeStreamHistory().await()
            true
        }.getOrDefault(false)
    }

    private fun parseSubtitleBody(body: String): List<LyricLine> {
        val lines = mutableListOf<LyricLine>()
        val ttmlMatches = TTML_P_REGEX.findAll(body).toList()
        if (ttmlMatches.isNotEmpty()) {
            for (match in ttmlMatches) {
                val startMs = parseTimestampMs(match.groupValues[1]) ?: continue
                val text = cleanSubtitleText(match.groupValues[2])
                if (text.isNotBlank()) {
                    lines.add(LyricLine(startMs = startMs, text = text))
                }
            }
            return lines.sortedBy { it.startMs }
        }

        val blocks = body.replace("\r\n", "\n").split("\n\n")
        for (block in blocks) {
            val blockLines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val timeLineIndex = blockLines.indexOfFirst { it.contains("-->") }
            if (timeLineIndex < 0) continue
            val startToken = blockLines[timeLineIndex].substringBefore("-->").trim()
            val startMs = parseTimestampMs(startToken) ?: continue
            val text = cleanSubtitleText(blockLines.drop(timeLineIndex + 1).joinToString(" "))
            if (text.isNotBlank()) {
                lines.add(LyricLine(startMs = startMs, text = text))
            }
        }
        return lines.sortedBy { it.startMs }
    }

    private fun parseTimestampMs(raw: String): Long? {
        val cleaned = raw.trim().replace(',', '.')
        if (cleaned.endsWith("s")) {
            val secs = cleaned.removeSuffix("s").toDoubleOrNull() ?: return null
            return (secs * 1000.0).toLong()
        }
        val parts = cleaned.split(":")
        return when (parts.size) {
            3 -> {
                val h = parts[0].toLongOrNull() ?: return null
                val m = parts[1].toLongOrNull() ?: return null
                val s = parts[2].toDoubleOrNull() ?: return null
                ((h * 3600 + m * 60) * 1000L) + (s * 1000.0).toLong()
            }

            2 -> {
                val m = parts[0].toLongOrNull() ?: return null
                val s = parts[1].toDoubleOrNull() ?: return null
                (m * 60 * 1000L) + (s * 1000.0).toLong()
            }

            else -> null
        }
    }

    private fun cleanSubtitleText(raw: String): String = raw
        .replace(HTML_TAG_REGEX, " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace(WHITESPACE_REGEX, " ")
        .trim()

    private fun MusicTrack.toStreamEntity(): StreamEntity = StreamEntity(
        serviceId = serviceId,
        url = url,
        title = title,
        streamType = if (isLive) StreamType.AUDIO_LIVE_STREAM else StreamType.AUDIO_STREAM,
        duration = durationSeconds.coerceAtLeast(0L),
        uploader = artist,
        uploaderUrl = artistUrl,
        thumbnailUrl = thumbnailUrl
    )

    private fun StreamInfoItem.toMusicTrack(): MusicTrack = MusicTrack(
        url = url,
        title = name.orEmpty(),
        artist = uploaderName.orEmpty(),
        artistUrl = uploaderUrl,
        thumbnailUrl = thumbnails.maxByOrNull { it.width }?.url,
        durationSeconds = duration,
        serviceId = serviceId,
        isLive = streamType.name.contains("LIVE", ignoreCase = true),
        rawItem = this
    )

    private fun PlaylistInfoItem.toMusicCollection(): MusicCollection = MusicCollection(
        url = url,
        title = name.orEmpty(),
        subtitle = uploaderName.orEmpty(),
        thumbnailUrl = thumbnails.maxByOrNull { it.width }?.url,
        streamCount = streamCount,
        serviceId = serviceId
    )

    private fun ChannelInfoItem.toMusicArtist(): MusicArtist = MusicArtist(
        url = url,
        name = name.orEmpty(),
        thumbnailUrl = thumbnails.maxByOrNull { it.width }?.url,
        subscriberCount = subscriberCount,
        serviceId = serviceId
    )

    companion object {
        private val TTML_P_REGEX = Regex("""<p[^>]*begin="([^"]+)"[^>]*>(.*?)</p>""", RegexOption.DOT_MATCHES_ALL)
        private val HTML_TAG_REGEX = Regex("""<[^>]+>""")
        private val WHITESPACE_REGEX = Regex("""\s+""")
    }
}
