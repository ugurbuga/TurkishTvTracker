package com.ugurbuga.turkishtvtracker.util

import androidx.compose.runtime.Composable

@Composable
actual fun RegisterShakeDetector(onShake: () -> Unit) {
    // Desktop has no accelerometer; could optionally listen to keyboard shortcuts
}
