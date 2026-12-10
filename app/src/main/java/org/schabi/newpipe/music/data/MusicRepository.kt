package org.schabi.newpipe.music.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.InfoItem
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.channel.ChannelInfoItem
import org.schabi.newpipe.extractor.playlist.PlaylistInfoItem
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.local.history.HistoryRecordManager
import org.schabi.newpipe.local.playlist.LocalPlaylistManager
import org.schabi.newpipe.local.subscription.SubscriptionManager
import org.schabi.newpipe.music.model.ArtistDetailData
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
    private val localPlaylistManager by lazy { LocalPlaylistManager(org.schabi.newpipe.NewPipeDatabase.getInstance(context)) }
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

    suspend fun getTrendingMusic(): List<MusicTrack> = withContext(Dispatchers.IO) {
        val kioskUrl = runCatching {
            val kioskList = ServiceList.YouTube.kioskList
            val kioskId = if (kioskList.availableKiosks.contains("trending_music")) {
                "trending_music"
            } else {
                kioskList.defaultKioskId
            }
            kioskList.getListLinkHandlerFactoryByType(kioskId).fromId(kioskId).url
        }.getOrNull() ?: return@withContext emptyList()

        val kioskInfo = runCatching {
            ExtractorHelper.getKioskInfo(youtubeServiceId, kioskUrl, false).await()
        }.getOrNull() ?: return@withContext emptyList()

        kioskInfo.relatedItems
            .filterIsInstance<StreamInfoItem>()
            .map { it.toMusicTrack() }
    }

    suspend fun searchMusic(
        query: String,
        filter: SearchFilter = SearchFilter.SONGS
    ): SearchResults = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext SearchResults()

        val searchInfo = runCatching {
            ExtractorHelper.searchFor(
                youtubeServiceId,
                query,
                listOf(filter.contentFilter),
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

    suspend fun getSearchSuggestions(query: String): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        runCatching {
            ExtractorHelper.suggestionsFor(youtubeServiceId, query).await()
        }.getOrNull().orEmpty().take(8)
    }

    suspend fun getRecentSearchQueries(): List<String> = withContext(Dispatchers.IO) {
        runCatching {
            historyManager.getRelatedSearches("", 10, 10).firstOrError().await()
        }.getOrNull().orEmpty()
    }

    suspend fun saveSearchQuery(query: String) = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext
        runCatching {
            historyManager.onSearched(youtubeServiceId, trimmed).ignoreElement().await()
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

    suspend fun getRemotePlaylistTracks(playlistUrl: String, serviceId: Int = youtubeServiceId): List<MusicTrack> = withContext(Dispatchers.IO) {
        val playlistInfo = runCatching {
            ExtractorHelper.getPlaylistInfo(serviceId, playlistUrl, false).await()
        }.getOrNull() ?: return@withContext emptyList()

        playlistInfo.relatedItems
            .filterIsInstance<StreamInfoItem>()
            .map { it.toMusicTrack() }
    }

    suspend fun getArtistDetail(artist: MusicArtist): ArtistDetailData = withContext(Dispatchers.IO) {
        val channelInfo = runCatching {
            ExtractorHelper.getChannelInfo(artist.serviceId, artist.url, false).await()
        }.getOrNull() ?: return@withContext ArtistDetailData(artist = artist)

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
            tracks = tracks
        )
    }

    suspend fun clearListeningHistory(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            historyManager.deleteWholeStreamHistory().await()
            true
        }.getOrDefault(false)
    }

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
}
