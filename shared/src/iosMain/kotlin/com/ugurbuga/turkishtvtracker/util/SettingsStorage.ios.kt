package com.ugurbuga.turkishtvtracker.util

import platform.Foundation.NSUserDefaults

actual class SettingsStorage {
    private val userDefaults = NSUserDefaults.standardUserDefaults

    actual fun getString(key: String, defaultValue: String): String {
        return userDefaults.stringForKey(key) ?: defaultValue
    }

    actual fun putString(key: String, value: String) {
        userDefaults.setObject(value, forKey = key)
    }
}
