package com.ugurbuga.turkishtvtracker.util

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun AppVerticalScrollbar(
    scrollState: LazyListState,
    modifier: Modifier = Modifier
)
