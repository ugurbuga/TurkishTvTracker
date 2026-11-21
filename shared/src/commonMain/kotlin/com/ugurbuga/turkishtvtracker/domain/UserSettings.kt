package com.ugurbuga.turkishtvtracker.domain

import kotlinx.serialization.Serializable

enum class ThemeOption {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AppTabId {
    SCHEDULE,
    NEWS,
    RATINGS,
    SETTINGS
}

@Serializable
data class UserSettings(
    val themeOption: ThemeOption = ThemeOption.SYSTEM,
    val initialTab: AppTabId = AppTabId.SCHEDULE,
    val tabOrder: List<AppTabId> = listOf(
        AppTabId.SCHEDULE,
        AppTabId.NEWS,
        AppTabId.RATINGS,
        AppTabId.SETTINGS
    )
)
