package com.ugurbuga.turkishtvtracker.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ugurbuga.turkishtvtracker.data.SeriesItem
import com.ugurbuga.turkishtvtracker.data.SeriesRepository
import com.ugurbuga.turkishtvtracker.data.TvSeriesDetail
import com.ugurbuga.turkishtvtracker.data.YoutubeVideoItem
import com.ugurbuga.turkishtvtracker.ui.theme.TvTrackerTheme
import com.ugurbuga.turkishtvtracker.util.BackHandler
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.jetbrains.compose.resources.stringResource
import turkishtvtracker.shared.generated.resources.Res
import turkishtvtracker.shared.generated.resources.back
import turkishtvtracker.shared.generated.resources.cast
import turkishtvtracker.shared.generated.resources.director
import turkishtvtracker.shared.generated.resources.production_company
import turkishtvtracker.shared.generated.resources.season_format
import turkishtvtracker.shared.generated.resources.synopsis
import turkishtvtracker.shared.generated.resources.videos_and_trailers
import turkishtvtracker.shared.generated.resources.watch_live
import turkishtvtracker.shared.generated.resources.writers

@Composable
fun SeriesDetailScreen(
    seriesItem: SeriesItem,
    onBackClick: () -> Unit,
    onVideoClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    todayDate: String? = null,
    repository: SeriesRepository = remember { SeriesRepository() }
) {
    BackHandler {
        onBackClick()
    }

    val uriHandler = LocalUriHandler.current

    // Save vertical detail list state and horizontal videos list state across recompositions/navigation
    val listState =
        rememberSaveable(seriesItem.name, saver = LazyListState.Saver) { LazyListState() }
    val videosLazyRowState =
        rememberSaveable(seriesItem.name, saver = LazyListState.Saver) { LazyListState() }

    var seriesDetail by remember { mutableStateOf<TvSeriesDetail?>(null) }
    var videos by remember { mutableStateOf<List<YoutubeVideoItem>>(emptyList()) }
    var isDataLoading by remember { mutableStateOf(true) }

    LaunchedEffect(seriesItem.name) {
        isDataLoading = true
        coroutineScope {
            val detailDeferred = async { repository.fetchSeriesDetail(seriesItem.name) }
            val videosDeferred = async { repository.fetchYoutubeVideos(seriesItem.name) }

            seriesDetail = detailDeferred.await()
            videos = videosDeferred.await()
        }
        isDataLoading = false
    }

    var toolbarHeightPx by remember { mutableStateOf(0f) }
    val density = LocalDensity.current
    val defaultToolbarHeightPx = with(density) { 96.dp.toPx() }

    val isToolbarVisible by remember {
        derivedStateOf {
            val actualToolbarHeight =
                if (toolbarHeightPx > 0f) toolbarHeightPx else defaultToolbarHeightPx
            if (listState.firstVisibleItemIndex > 1) {
                true
            } else if (listState.firstVisibleItemIndex == 1) {
                true
            } else {
                val headerItem = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == 0 }
                if (headerItem != null) {
                    val headerBottom = (headerItem.offset + headerItem.size).toFloat()
                    headerBottom <= actualToolbarHeight
                } else {
                    false
                }
            }
        }
    }

    val toolbarAlpha by animateFloatAsState(
        targetValue = if (isToolbarVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 150)
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header Backdrop Cover Image (Clean - No Overlay)
                item {
                    val rawLandscape = seriesDetail?.landscapePath?.takeIf { it.isNotBlank() }
                        ?: seriesItem.landscapePath?.takeIf { it.isNotBlank() }
                    val imageUrl = rawLandscape?.let { SeriesRepository.formatFullUrl(it) }

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (!imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = seriesItem.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            TvPlaceholderIcon(modifier = Modifier.fillMaxSize())
                        }
                    }
                }

                // Series Name & Header Info Below Image
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            modifier = Modifier.alpha(1f - toolbarAlpha),
                            text = seriesItem.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        // Channel Logo & Channel Name
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val logoUrl = seriesItem.channelLogo?.takeIf {
                                it.startsWith("http://") || it.startsWith("https://")
                            }
                            if (logoUrl != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(4.dp),
                                    shadowElevation = 2.dp
                                ) {
                                    AsyncImage(
                                        model = logoUrl,
                                        contentDescription = seriesItem.channel,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .padding(4.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = seriesItem.channel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                seriesItem.day?.let { day ->
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Badges Area (Strict 2-Row Layout)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Row 1: Genre & Season Count
                            if (seriesDetail?.genre != null || seriesDetail?.seasonCount != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    seriesDetail?.genre?.let { genre ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = genre,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(
                                                    horizontal = 10.dp,
                                                    vertical = 5.dp
                                                )
                                            )
                                        }
                                    }

                                    seriesDetail?.seasonCount?.let { count ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    Res.string.season_format,
                                                    count
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(
                                                    horizontal = 10.dp,
                                                    vertical = 5.dp
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            // Row 2: Air Time & Status Badge
                            if (seriesItem.time != null || seriesItem.status != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    seriesItem.time?.let { time ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "⏰ $time",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(
                                                    horizontal = 10.dp,
                                                    vertical = 5.dp
                                                )
                                            )
                                        }
                                    }

                                    seriesItem.status?.let { status ->
                                        val (statusBg, statusFg) = getStatusColors(status)

                                        Surface(
                                            color = statusBg,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = status,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = statusFg,
                                                modifier = Modifier.padding(
                                                    horizontal = 10.dp,
                                                    vertical = 5.dp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Live Stream Button (Visible ONLY on broadcast date after air time)
                        val liveUrl = seriesItem.liveUrl?.takeIf { it.isNotBlank() }
                            ?: seriesItem.url?.takeIf { it.isNotBlank() }

                        val isLiveNow = remember(seriesItem.date, seriesItem.time, todayDate) {
                            runCatching {
                                val todayLocalDate =
                                    com.ugurbuga.turkishtvtracker.util.getTodayLocalDate()
                                val currentToday = todayDate ?: todayLocalDate.toString()
                                val currentTime =
                                    com.ugurbuga.turkishtvtracker.util.getCurrentLocalTimeString()

                                val isToday =
                                    seriesItem.date.isBlank() || seriesItem.date == currentToday
                                val isAirTimeReached =
                                    seriesItem.time.isNullOrBlank() || currentTime >= seriesItem.time
                                isToday && isAirTimeReached
                            }.getOrDefault(true)
                        }

                        if (liveUrl != null && isLiveNow) {
                            Button(
                                onClick = { uriHandler.openUri(liveUrl) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(
                                    text = stringResource(Res.string.watch_live),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }

                // Loading Screen centered directly below the header info while details are fetching
                if (isDataLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TvTrackerLoadingScreen(modifier = Modifier.fillMaxSize())
                        }
                    }
                }

                // Synopsis (Özet) Section with ExpandableOverviewText (Max 5 lines)
                seriesDetail?.synopsis?.takeIf { it.isNotBlank() }?.let { synopsisText ->
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.synopsis),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            ExpandableOverviewText(
                                text = synopsisText,
                                maxLines = 5
                            )
                        }
                    }
                }

                // Production & Crew Metadata
                seriesDetail?.let { detail ->
                    if (!detail.productionCompany.isNullOrBlank() || detail.director.isNotEmpty() || detail.writers.isNotEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                detail.productionCompany?.takeIf { it.isNotBlank() }
                                    ?.let { company ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = stringResource(Res.string.production_company) + ":",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = company,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                if (detail.director.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = stringResource(Res.string.director) + ":",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = detail.director.joinToString(", "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (detail.writers.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = stringResource(Res.string.writers) + ":",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = detail.writers.joinToString(", "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Cast Section (Oyuncular)
                seriesDetail?.cast?.takeIf { it.isNotEmpty() }?.let { castList ->
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(Res.string.cast),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(castList) { castItem ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.width(130.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = castItem.actor,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            castItem.character?.takeIf { it.isNotBlank() }
                                                ?.let { character ->
                                                    Text(
                                                        text = character,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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

                // YouTube Trailers & Clips Section
                if (videos.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(Res.string.videos_and_trailers),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )

                            LazyRow(
                                state = videosLazyRowState,
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(videos) { video ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier
                                            .width(220.dp)
                                            .clickable {
                                                val videoUrl = video.url
                                                    ?: "https://www.youtube.com/watch?v=${video.videoId}"
                                                uriHandler.openUri(videoUrl)
                                                onVideoClick(videoUrl)
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(130.dp)
                                        ) {
                                            if (!video.thumbnail.isNullOrBlank()) {
                                                AsyncImage(
                                                    model = video.thumbnail,
                                                    contentDescription = video.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }

                                            // Gradient overlay
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                Color.Transparent,
                                                                Color.Black.copy(alpha = 0.85f)
                                                            ),
                                                            startY = 40f
                                                        )
                                                    )
                                            )

                                            // Play Icon in Center
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color.Red.copy(alpha = 0.9f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "▶",
                                                    color = Color.White,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            // Video Title at bottom
                                            Text(
                                                text = video.title,
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Top Animated Toolbar with Back Button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .onGloballyPositioned { coordinates ->
                        toolbarHeightPx = coordinates.size.height.toFloat()
                    },
                color = MaterialTheme.colorScheme.background.copy(alpha = toolbarAlpha)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val isDark = isSystemInDarkTheme()
                    val backBtnTint = if (isDark) Color.White else Color.Black
                    val backBtnBg = if (isDark) {
                        Color.Black.copy(alpha = if (toolbarAlpha > 0.5f) 0.5f else 0.65f)
                    } else {
                        Color.White.copy(alpha = if (toolbarAlpha > 0.5f) 0.9f else 0.85f)
                    }

                    // Back Button with Centered Material Icon
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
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

                    // Series Title (Appears when content title scrolls into toolbar area)
                    Text(
                        text = seriesItem.name,
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 48.dp)
                            .align(Alignment.Center)
                            .alpha(toolbarAlpha)
                    )
                }
            }
        }
    }
}

@Composable
fun SeriesDetailSkeletonLoading(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition()
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header Image Skeleton Box with Centered Animated Loader
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        TvTrackerLoadingScreen(modifier = Modifier.fillMaxSize())
                    }
                }

                // Series Title & Channel Skeleton Area
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Title Skeleton Bar
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(0.65f)
                                .height(32.dp),
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = shimmerAlpha)
                        ) {}

                        // Channel Skeleton Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = shimmerAlpha)
                            ) {}

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    modifier = Modifier
                                        .width(120.dp)
                                        .height(16.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                        alpha = shimmerAlpha
                                    )
                                ) {}
                                Surface(
                                    modifier = Modifier
                                        .width(70.dp)
                                        .height(12.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                        alpha = shimmerAlpha
                                    )
                                ) {}
                            }
                        }

                        // Badges Skeleton Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .width(90.dp)
                                    .height(26.dp),
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = shimmerAlpha)
                            ) {}
                            Surface(
                                modifier = Modifier
                                    .width(80.dp)
                                    .height(26.dp),
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = shimmerAlpha)
                            ) {}
                        }
                    }
                }

                // Overview Section Skeleton
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .width(80.dp)
                                .height(18.dp),
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = shimmerAlpha)
                        ) {}
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp),
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = shimmerAlpha)
                        ) {}
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(14.dp),
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = shimmerAlpha)
                        ) {}
                    }
                }
            }

            // Top Back Button over skeleton
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                val isDark = isSystemInDarkTheme()
                val backBtnTint = if (isDark) Color.White else Color.Black
                val backBtnBg =
                    if (isDark) Color.Black.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.85f)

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
            }
        }
    }
}

