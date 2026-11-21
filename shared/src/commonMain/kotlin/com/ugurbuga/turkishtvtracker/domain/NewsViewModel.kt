package com.ugurbuga.turkishtvtracker.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.turkishtvtracker.data.NewsItem
import com.ugurbuga.turkishtvtracker.data.SeriesRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime

class NewsViewModel(
    private val repository: SeriesRepository = SeriesRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    init {
        loadNews()
    }

    fun loadNews() {
        viewModelScope.launch {
            _uiState.value = NewsUiState.Loading
            try {
                val dates = repository.fetchNewsDates()
                val todayDateString = getTodayDateString()

                if (dates.isNotEmpty()) {
                    // Unified loading: fetch initial batch of dates concurrently and complete all initial data responses before dismissing loading
                    val initialDates = dates.take(2)
                    val loadedGroups = mutableListOf<NewsDayGroup>()
                    coroutineScope {
                        val deferredList = initialDates.map { date ->
                            async { date to repository.fetchNewsForDate(date) }
                        }
                        val results = deferredList.awaitAll()
                        for ((date, newsForDate) in results) {
                            if (newsForDate.isNotEmpty()) {
                                loadedGroups.add(buildNewsDayGroup(date, newsForDate, todayDateString))
                            }
                        }
                    }

                    var lastDateStr = initialDates.lastOrNull() ?: dates.first()
                    var consecutiveEmpty = 0

                    // If initial dates were empty, search backward up to 3 days while keeping loading state active
                    if (loadedGroups.isEmpty()) {
                        var currDate = try {
                            LocalDate.parse(lastDateStr)
                        } catch (_: Throwable) {
                            LocalDate.parse("2026-11-13")
                        }
                        while (consecutiveEmpty < 3) {
                            currDate = currDate.minus(1, DateTimeUnit.DAY)
                            val currStr = currDate.toString()
                            if (dates.contains(currStr)) {
                                val fallbackNews = repository.fetchNewsForDate(currStr)
                                if (fallbackNews.isNotEmpty()) {
                                    loadedGroups.add(buildNewsDayGroup(currStr, fallbackNews, todayDateString))
                                    lastDateStr = currStr
                                    consecutiveEmpty = 0
                                    break
                                } else {
                                    consecutiveEmpty++
                                }
                            } else {
                                consecutiveEmpty++
                            }
                        }
                    }

                    if (loadedGroups.isNotEmpty()) {
                        val allNews = loadedGroups.flatMap { it.news }
                        val seriesSet = extractSeriesList(allNews)
                        val hasMore = dates.any { it < lastDateStr }

                        _uiState.value = NewsUiState.Success(
                            allDayGroups = loadedGroups,
                            filteredDayGroups = loadedGroups,
                            availableDates = dates,
                            lastCheckedDateStr = lastDateStr,
                            consecutiveEmptyDays = consecutiveEmpty,
                            isLoadingMore = false,
                            hasMore = hasMore,
                            availableSeries = seriesSet,
                            selectedSeriesFilter = null
                        )
                    } else {
                        _uiState.value = NewsUiState.Success(
                            allDayGroups = emptyList(),
                            filteredDayGroups = emptyList(),
                            availableDates = dates,
                            lastCheckedDateStr = lastDateStr,
                            consecutiveEmptyDays = 3,
                            isLoadingMore = false,
                            hasMore = false,
                            availableSeries = emptyList(),
                            selectedSeriesFilter = null
                        )
                    }
                } else {
                    val news = repository.fetchNews()
                    val dayGroups = createFallbackDayGroups(news, todayDateString)
                    val seriesSet = extractSeriesList(news)

                    _uiState.value = NewsUiState.Success(
                        allDayGroups = dayGroups,
                        filteredDayGroups = dayGroups,
                        availableDates = emptyList(),
                        lastCheckedDateStr = "",
                        consecutiveEmptyDays = 0,
                        isLoadingMore = false,
                        hasMore = false,
                        availableSeries = seriesSet,
                        selectedSeriesFilter = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = NewsUiState.Error(e.message ?: "Failed to load news")
            }
        }
    }

    fun loadNextPage() {
        val currentState = _uiState.value as? NewsUiState.Success ?: return
        if (currentState.selectedSeriesFilter != null) return
        if (currentState.isLoadingMore || !currentState.hasMore) return

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoadingMore = true)
            try {
                val todayDateString = getTodayDateString()
                val updatedAllGroups = currentState.allDayGroups.toMutableList()
                val availableDates = currentState.availableDates

                // If we have availableDates from the repo, find the next date chronologically descending
                if (availableDates.isNotEmpty()) {
                    val nextDateCandidate = availableDates.firstOrNull { it < currentState.lastCheckedDateStr }
                    if (nextDateCandidate != null) {
                        val newsForDate = repository.fetchNewsForDate(nextDateCandidate)
                        if (newsForDate.isNotEmpty()) {
                            val newGroup = buildNewsDayGroup(nextDateCandidate, newsForDate, todayDateString)
                            updatedAllGroups.add(newGroup)
                        }
                        val allNewsItems = updatedAllGroups.flatMap { it.news }
                        val seriesSet = extractSeriesList(allNewsItems)
                        val filteredGroups = applySeriesFilter(updatedAllGroups, currentState.selectedSeriesFilter)
                        val hasMoreRemaining = availableDates.any { it < nextDateCandidate }

                        _uiState.value = currentState.copy(
                            allDayGroups = updatedAllGroups,
                            filteredDayGroups = filteredGroups,
                            lastCheckedDateStr = nextDateCandidate,
                            consecutiveEmptyDays = 0,
                            isLoadingMore = false,
                            hasMore = hasMoreRemaining,
                            availableSeries = seriesSet
                        )
                        return@launch
                    } else {
                        // No more dates in availableDates
                        _uiState.value = currentState.copy(
                            isLoadingMore = false,
                            hasMore = false
                        )
                        return@launch
                    }
                }

                // Fallback date-by-date iteration if availableDates was empty
                var currDate = try {
                    LocalDate.parse(currentState.lastCheckedDateStr).minus(1, DateTimeUnit.DAY)
                } catch (_: Throwable) {
                    _uiState.value = currentState.copy(isLoadingMore = false, hasMore = false)
                    return@launch
                }

                var consecutiveEmpty = currentState.consecutiveEmptyDays
                var foundNewDayGroup: NewsDayGroup? = null

                while (consecutiveEmpty < 3) {
                    val currStr = currDate.toString()
                    val newsForDate = repository.fetchNewsForDate(currStr)
                    if (newsForDate.isNotEmpty()) {
                        foundNewDayGroup = buildNewsDayGroup(currStr, newsForDate, todayDateString)
                        consecutiveEmpty = 0
                        break
                    } else {
                        consecutiveEmpty++
                    }
                    currDate = currDate.minus(1, DateTimeUnit.DAY)
                }

                if (foundNewDayGroup != null) {
                    updatedAllGroups.add(foundNewDayGroup)
                    val allNewsItems = updatedAllGroups.flatMap { it.news }
                    val seriesSet = extractSeriesList(allNewsItems)
                    val filteredGroups = applySeriesFilter(updatedAllGroups, currentState.selectedSeriesFilter)

                    _uiState.value = currentState.copy(
                        allDayGroups = updatedAllGroups,
                        filteredDayGroups = filteredGroups,
                        lastCheckedDateStr = currDate.toString(),
                        consecutiveEmptyDays = 0,
                        isLoadingMore = false,
                        hasMore = true,
                        availableSeries = seriesSet
                    )
                } else {
                    _uiState.value = currentState.copy(
                        lastCheckedDateStr = currDate.toString(),
                        consecutiveEmptyDays = consecutiveEmpty,
                        isLoadingMore = false,
                        hasMore = false
                    )
                }
            } catch (_: Exception) {
                _uiState.value = currentState.copy(isLoadingMore = false)
            }
        }
    }

    fun filterBySeries(seriesName: String?) {
        val currentState = _uiState.value as? NewsUiState.Success ?: return
        val filtered = applySeriesFilter(currentState.allDayGroups, seriesName)
        _uiState.value = currentState.copy(
            filteredDayGroups = filtered,
            selectedSeriesFilter = seriesName
        )
    }

    private fun applySeriesFilter(
        groups: List<NewsDayGroup>,
        seriesName: String?
    ): List<NewsDayGroup> {
        if (seriesName.isNullOrBlank()) return groups
        return groups.mapNotNull { group ->
            val matchingNews = group.news.filter { it.series.equals(seriesName, ignoreCase = true) }
            if (matchingNews.isNotEmpty()) {
                group.copy(news = matchingNews)
            } else {
                null
            }
        }
    }

    private fun buildNewsDayGroup(
        dateStr: String,
        newsItems: List<NewsItem>,
        todayDateString: String
    ): NewsDayGroup {
        val dayName = getDayOfWeekName(dateStr)
        val formattedDate = SeriesViewModel.formatTurkishDate(dateStr, dayName)
        return NewsDayGroup(
            date = dateStr,
            formattedDate = formattedDate,
            isToday = dateStr == todayDateString,
            news = newsItems
        )
    }

    private fun createFallbackDayGroups(
        newsList: List<NewsItem>,
        todayDateString: String
    ): List<NewsDayGroup> {
        val grouped = newsList.groupBy { item ->
            extractDateFromNewsItem(item)
        }
        val sortedDates = grouped.keys.sortedDescending()

        return sortedDates.map { dateStr ->
            buildNewsDayGroup(dateStr, grouped[dateStr] ?: emptyList(), todayDateString)
        }
    }

    private fun extractDateFromNewsItem(item: NewsItem): String {
        val published = item.publishedAt
        if (!published.isNullOrBlank() && published.contains("T")) {
            return published.split("T").first()
        }
        val fetched = item.fetchedAt
        if (!fetched.isNullOrBlank() && fetched.contains("T")) {
            return fetched.split("T").first()
        }
        return "1970-01-01"
    }

    private fun extractSeriesList(newsList: List<NewsItem>): List<String> {
        return newsList
            .mapNotNull { it.series?.trim() }
            .filter { it.isNotBlank() }
            .distinct()
    }

    private fun getTodayDateString(): String {
        return try {
            com.ugurbuga.turkishtvtracker.util.getTodayLocalDate().toString()
        } catch (_: Throwable) {
            ""
        }
    }

    private fun getDayOfWeekName(dateStr: String): String? {
        return try {
            val parsed = LocalDate.parse(dateStr)
            SeriesViewModel.getTurkishDayName(parsed.dayOfWeek)
        } catch (_: Throwable) {
            null
        }
    }
}
