package com.ugurbuga.turkishtvtracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ugurbuga.turkishtvtracker.data.NewsItem
import com.ugurbuga.turkishtvtracker.domain.NewsDayGroup
import com.ugurbuga.turkishtvtracker.domain.NewsUiState
import com.ugurbuga.turkishtvtracker.domain.NewsViewModel
import com.ugurbuga.turkishtvtracker.ui.PreviewConstants
import com.ugurbuga.turkishtvtracker.ui.theme.TvTrackerTheme
import com.ugurbuga.turkishtvtracker.util.getTodayLocalDate
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.stringResource
import turkishtvtracker.shared.generated.resources.*

private val newsItemSaver = Saver<NewsItem?, String>(
    save = { item -> item?.let { Json.encodeToString(NewsItem.serializer(), it) } ?: "" },
    restore = { jsonStr -> if (jsonStr.isNotBlank()) Json.decodeFromString(NewsItem.serializer(), jsonStr) else null }
)

@Composable
fun NewsScreen(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false,
    onThemeToggle: () -> Unit = {},
    reselectTrigger: Long = 0L,
    viewModel: NewsViewModel = viewModel { NewsViewModel() }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedNews by rememberSaveable(stateSaver = newsItemSaver) { mutableStateOf<NewsItem?>(null) }

    LaunchedEffect(reselectTrigger) {
        if (reselectTrigger > 0L) {
            if (selectedNews != null) {
                selectedNews = null
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        NewsScreenContent(
            uiState = uiState,
            isDarkTheme = isDarkTheme,
            onThemeToggle = onThemeToggle,
            reselectTrigger = reselectTrigger,
            onRetry = { viewModel.loadNews() },
            onLoadNextPage = { viewModel.loadNextPage() },
            onSeriesFilterSelect = { series -> viewModel.filterBySeries(series) },
            onNewsClick = { newsItem -> selectedNews = newsItem },
            modifier = Modifier.fillMaxSize()
        )

        if (selectedNews != null) {
            NewsDetailScreen(
                newsItem = selectedNews!!,
                onBackClick = { selectedNews = null },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreenContent(
    uiState: NewsUiState,
    isDarkTheme: Boolean = false,
    onThemeToggle: () -> Unit = {},
    reselectTrigger: Long = 0L,
    onRetry: () -> Unit = {},
    onLoadNextPage: () -> Unit = {},
    onSeriesFilterSelect: (String?) -> Unit = {},
    onNewsClick: (NewsItem) -> Unit = {},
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
    val todayDateStr = remember { getTodayLocalDate().toString() }

    // Prefetch trigger: when scrolling and the last visible item reaches or nears the end of the list, automatically trigger onLoadNextPage() (only in "All Series" view)
    val shouldLoadMore by remember(uiState) {
        derivedStateOf {
            if (uiState !is NewsUiState.Success || !uiState.hasMore || uiState.isLoadingMore || uiState.selectedSeriesFilter != null) {
                false
            } else {
                val totalItems = listState.layoutInfo.totalItemsCount
                val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                totalItems > 0 && lastVisibleItemIndex >= totalItems - 2
            }
        }
    }

    val currentOnLoadNextPage by rememberUpdatedState(onLoadNextPage)
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            currentOnLoadNextPage()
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
                                    text = "HABER",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = stringResource(Res.string.news_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = stringResource(Res.string.news_subtitle),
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
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = PreviewConstants.APP_MAX_CONTENT_WIDTH)
            ) {
                when (val state = uiState) {
                is NewsUiState.Loading -> {
                    TvTrackerLoadingScreen(modifier = Modifier.fillMaxSize())
                }

                is NewsUiState.Error -> {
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
                            text = stringResource(Res.string.news_error_title),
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

                is NewsUiState.Success -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Series Filter Chips Row (if available)
                        if (state.availableSeries.isNotEmpty()) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                item {
                                    FilterChip(
                                        selected = state.selectedSeriesFilter == null,
                                        onClick = { onSeriesFilterSelect(null) },
                                        label = {
                                            Text(
                                                text = stringResource(Res.string.all_series),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (state.selectedSeriesFilter == null) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                }

                                items(
                                    items = state.availableSeries,
                                    key = { "filter_series_$it" }
                                ) { seriesName ->
                                    val isSelected = state.selectedSeriesFilter.equals(seriesName, ignoreCase = true)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (isSelected) onSeriesFilterSelect(null) else onSeriesFilterSelect(seriesName)
                                        },
                                        label = {
                                            Text(
                                                text = seriesName,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                }
                            }
                        }

                        // Total News Count Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(Res.string.news_count, state.totalNewsCount),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Day-Grouped News List
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(
                                items = state.filteredDayGroups,
                                key = { _, dayGroup -> "news_day_group_${dayGroup.date}" }
                            ) { _, dayGroup ->
                                val isToday = dayGroup.isToday
                                val isPast = !isToday && dayGroup.date.compareTo(todayDateStr) < 0

                                val sectionContainerColor = MaterialTheme.colorScheme.surface
                                val sectionBorder = when {
                                    isToday -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                    isPast -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f))
                                    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(4.dp),
                                    color = sectionContainerColor,
                                    border = sectionBorder,
                                    shadowElevation = 0.dp
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        NewsDateHeader(dayGroup = dayGroup)

                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            dayGroup.news.forEach { newsItem ->
                                                NewsCard(
                                                    newsItem = newsItem,
                                                    onClick = { onNewsClick(newsItem) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Lazy Bottom Loading List Item for Next Page (displayed only while actively loading more and in All Series view)
                            if (state.hasMore && state.isLoadingMore && state.selectedSeriesFilter == null) {
                                item(key = "news_loading_more_item") {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = stringResource(Res.string.news_loading_subtitle),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Coming Soon Overlay on top of existing screen
            NewsComingSoonOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}
}

@Composable
fun NewsDateHeader(
    dayGroup: NewsDayGroup,
    modifier: Modifier = Modifier
) {
    val isToday = dayGroup.isToday

    val titleColor = if (isToday) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val subtitleColor = if (isToday) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = dayGroup.formattedDate,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Bold,
                color = titleColor
            )

            if (dayGroup.news.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(Res.string.news_count, dayGroup.news.size),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = subtitleColor
                )
            }
        }

        if (isToday) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(4.dp),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = stringResource(Res.string.today_badge),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Preview(name = "[Screens] [1] [NewsScreen] [Light Mode]")
@Composable
fun NewsScreenLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        NewsScreenContent(
            uiState = NewsUiState.Success(
                allDayGroups = listOf(
                    NewsDayGroup(
                        date = "2026-11-13",
                        formattedDate = "13 Kasım 2026, Cuma",
                        isToday = true,
                        news = listOf(
                            NewsItem(
                                id = "1",
                                title = "Kızılcık Şerbeti Dizisinde Flaş Gelişme!",
                                summary = "Başarılı dizi kadrosuna yeni bir oyuncu dahil oluyor.",
                                series = "Kızılcık Şerbeti",
                                source = "Dizi Dünyası",
                                publishedAt = "2026-11-13T23:19:14+03:00"
                            )
                        )
                    )
                ),
                filteredDayGroups = listOf(
                    NewsDayGroup(
                        date = "2026-11-13",
                        formattedDate = "13 Kasım 2026, Cuma",
                        isToday = true,
                        news = listOf(
                            NewsItem(
                                id = "1",
                                title = "Kızılcık Şerbeti Dizisinde Flaş Gelişme!",
                                summary = "Başarılı dizi kadrosuna yeni bir oyuncu dahil oluyor.",
                                series = "Kızılcık Şerbeti",
                                source = "Dizi Dünyası",
                                publishedAt = "2026-11-13T23:19:14+03:00"
                            )
                        )
                    )
                ),
                availableSeries = listOf("Kızılcık Şerbeti", "Yörük Kızı")
            )
        )
    }
}

@Preview(name = "[Screens] [2] [NewsScreen] [Dark Mode]")
@Composable
fun NewsScreenDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        NewsScreenContent(
            uiState = NewsUiState.Success(
                allDayGroups = listOf(
                    NewsDayGroup(
                        date = "2026-11-13",
                        formattedDate = "13 Kasım 2026, Cuma",
                        isToday = true,
                        news = listOf(
                            NewsItem(
                                id = "1",
                                title = "Kızılcık Şerbeti Dizisinde Flaş Gelişme!",
                                summary = "Başarılı dizi kadrosuna yeni bir oyuncu dahil oluyor.",
                                series = "Kızılcık Şerbeti",
                                source = "Dizi Dünyası",
                                publishedAt = "2026-11-13T23:19:14+03:00"
                            )
                        )
                    )
                ),
                filteredDayGroups = listOf(
                    NewsDayGroup(
                        date = "2026-11-13",
                        formattedDate = "13 Kasım 2026, Cuma",
                        isToday = true,
                        news = listOf(
                            NewsItem(
                                id = "1",
                                title = "Kızılcık Şerbeti Dizisinde Flaş Gelişme!",
                                summary = "Başarılı dizi kadrosuna yeni bir oyuncu dahil oluyor.",
                                series = "Kızılcık Şerbeti",
                                source = "Dizi Dünyası",
                                publishedAt = "2026-11-13T23:19:14+03:00"
                            )
                        )
                    )
                ),
                availableSeries = listOf("Kızılcık Şerbeti", "Yörük Kızı")
            )
        )
    }
}

@Composable
fun NewsComingSoonOverlay(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { /* Consume touch events to prevent background clicks */ }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Icon & Badge
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(text = "✨", fontSize = 18.sp)
                        Text(
                            text = "YAPIM AŞAMASINDA",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Text(
                    text = "📰",
                    fontSize = 48.sp
                )

                Text(
                    text = "Haberler Çok Yakında!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Dizi ve televizyon dünyasından en güncel gelişmeler, özel röportajlar ve gündem haberleri çok yakında burada sizlerle buluşacak.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Preview(name = "[Components] [1] [NewsComingSoonOverlay] [Light Mode]")
@Composable
fun NewsComingSoonOverlayLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        NewsComingSoonOverlay()
    }
}

@Preview(name = "[Components] [2] [NewsComingSoonOverlay] [Dark Mode]")
@Composable
fun NewsComingSoonOverlayDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        NewsComingSoonOverlay()
    }
}
