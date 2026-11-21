package com.ugurbuga.turkishtvtracker.data

import com.ugurbuga.turkishtvtracker.util.CryptoUtils
import kotlinx.serialization.Serializable

@Serializable
data class NewsItem(
    val id: String = "",
    val title: String = "",
    val summary: String = "",
    val content: String? = null,
    val series: String? = null,
    val aiProvider: String? = null,
    val aiStatus: String? = null,
    val sourceTitle: String? = null,
    val source: String? = null,
    val sourceUrl: String? = null,
    val sourceDescription: String? = null,
    val imageUrl: String? = null,
    val images: List<String> = emptyList(),
    val publishedAt: String? = null,
    val fetchedAt: String? = null
) {
    val decryptedSource: String?
        get() = CryptoUtils.xorDecrypt(source)

    val decryptedSourceUrl: String?
        get() = CryptoUtils.xorDecrypt(sourceUrl)

    val decryptedImageUrl: String?
        get() = CryptoUtils.xorDecrypt(imageUrl)

    val decryptedImages: List<String>
        get() = images.mapNotNull { CryptoUtils.xorDecrypt(it)?.takeIf { decrypted -> decrypted.isNotBlank() } }
}
