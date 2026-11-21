package com.ugurbuga.turkishtvtracker.domain

import androidx.lifecycle.ViewModel
import com.ugurbuga.turkishtvtracker.util.SettingsStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel(
    private val storage: SettingsStorage = SettingsStorage()
) : ViewModel() {

    private val _settings = MutableStateFlow(loadSavedSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun loadSavedSettings(): UserSettings {
        return try {
            val savedThemeStr = storage.getString("pref_theme_option", ThemeOption.SYSTEM.name)
            val savedTheme = ThemeOption.entries.firstOrNull { it.name == savedThemeStr } ?: ThemeOption.SYSTEM

            val savedTabStr = storage.getString("pref_initial_tab", AppTabId.SCHEDULE.name)
            val savedTab = AppTabId.entries.firstOrNull { it.name == savedTabStr } ?: AppTabId.SCHEDULE

            val savedOrderStr = storage.getString("pref_tab_order", "SCHEDULE,NEWS,RATINGS,SETTINGS")
            val parsedOrder = savedOrderStr.split(",")
                .mapNotNull { name -> AppTabId.entries.firstOrNull { it.name == name.trim() } }
                .distinct()

            val finalOrder = if (parsedOrder.size == AppTabId.entries.size) {
                parsedOrder
            } else {
                AppTabId.entries
            }

            UserSettings(
                themeOption = savedTheme,
                initialTab = savedTab,
                tabOrder = finalOrder
            )
        } catch (_: Throwable) {
            UserSettings()
        }
    }

    private fun saveSettings(newSettings: UserSettings) {
        _settings.value = newSettings
        try {
            storage.putString("pref_theme_option", newSettings.themeOption.name)
            storage.putString("pref_initial_tab", newSettings.initialTab.name)
            storage.putString("pref_tab_order", newSettings.tabOrder.joinToString(",") { it.name })
        } catch (_: Throwable) {}
    }

    fun updateTheme(option: ThemeOption) {
        saveSettings(_settings.value.copy(themeOption = option))
    }

    fun updateInitialTab(tab: AppTabId) {
        saveSettings(_settings.value.copy(initialTab = tab))
    }

    fun updateTabOrder(newOrder: List<AppTabId>) {
        saveSettings(_settings.value.copy(tabOrder = newOrder))
    }

    fun moveTabUp(tab: AppTabId) {
        val currentList = _settings.value.tabOrder.toMutableList()
        val index = currentList.indexOf(tab)
        if (index > 0) {
            currentList.removeAt(index)
            currentList.add(index - 1, tab)
            saveSettings(_settings.value.copy(tabOrder = currentList))
        }
    }

    fun moveTabDown(tab: AppTabId) {
        val currentList = _settings.value.tabOrder.toMutableList()
        val index = currentList.indexOf(tab)
        if (index >= 0 && index < currentList.size - 1) {
            currentList.removeAt(index)
            currentList.add(index + 1, tab)
            saveSettings(_settings.value.copy(tabOrder = currentList))
        }
    }

    fun resetDefaults() {
        saveSettings(UserSettings())
    }
}
