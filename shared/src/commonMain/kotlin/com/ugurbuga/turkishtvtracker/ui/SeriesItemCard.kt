package com.ugurbuga.turkishtvtracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ugurbuga.turkishtvtracker.data.SeriesItem
import com.ugurbuga.turkishtvtracker.ui.theme.TvTrackerTheme

@Composable
fun getStatusColors(status: String): Pair<Color, Color> {
    val badgeColors = getStatusBadgeColors(status)
    return badgeColors.containerColor to badgeColors.textColor
}

@Composable
fun TvPlaceholderIcon(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(10.dp)
                        .background(tint)
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(10.dp)
                        .background(tint)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                modifier = Modifier.size(width = 40.dp, height = 28.dp),
                shape = RoundedCornerShape(4.dp),
                color = tint.copy(alpha = 0.15f),
                border = BorderStroke(2.dp, tint)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 24.dp, height = 16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(tint.copy(alpha = 0.25f))
                    )
                }
            }
        }
    }
}

@Composable
fun SeriesItemCard(
    seriesItem: SeriesItem,
    modifier: Modifier = Modifier,
    isGridView: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    if (isGridView) {
        SeriesItemCardGrid(seriesItem = seriesItem, modifier = modifier, onClick = onClick)
    } else {
        SeriesItemCardList(seriesItem = seriesItem, modifier = modifier, onClick = onClick)
    }
}

