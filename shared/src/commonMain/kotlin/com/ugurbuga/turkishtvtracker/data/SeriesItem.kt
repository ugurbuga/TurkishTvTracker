package com.ugurbuga.turkishtvtracker.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeriesResponse(
    @SerialName("lastUpdated") val lastUpdated: String? = null,
    @SerialName("seriesCount") val seriesCount: Int? = null,
    @SerialName("series") val series: List<SeriesItem> = emptyList()
)

@Serializable
data class SeriesItem(
    @SerialName("name") val name: String,
    @SerialName("url") val url: String? = null,
    @SerialName("liveUrl") val liveUrl: String? = null,
    @SerialName("image") val image: String? = null,
    @SerialName("landscapePath") val landscapePath: String? = null,
    @SerialName("channel") val channel: String,
    @SerialName("channelLogo") val channelLogo: String? = null,
    @SerialName("day") val day: String? = null,
    @SerialName("date") val date: String,
    @SerialName("time") val time: String? = null,
    @SerialName("episode") val episode: String? = null,
    @SerialName("status") val status: String? = null
)

@Serializable
data class ChannelResponse(
    @SerialName("channels") val channels: List<ChannelItem> = emptyList()
)

@Serializable
data class ChannelItem(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("logo") val logo: String? = null,
    @SerialName("liveUrl") val liveUrl: String? = null
)

@Serializable
data class YoutubeChannelItem(
    @SerialName("name") val name: String,
    @SerialName("handle") val handle: String? = null,
    @SerialName("channelId") val channelId: String? = null,
    @SerialName("uploadsPlaylistId") val uploadsPlaylistId: String? = null,
    @SerialName("videosPath") val videosPath: String? = null
)

@Serializable
data class YoutubeVideosResponse(
    @SerialName("channelId") val channelId: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("handle") val handle: String? = null,
    @SerialName("videoCount") val videoCount: Int? = null,
    @SerialName("videos") val videos: List<YoutubeVideoItem> = emptyList()
)

@Serializable
data class YoutubeVideoItem(
    @SerialName("videoId") val videoId: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String? = null,
    @SerialName("publishedAt") val publishedAt: String? = null,
    @SerialName("thumbnail") val thumbnail: String? = null,
    @SerialName("url") val url: String? = null
)

@Serializable
data class TvSeriesDetail(
    @SerialName("name") val name: String,
    @SerialName("handle") val handle: String? = null,
    @SerialName("channelId") val channelId: String? = null,
    @SerialName("uploadsPlaylistId") val uploadsPlaylistId: String? = null,
    @SerialName("videosPath") val videosPath: String? = null,
    @SerialName("posterPath") val posterPath: String? = null,
    @SerialName("landscapePath") val landscapePath: String? = null,
    @SerialName("seasonCount") val seasonCount: Int? = null,
    @SerialName("productionCompany") val productionCompany: String? = null,
    @SerialName("director") val director: List<String> = emptyList(),
    @SerialName("writers") val writers: List<String> = emptyList(),
    @SerialName("history") val history: List<String> = emptyList(),
    @SerialName("synopsis") val synopsis: String? = null,
    @SerialName("genre") val genre: String? = null,
    @SerialName("cast") val cast: List<SeriesCastItem> = emptyList()
)

@Serializable
data class SeriesCastItem(
    @SerialName("character") val character: String? = null,
    @SerialName("actor") val actor: String
)
