package com.ugurbuga.turkishtvtracker.domain

sealed interface SeriesUiState {
    data object Loading : SeriesUiState
    data class Success(
        val dayGroups: List<DayGroup>,
        val initialScrollIndex: Int
    ) : SeriesUiState
    data class Error(val message: String) : SeriesUiState
}
