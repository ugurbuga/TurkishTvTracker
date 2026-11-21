package com.ugurbuga.turkishtvtracker.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TimeApiResponse(
    val year: Int? = null,
    val month: Int? = null,
    val day: Int? = null,
    val hour: Int? = null,
    val minute: Int? = null,
    val seconds: Int? = null,
    val date: String? = null,
    val time: String? = null,
    @SerialName("dateTime") val dateTime: String? = null
)
