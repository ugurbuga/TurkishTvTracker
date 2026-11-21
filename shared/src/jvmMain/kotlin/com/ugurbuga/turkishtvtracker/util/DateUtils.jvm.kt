package com.ugurbuga.turkishtvtracker.util

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.time.ZoneId

private val TURKEY_ZONE_ID = ZoneId.of("Europe/Istanbul")

actual fun getTodayLocalDate(): LocalDate {
    return try {
        val javaDate = java.time.LocalDate.now(TURKEY_ZONE_ID)
        LocalDate(javaDate.year, javaDate.monthValue, javaDate.dayOfMonth)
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
        val localTime = java.time.LocalTime.now(TURKEY_ZONE_ID)
        val h = localTime.hour.toString().padStart(2, '0')
        val m = localTime.minute.toString().padStart(2, '0')
        "$h:$m"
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

