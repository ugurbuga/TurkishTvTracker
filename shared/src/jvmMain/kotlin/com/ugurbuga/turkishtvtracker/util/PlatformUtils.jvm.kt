package com.ugurbuga.turkishtvtracker.util

actual fun isDebug(): Boolean {
    return System.getProperty("app.release") == null
}
