package com.ugurbuga.turkishtvtracker.domain

import com.ugurbuga.turkishtvtracker.data.RatingEntry
import com.ugurbuga.turkishtvtracker.data.RatingResponse

enum class RatingMode {
    DAILY,
    WEEKLY
}

sealed interface RatingsUiState {
    data object Loading : RatingsUiState
    data class Error(val message: String) : RatingsUiState
    data class Success(
        val ratingMode: RatingMode = RatingMode.DAILY,
        val allDates: List<String> = emptyList(),
        val visibleDates: List<String> = emptyList(),
        val selectedDate: String,
        val ratingResponse: RatingResponse?,
        val selectedAudience: String = "TOTAL",
        val audienceEntries: List<RatingEntry> = emptyList(),
        val isModeLoading: Boolean = false,
        val isDateLoading: Boolean = false,
        val hasMoreDates: Boolean = false,
        val onlyMySeries: Boolean = false,
        val mySeriesNames: Set<String> = emptySet(),
        val mySeriesItems: List<com.ugurbuga.turkishtvtracker.data.SeriesItem> = emptyList()
    ) : RatingsUiState
}
