package com.ugurbuga.turkishtvtracker.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RatingFileItem(
    @SerialName("name") val name: String = "",
    @SerialName("path") val path: String = "",
    @SerialName("download_url") val downloadUrl: String? = null
) {
    val date: String
        get() = name.removeSuffix(".json")
}

@Serializable
data class GitHubTreeItem(
    @SerialName("path") val path: String = "",
    @SerialName("mode") val mode: String = "",
    @SerialName("type") val type: String = "",
    @SerialName("sha") val sha: String = "",
    @SerialName("size") val size: Long = 0,
    @SerialName("url") val url: String = ""
) {
    val date: String
        get() = path.substringAfterLast("/").removeSuffix(".json")
}

@Serializable
data class GitHubTreeResponse(
    @SerialName("sha") val sha: String = "",
    @SerialName("url") val url: String = "",
    @SerialName("tree") val tree: List<GitHubTreeItem> = emptyList(),
    @SerialName("truncated") val truncated: Boolean = false
)

@Serializable
data class RatingResponse(
    @SerialName("date") val date: String = "",
    @SerialName("week_start") val weekStart: String? = null,
    @SerialName("week_end") val weekEnd: String? = null,
    @SerialName("source") val source: String? = null,
    @SerialName("audiences") val audiences: Map<String, List<RatingEntry>> = emptyMap()
)

@Serializable
data class RatingEntry(
    @SerialName("rank") val rank: Int = 0,
    @SerialName("name") val name: String = "",
    @SerialName("channel") val channel: String = "",
    @SerialName("date") val date: String? = null,
    @SerialName("start_time") val startTime: String? = null,
    @SerialName("end_time") val endTime: String? = null,
    @SerialName("rating") val rating: Double = 0.0,
    @SerialName("share") val share: Double = 0.0,
    @SerialName("previous_date") val previousDate: String? = null,
    @SerialName("previous_rating") val previousRating: Double? = null,
    @SerialName("rating_change") val ratingChange: Double? = null
)
