package com.ugurbuga.turkishtvtracker.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.turkishtvtracker.data.SeriesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus

class RatingsViewModel(
    private val repository: SeriesRepository = SeriesRepository(),
    initialMode: RatingMode = RatingMode.DAILY
) : ViewModel() {

    private val _uiState = MutableStateFlow<RatingsUiState>(RatingsUiState.Loading)
    val uiState: StateFlow<RatingsUiState> = _uiState.asStateFlow()

    private var currentMode: RatingMode = initialMode
    private var cachedMySeriesNames: Set<String> = emptySet()
    private var cachedMySeriesItems: List<com.ugurbuga.turkishtvtracker.data.SeriesItem> = emptyList()

    init {
        fetchUserSeries()
        loadRatings(initialMode)
    }

    private fun fetchUserSeries() {
        viewModelScope.launch {
            runCatching {
                val seriesList = repository.fetchSeries()
                cachedMySeriesItems = seriesList
                val names = seriesList.map { it.name }.filter { it.isNotBlank() }.toSet()
                cachedMySeriesNames = names
                val currentState = _uiState.value as? RatingsUiState.Success
                if (currentState != null) {
                    _uiState.value = currentState.copy(
                        mySeriesNames = names,
                        mySeriesItems = seriesList
                    )
                }
            }
        }
    }

    fun switchMode(mode: RatingMode) {
        val currentState = _uiState.value as? RatingsUiState.Success
        if (currentMode == mode && currentState != null && !currentState.isModeLoading) return
        currentMode = mode
        if (currentState != null) {
            _uiState.value = currentState.copy(isModeLoading = true, ratingMode = mode)
        }
        loadRatings(mode = mode, isModeSwitch = currentState != null)
    }

    fun loadRatings(mode: RatingMode = currentMode, initialDate: String? = null, isModeSwitch: Boolean = false) {
        viewModelScope.launch {
            if (!isModeSwitch && _uiState.value !is RatingsUiState.Success) {
                _uiState.value = RatingsUiState.Loading
            }
            try {
                val todayLocalDate = repository.getTodayDate()

                val allDates: List<String>
                val defaultTargetDate: String

                if (mode == RatingMode.DAILY) {
                    allDates = repository.fetchRatingDates()
                    val yesterdayDateString = todayLocalDate.minus(1, DateTimeUnit.DAY).toString()
                    defaultTargetDate = if (allDates.contains(yesterdayDateString)) yesterdayDateString else allDates.first()
                } else {
                    allDates = repository.fetchWeeklyRatingDates()
                    defaultTargetDate = allDates.first()
                }

                if (allDates.isEmpty()) {
                    _uiState.value = RatingsUiState.Error("No ratings dates available")
                    return@launch
                }

                val targetDate = initialDate?.takeIf { allDates.contains(it) } ?: defaultTargetDate

                val response = if (mode == RatingMode.DAILY) {
                    repository.fetchRatingDetail(targetDate)
                } else {
                    repository.fetchWeeklyRatingDetail(targetDate)
                }

                val visible = allDates.take(10)
                val entries = response?.audiences?.get("TOTAL") ?: emptyList()

                val existingOnlyMySeries = (_uiState.value as? RatingsUiState.Success)?.onlyMySeries ?: false

                _uiState.value = RatingsUiState.Success(
                    ratingMode = mode,
                    allDates = allDates,
                    visibleDates = visible,
                    selectedDate = targetDate,
                    ratingResponse = response,
                    selectedAudience = "TOTAL",
                    audienceEntries = entries,
                    isModeLoading = false,
                    isDateLoading = false,
                    hasMoreDates = allDates.size > visible.size,
                    onlyMySeries = existingOnlyMySeries,
                    mySeriesNames = cachedMySeriesNames,
                    mySeriesItems = cachedMySeriesItems
                )
            } catch (e: Exception) {
                _uiState.value = RatingsUiState.Error(e.message ?: "Failed to load ratings")
            }
        }
    }

    fun selectDate(date: String) {
        val currentState = _uiState.value as? RatingsUiState.Success ?: return
        if (currentState.selectedDate == date && currentState.ratingResponse != null && !currentState.isDateLoading) return

        viewModelScope.launch {
            _uiState.value = currentState.copy(isDateLoading = true, selectedDate = date)
            try {
                val response = if (currentState.ratingMode == RatingMode.DAILY) {
                    repository.fetchRatingDetail(date)
                } else {
                    repository.fetchWeeklyRatingDetail(date)
                }
                val audience = currentState.selectedAudience
                val entries = response?.audiences?.get(audience) ?: emptyList()
                _uiState.value = currentState.copy(
                    selectedDate = date,
                    ratingResponse = response,
                    audienceEntries = entries,
                    isDateLoading = false
                )
            } catch (_: Exception) {
                _uiState.value = currentState.copy(isDateLoading = false)
            }
        }
    }

    fun toggleOnlyMySeries() {
        val currentState = _uiState.value as? RatingsUiState.Success ?: return
        _uiState.value = currentState.copy(onlyMySeries = !currentState.onlyMySeries)
    }

    fun loadMoreDates() {
        val currentState = _uiState.value as? RatingsUiState.Success ?: return
        val currentSize = currentState.visibleDates.size
        val newVisible = currentState.allDates.take(currentSize + 10)
        _uiState.value = currentState.copy(
            visibleDates = newVisible,
            hasMoreDates = currentState.allDates.size > newVisible.size
        )
    }

    fun selectAudience(audience: String) {
        val currentState = _uiState.value as? RatingsUiState.Success ?: return
        val entries = currentState.ratingResponse?.audiences?.get(audience) ?: emptyList()
        _uiState.value = currentState.copy(
            selectedAudience = audience,
            audienceEntries = entries
        )
    }
}
