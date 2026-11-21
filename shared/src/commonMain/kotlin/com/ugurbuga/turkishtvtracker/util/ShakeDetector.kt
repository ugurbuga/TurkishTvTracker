package com.ugurbuga.turkishtvtracker.util

import androidx.compose.runtime.Composable

/**
 * Multiplatform shake detector.
 * On Android, listens to the accelerometer and triggers [onShake] when a shake gesture is detected.
 * On non-sensor platforms (Desktop/JVM, Web), this can be a no-op or trigger via alternative input.
 */
@Composable
expect fun RegisterShakeDetector(onShake: () -> Unit)
