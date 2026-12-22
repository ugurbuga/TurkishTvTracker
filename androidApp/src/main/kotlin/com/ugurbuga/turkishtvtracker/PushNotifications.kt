package com.ugurbuga.turkishtvtracker

import android.content.Intent
import com.ugurbuga.turkishtvtracker.domain.AppTabId
import com.ugurbuga.turkishtvtracker.domain.RatingMode

internal object PushNotifications {
    const val TOPIC = "all_users"
    const val CHANNEL_ID = "tv_tracker_updates"
    const val DAILY_RATING_KEY = "daily_rating"
    const val WEEKLY_RATING_KEY = "weekly_rating"
    const val DAILY_SERIES_KEY = "daily_series"
    const val WEEKLY_CALENDAR_KEY = "weekly_calendar"
    const val DATE_KEY = "date"

    val DATA_KEYS = listOf(
        DAILY_RATING_KEY,
        WEEKLY_RATING_KEY,
        DAILY_SERIES_KEY,
        WEEKLY_CALENDAR_KEY,
        DATE_KEY
    )

    fun navigationRequest(data: Map<String, String>): PushNavigationRequest? =
        when {
            data[DAILY_RATING_KEY] == "true" -> PushNavigationRequest(
                tab = AppTabId.RATINGS,
                ratingMode = RatingMode.DAILY
            )

            data[WEEKLY_RATING_KEY] == "true" -> PushNavigationRequest(
                tab = AppTabId.RATINGS,
                ratingMode = RatingMode.WEEKLY
            )

            data[DAILY_SERIES_KEY] == "true" ||
                data[WEEKLY_CALENDAR_KEY] == "true" -> PushNavigationRequest(
                tab = AppTabId.SCHEDULE
            )

            else -> null
        }

    fun navigationRequest(intent: Intent?): PushNavigationRequest? {
        val data = DATA_KEYS.mapNotNull { key ->
            intent?.getStringExtra(key)?.let { value -> key to value }
        }.toMap()
        return navigationRequest(data)
    }
}

internal data class PushNavigationRequest(
    val tab: AppTabId,
    val ratingMode: RatingMode? = null
)
