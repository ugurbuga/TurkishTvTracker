package com.ugurbuga.turkishtvtracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ugurbuga.turkishtvtracker.data.SeriesItem
import com.ugurbuga.turkishtvtracker.domain.DayGroup
import com.ugurbuga.turkishtvtracker.domain.SeriesUiState
import com.ugurbuga.turkishtvtracker.util.AppVerticalScrollbar
import com.ugurbuga.turkishtvtracker.domain.SeriesViewModel
import com.ugurbuga.turkishtvtracker.ui.PreviewConstants
import com.ugurbuga.turkishtvtracker.ui.theme.TvTrackerTheme
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.stringResource
import turkishtvtracker.shared.generated.resources.*

private val seriesItemSaver = Saver<SeriesItem?, String>(
    save = { item -> item?.let { Json.encodeToString(SeriesItem.serializer(), it) } ?: "" },
    restore = { jsonStr -> if (jsonStr.isNotBlank()) Json.decodeFromString(SeriesItem.serializer(), jsonStr) else null }
)

@Composable
fun SeriesScreen(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false,
    onThemeToggle: () -> Unit = {},
    reselectTrigger: Long = 0L,
    viewModel: SeriesViewModel = viewModel { SeriesViewModel() }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedSeries by rememberSaveable(stateSaver = seriesItemSaver) { mutableStateOf<SeriesItem?>(null) }
    val uriHandler = LocalUriHandler.current

    val todayDate = (uiState as? SeriesUiState.Success)?.dayGroups?.firstOrNull { it.isToday }?.date

    LaunchedEffect(reselectTrigger) {
        if (reselectTrigger > 0L) {
            if (selectedSeries != null) {
                selectedSeries = null
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Layer 1: Base Series List Screen (Always kept in composition so listState is 100% preserved)
        SeriesScreenContent(
            uiState = uiState,
            isDarkTheme = isDarkTheme,
            onThemeToggle = onThemeToggle,
            reselectTrigger = reselectTrigger,
            onRetry = { viewModel.loadSeries() },
            onSeriesClick = { series -> selectedSeries = series },
            modifier = Modifier.fillMaxSize()
        )

        // Layer 2: Series Detail Screen (Overlays when selectedSeries != null)
        if (selectedSeries != null) {
            SeriesDetailScreen(
                seriesItem = selectedSeries!!,
                onBackClick = { selectedSeries = null },
                onVideoClick = { videoKey ->
                    runCatching {
                        uriHandler.openUri("https://www.youtube.com/watch?v=$videoKey")
                    }
                },
                todayDate = todayDate,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeriesScreenContent(
    uiState: SeriesUiState,
    isDarkTheme: Boolean = false,
    onThemeToggle: () -> Unit = {},
    reselectTrigger: Long = 0L,
    onRetry: () -> Unit = {},
    onSeriesClick: (SeriesItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Preserve main list state across recompositions/navigation
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    var isGridView by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(reselectTrigger) {
        if (reselectTrigger > 0L) {
            if (listState.firstVisibleItemIndex > 15) {
                listState.scrollToItem(10)
            }
            listState.animateScrollToItem(0)
        }
    }

    val todayDate = (uiState as? SeriesUiState.Success)?.dayGroups?.firstOrNull { it.isToday }?.date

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
                                    text = "TV",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = stringResource(Res.string.series_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = stringResource(Res.string.schedule_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        IconButton(
                            onClick = { isGridView = !isGridView }
                        ) {
                            if (isGridView) {
                                ListViewIcon(color = MaterialTheme.colorScheme.primary)
                            } else {
                                GridViewIcon(color = MaterialTheme.colorScheme.primary)
                            }
                        }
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
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is SeriesUiState.Loading -> {
                    TvTrackerLoadingScreen(modifier = Modifier.fillMaxSize())
                }

                is SeriesUiState.Error -> {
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
                            text = stringResource(Res.string.error_title),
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

                is SeriesUiState.Success -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val screenWidth = maxWidth

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            itemsIndexed(
                                items = state.dayGroups,
                                key = { _, dayGroup -> "day_group_${dayGroup.date}" }
                            ) { _, dayGroup ->
                                val isToday = dayGroup.isToday
                                val isPast = !isToday && todayDate != null && dayGroup.date < todayDate

                                val sectionContainerColor = MaterialTheme.colorScheme.surface

                                val sectionBorder = when {
                                    isToday -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                    isPast -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f))
                                    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                }

                                val minGridWidth = 180.dp
                                val columnsCount = when {
                                    screenWidth >= minGridWidth * 5 -> 5
                                    screenWidth >= minGridWidth * 4 -> 4
                                    screenWidth >= minGridWidth * 3 -> 3
                                    else -> 2
                                }

                                val minListWidth = 340.dp
                                val listColumnsCount = when {
                                    screenWidth >= minListWidth * 3 -> 3
                                    screenWidth >= minListWidth * 2 -> 2
                                    else -> 1
                                }

                                val maxSectionWidth = if (isGridView) {
                                    ((240.dp * columnsCount) + (12.dp * (columnsCount - 1)) + 24.dp).coerceAtMost(PreviewConstants.APP_MAX_CONTENT_WIDTH)
                                } else {
                                    ((480.dp * listColumnsCount) + (10.dp * (listColumnsCount - 1)) + 24.dp).coerceAtMost(PreviewConstants.APP_MAX_CONTENT_WIDTH)
                                }

                                Surface(
                                    modifier = Modifier
                                        .wrapContentWidth(align = Alignment.CenterHorizontally)
                                        .widthIn(max = maxSectionWidth),
                                    shape = RoundedCornerShape(4.dp),
                                    color = sectionContainerColor,
                                    border = sectionBorder,
                                    shadowElevation = 0.dp
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .wrapContentWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        DateHeader(dayGroup = dayGroup)

                                        if (isGridView) {
                                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                dayGroup.series.chunked(columnsCount).forEach { rowSeries ->
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        rowSeries.forEach { seriesItem ->
                                                            Box(
                                                                modifier = Modifier.weight(1f),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                SeriesItemCard(
                                                                    seriesItem = seriesItem,
                                                                    isGridView = true,
                                                                    onClick = { onSeriesClick(seriesItem) }
                                                                )
                                                            }
                                                        }
                                                        if (rowSeries.size < columnsCount) {
                                                            repeat(columnsCount - rowSeries.size) {
                                                                Spacer(modifier = Modifier.weight(1f))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            if (listColumnsCount == 1) {
                                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    dayGroup.series.forEach { seriesItem ->
                                                        SeriesItemCard(
                                                            seriesItem = seriesItem,
                                                            isGridView = false,
                                                            onClick = { onSeriesClick(seriesItem) }
                                                        )
                                                    }
                                                }
                                            } else {
                                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    dayGroup.series.chunked(listColumnsCount).forEach { rowSeries ->
                                                        Row(
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            rowSeries.forEach { seriesItem ->
                                                                Box(
                                                                    modifier = Modifier.weight(1f),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    SeriesItemCard(
                                                                        seriesItem = seriesItem,
                                                                        isGridView = false,
                                                                        onClick = { onSeriesClick(seriesItem) }
                                                                    )
                                                                }
                                                            }
                                                            if (rowSeries.size < listColumnsCount) {
                                                                repeat(listColumnsCount - rowSeries.size) {
                                                                    Spacer(modifier = Modifier.weight(1f))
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

@Composable
fun GridViewIcon(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = modifier.size(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(modifier = Modifier.weight(1f).fillMaxHeight(), color = color, shape = RoundedCornerShape(4.dp)) {}
            Spacer(modifier = Modifier.width(2.dp))
            Surface(modifier = Modifier.weight(1f).fillMaxHeight(), color = color, shape = RoundedCornerShape(4.dp)) {}
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(modifier = Modifier.weight(1f).fillMaxHeight(), color = color, shape = RoundedCornerShape(4.dp)) {}
            Spacer(modifier = Modifier.width(2.dp))
            Surface(modifier = Modifier.weight(1f).fillMaxHeight(), color = color, shape = RoundedCornerShape(4.dp)) {}
        }
    }
}

@Composable
fun ListViewIcon(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = modifier.size(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(modifier = Modifier.fillMaxWidth().weight(1f), color = color, shape = RoundedCornerShape(4.dp)) {}
        Spacer(modifier = Modifier.height(3.dp))
        Surface(modifier = Modifier.fillMaxWidth().weight(1f), color = color, shape = RoundedCornerShape(4.dp)) {}
        Spacer(modifier = Modifier.height(3.dp))
        Surface(modifier = Modifier.fillMaxWidth().weight(1f), color = color, shape = RoundedCornerShape(4.dp)) {}
    }
}

@Preview(name = "[Screens] [1] [SeriesScreen] [Light Mode]")
@Composable
fun SeriesScreenLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        SeriesScreenContent(
            uiState = SeriesUiState.Success(
                dayGroups = listOf(
                    DayGroup(
                        date = "2026-10-09",
                        dayName = "Pazartesi",
                        formattedDate = "9 Kasım 2026, Pazartesi",
                        isToday = true,
                        series = listOf(
                            SeriesItem(
                                name = "Altı Üstü İstanbul",
                                channel = "atv",
                                day = "Pazartesi",
                                date = "2026-11-09",
                                time = "20:00",
                                episode = "20. Bölüm",
                                status = "Yeni Bölüm",
                                channelLogo = "https://"
                            ),
                            SeriesItem(
                                name = "Evlilik Güzeldir",
                                channel = "TRT 1",
                                day = "Pazartesi",
                                date = "2026-11-09",
                                time = "20:00",
                                episode = "10. Bölüm",
                                status = "Bu hafta yok"
                            )
                        )
                    ),
                    DayGroup(
                        date = "2026-10-08",
                        dayName = "Pazartesi",
                        formattedDate = "9 Kasım 2026, Pazartesi",
                        isToday = false,
                        series = listOf(
                            SeriesItem(
                                name = "Altı Üstü İstanbul",
                                channel = "atv",
                                day = "Pazartesi",
                                date = "2026-11-09",
                                time = "20:00",
                                episode = "20. Bölüm",
                                status = "Yeni Bölüm",
                                channelLogo = "https://"
                            ),
                            SeriesItem(
                                name = "Evlilik Güzeldir",
                                channel = "TRT 1",
                                day = "Pazartesi",
                                date = "2026-11-09",
                                time = "20:00",
                                episode = "10. Bölüm",
                                status = "Bu hafta yok"
                            )
                        )
                    )
                ),
                initialScrollIndex = 0
            ),
            onRetry = {},
            onSeriesClick = {}
        )
    }
}

@Preview(name = "[Screens] [2] [SeriesScreen] [Dark Mode]")
@Composable
fun SeriesScreenDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        SeriesScreenContent(
            uiState = SeriesUiState.Success(
                dayGroups = listOf(
                    DayGroup(
                        date = "2026-10-07",
                        dayName = "Pazartesi",
                        formattedDate = "9 Kasım 2026, Pazartesi",
                        isToday = true,
                        series = listOf(
                            SeriesItem(
                                name = "Altı Üstü İstanbul",
                                channel = "atv",
                                day = "Pazartesi",
                                date = "2026-11-09",
                                time = "20:00",
                                episode = "20. Bölüm",
                                status = "Yeni Bölüm"
                            )
                        )
                    ),
                    DayGroup(
                        date = "2026-10-06",
                        dayName = "Pazartesi",
                        formattedDate = "9 Kasım 2026, Pazartesi",
                        isToday = false,
                        series = listOf(
                            SeriesItem(
                                name = "Altı Üstü İstanbul",
                                channel = "atv",
                                day = "Pazartesi",
                                date = "2026-11-09",
                                time = "20:00",
                                episode = "20. Bölüm",
                                status = "Yeni Bölüm"
                            )
                        )
                    )
                ),
                initialScrollIndex = 0
            ),
            onRetry = {},
            onSeriesClick = {}
        )
    }
}

@Preview(name = "[Screens] [3] [SeriesScreen] [Wide Screen Light]")
@Composable
fun SeriesScreenWideLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        SeriesScreenContent(
            uiState = SeriesUiState.Success(
                dayGroups = listOf(
                    DayGroup(
                        date = "2026-12-14",
                        dayName = "Pazartesi",
                        formattedDate = "14 Aralık 2026, Pazartesi",
                        isToday = true,
                        series = listOf(
                            SeriesItem(
                                name = "Altı Üstü İstanbul",
                                channel = "atv",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "25. Bölüm",
                                status = "Yeni Bölüm"
                            ),
                            SeriesItem(
                                name = "Uzak Şehir",
                                channel = "Kanal D",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "77. Bölüm",
                                status = "Yeni Bölüm"
                            ),
                            SeriesItem(
                                name = "Evlilik Güzeldir",
                                channel = "TRT 1",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "14. Bölüm",
                                status = "Yeni Bölüm"
                            )
                        )
                    )
                ),
                initialScrollIndex = 0
            ),
            onRetry = {},
            onSeriesClick = {}
        )
    }
}

@Preview(name = "[Screens] [4] [SeriesScreen] [Wide Screen Dark]")
@Composable
fun SeriesScreenWideDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        SeriesScreenContent(
            uiState = SeriesUiState.Success(
                dayGroups = listOf(
                    DayGroup(
                        date = "2026-12-14",
                        dayName = "Pazartesi",
                        formattedDate = "14 Aralık 2026, Pazartesi",
                        isToday = true,
                        series = listOf(
                            SeriesItem(
                                name = "Altı Üstü İstanbul",
                                channel = "atv",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "25. Bölüm",
                                status = "Yeni Bölüm"
                            ),
                            SeriesItem(
                                name = "Uzak Şehir",
                                channel = "Kanal D",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "77. Bölüm",
                                status = "Yeni Bölüm"
                            ),
                            SeriesItem(
                                name = "Evlilik Güzeldir",
                                channel = "TRT 1",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "14. Bölüm",
                                status = "Yeni Bölüm"
                            )
                        )
                    )
                ),
                initialScrollIndex = 0
            ),
            onRetry = {},
            onSeriesClick = {}
        )
    }
}

@Preview(
    name = "[Screens] [5] [SeriesScreen] [Web Browser 2440x900 Light]",
    device = PreviewConstants.WEB_BROWSER_SPEC
)
@Composable
fun SeriesScreenWebBrowserLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        SeriesScreenContent(
            uiState = SeriesUiState.Success(
                dayGroups = listOf(
                    DayGroup(
                        date = "2026-12-14",
                        dayName = "Pazartesi",
                        formattedDate = "14 Aralık 2026, Pazartesi",
                        isToday = true,
                        series = listOf(
                            SeriesItem(
                                name = "Altı Üstü İstanbul",
                                channel = "atv",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "25. Bölüm",
                                status = "Yeni Bölüm"
                            ),
                            SeriesItem(
                                name = "Uzak Şehir",
                                channel = "Kanal D",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "77. Bölüm",
                                status = "Yeni Bölüm"
                            ),
                            SeriesItem(
                                name = "Evlilik Güzeldir",
                                channel = "TRT 1",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "14. Bölüm",
                                status = "Yeni Bölüm"
                            ),
                            SeriesItem(
                                name = "Kızılcık Şerbeti",
                                channel = "Show TV",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "80. Bölüm",
                                status = "Yeni Bölüm"
                            )
                        )
                    )
                ),
                initialScrollIndex = 0
            ),
            onRetry = {},
            onSeriesClick = {}
        )
    }
}

@Preview(
    name = "[Screens] [6] [SeriesScreen] [Web Browser 2440x900 Dark]",
    device = PreviewConstants.WEB_BROWSER_SPEC
)
@Composable
fun SeriesScreenWebBrowserDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        SeriesScreenContent(
            uiState = SeriesUiState.Success(
                dayGroups = listOf(
                    DayGroup(
                        date = "2026-12-14",
                        dayName = "Pazartesi",
                        formattedDate = "14 Aralık 2026, Pazartesi",
                        isToday = true,
                        series = listOf(
                            SeriesItem(
                                name = "Altı Üstü İstanbul",
                                channel = "atv",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "25. Bölüm",
                                status = "Yeni Bölüm"
                            ),
                            SeriesItem(
                                name = "Uzak Şehir",
                                channel = "Kanal D",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "77. Bölüm",
                                status = "Yeni Bölüm"
                            ),
                            SeriesItem(
                                name = "Evlilik Güzeldir",
                                channel = "TRT 1",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "14. Bölüm",
                                status = "Yeni Bölüm"
                            ),
                            SeriesItem(
                                name = "Kızılcık Şerbeti",
                                channel = "Show TV",
                                day = "Pazartesi",
                                date = "2026-12-14",
                                time = "20:00",
                                episode = "80. Bölüm",
                                status = "Yeni Bölüm"
                            )
                        )
                    )
                ),
                initialScrollIndex = 0
            ),
            onRetry = {},
            onSeriesClick = {}
        )
    }
}
