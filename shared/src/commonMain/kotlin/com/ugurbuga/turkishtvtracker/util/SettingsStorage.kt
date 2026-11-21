package com.ugurbuga.turkishtvtracker.util

expect class SettingsStorage() {
    fun getString(key: String, defaultValue: String): String
    fun putString(key: String, value: String)
}
