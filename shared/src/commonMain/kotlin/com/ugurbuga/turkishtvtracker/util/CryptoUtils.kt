package com.ugurbuga.turkishtvtracker.util

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

object CryptoUtils {
    private const val SECRET_KEY = "turkish-tv-tracker-2026"

    @OptIn(ExperimentalEncodingApi::class)
    fun xorDecrypt(value: String?, key: String = SECRET_KEY): String? {
        if (value.isNullOrBlank()) return null
        return try {
            val keyBytes = key.encodeToByteArray()
            val encryptedBytes = Base64.Default.decode(value.trim())
            val decryptedBytes = ByteArray(encryptedBytes.size) { index ->
                (encryptedBytes[index].toInt() xor keyBytes[index % keyBytes.size].toInt()).toByte()
            }
            decryptedBytes.decodeToString()
        } catch (_: Throwable) {
            null
        }
    }
}
