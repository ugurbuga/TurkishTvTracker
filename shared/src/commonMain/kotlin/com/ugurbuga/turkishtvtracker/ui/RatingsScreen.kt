package com.ugurbuga.turkishtvtracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import com.ugurbuga.turkishtvtracker.util.AppVerticalScrollbar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.ugurbuga.turkishtvtracker.data.RatingEntry
import com.ugurbuga.turkishtvtracker.data.SeriesItem
import com.ugurbuga.turkishtvtracker.domain.RatingMode
import com.ugurbuga.turkishtvtracker.domain.RatingsUiState
import com.ugurbuga.turkishtvtracker.domain.RatingsViewModel
import com.ugurbuga.turkishtvtracker.ui.theme.TvTrackerTheme
import com.ugurbuga.turkishtvtracker.util.SeriesMatcher
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.stringResource
import turkishtvtracker.shared.generated.resources.*

private val seriesItemSaver = Saver<SeriesItem?, String>(
    save = { item -> item?.let { Json.encodeToString(SeriesItem.serializer(), it) } ?: "" },
    restore = { jsonStr -> if (jsonStr.isNotBlank()) Json.decodeFromString(SeriesItem.serializer(), jsonStr) else null }
)

@Composable
fun RatingsScreen(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false,
    onThemeToggle: () -> Unit = {},
    reselectTrigger: Long = 0L,
    viewModel: RatingsViewModel = viewModel { RatingsViewModel() }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedSeries by rememberSaveable(stateSaver = seriesItemSaver) { mutableStateOf<SeriesItem?>(null) }
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(reselectTrigger) {
        if (reselectTrigger > 0L) {
            if (selectedSeries != null) {
                selectedSeries = null
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        RatingsScreenContent(
            uiState = uiState,
            isDarkTheme = isDarkTheme,
            onThemeToggle = onThemeToggle,
            reselectTrigger = reselectTrigger,
            onRetry = { viewModel.loadRatings() },
            onModeSelect = { mode -> viewModel.switchMode(mode) },
            onDateSelect = { date -> viewModel.selectDate(date) },
            onLoadMoreDates = { viewModel.loadMoreDates() },
            onAudienceSelect = { audience -> viewModel.selectAudience(audience) },
            onToggleOnlyMySeries = { viewModel.toggleOnlyMySeries() },
            onSeriesClick = { series -> selectedSeries = series },
            modifier = Modifier.fillMaxSize()
        )

        if (selectedSeries != null) {
            SeriesDetailScreen(
                seriesItem = selectedSeries!!,
                onBackClick = { selectedSeries = null },
                onVideoClick = { videoKey ->
                    runCatching {
                        uriHandler.openUri("https://www.youtube.com/watch?v=$videoKey")
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatingsScreenContent(
    uiState: RatingsUiState,
    isDarkTheme: Boolean = false,
    onThemeToggle: () -> Unit = {},
    reselectTrigger: Long = 0L,
    onRetry: () -> Unit = {},
    onModeSelect: (RatingMode) -> Unit = {},
    onDateSelect: (String) -> Unit = {},
    onLoadMoreDates: () -> Unit = {},
    onAudienceSelect: (String) -> Unit = {},
    onToggleOnlyMySeries: () -> Unit = {},
    onSeriesClick: (SeriesItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    LaunchedEffect(reselectTrigger) {
        if (reselectTrigger > 0L) {
            if (listState.firstVisibleItemIndex > 15) {
                listState.scrollToItem(10)
            }
            listState.animateScrollToItem(0)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    DebugThemeToggleButton(
                        isDarkTheme = isDarkTheme,
                        onThemeToggle = onThemeToggle,
                    )
                },
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = stringResource(Res.string.ratings_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = stringResource(Res.string.ratings_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = stringResource(Res.string.ratings_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                thickness = 1.dp
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val state = uiState) {
                is RatingsUiState.Loading -> {
                    TvTrackerLoadingScreen(modifier = Modifier.fillMaxSize())
                }

                is RatingsUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            Text(
                                text = "!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                        Text(
                            text = stringResource(Res.string.ratings_error_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                text = stringResource(Res.string.retry),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                is RatingsUiState.Success -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top Mode Selection Row (Günlük / Haftalık)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = state.ratingMode == RatingMode.DAILY,
                                onClick = { onModeSelect(RatingMode.DAILY) },
                                label = {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = stringResource(Res.string.daily_ratings),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (state.ratingMode == RatingMode.DAILY) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = state.ratingMode == RatingMode.WEEKLY,
                                onClick = { onModeSelect(RatingMode.WEEKLY) },
                                label = {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = stringResource(Res.string.weekly_ratings),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (state.ratingMode == RatingMode.WEEKLY) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (state.isModeLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                TvTrackerLoadingScreen(modifier = Modifier.fillMaxSize())
                            }
                        } else {
                            // Rating Dates Horizontal Row
                            if (state.visibleDates.isNotEmpty()) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(state.visibleDates, key = { "rating_date_${state.ratingMode}_$it" }) { date ->
                                        val isSelected = date == state.selectedDate
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { onDateSelect(date) },
                                            label = {
                                                Text(
                                                    text = formatDateLabel(date, state.ratingMode),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                    }

                                    if (state.hasMoreDates) {
                                        item {
                                            FilterChip(
                                                selected = false,
                                                onClick = onLoadMoreDates,
                                                label = {
                                                    Text(
                                                        text = "+10 Eskiler",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                },
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Audience Selection Tabs & Refined "Sadece Dizilerim" Filter Chip
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val audiences = listOf("TOTAL", "AB", "ABC1")
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    audiences.forEach { audience ->
                                        val selected = state.selectedAudience == audience
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onAudienceSelect(audience) },
                                            label = {
                                                Text(
                                                    text = audience,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                    }
                                }

                                FilterChip(
                                    selected = state.onlyMySeries,
                                    onClick = onToggleOnlyMySeries,
                                    label = {
                                        Text(
                                            text = if (state.mySeriesNames.isNotEmpty()) "Dizilerim (${state.mySeriesNames.size})" else "Dizilerim",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (state.onlyMySeries) FontWeight.ExtraBold else FontWeight.Medium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (state.onlyMySeries) Icons.Filled.Star else Icons.Filled.Bookmark,
                                            contentDescription = "Dizilerim Filtresi",
                                            tint = if (state.onlyMySeries) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = state.onlyMySeries,
                                        selectedBorderColor = MaterialTheme.colorScheme.primary,
                                        selectedBorderWidth = 1.5.dp
                                    ),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    shape = RoundedCornerShape(4.dp)
                                )
                            }

                            if (state.isDateLoading) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    TvTrackerLoadingScreen(modifier = Modifier.fillMaxSize())
                                }
                            } else {
                                val processedEntries = remember(state.audienceEntries, state.ratingMode, state.onlyMySeries, state.mySeriesNames) {
                                    // 1. Exclude (OZET) in Weekly ratings
                                    var entries = if (state.ratingMode == RatingMode.WEEKLY) {
                                        state.audienceEntries.filterNot { entry ->
                                            entry.name.contains(Regex("""\bOZET\b|\bÖZET\b|\(OZET\)|\(ÖZET\)""", RegexOption.IGNORE_CASE))
                                        }
                                    } else {
                                        state.audienceEntries
                                    }

                                    // 2. Filter by "Sadece Dizilerim" if enabled
                                    if (state.onlyMySeries && state.mySeriesNames.isNotEmpty()) {
                                        entries = entries.filter { entry ->
                                            val cleanName = entry.name.replace(Regex("""\s*\(ÖZET\)|\s*\(OZET\)|\s*ÖZET|\s*OZET""", RegexOption.IGNORE_CASE), "").trim()
                                            state.mySeriesNames.any { mySeriesName ->
                                                SeriesMatcher.isMatch(cleanName, mySeriesName)
                                            }
                                        }
                                    }

                                    // 3. Re-index rank numbers sequentially (1, 2, 3... N)
                                    entries.mapIndexed { index, entry ->
                                        entry.copy(rank = index + 1)
                                    }
                                }

                                if (processedEntries.isEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .padding(24.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.size(64.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                                Icon(
                                                    imageVector = Icons.Filled.Inbox,
                                                    contentDescription = "No Data",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = if (state.onlyMySeries) "Takip Edilen Dizi Bulunamadı" else "Reyting Verisi Bulunamadı",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (state.onlyMySeries)
                                                "Seçilen tarihte (${formatDateLabel(state.selectedDate, state.ratingMode)}) takip ettiğiniz dizilerden reyting verisi bulunan dizi yok."
                                            else
                                                "Seçilen tarih (${formatDateLabel(state.selectedDate, state.ratingMode)}) için henüz reyting verisi yayınlanmamış veya mevcut değil.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        if (state.onlyMySeries) {
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Button(
                                                onClick = onToggleOnlyMySeries,
                                                shape = RoundedCornerShape(4.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary
                                                )
                                            ) {
                                                Text(
                                                    text = "Tüm Reytingleri Göster",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // Rating Entries List with Vertical Scrollbar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                    ) {
                                        LazyColumn(
                                            state = listState,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(
                                                items = processedEntries,
                                                key = { entry -> "rating_${entry.rank}_${entry.name}_${entry.channel}" }
                                            ) { entry ->
                                                val matchedSeries = remember(entry.name, state.mySeriesItems) {
                                                    SeriesMatcher.findBestMatch(entry.name, state.mySeriesItems) { it.name }
                                                }
                                                RatingCard(
                                                    entry = entry,
                                                    matchedSeries = matchedSeries,
                                                    onSeriesClick = onSeriesClick
                                                )
                                            }
                                        }

                                        AppVerticalScrollbar(
                                            scrollState = listState,
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .fillMaxHeight()
                                                .padding(end = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RatingCard(
    entry: RatingEntry,
    matchedSeries: SeriesItem? = null,
    onSeriesClick: ((SeriesItem) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    val rankColor = when (entry.rank) {
        1 -> if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706) // Primetime Gold
        2 -> if (isDark) Color(0xFFCBD5E1) else Color(0xFF78909C) // Radiant Platinum Silver
        3 -> if (isDark) Color(0xFFF97316) else Color(0xFFC2410C) // Warm Bronze
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }

    val rankTextColor = when (entry.rank) {
        1, 3 -> Color.White
        2 -> if (isDark) Color(0xFF0F172A) else Color.White
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val cardBorder = BorderStroke(2.dp, rankColor)

    val isClickable = matchedSeries != null && onSeriesClick != null

    Surface(
        modifier = modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .then(
                if (matchedSeries != null && onSeriesClick != null) {
                    Modifier.clickable { onSeriesClick(matchedSeries) }
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = cardBorder,
        shadowElevation = if (entry.rank <= 3) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .clip(RoundedCornerShape(4.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Side Visual: Flush Poster Image (Top, Bottom, Left) matching Details Container Height
            val seriesCoverUrl = matchedSeries?.image?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
            if (matchedSeries != null && seriesCoverUrl != null) {
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                ) {
                    AsyncImage(
                        model = seriesCoverUrl,
                        contentDescription = matchedSeries.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Rank Overlay Badge
                    Surface(
                        color = rankColor,
                        shape = RoundedCornerShape(bottomEnd = 6.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "#${entry.rank}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = rankTextColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            } else {
                Surface(
                    color = rankColor,
                    shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp),
                    modifier = Modifier
                        .width(68.dp)
                        .fillMaxHeight()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "#${entry.rank}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = rankTextColor
                        )
                    }
                }
            }

            // Details Container (Split into Left Column and Right Column)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left Column: Lines 1-5 (Top to Bottom)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // 1. Satır: entry.name
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // 2. Satır: entry.channel ve matchedSeries ise "Dizim" tagi
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = entry.channel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        if (matchedSeries != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bookmark,
                                        contentDescription = null,
                                        modifier = Modifier.size(10.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = stringResource(Res.string.my_series_tag),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }

                    // 3. Satır: Tarih (remote entry.date)
                    val dateFormatted = formatDateWithDayName(entry.date ?: "")
                    if (dateFormatted.isNotBlank()) {
                        Text(
                            text = dateFormatted,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // 4. Satır: Yayın Saati
                    if (!entry.startTime.isNullOrBlank() && !entry.endTime.isNullOrBlank()) {
                        Text(
                            text = "${entry.startTime.take(5)} - ${entry.endTime.take(5)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // 5. Satır: Prev Bilgisi
                    val prevDateFormatted = formatPreviousDateLabel(entry.previousDate)
                    val prevText = when {
                        entry.previousRating != null && prevDateFormatted != null ->
                            stringResource(Res.string.previous_rating_format, formatDecimal(entry.previousRating), prevDateFormatted)
                        entry.previousRating != null ->
                            stringResource(Res.string.previous_rating_simple, formatDecimal(entry.previousRating))
                        prevDateFormatted != null -> prevDateFormatted
                        else -> null
                    }
                    if (prevText != null) {
                        Text(
                            text = prevText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right Column: Top Arrow Icon, Bottom-to-Top Change Badge and Share/Rating
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(start = 8.dp)
                ) {
                    // Sağ Üst Köşede İkon
                    Box(modifier = Modifier.height(24.dp)) {
                        if (isClickable) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Detay",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Sağ Taraf: Pay (üstte) -> Reyting (ortada) -> Değişim Trend Rozeti (en altta)
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Pay (Share) Bilgisi
                        Text(
                            text = "%${formatDecimal(entry.share)} pay",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Reyting Skoru
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = formatDecimal(entry.rating),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }

                        // Değişim (Değişim Trend Rozeti)
                        entry.ratingChange?.let { change ->
                            RatingChangeBadge(ratingChange = change)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingChangeBadge(ratingChange: Double) {
    val isDark = isSystemInDarkTheme()
    val (containerColor, textColor, textVal) = when {
        ratingChange > 0.0 -> Triple(
            if (isDark) Color(0xFF064E3B) else Color(0xFFDCFCE7),
            if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D),
            stringResource(Res.string.rating_change_up, formatDecimal(ratingChange))
        )
        ratingChange < 0.0 -> Triple(
            if (isDark) Color(0xFF7F1D1D) else Color(0xFFFEE2E2),
            if (isDark) Color(0xFFF87171) else Color(0xFFB91C1C),
            stringResource(Res.string.rating_change_down, formatDecimal(ratingChange.let { if (it < 0) -it else it }))
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.onSurfaceVariant,
            stringResource(Res.string.rating_change_none)
        )
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = textVal,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

private fun formatDateWithDayName(dateStr: String): String {
    if (dateStr.isBlank()) return ""
    val parts = dateStr.split("-")
    if (parts.size != 3) return dateStr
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

    val dayOfWeekName = try {
        val localDate = LocalDate.parse(dateStr)
        when (localDate.dayOfWeek.name) {
            "MONDAY" -> "Pazartesi"
            "TUESDAY" -> "Salı"
            "WEDNESDAY" -> "Çarşamba"
            "THURSDAY" -> "Perşembe"
            "FRIDAY" -> "Cuma"
            "SATURDAY" -> "Cumartesi"
            "SUNDAY" -> "Pazar"
            else -> ""
        }
    } catch (_: Throwable) {
        ""
    }

    val daySuffix = if (dayOfWeekName.isNotBlank()) " $dayOfWeekName" else ""
    return "$day $month $year$daySuffix"
}

private fun formatPreviousDateLabel(dateStr: String?): String? {
    if (dateStr.isNullOrBlank()) return null
    return formatDateWithDayName(dateStr)
}

private fun formatDecimal(value: Double): String {
    if (value <= 0.0) return "0.00"
    val rounded = (value * 100).toLong()
    val integerPart = rounded / 100
    val decimalPart = (rounded % 100).toString().padStart(2, '0')
    return "$integerPart.$decimalPart"
}

private fun formatDateLabel(date: String, ratingMode: RatingMode): String {
    if (ratingMode == RatingMode.WEEKLY) {
        return formatWeeklyDateRange(date)
    }
    return formatDateWithDayName(date)
}

fun formatWeeklyDateRange(sundayDateStr: String): String {
    if (sundayDateStr.isBlank()) return ""
    return try {
        val sundayLocalDate = LocalDate.parse(sundayDateStr)
        val mondayLocalDate = sundayLocalDate.minus(6, DateTimeUnit.DAY)

        val mondayDay = mondayLocalDate.dayOfMonth
        val sundayDay = sundayLocalDate.dayOfMonth

        fun monthName(m: Int): String = when (m) {
            1 -> "Ocak"
            2 -> "Şubat"
            3 -> "Mart"
            4 -> "Nisan"
            5 -> "Mayıs"
            6 -> "Haziran"
            7 -> "Temmuz"
            8 -> "Ağustos"
            9 -> "Eylül"
            10 -> "Ekim"
            11 -> "Kasım"
            12 -> "Aralık"
            else -> ""
        }

        val mMonth = mondayLocalDate.month.ordinal + 1
        val sMonth = sundayLocalDate.month.ordinal + 1
        val mYear = mondayLocalDate.year
        val sYear = sundayLocalDate.year

        if (mMonth == sMonth && mYear == sYear) {
            "$mondayDay-$sundayDay ${monthName(sMonth)} $sYear"
        } else if (mYear == sYear) {
            "$mondayDay ${monthName(mMonth)} - $sundayDay ${monthName(sMonth)} $sYear"
        } else {
            "$mondayDay ${monthName(mMonth)} $mYear - $sundayDay ${monthName(sMonth)} $sYear"
        }
    } catch (_: Throwable) {
        sundayDateStr
    }
}

private val samplePreviewEntries = listOf(
    RatingEntry(
        rank = 1,
        name = "OMUR USTA",
        channel = "NOW",
        startTime = "20:55:00",
        endTime = "23:48:13",
        rating = 9.01,
        share = 22.81,
        previousDate = "2026-12-13",
        previousRating = 8.48,
        ratingChange = 0.53
    ),
    RatingEntry(
        rank = 2,
        name = "DAHA 17",
        channel = "KANAL D",
        startTime = "20:59:47",
        endTime = "24:17:08",
        rating = 6.90,
        share = 17.98,
        previousDate = "2026-12-13",
        previousRating = 7.03,
        ratingChange = -0.13
    ),
    RatingEntry(
        rank = 3,
        name = "BAHAR",
        channel = "SHOW TV",
        startTime = "20:00:00",
        endTime = "23:15:00",
        rating = 5.75,
        share = 14.50,
        previousDate = "2026-12-13",
        previousRating = 5.75,
        ratingChange = 0.0
    ),
    RatingEntry(
        rank = 4,
        name = "GÖNÜL DAĞI",
        channel = "TRT 1",
        startTime = "20:00:00",
        endTime = "23:30:00",
        rating = 5.20,
        share = 13.10,
        previousDate = "2026-12-13",
        previousRating = 4.80,
        ratingChange = 0.40
    ),
    RatingEntry(
        rank = 5,
        name = "KIZILCIK ŞERBETİ",
        channel = "SHOW TV",
        startTime = "20:00:00",
        endTime = "23:45:00",
        rating = 4.80,
        share = 11.90,
        previousDate = "2026-12-13",
        previousRating = 5.10,
        ratingChange = -0.30
    )
)

private val sampleMySeries = listOf(
    SeriesItem(
        name = "GÖNÜL DAĞI",
        channel = "TRT 1",
        day = "Cumartesi",
        date = "2026-12-13"
    )
)

@Preview(name = "[Screens] [1] [RatingsScreen] [Light Mode]")
@Composable
fun RatingsScreenLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        RatingsScreenContent(
            uiState = RatingsUiState.Success(
                ratingMode = RatingMode.DAILY,
                allDates = listOf("2026-12-20", "2026-12-13"),
                visibleDates = listOf("2026-12-20", "2026-12-13"),
                selectedDate = "2026-12-20",
                ratingResponse = null,
                selectedAudience = "TOTAL",
                audienceEntries = samplePreviewEntries,
                mySeriesNames = setOf("GÖNÜL DAĞI"),
                mySeriesItems = sampleMySeries
            )
        )
    }
}

@Preview(name = "[Screens] [2] [RatingsScreen] [Dark Mode]")
@Composable
fun RatingsScreenDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        RatingsScreenContent(
            uiState = RatingsUiState.Success(
                ratingMode = RatingMode.DAILY,
                allDates = listOf("2026-12-20", "2026-12-13"),
                visibleDates = listOf("2026-12-20", "2026-12-13"),
                selectedDate = "2026-12-20",
                ratingResponse = null,
                selectedAudience = "TOTAL",
                audienceEntries = samplePreviewEntries,
                mySeriesNames = setOf("GÖNÜL DAĞI"),
                mySeriesItems = sampleMySeries
            )
        )
    }
}

@Preview(
    name = "[Screens] [3] [RatingsScreen] [Web Browser 2440x900 Light]",
    device = PreviewConstants.WEB_BROWSER_SPEC
)
@Composable
fun RatingsScreenWebBrowserLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        RatingsScreenContent(
            uiState = RatingsUiState.Success(
                ratingMode = RatingMode.DAILY,
                allDates = listOf("2026-12-20", "2026-12-13"),
                visibleDates = listOf("2026-12-20", "2026-12-13"),
                selectedDate = "2026-12-20",
                ratingResponse = null,
                selectedAudience = "TOTAL",
                audienceEntries = samplePreviewEntries,
                mySeriesNames = setOf("GÖNÜL DAĞI"),
                mySeriesItems = sampleMySeries
            )
        )
    }
}

@Preview(
    name = "[Screens] [4] [RatingsScreen] [Web Browser 2440x900 Dark]",
    device = PreviewConstants.WEB_BROWSER_SPEC
)
@Composable
fun RatingsScreenWebBrowserDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        RatingsScreenContent(
            uiState = RatingsUiState.Success(
                ratingMode = RatingMode.DAILY,
                allDates = listOf("2026-12-20", "2026-12-13"),
                visibleDates = listOf("2026-12-20", "2026-12-13"),
                selectedDate = "2026-12-20",
                ratingResponse = null,
                selectedAudience = "TOTAL",
                audienceEntries = samplePreviewEntries,
                mySeriesNames = setOf("GÖNÜL DAĞI"),
                mySeriesItems = sampleMySeries
            )
        )
    }
}
