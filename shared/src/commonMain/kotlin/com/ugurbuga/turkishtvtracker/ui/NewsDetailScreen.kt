package com.ugurbuga.turkishtvtracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ugurbuga.turkishtvtracker.data.NewsItem
import com.ugurbuga.turkishtvtracker.ui.theme.TvTrackerTheme
import com.ugurbuga.turkishtvtracker.util.BackHandler
import org.jetbrains.compose.resources.stringResource
import turkishtvtracker.shared.generated.resources.*

private sealed class NewsContentBlock {
    data class Heading(val text: String) : NewsContentBlock()
    data class Paragraph(val text: String) : NewsContentBlock()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsDetailScreen(
    newsItem: NewsItem,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackClick)
    val heroImageUrl = newsItem.decryptedImageUrl?.takeIf { it.isNotBlank() } ?: newsItem.imageUrl

    val articleImages = newsItem.images.ifEmpty { newsItem.decryptedImages }

    val rawContent = newsItem.content?.takeIf { it.isNotBlank() } ?: newsItem.summary
    val blocks = parseContentBlocks(rawContent)

    val scrollState = rememberScrollState()
    var titleOffsetInScroll by remember { mutableStateOf<Float?>(null) }
    var toolbarHeightPx by remember { mutableStateOf(0f) }

    val density = LocalDensity.current
    val defaultToolbarHeightPx = with(density) { 96.dp.toPx() }
    val fadeTransitionPx = with(density) { 48.dp.toPx() }

    val scrollTransitionProgress by remember {
        derivedStateOf {
            val offset = titleOffsetInScroll
            val actualToolbarHeight = if (toolbarHeightPx > 0f) toolbarHeightPx else defaultToolbarHeightPx
            if (offset == null) {
                0f
            } else {
                val titleTopY = offset - scrollState.value
                val fadeStart = actualToolbarHeight + fadeTransitionPx
                val fadeEnd = actualToolbarHeight
                ((fadeStart - titleTopY) / (fadeStart - fadeEnd)).coerceIn(0f, 1f)
            }
        }
    }

