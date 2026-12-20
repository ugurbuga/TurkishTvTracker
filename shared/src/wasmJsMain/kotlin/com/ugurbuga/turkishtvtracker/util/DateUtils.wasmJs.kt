package com.ugurbuga.turkishtvtracker.util

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun getWasmJsDateNowMs(): Double = js("Date.now()")

actual fun getTodayLocalDate(): LocalDate {
    return try {
        val epochMs = getWasmJsDateNowMs().toLong()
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

actual fun getCurrentLocalTimeString(): String {
    return try {
        val epochMs = getWasmJsDateNowMs().toLong()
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
