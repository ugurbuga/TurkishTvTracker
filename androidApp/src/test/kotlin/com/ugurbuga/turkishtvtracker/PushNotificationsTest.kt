package com.ugurbuga.turkishtvtracker

import com.ugurbuga.turkishtvtracker.domain.AppTabId
import com.ugurbuga.turkishtvtracker.domain.RatingMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PushNotificationsTest {
    @Test
    fun dailyRatingOpensDailyRatings() {
        assertEquals(
            PushNavigationRequest(AppTabId.RATINGS, RatingMode.DAILY),
            PushNotifications.navigationRequest(mapOf("daily_rating" to "true"))
        )
    }

    @Test
    fun weeklyRatingOpensWeeklyRatings() {
        assertEquals(
            PushNavigationRequest(AppTabId.RATINGS, RatingMode.WEEKLY),
            PushNotifications.navigationRequest(mapOf("weekly_rating" to "true"))
        )
    }

    @Test
    fun dailySeriesOpensSchedule() {
        assertEquals(
            PushNavigationRequest(AppTabId.SCHEDULE),
            PushNotifications.navigationRequest(
                mapOf("daily_series" to "true", "date" to "2026-12-22")
            )
        )
    }

    @Test
    fun weeklyCalendarOpensSchedule() {
        assertEquals(
            PushNavigationRequest(AppTabId.SCHEDULE),
            PushNotifications.navigationRequest(
                mapOf("weekly_calendar" to "true", "date" to "2026-12-22")
            )
        )
    }

    @Test
    fun unknownDataDoesNotRequestNavigation() {
        assertNull(PushNotifications.navigationRequest(mapOf("other" to "true")))
    }
}
