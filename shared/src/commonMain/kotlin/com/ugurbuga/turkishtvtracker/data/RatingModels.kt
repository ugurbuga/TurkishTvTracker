package com.ugurbuga.turkishtvtracker.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RatingFileItem(
    val name: String = "",
    val path: String = "",
    val download_url: String? = null
) {
    val date: String
        get() = name.removeSuffix(".json")
}

@Serializable
data class GitHubTreeItem(
    val path: String = "",
    val mode: String = "",
    val type: String = "",
    val sha: String = "",
    val size: Long = 0,
    val url: String = ""
) {
    val date: String
        get() = path.substringAfterLast("/").removeSuffix(".json")
}

@Serializable
data class GitHubTreeResponse(
    val sha: String = "",
    val url: String = "",
    val tree: List<GitHubTreeItem> = emptyList(),
    val truncated: Boolean = false
)

@Serializable
data class RatingResponse(
    val date: String = "",
    val weekStart: String? = null,
    val weekEnd: String? = null,
    val source: String? = null,
    val audiences: Map<String, List<RatingEntry>> = emptyMap()
)

@Serializable
data class RatingEntry(
    val rank: Int = 0,
    val name: String = "",
    val channel: String = "",
    @SerialName("start_time") val startTime: String? = null,
    @SerialName("end_time") val endTime: String? = null,
    val rating: Double = 0.0,
    val share: Double = 0.0,
    @SerialName("previous_date") val previousDate: String? = null,
    @SerialName("previous_rating") val previousRating: Double? = null,
    @SerialName("rating_change") val ratingChange: Double? = null
)
