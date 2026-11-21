package com.ugurbuga.turkishtvtracker.domain

import com.ugurbuga.turkishtvtracker.data.NewsItem

data class NewsDayGroup(
    val date: String,
    val formattedDate: String,
    val isToday: Boolean = false,
    val news: List<NewsItem> = emptyList()
)

sealed interface NewsUiState {
    data object Loading : NewsUiState
    data class Error(val message: String) : NewsUiState
    data class Success(
        val allDayGroups: List<NewsDayGroup> = emptyList(),
        val filteredDayGroups: List<NewsDayGroup> = emptyList(),
        val availableDates: List<String> = emptyList(),
        val lastCheckedDateStr: String = "",
        val consecutiveEmptyDays: Int = 0,
        val isLoadingMore: Boolean = false,
        val hasMore: Boolean = false,
        val availableSeries: List<String> = emptyList(),
        val selectedSeriesFilter: String? = null
    ) : NewsUiState {
        val totalNewsCount: Int
            get() = filteredDayGroups.sumOf { it.news.size }
    }
}
