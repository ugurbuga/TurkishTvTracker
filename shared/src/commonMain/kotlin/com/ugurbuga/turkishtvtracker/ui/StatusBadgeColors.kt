package com.ugurbuga.turkishtvtracker.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class SeriesStatus(val displayName: String) {
    YENI_BOLUM("Yeni Bölüm"),
    YENI_DIZI("Yeni Dizi"),
    YENI_SEZON("Yeni Sezon"),
    FINAL("Final"),
    BU_HAFTA_YOK("Bu hafta yok"),
    UNKNOWN("");

    companion object {
        fun from(rawStatus: String?): SeriesStatus {
            if (rawStatus.isNullOrBlank()) return UNKNOWN
            val normalized = normalizeStatusText(rawStatus)

            return when {
                // 1. Bu Hafta Yok / Yayın Yok / Tekrar / Özet / Ara Verdi
                normalized.contains("BU HAFTA YOK") ||
                normalized.contains("HAFTA YOK") ||
                normalized.contains("YOKTUR") ||
                normalized.contains("YAYINLANMAYACAK") ||
                normalized.contains("YAYIN DISI") ||
                normalized.contains("TEKRAR") ||
                normalized.contains("PAS") ||
                normalized.contains("ARA VERDI") ||
                normalized.contains("YAYIN YOK") -> BU_HAFTA_YOK

                // 2. Final / Sezon Finali / Büyük Final / Veda
                normalized.contains("SEZON FINALI") ||
                normalized.contains("SEZON FINAL") ||
                normalized.contains("BUYUK FINAL") ||
                normalized.contains("VEDA FINALI") ||
                normalized.contains("FINAL") -> FINAL

                // 3. Yeni Sezon / Sezon Prömiyeri
                normalized.contains("YENI SEZON") ||
                normalized.contains("YENISEZON") ||
                normalized.contains("SEZON PREMIYERI") ||
                normalized.contains("SEZON PROMIYERI") ||
                normalized.contains("SEZON PREMIYER") ||
                normalized.contains("SEZON PROMIYER") ||
                normalized.contains("PREMIYER") ||
                normalized.contains("PROMIYER") -> YENI_SEZON

                // 4. Yeni Dizi / İlk Bölüm / Yeni Başlıyor
                normalized.contains("YENI DIZI") ||
                normalized.contains("YENIDIZI") ||
                normalized.contains("ILK BOLUM") ||
                normalized.contains("YENI BASLIYOR") ||
                normalized.contains("YENIBASLIYOR") ||
                normalized.contains("YENI SERI") -> YENI_DIZI

                // 5. Yeni Bölüm / Bölüm / Yeni
                normalized.contains("YENI BOLUM") ||
                normalized.contains("YENIBOLUM") ||
                normalized.contains("YENI EPISODE") ||
                normalized.contains("YENI") ||
                normalized.contains("OZETSIZ") ||
                normalized.contains("BOLUM") -> YENI_BOLUM

                else -> UNKNOWN
            }
        }

        fun normalizeStatusText(input: String?): String {
            if (input == null) return ""
            return input
                .trim()
                .uppercase()
                .replace('İ', 'I')
                .replace('I', 'I')
                .replace('Ş', 'S')
                .replace('Ğ', 'G')
                .replace('Ü', 'U')
                .replace('Ö', 'O')
                .replace('Ç', 'C')
                .replace(Regex("[^A-Z0-9\\s]"), " ")
                .replace(Regex("\\s+"), " ")
        }
    }
}

data class StatusBadgeColors(
    val containerColor: Color,
    val textColor: Color,
    val borderColor: Color = Color.Transparent,
    val cardHighlightColor: Color = Color.Transparent
)

