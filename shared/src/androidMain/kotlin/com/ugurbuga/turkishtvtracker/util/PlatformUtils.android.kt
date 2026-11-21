package com.ugurbuga.turkishtvtracker.util

import android.content.pm.ApplicationInfo

actual fun isDebug(): Boolean {
    val context = ApplicationContextProvider.context ?: return true
    return (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
}
