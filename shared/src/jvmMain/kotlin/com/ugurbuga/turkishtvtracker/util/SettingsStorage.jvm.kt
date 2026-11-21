package com.ugurbuga.turkishtvtracker.util

import java.util.prefs.Preferences

actual class SettingsStorage {
    private val prefs = Preferences.userRoot().node("turkishtvtracker")

    actual fun getString(key: String, defaultValue: String): String {
        return prefs.get(key, defaultValue)
    }

    actual fun putString(key: String, value: String) {
        prefs.put(key, value)
    }
}