@Composable
fun getStatusBadgeColors(status: String?): StatusBadgeColors {
    val isDark = isSystemInDarkTheme()
    val seriesStatus = SeriesStatus.from(status)

    return when (seriesStatus) {
        SeriesStatus.YENI_BOLUM -> {
            if (isDark) {
                StatusBadgeColors(
                    containerColor = Color(0xFF064E3B),
                    textColor = Color(0xFFA7F3D0),
                    borderColor = Color(0xFF10B981).copy(alpha = 0.65f),
                    cardHighlightColor = Color(0xFF10B981).copy(alpha = 0.10f)
                )
            } else {
                StatusBadgeColors(
                    containerColor = Color(0xFFDCFCE7),
                    textColor = Color(0xFF166534),
                    borderColor = Color(0xFF16A34A).copy(alpha = 0.50f),
                    cardHighlightColor = Color(0xFF22C55E).copy(alpha = 0.08f)
                )
            }
        }
        SeriesStatus.YENI_SEZON -> {
            if (isDark) {
                StatusBadgeColors(
                    containerColor = Color(0xFF1E3A8A),
                    textColor = Color(0xFFBFDBFE),
                    borderColor = Color(0xFF3B82F6).copy(alpha = 0.65f),
                    cardHighlightColor = Color(0xFF3B82F6).copy(alpha = 0.10f)
                )
            } else {
                StatusBadgeColors(
                    containerColor = Color(0xFFDBEAFE),
                    textColor = Color(0xFF1E40AF),
                    borderColor = Color(0xFF2563EB).copy(alpha = 0.50f),
                    cardHighlightColor = Color(0xFF3B82F6).copy(alpha = 0.08f)
                )
            }
        }
        SeriesStatus.YENI_DIZI -> {
            if (isDark) {
                StatusBadgeColors(
                    containerColor = Color(0xFF4C1D95),
                    textColor = Color(0xFFE9D5FF),
                    borderColor = Color(0xFF8B5CF6).copy(alpha = 0.65f),
                    cardHighlightColor = Color(0xFF8B5CF6).copy(alpha = 0.12f)
                )
            } else {
                StatusBadgeColors(
                    containerColor = Color(0xFFF3E8FF),
                    textColor = Color(0xFF6B21A8),
                    borderColor = Color(0xFF9333EA).copy(alpha = 0.50f),
                    cardHighlightColor = Color(0xFFA855F7).copy(alpha = 0.08f)
                )
            }
        }
        SeriesStatus.FINAL -> {
            if (isDark) {
                StatusBadgeColors(
                    containerColor = Color(0xFF7F1D1D),
                    textColor = Color(0xFFFCA5A5),
                    borderColor = Color(0xFFEF4444).copy(alpha = 0.70f),
                    cardHighlightColor = Color(0xFFEF4444).copy(alpha = 0.14f)
                )
            } else {
                StatusBadgeColors(
                    containerColor = Color(0xFFFEE2E2),
                    textColor = Color(0xFF991B1B),
                    borderColor = Color(0xFFDC2626).copy(alpha = 0.55f),
                    cardHighlightColor = Color(0xFFEF4444).copy(alpha = 0.10f)
                )
            }
        }
        SeriesStatus.BU_HAFTA_YOK -> {
            if (isDark) {
                StatusBadgeColors(
                    containerColor = Color(0xFF7C2D12),
                    textColor = Color(0xFFFED7AA),
                    borderColor = Color(0xFFF97316).copy(alpha = 0.65f),
                    cardHighlightColor = Color(0xFFF97316).copy(alpha = 0.12f)
                )
            } else {
                StatusBadgeColors(
                    containerColor = Color(0xFFFFEDD5),
                    textColor = Color(0xFFC2410C),
                    borderColor = Color(0xFFEA580C).copy(alpha = 0.50f),
                    cardHighlightColor = Color(0xFFFB923C).copy(alpha = 0.08f)
                )
            }
        }
        SeriesStatus.UNKNOWN -> {
            if (isDark) {
                StatusBadgeColors(
                    containerColor = Color(0xFF1F2937),
                    textColor = Color(0xFFE5E7EB),
                    borderColor = Color(0xFF374151),
                    cardHighlightColor = Color.Transparent
                )
            } else {
                StatusBadgeColors(
                    containerColor = Color(0xFFF3F4F6),
                    textColor = Color(0xFF374151),
                    borderColor = Color(0xFFE5E7EB),
                    cardHighlightColor = Color.Transparent
                )
            }
        }
    }
}
