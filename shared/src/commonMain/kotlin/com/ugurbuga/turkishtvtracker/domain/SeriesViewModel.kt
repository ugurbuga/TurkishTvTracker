package com.ugurbuga.turkishtvtracker.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.turkishtvtracker.data.SeriesItem
import com.ugurbuga.turkishtvtracker.data.SeriesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class SeriesViewModel(
    private val repository: SeriesRepository = SeriesRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<SeriesUiState>(SeriesUiState.Loading)
    val uiState: StateFlow<SeriesUiState> = _uiState.asStateFlow()

    init {
        loadSeries()
    }

    fun loadSeries() {
        viewModelScope.launch {
            _uiState.value = SeriesUiState.Loading
            try {
                val rawSeries = repository.fetchSeries()
                val todayLocalDate = com.ugurbuga.turkishtvtracker.util.getTodayLocalDate()
                val todayDateString = todayLocalDate.toString()
                val todayDayName = getTurkishDayName(todayLocalDate.dayOfWeek)

                val allDayGroups = processAndGroupSeries(rawSeries, todayDateString, todayDayName)
                val todayGroupIndex = allDayGroups.indexOfFirst { it.isToday }

                val todayAndFutureGroups = if (todayGroupIndex != -1) {
                    allDayGroups.subList(todayGroupIndex, allDayGroups.size)
                } else {
                    allDayGroups
                }

                val pastGroups = if (todayGroupIndex > 0) {
                    allDayGroups.subList(0, todayGroupIndex)
                } else {
                    emptyList()
                }

                // Step 1: Immediately emit today and upcoming days (Today is at index 0)
                _uiState.value = SeriesUiState.Success(
                    dayGroups = todayAndFutureGroups,
                    initialScrollIndex = 0
                )

                // Step 2: After 1 second, prepend past groups to the list
                if (pastGroups.isNotEmpty()) {
                    delay(1000L)
                    _uiState.value = SeriesUiState.Success(
                        dayGroups = pastGroups + todayAndFutureGroups,
                        initialScrollIndex = 0
                    )
                }
            } catch (e: Throwable) {
                _uiState.value = SeriesUiState.Error(e.message ?: "Bilinmeyen bir hata oluştu")
            }
        }
    }

    companion object {
        fun getTurkishDayName(dayOfWeek: DayOfWeek): String {
            return when (dayOfWeek) {
                DayOfWeek.MONDAY -> "Pazartesi"
                DayOfWeek.TUESDAY -> "Salı"
                DayOfWeek.WEDNESDAY -> "Çarşamba"
                DayOfWeek.THURSDAY -> "Perşembe"
                DayOfWeek.FRIDAY -> "Cuma"
                DayOfWeek.SATURDAY -> "Cumartesi"
                DayOfWeek.SUNDAY -> "Pazar"
            }
        }

        fun processAndGroupSeries(
            seriesList: List<SeriesItem>,
            todayDateString: String,
            todayDayName: String = ""
        ): List<DayGroup> {
            val groupedByDate = seriesList.groupBy { it.date }
            val sortedDates = groupedByDate.keys.sorted()

            // Determine target today date
            val targetTodayDate = when {
                todayDateString.isNotBlank() && sortedDates.contains(todayDateString) -> todayDateString
                todayDayName.isNotBlank() -> sortedDates.firstOrNull { date ->
                    val day = groupedByDate[date]?.firstOrNull()?.day
                    day?.equals(todayDayName, ignoreCase = true) == true
                }
                todayDateString.isNotBlank() -> sortedDates.firstOrNull { it >= todayDateString }
                else -> null
            } ?: sortedDates.firstOrNull()

            return sortedDates.map { date ->
                val itemsForDay = groupedByDate[date]?.sortedBy { it.time ?: "00:00" } ?: emptyList()
                val firstItemDay = itemsForDay.firstOrNull()?.day

                DayGroup(
                    date = date,
                    dayName = firstItemDay,
                    formattedDate = formatTurkishDate(date, firstItemDay),
                    isToday = date == targetTodayDate,
                    series = itemsForDay
                )
            }
        }

        fun calculateTodayScrollIndex(
            dayGroups: List<DayGroup>,
            todayDateString: String = "",
            todayDayName: String = ""
        ): Int {
            if (dayGroups.isEmpty()) return 0

            var targetGroupIndex = dayGroups.indexOfFirst { it.isToday }
            if (targetGroupIndex == -1 && todayDateString.isNotBlank()) {
                targetGroupIndex = dayGroups.indexOfFirst { it.date == todayDateString }
            }
            if (targetGroupIndex == -1 && todayDayName.isNotBlank()) {
                targetGroupIndex = dayGroups.indexOfFirst { it.dayName?.equals(todayDayName, ignoreCase = true) == true }
            }
            if (targetGroupIndex == -1 && todayDateString.isNotBlank()) {
                targetGroupIndex = dayGroups.indexOfFirst { it.date >= todayDateString }
            }
            if (targetGroupIndex == -1) {
                targetGroupIndex = 0
            }

            var flatIndex = 0
            for (i in 0 until targetGroupIndex) {
                flatIndex += 1 // Header item
                flatIndex += dayGroups[i].series.size // Series items
            }
            return flatIndex
        }

        fun formatTurkishDate(dateStr: String, dayName: String?): String {
            return try {
                val parsed = LocalDate.parse(dateStr)
                val monthName = when (parsed.month.ordinal + 1) {
                    1 -> "Ocak"
                    2 -> "Şubat"
                    3 -> "Mart"
                    4 -> "Nisan"
                    5 -> "Mayıs"
                    6 -> "Haziran"
                    7 -> "Temmuz"
                    8 -> "Ağustos"
                    9 -> "Eylül"
                    10 -> "Ekim"
                    11 -> "Kasım"
                    12 -> "Aralık"
                    else -> ""
                }
                val formatted = "${parsed.dayOfMonth} $monthName ${parsed.year}"
                if (!dayName.isNullOrBlank()) "$formatted, $dayName" else formatted
            } catch (_: Throwable) {
                if (!dayName.isNullOrBlank()) "$dateStr, $dayName" else dateStr
            }
        }
    }
}
