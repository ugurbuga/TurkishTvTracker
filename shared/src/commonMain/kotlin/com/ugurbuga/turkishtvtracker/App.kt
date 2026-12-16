package com.ugurbuga.turkishtvtracker

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.svg.SvgDecoder
import com.ugurbuga.inspecto.Inspecto
import com.ugurbuga.inspecto.InspectoOverlay
import com.ugurbuga.previo.runtime.Previo
import com.ugurbuga.previo.runtime.PrevioConfig
import com.ugurbuga.previo.runtime.PrevioOverlay
import com.ugurbuga.turkishtvtracker.domain.AppTabId
import com.ugurbuga.turkishtvtracker.domain.SettingsViewModel
import com.ugurbuga.turkishtvtracker.domain.ThemeOption
import com.ugurbuga.turkishtvtracker.ui.NewsScreen
import com.ugurbuga.turkishtvtracker.ui.RatingsScreen
import com.ugurbuga.turkishtvtracker.ui.SeriesScreen
import com.ugurbuga.turkishtvtracker.ui.SettingsScreen
import com.ugurbuga.turkishtvtracker.ui.theme.DarkColorScheme
import com.ugurbuga.turkishtvtracker.ui.theme.LightColorScheme
import com.ugurbuga.turkishtvtracker.ui.theme.TvTrackerTheme
import com.ugurbuga.turkishtvtracker.ui.theme.rememberTvTrackerTypography
import com.ugurbuga.turkishtvtracker.util.RegisterShakeDetector
import com.ugurbuga.turkishtvtracker.util.isDebug
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.stringResource
import turkishtvtracker.shared.generated.resources.Res
import turkishtvtracker.shared.generated.resources.nav_news
import turkishtvtracker.shared.generated.resources.nav_ratings
import turkishtvtracker.shared.generated.resources.nav_schedule
import turkishtvtracker.shared.generated.resources.nav_settings
import turkishtvtracker.shared.generated.resources.plus_jakarta_sans

