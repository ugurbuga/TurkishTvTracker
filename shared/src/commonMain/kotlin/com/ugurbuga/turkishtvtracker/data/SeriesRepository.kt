package com.ugurbuga.turkishtvtracker.data

import com.ugurbuga.inspecto.Inspecto
import com.ugurbuga.inspecto.InspectoKtorLogging
import com.ugurbuga.turkishtvtracker.util.CryptoUtils
import com.ugurbuga.turkishtvtracker.util.getCurrentLocalTimeString
import com.ugurbuga.turkishtvtracker.util.getTodayLocalDate
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.observer.ResponseObserver
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.serialization.json.Json

class SeriesRepository(
    private val client: HttpClient = createHttpClient()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    suspend fun syncNetworkTime(): Pair<LocalDate?, String?> = coroutineScope {
        runCatching {
            val responseString = client.get("https://timeapi.io/api/v1/time/current/zone?timezone=Europe/Istanbul").body<String>()
            val timeResponse: TimeApiResponse = json.decodeFromString(responseString)
            val dateStr = timeResponse.date ?: if (timeResponse.year != null && timeResponse.month != null && timeResponse.day != null) {
                "${timeResponse.year}-${timeResponse.month.toString().padStart(2, '0')}-${timeResponse.day.toString().padStart(2, '0')}"
            } else null

            val parsedDate = dateStr?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val timeStr = timeResponse.time ?: if (timeResponse.hour != null && timeResponse.minute != null) {
                "${timeResponse.hour.toString().padStart(2, '0')}:${timeResponse.minute.toString().padStart(2, '0')}"
            } else null

            if (parsedDate != null) {
                cachedNetworkDate = parsedDate
            }
            if (timeStr != null) {
                cachedNetworkTime = timeStr
            }
            Pair(parsedDate, timeStr)
        }.getOrDefault(Pair(null, null))
    }

    fun getTodayDate(): LocalDate {
        return cachedNetworkDate ?: getTodayLocalDate()
    }

    fun getCurrentTime(): String {
        return cachedNetworkTime ?: getCurrentLocalTimeString()
    }

    suspend fun fetchSeries(): List<SeriesItem> = coroutineScope {
        val seriesDeferred = async { client.get("${BASE_URL}data/weekly_calendar.json").body<String>() }
        val imagesDeferred = async {
            runCatching { client.get("${BASE_URL}data/series_images.json").body<String>() }.getOrNull()
        }
        val channelsDeferred = async {
            runCatching { client.get("${BASE_URL}data/live_channels.json").body<String>() }.getOrNull()
        }

        val seriesString = seriesDeferred.await()
        val imagesString = imagesDeferred.await()
        val channelsString = channelsDeferred.await()

        val seriesResponse: SeriesResponse = json.decodeFromString(seriesString)

        val imageMap: Map<String, String> = if (!imagesString.isNullOrBlank()) {
            runCatching { json.decodeFromString<Map<String, String>>(imagesString) }.getOrDefault(emptyMap())
        } else emptyMap()

        val channelsList: List<ChannelItem> = if (!channelsString.isNullOrBlank()) {
            runCatching { json.decodeFromString<ChannelResponse>(channelsString).channels }.getOrDefault(emptyList())
        } else emptyList()

        seriesResponse.series.map { item ->
            // Obtain cover image from series_images.json (ignoring image from series.json)
            val mappedImageRelative = imageMap[item.name]
            val mappedImage = mappedImageRelative?.let { formatFullUrl(it) }

            // Obtain channel logo from live_channels.json (ignoring channelLogo from series.json)
            val mappedLogoRelative = findChannelLogo(item.channel, channelsList)
            val mappedChannelLogo = mappedLogoRelative?.let { formatFullUrl(it) }

            // Obtain liveUrl from live_channels.json or fallback
            val liveUrl = findChannelLiveUrl(item.channel, channelsList) ?: item.url

            item.copy(
                url = CryptoUtils.xorDecrypt(item.url),
                liveUrl = liveUrl,
                image = mappedImage,
                channelLogo = mappedChannelLogo
            )
        }
    }

    suspend fun fetchSeriesDetail(seriesName: String): TvSeriesDetail? = coroutineScope {
        runCatching {
            val seriesString = client.get("${BASE_URL}data/tv_series.json").body<String>()
            val seriesList: List<TvSeriesDetail> = json.decodeFromString(seriesString)

            seriesList.firstOrNull { it.name.equals(seriesName, ignoreCase = true) }
                ?: seriesList.firstOrNull { seriesName.contains(it.name, ignoreCase = true) || it.name.contains(seriesName, ignoreCase = true) }
        }.getOrNull()
    }

    suspend fun fetchYoutubeVideos(seriesName: String): List<YoutubeVideoItem> = coroutineScope {
        runCatching {
            val channelsString = client.get("${BASE_URL}data/tv_series.json").body<String>()
            val channels: List<YoutubeChannelItem> = json.decodeFromString(channelsString)

            val matchedChannel = channels.firstOrNull { it.name.equals(seriesName, ignoreCase = true) }
                ?: channels.firstOrNull { seriesName.contains(it.name, ignoreCase = true) || it.name.contains(seriesName, ignoreCase = true) }

            if (matchedChannel?.videosPath != null) {
                val videosString = client.get("${BASE_URL}${matchedChannel.videosPath.removePrefix("/")}").body<String>()
                val videosResponse: YoutubeVideosResponse = json.decodeFromString(videosString)
                videosResponse.videos
            } else if (matchedChannel?.channelId != null) {
                val videosString = client.get("${BASE_URL}data/youtubevideos/${matchedChannel.channelId}.json").body<String>()
                val videosResponse: YoutubeVideosResponse = json.decodeFromString(videosString)
                videosResponse.videos
            } else {
                emptyList()
            }
        }.getOrDefault(emptyList())
    }

    suspend fun fetchNewsDates(): List<String> = coroutineScope {
        val fromApi = runCatching {
            val jsonString = client.get("https://api.github.com/repos/ugurbuga/turkish-tv-tracker/contents/data/news").body<String>()
            val files: List<RatingFileItem> = json.decodeFromString(jsonString)
            files.map { it.date }
                .filter { it.matches("\\d{4}-\\d{2}-\\d{2}".toRegex()) }
                .sortedDescending()
        }.getOrDefault(emptyList())

        if (fromApi.isNotEmpty()) {
            fromApi
        } else {
            val today = getTodayLocalDate()
            var curr = today
            val fallbackDates = mutableListOf<String>()
            repeat(30) {
                fallbackDates.add(curr.toString())
                curr = curr.minus(1, DateTimeUnit.DAY)
            }
            fallbackDates
        }
    }

    suspend fun fetchNewsForDate(date: String): List<NewsItem> = coroutineScope {
        runCatching {
            val newsString = client.get("${BASE_URL}data/news/$date.json").body<String>()
            val newsList: List<NewsItem> = json.decodeFromString(newsString)
            newsList.map { item ->
                val decryptedImg = item.decryptedImageUrl?.let { formatFullUrl(it) }
                val decryptedUrl = item.decryptedSourceUrl?.let { formatFullUrl(it) }
                val mappedImages = item.decryptedImages.map { formatFullUrl(it) }
                item.copy(
                    imageUrl = decryptedImg ?: item.imageUrl,
                    images = if (mappedImages.isNotEmpty()) mappedImages else item.images,
                    sourceUrl = decryptedUrl ?: item.sourceUrl,
                    source = item.decryptedSource ?: item.source
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun fetchNews(): List<NewsItem> = coroutineScope {
        runCatching {
            val newsString = client.get("${BASE_URL}data/news.json").body<String>()
            val newsList: List<NewsItem> = json.decodeFromString(newsString)
            newsList.map { item ->
                val decryptedImg = item.decryptedImageUrl?.let { formatFullUrl(it) }
                val decryptedUrl = item.decryptedSourceUrl?.let { formatFullUrl(it) }
                val mappedImages = item.decryptedImages.map { formatFullUrl(it) }
                item.copy(
                    imageUrl = decryptedImg ?: item.imageUrl,
                    images = if (mappedImages.isNotEmpty()) mappedImages else item.images,
                    sourceUrl = decryptedUrl ?: item.sourceUrl,
                    source = item.decryptedSource ?: item.source
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun fetchRatingDates(): List<String> = coroutineScope {
        val today = getTodayDate()
        val yesterday = today.minus(1, DateTimeUnit.DAY)
        var curr = yesterday
        val dates = mutableListOf<String>()
        repeat(60) {
            dates.add(curr.toString())
            curr = curr.minus(1, DateTimeUnit.DAY)
        }
        dates
    }

    suspend fun fetchRatingDetail(date: String): RatingResponse? = coroutineScope {
        runCatching {
            val ratingString = client.get("${BASE_URL}data/ratings/$date.json").body<String>()
            json.decodeFromString<RatingResponse>(ratingString)
        }.getOrNull()
    }

    suspend fun fetchWeeklyRatingDates(): List<String> = coroutineScope {
        val today = getTodayDate()
        val daysToSubtract = today.dayOfWeek.ordinal + 1
        var curr = today.minus(daysToSubtract, DateTimeUnit.DAY)

        val dates = mutableListOf<String>()
        repeat(30) {
            dates.add(curr.toString())
            curr = curr.minus(7, DateTimeUnit.DAY)
        }
        dates
    }

    suspend fun fetchWeeklyRatingDetail(date: String): RatingResponse? = coroutineScope {
        runCatching {
            val ratingString = client.get("${BASE_URL}data/rating_weekly/$date.json").body<String>()
            json.decodeFromString<RatingResponse>(ratingString)
        }.getOrNull()
    }

    companion object {
        private var cachedNetworkDate: LocalDate? = null
        private var cachedNetworkTime: String? = null

        const val BASE_URL = "https://raw.githubusercontent.com/ugurbuga/turkish-tv-tracker/main/"

        fun formatFullUrl(path: String): String {
            if (path.isBlank()) return ""
            if (path.startsWith("http://") || path.startsWith("https://")) return path
            return BASE_URL + path.removePrefix("/")
        }

        fun findChannelLogo(channelName: String, channels: List<ChannelItem>): String? {
            if (channelName.isBlank()) return null
            // 1. Exact name match
            val exactName = channels.firstOrNull { it.name.equals(channelName, ignoreCase = true) }
            if (exactName?.logo != null) return exactName.logo

            // 2. ID match or normalized ID match (e.g. "Show TV" -> "show-tv")
            val normalizedSearchId = channelName.trim().lowercase().replace("\\s+".toRegex(), "-")
            val idMatch = channels.firstOrNull { it.id.equals(normalizedSearchId, ignoreCase = true) }
            if (idMatch?.logo != null) return idMatch.logo

            return null
        }

        fun findChannelLiveUrl(channelName: String, channels: List<ChannelItem>): String? {
            if (channelName.isBlank()) return null
            val exactName = channels.firstOrNull { it.name.equals(channelName, ignoreCase = true) }
            if (!exactName?.liveUrl.isNullOrBlank()) return exactName.liveUrl

            val normalizedSearchId = channelName.trim().lowercase().replace("\\s+".toRegex(), "-")
            val idMatch = channels.firstOrNull { it.id.equals(normalizedSearchId, ignoreCase = true) }
            if (!idMatch?.liveUrl.isNullOrBlank()) return idMatch.liveUrl

            return null
        }

        fun createHttpClient(): HttpClient {
            return HttpClient {
                install(DefaultRequest) {
                    header(HttpHeaders.UserAgent, "TurkishTvTrackerApp/1.0 (Desktop/Mobile)")
                }
                install(ContentNegotiation) {
                    json(
                        json = Json {
                            ignoreUnknownKeys = true
                            coerceInputValues = true
                            isLenient = true
                        },
                        contentType = ContentType.Any
                    )
                }
                install(InspectoKtorLogging)
            }
        }
    }
}
