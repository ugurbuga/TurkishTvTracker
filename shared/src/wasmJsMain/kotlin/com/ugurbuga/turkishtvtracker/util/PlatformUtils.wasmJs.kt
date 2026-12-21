package com.ugurbuga.turkishtvtracker.util

import kotlinx.browser.window

actual fun isDebug(): Boolean {
    return true
    //return try {
    //    val hostname = window.location.hostname
    //    hostname == "localhost" || hostname == "127.0.0.1" || hostname == "0.0.0.0" || hostname.isEmpty()
    //} catch (_: Throwable) {
    //    true
    //}
}
