package com.ugurbuga.turkishtvtracker.util

import android.content.Context
import android.content.SharedPreferences

actual class SettingsStorage {
    private val memoryStorage = mutableMapOf<String, String>()

    private val prefs: SharedPreferences?
        get() = try {
            ApplicationContextProvider.context?.getSharedPreferences("tv_tracker_prefs", Context.MODE_PRIVATE)
        } catch (_: Throwable) {
            null
        }

    actual fun getString(key: String, defaultValue: String): String {
        return prefs?.getString(key, null) ?: memoryStorage[key] ?: defaultValue
    }

    actual fun putString(key: String, value: String) {
        memoryStorage[key] = value
        prefs?.edit()?.putString(key, value)?.apply()
    }
}

object ApplicationContextProvider {
    var context: Context? = null
}