@Preview(name = "[Screens] [1] [SeriesDetailScreen] [Light Mode]")
@Composable
fun SeriesDetailScreenLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        SeriesDetailScreen(
            seriesItem = SeriesItem(
                name = "Kızılcık Şerbeti",
                channel = "Show TV",
                day = "Cuma",
                date = "2026-11-13",
                time = "20:00",
                episode = "146. Bölüm",
                status = "Yeni Bölüm",
                liveUrl = "https://www.showtv.com.tr/canli-yayin"
            ),
            onBackClick = {}
        )
    }
}

@Preview(name = "[Screens] [2] [SeriesDetailScreen] [Dark Mode]")
@Composable
fun SeriesDetailScreenDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        SeriesDetailScreen(
            seriesItem = SeriesItem(
                name = "Kızılcık Şerbeti",
                channel = "Show TV",
                day = "Cuma",
                date = "2026-11-13",
                time = "20:00",
                episode = "146. Bölüm",
                status = "Yeni Bölüm",
                liveUrl = "https://www.showtv.com.tr/canli-yayin"
            ),
            onBackClick = {}
        )
    }
}

@Preview(
    name = "[Screens] [3] [SeriesDetailScreen] [Web Browser 2440x900 Light]",
    device = PreviewConstants.WEB_BROWSER_SPEC
)
@Composable
fun SeriesDetailScreenWebBrowserLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        SeriesDetailScreen(
            seriesItem = SeriesItem(
                name = "Kızılcık Şerbeti",
                channel = "Show TV",
                day = "Cuma",
                date = "2026-11-13",
                time = "20:00",
                episode = "146. Bölüm",
                status = "Yeni Bölüm",
                liveUrl = "https://www.showtv.com.tr/canli-yayin"
            ),
            onBackClick = {}
        )
    }
}

@Preview(
    name = "[Screens] [4] [SeriesDetailScreen] [Web Browser 2440x900 Dark]",
    device = PreviewConstants.WEB_BROWSER_SPEC
)
@Composable
fun SeriesDetailScreenWebBrowserDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        SeriesDetailScreen(
            seriesItem = SeriesItem(
                name = "Kızılcık Şerbeti",
                channel = "Show TV",
                day = "Cuma",
                date = "2026-11-13",
                time = "20:00",
                episode = "146. Bölüm",
                status = "Yeni Bölüm",
                liveUrl = "https://www.showtv.com.tr/canli-yayin"
            ),
            onBackClick = {}
        )
    }
}
