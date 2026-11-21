package com.ugurbuga.turkishtvtracker.util

import android.os.Build
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

actual fun getTodayLocalDate(): LocalDate {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val javaDate = java.time.LocalDate.now(java.time.ZoneId.of("Europe/Istanbul"))
            LocalDate(javaDate.year, javaDate.monthValue, javaDate.dayOfMonth)
        } else {
            val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Europe/Istanbul"))
            LocalDate(
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH) + 1,
                cal.get(java.util.Calendar.DAY_OF_MONTH)
            )
        }
    } catch (_: Throwable) {
        try {
            val epochMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
            val instant = Instant.fromEpochMilliseconds(epochMs)
            try {
                instant.toLocalDateTime(TimeZone.of("Europe/Istanbul")).date
            } catch (_: Throwable) {
                instant.toLocalDateTime(TimeZone.currentSystemDefault()).date
            }
        } catch (_: Throwable) {
            LocalDate(2026, 11, 15)
        }
    }
}

actual fun getCurrentLocalTimeString(): String {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val localTime = java.time.LocalTime.now(java.time.ZoneId.of("Europe/Istanbul"))
            val h = localTime.hour.toString().padStart(2, '0')
            val m = localTime.minute.toString().padStart(2, '0')
            "$h:$m"
        } else {
            val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Europe/Istanbul"))
            val h = cal.get(java.util.Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
            val m = cal.get(java.util.Calendar.MINUTE).toString().padStart(2, '0')
            "$h:$m"
        }
    } catch (_: Throwable) {
        try {
            val epochMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
            val instant = Instant.fromEpochMilliseconds(epochMs)
            val ldt = try {
                instant.toLocalDateTime(TimeZone.of("Europe/Istanbul"))
            } catch (_: Throwable) {
                instant.toLocalDateTime(TimeZone.currentSystemDefault())
            }
            val h = ldt.hour.toString().padStart(2, '0')
            val m = ldt.minute.toString().padStart(2, '0')
            "$h:$m"
        } catch (_: Throwable) {
            "20:00"
        }
    }
}


