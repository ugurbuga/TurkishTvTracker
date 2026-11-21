package com.ugurbuga.turkishtvtracker.util

object SeriesMatcher {
    fun normalize(name: String?): String {
        if (name.isNullOrBlank()) return ""
        return name.trim()
            .lowercase()
            .replace('ç', 'c')
            .replace('ğ', 'g')
            .replace('ı', 'i')
            .replace('İ', 'i')
            .replace('ö', 'o')
            .replace('ş', 's')
            .replace('ü', 'u')
            .replace("[^a-z0-9]".toRegex(), "")
    }

    fun isMatch(name1: String?, name2: String?): Boolean {
        if (name1.isNullOrBlank() || name2.isNullOrBlank()) return false
        val n1 = normalize(name1)
        val n2 = normalize(name2)
        if (n1.isBlank() || n2.isBlank()) return false
        if (n1 == n2) return true
        if (n1.contains(n2) || n2.contains(n1)) return true
        return false
    }

    fun <T> findBestMatch(targetName: String?, items: List<T>, nameExtractor: (T) -> String?): T? {
        if (targetName.isNullOrBlank() || items.isEmpty()) return null
        val targetNorm = normalize(targetName)
        if (targetNorm.isBlank()) return null

        // 1. Exact normalized match
        items.firstOrNull { normalize(nameExtractor(it)) == targetNorm }?.let { return it }

        // 2. Substring match
        return items.firstOrNull {
            val norm = normalize(nameExtractor(it))
            norm.isNotBlank() && (targetNorm.contains(norm) || norm.contains(targetNorm))
        }
    }
}