    if (newsItem.title.isBlank() && rawContent.isBlank() && heroImageUrl.isNullOrBlank()) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                TvTrackerLoadingScreen(modifier = Modifier.fillMaxSize())
            }
        }
        return
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Header Image Container with Gradient Bottom Fade
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    if (!heroImageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = heroImageUrl,
                            contentDescription = newsItem.title,
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                        )
                                    )
                                )
                        ) {
                            Text(
                                text = "📰 TV HABER",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    // Bottom Gradient Fade Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                    )
                }

                // Article Content Container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Tag and Published Date Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!newsItem.series.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "🎬",
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = newsItem.series,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (!newsItem.publishedAt.isNullOrBlank()) {
                            val dateFormatted = formatNewsDateOnly(newsItem.publishedAt)
                            if (dateFormatted.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = dateFormatted,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Title
                    Text(
                        text = newsItem.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .alpha(1f - scrollTransitionProgress)
                            .onGloballyPositioned { coords ->
                                if (coords.isAttached) {
                                    titleOffsetInScroll = coords.positionInRoot().y + scrollState.value
                                }
                            }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Content Blocks & Intersperse Images
                    var nextImageIndex = 0

                    blocks.forEach { block ->
                        when (block) {
                            is NewsContentBlock.Heading -> {
                                Text(
                                    text = block.text,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                            is NewsContentBlock.Paragraph -> {
                                Text(
                                    text = block.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 26.sp
                                )
                            }
                        }

                        if ((block is NewsContentBlock.Paragraph) && (nextImageIndex < articleImages.size)) {
                            val currentImage = articleImages[nextImageIndex]
                            if (currentImage.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    AsyncImage(
                                        model = currentImage,
                                        contentDescription = newsItem.title,
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            nextImageIndex++
                        }
                    }

                    while (nextImageIndex < articleImages.size) {
                        val remainingImage = articleImages[nextImageIndex]
                        if (remainingImage.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                AsyncImage(
                                    model = remainingImage,
                                    contentDescription = newsItem.title,
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        nextImageIndex++
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            // Floating / Collapsing Top Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .onGloballyPositioned { coordinates ->
                        toolbarHeightPx = coordinates.size.height.toFloat()
                    },
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = scrollTransitionProgress)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    val isDark = isSystemInDarkTheme()
                    val backBtnTint = if (isDark) Color.White else Color.Black
                    val backBtnBg = if (isDark) {
                        Color.Black.copy(alpha = if (scrollTransitionProgress > 0.5f) 0.5f else 0.65f)
                    } else {
                        Color.White.copy(alpha = if (scrollTransitionProgress > 0.5f) 0.9f else 0.85f)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(backBtnBg)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.back),
                                tint = backBtnTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = newsItem.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .alpha(scrollTransitionProgress)
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f * scrollTransitionProgress),
                        thickness = 1.dp,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}

private fun parseContentBlocks(htmlOrText: String): List<NewsContentBlock> {
    if (htmlOrText.isBlank()) return emptyList()

    if (!htmlOrText.contains("<")) {
        return htmlOrText.split("\n\n", "\r\n\r\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { NewsContentBlock.Paragraph(it) }
    }

    val blocks = mutableListOf<NewsContentBlock>()

    val pattern = Regex("(?is)<(h[1-6]|p|div)[^>]*>(.*?)</\\1>")
    val matches = pattern.findAll(htmlOrText).toList()

    if (matches.isNotEmpty()) {
        for (match in matches) {
            val tag = match.groupValues.getOrNull(1)?.lowercase() ?: "p"
            val innerContent = match.groupValues.getOrNull(2) ?: ""
            val cleanedText = cleanHtmlTags(innerContent)

            if (cleanedText.isNotBlank()) {
                if (tag.startsWith("h")) {
                    blocks.add(NewsContentBlock.Heading(cleanedText))
                } else {
                    blocks.add(NewsContentBlock.Paragraph(cleanedText))
                }
            }
        }
    }

    if (blocks.isEmpty()) {
        val cleaned = cleanHtmlTags(htmlOrText)
        if (cleaned.isNotBlank()) {
            blocks.add(NewsContentBlock.Paragraph(cleaned))
        }
    }

    return blocks
}

private fun cleanHtmlTags(html: String): String {
    return html
        .replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
        .replace(Regex("<[^>]+>"), "")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .trim()
}

private fun formatNewsDateOnly(isoDate: String): String {
    val datePart = isoDate.split("T").firstOrNull() ?: return ""
    val parts = datePart.split("-")
    if (parts.size != 3) return datePart
    val year = parts[0]
    val month = when (parts[1]) {
        "01" -> "Ocak"
        "02" -> "Şubat"
        "03" -> "Mart"
        "04" -> "Nisan"
        "05" -> "Mayıs"
        "06" -> "Haziran"
        "07" -> "Temmuz"
        "08" -> "Ağustos"
        "09" -> "Eylül"
        "10" -> "Ekim"
        "11" -> "Kasım"
        "12" -> "Aralık"
        else -> parts[1]
    }
    val day = parts[2].toIntOrNull()?.toString() ?: parts[2]
    return "$day $month $year"
}

@Preview(name = "[Screens] [1] [NewsDetailScreen] [Light Mode]")
@Composable
fun NewsDetailScreenLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        NewsDetailScreen(
            newsItem = NewsItem(
                id = "1",
                title = "Televizyon Dünyasında Reklam Krizi: Dizi Süreleri ve Ortak Karar Beklentisi",
                summary = "Dizi sürelerinin kısaltılması konusunda yapımcılar ve kanallar uzlaşma arayışında.",
                content = "<p>Televizyon sektöründe derinleşen reklam krizinin ardından kanallar maliyetlerin düşürülmesini istedi. Yapım şirketleri 110 dakikaya indirilmesini teklif etti.</p><h2>Uzlaşma Engeli: Haksız Rekabet Kaygısı</h2><p>Sürelerin kısaltılması yönündeki öneri henüz resmi bir karara bağlanabilmiş değil.</p>",
                images = listOf("https://example.com/image1.jpg", "https://example.com/image2.jpg"),
                series = "Sektör Haberleri",
                publishedAt = "2026-11-13T23:19:14+03:00"
            ),
            onBackClick = {}
        )
    }
}

@Preview(name = "[Screens] [2] [NewsDetailScreen] [Dark Mode]")
@Composable
fun NewsDetailScreenDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        NewsDetailScreen(
            newsItem = NewsItem(
                id = "1",
                title = "Televizyon Dünyasında Reklam Krizi: Dizi Süreleri ve Ortak Karar Beklentisi",
                summary = "Dizi sürelerinin kısaltılması konusunda yapımcılar ve kanallar uzlaşma arayışında.",
                content = "<p>Televizyon sektöründe derinleşen reklam krizinin ardından kanallar maliyetlerin düşürülmesini istedi. Yapım şirketleri 110 dakikaya indirilmesini teklif etti.</p><h2>Uzlaşma Engeli: Haksız Rekabet Kaygısı</h2><p>Sürelerin kısaltılması yönündeki öneri henüz resmi bir karara bağlanabilmiş değil.</p>",
                images = listOf("https://example.com/image1.jpg"),
                series = "Sektör Haberleri",
                publishedAt = "2026-11-13T23:19:14+03:00"
            ),
            onBackClick = {}
        )
    }
}
