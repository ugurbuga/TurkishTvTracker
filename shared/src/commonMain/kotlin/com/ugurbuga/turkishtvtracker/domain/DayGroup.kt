package com.ugurbuga.turkishtvtracker.domain

import com.ugurbuga.turkishtvtracker.data.SeriesItem

data class DayGroup(
    val date: String,
    val dayName: String?,
    val formattedDate: String,
    val isToday: Boolean,
    val series: List<SeriesItem>
)
