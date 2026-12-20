package com.ugurbuga.turkishtvtracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsSystemDaydream
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ugurbuga.turkishtvtracker.domain.AppTabId
import com.ugurbuga.turkishtvtracker.domain.ThemeOption
import com.ugurbuga.turkishtvtracker.domain.UserSettings
import com.ugurbuga.turkishtvtracker.ui.theme.TvTrackerTheme
import com.ugurbuga.turkishtvtracker.util.isDebug
import org.jetbrains.compose.resources.stringResource
import turkishtvtracker.shared.generated.resources.Res
import turkishtvtracker.shared.generated.resources.developer_options
import turkishtvtracker.shared.generated.resources.initial_tab_selection
import turkishtvtracker.shared.generated.resources.nav_news
import turkishtvtracker.shared.generated.resources.nav_ratings
import turkishtvtracker.shared.generated.resources.nav_schedule
import turkishtvtracker.shared.generated.resources.nav_settings
import turkishtvtracker.shared.generated.resources.network_inspector
import turkishtvtracker.shared.generated.resources.network_inspector_subtitle
import turkishtvtracker.shared.generated.resources.open_network_inspector
import turkishtvtracker.shared.generated.resources.open_previo_catalog
import turkishtvtracker.shared.generated.resources.previo_catalog
import turkishtvtracker.shared.generated.resources.previo_catalog_subtitle
import turkishtvtracker.shared.generated.resources.reset_defaults
import turkishtvtracker.shared.generated.resources.settings_badge
import turkishtvtracker.shared.generated.resources.settings_subtitle
import turkishtvtracker.shared.generated.resources.settings_title
import turkishtvtracker.shared.generated.resources.tab_order_selection
import turkishtvtracker.shared.generated.resources.theme_dark
import turkishtvtracker.shared.generated.resources.theme_dark_subtitle
import turkishtvtracker.shared.generated.resources.theme_light
import turkishtvtracker.shared.generated.resources.theme_light_subtitle
import turkishtvtracker.shared.generated.resources.theme_selection
import turkishtvtracker.shared.generated.resources.theme_system
import turkishtvtracker.shared.generated.resources.theme_system_subtitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userSettings: UserSettings,
    isDarkTheme: Boolean = false,
    onThemeToggle: () -> Unit = {},
    reselectTrigger: Long = 0L,
    onThemeSelect: (ThemeOption) -> Unit,
    onInitialTabSelect: (AppTabId) -> Unit,
    onMoveTabUp: (AppTabId) -> Unit = {},
    onMoveTabDown: (AppTabId) -> Unit = {},
    onReorderTabs: (List<AppTabId>) -> Unit = {},
    onResetDefaults: () -> Unit,
    onOpenNetworkInspector: () -> Unit = {},
    onOpenPrevioCatalog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var draggingTabId by remember { mutableStateOf<AppTabId?>(null) }
    val scrollState = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }

    LaunchedEffect(reselectTrigger) {
        if (reselectTrigger > 0L) {
            scrollState.animateScrollTo(0)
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
                actions = {
                    IconButton(onClick = onResetDefaults) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(Res.string.reset_defaults),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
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
                                    text = stringResource(Res.string.settings_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = stringResource(Res.string.settings_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = stringResource(Res.string.settings_subtitle),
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
                // 1. Theme Selection Section (Centered Logo + 2 Lines Cards)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(Res.string.theme_selection),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CenteredOptionCard(
                            icon = Icons.Filled.SettingsSystemDaydream,
                            title = stringResource(Res.string.theme_system),
                            subtitle = stringResource(Res.string.theme_system_subtitle),
                            isSelected = userSettings.themeOption == ThemeOption.SYSTEM,
                            onClick = { onThemeSelect(ThemeOption.SYSTEM) },
                            modifier = Modifier.weight(1f)
                        )

                        CenteredOptionCard(
                            icon = Icons.Filled.LightMode,
                            title = stringResource(Res.string.theme_light),
                            subtitle = stringResource(Res.string.theme_light_subtitle),
                            isSelected = userSettings.themeOption == ThemeOption.LIGHT,
                            onClick = { onThemeSelect(ThemeOption.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )

                        CenteredOptionCard(
                            icon = Icons.Filled.DarkMode,
                            title = stringResource(Res.string.theme_dark),
                            subtitle = stringResource(Res.string.theme_dark_subtitle),
                            isSelected = userSettings.themeOption == ThemeOption.DARK,
                            onClick = { onThemeSelect(ThemeOption.DARK) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Tab Order & Initial Tab Combined Section (Dual Header + Reorderable List with Checkmark)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(Res.string.tab_order_selection),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(Res.string.initial_tab_selection),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        shadowElevation = 1.dp
                    ) {
                        ReorderableTabList(
                            tabOrder = userSettings.tabOrder,
                            initialTab = userSettings.initialTab,
                            draggingTabId = draggingTabId,
                            onDragStart = { tabId -> draggingTabId = tabId },
                            onDragEnd = { draggingTabId = null },
                            onReorderTabs = onReorderTabs,
                            onInitialTabSelect = onInitialTabSelect
                        )
                    }
                }

                // 3. Developer Options / Network Inspector Section (Debug Only)
                if (isDebug()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(Res.string.developer_options),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenNetworkInspector),
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            ),
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.BugReport,
                                                contentDescription = stringResource(Res.string.network_inspector),
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = stringResource(Res.string.network_inspector),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(Res.string.network_inspector_subtitle),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onOpenNetworkInspector,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier
                                        .padding(start = 8.dp)
                                        .size(38.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = stringResource(Res.string.open_network_inspector),
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Previo Component Catalog Card
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenPrevioCatalog),
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            ),
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.GridView,
                                                contentDescription = stringResource(Res.string.previo_catalog),
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = stringResource(Res.string.previo_catalog),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(Res.string.previo_catalog_subtitle),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onOpenPrevioCatalog,
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier
                                        .padding(start = 8.dp)
                                        .size(38.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = stringResource(Res.string.open_previo_catalog),
                                            tint = MaterialTheme.colorScheme.onSecondary,
                                            modifier = Modifier.size(20.dp)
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

@Composable
fun CenteredOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = MaterialTheme.colorScheme.surface
    val borderColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = 0.5f
        )
    val contentColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = modifier
            .height(115.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(4.dp),
        color = containerColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Centered Logo / Icon Container
                Surface(
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Line 1: Title
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Line 2: Subtitle / Description
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Selected Checkmark Badge
            if (isSelected) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ReorderableTabList(
    tabOrder: List<AppTabId>,
    initialTab: AppTabId,
    draggingTabId: AppTabId?,
    onDragStart: (AppTabId) -> Unit,
    onDragEnd: () -> Unit,
    onReorderTabs: (List<AppTabId>) -> Unit,
    onInitialTabSelect: (AppTabId) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var localTabOrder by remember(tabOrder) { mutableStateOf(tabOrder) }
    var dragVisualOffsetY by remember { mutableFloatStateOf(0f) }
    var itemHeightPx by remember { mutableFloatStateOf(with(density) { 56.dp.toPx() }) }
    val spacingPx = with(density) { 8.dp.toPx() }
    val slotHeightPx = itemHeightPx + spacingPx

    // Keep latest references for callbacks
    val currentTabOrder by rememberUpdatedState(localTabOrder)
    val currentOnReorderTabs by rememberUpdatedState(onReorderTabs)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    LaunchedEffect(tabOrder) {
        if (draggingTabId == null) {
            localTabOrder = tabOrder
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val currentOrder = localTabOrder
        currentOrder.forEachIndexed { index, tabId ->
            key(tabId) {
                val isBeingDragged = draggingTabId == tabId
                val isInitialTab = tabId == initialTab

                ReorderableTabCard(
                    index = index,
                    tabId = tabId,
                    isInitialTab = isInitialTab,
                    isBeingDragged = isBeingDragged,
                    dragOffsetY = if (isBeingDragged) dragVisualOffsetY else 0f,
                    onInitialTabSelect = { onInitialTabSelect(tabId) },
                    onDragStart = {
                        currentOnDragStart(tabId)
                        dragVisualOffsetY = 0f
                    },
                    onDragDelta = { deltaY ->
                        dragVisualOffsetY += deltaY

                        val currentPos = currentTabOrder.indexOf(tabId)
                        if (currentPos != -1 && slotHeightPx > 0) {
                            val threshold = slotHeightPx * 0.5f

                            if (dragVisualOffsetY > threshold && currentPos < currentTabOrder.size - 1) {
                                // Swap down
                                val targetPos = currentPos + 1
                                val updatedList = currentTabOrder.toMutableList()
                                val item = updatedList.removeAt(currentPos)
                                updatedList.add(targetPos, item)
                                localTabOrder = updatedList
                                dragVisualOffsetY -= slotHeightPx
                                currentOnReorderTabs(updatedList)
                            } else if (dragVisualOffsetY < -threshold && currentPos > 0) {
                                // Swap up
                                val targetPos = currentPos - 1
                                val updatedList = currentTabOrder.toMutableList()
                                val item = updatedList.removeAt(currentPos)
                                updatedList.add(targetPos, item)
                                localTabOrder = updatedList
                                dragVisualOffsetY += slotHeightPx
                                currentOnReorderTabs(updatedList)
                            }
                        }
                    },
                    onDragEnd = {
                        val finalOrder = currentTabOrder
                        dragVisualOffsetY = 0f
                        currentOnDragEnd()
                        currentOnReorderTabs(finalOrder)
                    },
                    onPositioned = { heightPx ->
                        if (heightPx > 0) {
                            itemHeightPx = heightPx
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ReorderableTabCard(
    index: Int,
    tabId: AppTabId,
    isInitialTab: Boolean = false,
    isBeingDragged: Boolean = false,
    dragOffsetY: Float = 0f,
    onInitialTabSelect: () -> Unit = {},
    onDragStart: () -> Unit = {},
    onDragDelta: (Float) -> Unit = {},
    onDragEnd: () -> Unit = {},
    onPositioned: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val (icon, labelRes) = when (tabId) {
        AppTabId.SCHEDULE -> Icons.Filled.CalendarMonth to Res.string.nav_schedule
        AppTabId.NEWS -> Icons.Filled.Newspaper to Res.string.nav_news
        AppTabId.RATINGS -> Icons.Filled.Leaderboard to Res.string.nav_ratings
        AppTabId.SETTINGS -> Icons.Filled.Settings to Res.string.nav_settings
    }

    val cardColor =
        if (isBeingDragged) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val borderColor =
        if (isBeingDragged) MaterialTheme.colorScheme.primary else if (isInitialTab) MaterialTheme.colorScheme.primary.copy(
            alpha = 0.5f
        ) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)

    Surface(
        color = cardColor,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(if (isBeingDragged || isInitialTab) 2.dp else 1.dp, borderColor),
        shadowElevation = if (isBeingDragged) 8.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isBeingDragged) 10f else 0f)
            .graphicsLayer {
                translationY = if (isBeingDragged) dragOffsetY else 0f
            }
            .onGloballyPositioned { coordinates ->
                onPositioned(coordinates.size.height.toFloat())
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Drag Handle Touch Area with detectDragGestures
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .pointerInput(tabId) {
                            detectDragGestures(
                                onDragStart = { _ ->
                                    onDragStart()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragDelta(dragAmount.y)
                                },
                                onDragEnd = {
                                    onDragEnd()
                                },
                                onDragCancel = {
                                    onDragEnd()
                                }
                            )
                        }
                ) {
                    Icon(
                        imageVector = Icons.Filled.DragHandle,
                        contentDescription = "Drag Handle",
                        tint = if (isBeingDragged) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(
                            alpha = 0.8f
                        ),
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Icon & Label
                Icon(
                    imageVector = icon,
                    contentDescription = stringResource(labelRes),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )

                Text(
                    text = "${index + 1}. " + stringResource(labelRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isBeingDragged) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            }

            // Right Action: Checkmark Button for Setting Initial Tab
            Surface(
                onClick = onInitialTabSelect,
                color = if (isInitialTab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(
                    1.dp,
                    if (isInitialTab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
                        alpha = 0.5f
                    )
                ),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Açılış Sekmesi Yap",
                        tint = if (isInitialTab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = 0.4f
                        ),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "[Screens] [1] [SettingsScreen] [Light Mode]")
@Composable
fun SettingsScreenLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        SettingsScreen(
            userSettings = UserSettings(),
            onThemeSelect = {},
            onInitialTabSelect = {},
            onMoveTabUp = {},
            onMoveTabDown = {},
            onReorderTabs = {},
            onResetDefaults = {}
        )
    }
}

@Preview(name = "[Screens] [2] [SettingsScreen] [Dark Mode]")
@Composable
fun SettingsScreenDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        SettingsScreen(
            userSettings = UserSettings(),
            onThemeSelect = {},
            onInitialTabSelect = {},
            onMoveTabUp = {},
            onMoveTabDown = {},
            onReorderTabs = {},
            onResetDefaults = {}
        )
    }
}

@Preview(
    name = "[Screens] [3] [SettingsScreen] [Web Browser 2440x900 Light]",
    device = PreviewConstants.WEB_BROWSER_SPEC
)
@Composable
fun SettingsScreenWebBrowserLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        SettingsScreen(
            userSettings = UserSettings(),
            onThemeSelect = {},
            onInitialTabSelect = {},
            onMoveTabUp = {},
            onMoveTabDown = {},
            onReorderTabs = {},
            onResetDefaults = {}
        )
    }
}

@Preview(
    name = "[Screens] [4] [SettingsScreen] [Web Browser 2440x900 Dark]",
    device = PreviewConstants.WEB_BROWSER_SPEC
)
@Composable
fun SettingsScreenWebBrowserDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        SettingsScreen(
            userSettings = UserSettings(),
            onThemeSelect = {},
            onInitialTabSelect = {},
            onMoveTabUp = {},
            onMoveTabDown = {},
            onReorderTabs = {},
            onResetDefaults = {}
        )
    }
}