@Composable
fun App(
    settingsViewModel: SettingsViewModel = viewModel { SettingsViewModel() }
) {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
    }

    val userSettings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()

    val isDarkTheme = when (userSettings.themeOption) {
        ThemeOption.SYSTEM -> systemDark
        ThemeOption.LIGHT -> false
        ThemeOption.DARK -> true
    }

    var currentTab by rememberSaveable { mutableStateOf(userSettings.initialTab) }
    var reselectTriggers by remember { mutableStateOf(mapOf<AppTabId, Long>()) }

    val saveableStateHolder = rememberSaveableStateHolder()

    if (isDebug()) {
        RegisterShakeDetector {
            Inspecto.launch()
        }
    }

    val typography = rememberTvTrackerTypography()
    val colorScheme = if (isDarkTheme) DarkColorScheme else LightColorScheme

    val appFontFamily = FontFamily(Font(Res.font.plus_jakarta_sans))

    TvTrackerTheme(darkTheme = isDarkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val isWideScreen = maxWidth > 600.dp
                val appModifier = if (isWideScreen) {
                    val targetWidth = (maxHeight * (9f / 16f)).coerceAtMost(540.dp)
                    Modifier
                        .width(targetWidth)
                        .fillMaxHeight()
                        .padding(vertical = 16.dp)
                        .shadow(24.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                } else {
                    Modifier.fillMaxSize()
                }

                Surface(
                    modifier = appModifier,
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        bottomBar = {
                            Column {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    thickness = 1.dp
                                )
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    tonalElevation = 0.dp
                                ) {
                                    userSettings.tabOrder.forEach { tabId ->
                                        val selected = currentTab == tabId
                                        val (iconVector, labelRes) = when (tabId) {
                                            AppTabId.SCHEDULE -> Icons.Filled.CalendarMonth to Res.string.nav_schedule
                                            AppTabId.NEWS -> Icons.Filled.Newspaper to Res.string.nav_news
                                            AppTabId.RATINGS -> Icons.Filled.Leaderboard to Res.string.nav_ratings
                                            AppTabId.SETTINGS -> Icons.Filled.Settings to Res.string.nav_settings
                                        }
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = {
                                                if (currentTab == tabId) {
                                                    reselectTriggers =
                                                        reselectTriggers + (tabId to kotlin.time.Clock.System.now()
                                                            .toEpochMilliseconds())
                                                } else {
                                                    currentTab = tabId
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = iconVector,
                                                    contentDescription = stringResource(labelRes),
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = stringResource(labelRes),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = Color.Transparent,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = innerPadding.calculateBottomPadding())
                        ) {
                            saveableStateHolder.SaveableStateProvider(currentTab) {
                                when (currentTab) {
                                    AppTabId.SCHEDULE -> {
                                        SeriesScreen(
                                            isDarkTheme = isDarkTheme,
                                            onThemeToggle = {
                                                val nextTheme =
                                                    if (isDarkTheme) ThemeOption.LIGHT else ThemeOption.DARK
                                                settingsViewModel.updateTheme(nextTheme)
                                            },
                                            reselectTrigger = reselectTriggers[AppTabId.SCHEDULE]
                                                ?: 0L,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    AppTabId.NEWS -> {
                                        NewsScreen(
                                            isDarkTheme = isDarkTheme,
                                            onThemeToggle = {
                                                val nextTheme =
                                                    if (isDarkTheme) ThemeOption.LIGHT else ThemeOption.DARK
                                                settingsViewModel.updateTheme(nextTheme)
                                            },
                                            reselectTrigger = reselectTriggers[AppTabId.NEWS] ?: 0L,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    AppTabId.RATINGS -> {
                                        RatingsScreen(
                                            isDarkTheme = isDarkTheme,
                                            onThemeToggle = {
                                                val nextTheme =
                                                    if (isDarkTheme) ThemeOption.LIGHT else ThemeOption.DARK
                                                settingsViewModel.updateTheme(nextTheme)
                                            },
                                            reselectTrigger = reselectTriggers[AppTabId.RATINGS]
                                                ?: 0L,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    AppTabId.SETTINGS -> {
                                        SettingsScreen(
                                            userSettings = userSettings,
                                            isDarkTheme = isDarkTheme,
                                            onThemeToggle = {
                                                val nextTheme =
                                                    if (isDarkTheme) ThemeOption.LIGHT else ThemeOption.DARK
                                                settingsViewModel.updateTheme(nextTheme)
                                            },
                                            reselectTrigger = reselectTriggers[AppTabId.SETTINGS]
                                                ?: 0L,
                                            onThemeSelect = { option ->
                                                settingsViewModel.updateTheme(
                                                    option
                                                )
                                            },
                                            onInitialTabSelect = { tab ->
                                                settingsViewModel.updateInitialTab(
                                                    tab
                                                )
                                            },
                                            onMoveTabUp = { tab -> settingsViewModel.moveTabUp(tab) },
                                            onMoveTabDown = { tab ->
                                                settingsViewModel.moveTabDown(
                                                    tab
                                                )
                                            },
                                            onReorderTabs = { newOrder ->
                                                settingsViewModel.updateTabOrder(
                                                    newOrder
                                                )
                                            },
                                            onResetDefaults = { settingsViewModel.resetDefaults() },
                                            onOpenNetworkInspector = { Inspecto.launch() },
                                            onOpenPrevioCatalog = { Previo.launch() },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isDebug()) {
                InspectoOverlay(fontFamily = appFontFamily) {}
                PrevioOverlay(
                    config = PrevioConfig(
                        title = "Previo Component Catalog",
                        enabled = isDebug(),
                        typography = typography,
                        colorScheme = colorScheme,
                        isDarkTheme = isDarkTheme
                    )
                ) {}
            }
        }
    }
}