@Composable
fun SeriesItemCardGrid(
    seriesItem: SeriesItem,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val statusColors = getStatusBadgeColors(seriesItem.status)
    val cardBorder = if (statusColors.borderColor != Color.Transparent) {
        BorderStroke(1.dp, statusColors.borderColor)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = cardBorder,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp,
            focusedElevation = 5.dp
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Full-Cover Background Image
            val imageUrl =
                seriesItem.image?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = seriesItem.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                TvPlaceholderIcon(modifier = Modifier.fillMaxSize())
            }

            // Status Card Highlight Tint Overlay
            if (statusColors.cardHighlightColor != Color.Transparent) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(statusColors.cardHighlightColor)
                )
            }

            // Top-Left: Channel Logo or Badge
            val logoUrl =
                seriesItem.channelLogo?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
            Box(
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                if (logoUrl != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(4.dp),
                        shadowElevation = 2.dp
                    ) {
                        AsyncImage(
                            model = logoUrl,
                            contentDescription = seriesItem.channel,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(38.dp)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(4.dp),
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = seriesItem.channel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Top-Right: Broadcast Time Badge
            seriesItem.time?.let { time ->
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(4.dp),
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = time,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Bottom Section: Semi-Transparent Overlay with Series Details
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    Text(
                        text = seriesItem.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        seriesItem.episode?.let { episode ->
                            Text(
                                text = episode,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }

                        seriesItem.status?.let { status ->
                            val badgeBorder = if (statusColors.borderColor != Color.Transparent) {
                                BorderStroke(1.dp, statusColors.borderColor)
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            }
                            Surface(
                                color = statusColors.containerColor,
                                shape = RoundedCornerShape(4.dp),
                                border = badgeBorder
                            ) {
                                Text(
                                    text = status,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = statusColors.textColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeriesItemCardList(
    seriesItem: SeriesItem,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val statusColors = getStatusBadgeColors(seriesItem.status)
    val cardBorder = if (statusColors.borderColor != Color.Transparent) {
        BorderStroke(1.dp, statusColors.borderColor)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(135.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = cardBorder,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            focusedElevation = 5.dp
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            // Left Side: Image Box (110.dp width, 50% red overlay if not broadcasting)
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
            ) {
                val imageUrl =
                    seriesItem.image?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
                if (imageUrl != null) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = seriesItem.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    TvPlaceholderIcon(modifier = Modifier.fillMaxSize())
                }
            }

            // Right Side: 3-Row Details Layout
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (statusColors.cardHighlightColor != Color.Transparent) statusColors.cardHighlightColor else Color.Transparent)
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Row 1: Left = Name, Right = Air Time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = seriesItem.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    seriesItem.time?.let { time ->
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = time,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Row 2: Left = Episode Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    seriesItem.episode?.let { episode ->
                        Text(
                            text = episode,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Row 3: Left = Status Badge, Right = Channel Logo/Name
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Status Badge
                    Box {
                        seriesItem.status?.let { status ->
                            val badgeBorder = if (statusColors.borderColor != Color.Transparent) {
                                BorderStroke(1.dp, statusColors.borderColor)
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            }
                            Surface(
                                color = statusColors.containerColor,
                                shape = RoundedCornerShape(4.dp),
                                border = badgeBorder
                            ) {
                                Text(
                                    text = status,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = statusColors.textColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Right: Channel Logo or Channel Name
                    Box {
                        val logoUrl = seriesItem.channelLogo?.takeIf {
                            it.startsWith("http://") || it.startsWith("https://")
                        }
                        if (logoUrl != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(4.dp),
                                shadowElevation = 1.dp
                            ) {
                                AsyncImage(
                                    model = logoUrl,
                                    contentDescription = seriesItem.channel,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(width = 46.dp, height = 26.dp)
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(4.dp),
                                shadowElevation = 1.dp
                            ) {
                                Text(
                                    text = seriesItem.channel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Sample items representing each status
private val sampleYeniBolum = SeriesItem(
    name = "Kızılcık Şerbeti",
    channel = "Show TV",
    day = "Cuma",
    date = "2026-11-13",
    time = "20:00",
    episode = "146. Bölüm",
    status = "Yeni Bölüm"
)

private val sampleYeniSezon = SeriesItem(
    name = "Yalı Çapkını",
    channel = "Star TV",
    day = "Cuma",
    date = "2026-11-13",
    time = "20:00",
    episode = "1. Bölüm (3. Sezon)",
    status = "Yeni Sezon"
)

private val sampleFinal = SeriesItem(
    name = "Halef Köklerin Çağrısı",
    channel = "NOW",
    day = "Pazartesi",
    date = "2026-11-16",
    time = "20:00",
    episode = "18. Bölüm",
    status = "Final"
)

private val sampleBuHaftaYok = SeriesItem(
    name = "Gönül Dağı",
    channel = "TRT 1",
    day = "Cumartesi",
    date = "2026-11-14",
    time = "20:00",
    episode = "154. Bölüm",
    status = "Bu hafta yok"
)

@Preview(name = "[Components] [1] [SeriesItemCard List] [Light Mode]")
@Composable
fun SeriesItemCardStatusesListLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SeriesItemCard(seriesItem = sampleYeniBolum, isGridView = false)
            SeriesItemCard(seriesItem = sampleYeniSezon, isGridView = false)
            SeriesItemCard(seriesItem = sampleFinal, isGridView = false)
            SeriesItemCard(seriesItem = sampleBuHaftaYok, isGridView = false)
        }
    }
}

@Preview(name = "[Components] [2] [SeriesItemCard List] [Dark Mode]")
@Composable
fun SeriesItemCardStatusesListDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SeriesItemCard(seriesItem = sampleYeniBolum, isGridView = false)
            SeriesItemCard(seriesItem = sampleYeniSezon, isGridView = false)
            SeriesItemCard(seriesItem = sampleFinal, isGridView = false)
            SeriesItemCard(seriesItem = sampleBuHaftaYok, isGridView = false)
        }
    }
}

@Preview(name = "[Components] [3] [SeriesItemCard Grid] [Light Mode]")
@Composable
fun SeriesItemCardStatusesGridLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        Column {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SeriesItemCard(seriesItem = sampleYeniBolum, isGridView = true)
                }
                Box(modifier = Modifier.weight(1f)) {
                    SeriesItemCard(seriesItem = sampleYeniSezon, isGridView = true)
                }
            }
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SeriesItemCard(seriesItem = sampleFinal, isGridView = true)
                }
                Box(modifier = Modifier.weight(1f)) {
                    SeriesItemCard(seriesItem = sampleBuHaftaYok, isGridView = true)
                }
            }
        }
    }
}


@Preview(name = "[Components] [4] [SeriesItemCard Grid] [Dark Mode]")
@Composable
fun SeriesItemCardStatusesGridDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        Column {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SeriesItemCard(seriesItem = sampleYeniBolum, isGridView = true)
                }
                Box(modifier = Modifier.weight(1f)) {
                    SeriesItemCard(seriesItem = sampleYeniSezon, isGridView = true)
                }
            }
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SeriesItemCard(seriesItem = sampleFinal, isGridView = true)
                }
                Box(modifier = Modifier.weight(1f)) {
                    SeriesItemCard(seriesItem = sampleBuHaftaYok, isGridView = true)
                }
            }
        }
    }
}
