package com.ugurbuga.turkishtvtracker.util

object SeriesMatcher {

    /**
     * Converts Turkish number words (e.g. "on yedi", "onyedi", "üç") into digits (e.g. "17", "3").
     */
    private fun convertTurkishNumberWords(text: String): String {
        var t = text
            .replace("on yedi", "17")
            .replace("on altı", "16")
            .replace("on alti", "16")
            .replace("on beş", "15")
            .replace("on bes", "15")
            .replace("on dört", "14")
            .replace("on dort", "14")
            .replace("on üç", "13")
            .replace("on uc", "13")
            .replace("on iki", "12")
            .replace("on bir", "11")
            .replace("on sekiz", "18")
            .replace("on dokuz", "19")
            .replace("onyedi", "17")
            .replace("onalti", "16")
            .replace("onaltı", "16")
            .replace("onbes", "15")
            .replace("onbeş", "15")
            .replace("ondort", "14")
            .replace("ondört", "14")
            .replace("onuc", "13")
            .replace("onüç", "13")
            .replace("oniki", "12")
            .replace("onbir", "11")
            .replace("onsekiz", "18")
            .replace("ondokuz", "19")

        t = t.replace("\\b(üç|uc)\\b".toRegex(), "3")
            .replace("\\b(dört|dort)\\b".toRegex(), "4")
            .replace("\\b(beş|bes)\\b".toRegex(), "5")
            .replace("\\b(altı|alti)\\b".toRegex(), "6")
            .replace("\\byedi\\b".toRegex(), "7")
            .replace("\\bsekiz\\b".toRegex(), "8")
            .replace("\\bdokuz\\b".toRegex(), "9")

        return t
    }

    /**
     * Normalizes series names by converting Turkish characters (handling capital 'İ' and 'I'), punctuation, and number words to digits.
     * E.g. "Altı Üstü İstanbul" -> "6ustuistanbul"
     * E.g. "ALTI ÜSTÜ İSTANBUL" -> "6ustuistanbul"
     * E.g. "DAHA ON YEDİ" -> "daha17"
     * E.g. "DAHA 17" -> "daha17"
     * E.g. "ÜÇ KIZ KARDEŞ" -> "3kizkardes"
     */
    fun normalize(name: String?): String {
        if (name.isNullOrBlank()) return ""
        val turkishCleaned = name.trim()
            .replace('İ', 'i')
            .replace('I', 'i')
            .replace('ı', 'i')
            .replace('Ç', 'c')
            .replace('ç', 'c')
            .replace('Ğ', 'g')
            .replace('ğ', 'g')
            .replace('Ö', 'o')
            .replace('ö', 'o')
            .replace('Ş', 's')
            .replace('ş', 's')
            .replace('Ü', 'u')
            .replace('ü', 'u')
            .lowercase()

        val convertedNumbers = convertTurkishNumberWords(turkishCleaned)

        return convertedNumbers.replace("[^a-z0-9]".toRegex(), "")
    }

    /**
     * Returns true if two series names match (accounting for Turkish characters and numbers).
     */
    fun isMatch(name1: String?, name2: String?): Boolean {
        if (name1.isNullOrBlank() || name2.isNullOrBlank()) return false
        val n1 = normalize(name1)
        val n2 = normalize(name2)
        if (n1.isBlank() || n2.isBlank()) return false
        if (n1 == n2) return true
        if (n1.contains(n2) || n2.contains(n1)) return true
        return false
    }

    /**
     * Finds the best matching item from a list based on normalized series name.
     */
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
