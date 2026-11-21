package com.ugurbuga.turkishtvtracker.util

import kotlinx.datetime.LocalDate

/**
 * Returns today's date in Turkey Time (Europe/Istanbul - UTC+3).
 */
expect fun getTodayLocalDate(): LocalDate

/**
 * Returns current time as "HH:mm" in Turkey Time (Europe/Istanbul - UTC+3).
 */
expect fun getCurrentLocalTimeString(): String

