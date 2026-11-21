package com.ugurbuga.turkishtvtracker.util

import kotlinx.browser.localStorage

actual class SettingsStorage {
    actual fun getString(key: String, defaultValue: String): String {
        return localStorage.getItem(key) ?: defaultValue
    }

    actual fun putString(key: String, value: String) {
        localStorage.setItem(key, value)
    }
}
