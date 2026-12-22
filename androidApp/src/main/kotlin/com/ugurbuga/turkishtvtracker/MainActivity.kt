package com.ugurbuga.turkishtvtracker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Log.i(TAG, "Notification permission was not granted")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        com.ugurbuga.turkishtvtracker.util.ApplicationContextProvider.context = applicationContext
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setupPushNotifications()
        val navigationRequest = PushNotifications.navigationRequest(intent)

        setContent {
            App(
                initialTab = navigationRequest?.tab,
                initialRatingMode = navigationRequest?.ratingMode
            )
        }
    }

    private fun setupPushNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                PushNotifications.CHANNEL_ID,
                getString(R.string.push_notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.push_notification_channel_description)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        FirebaseMessaging.getInstance()
            .subscribeToTopic(PushNotifications.TOPIC)
            .addOnSuccessListener {
                Log.i(TAG, "Subscribed to push notification topic")
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "Failed to subscribe to push notification topic", error)
            }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED &&
            !getPreferences(MODE_PRIVATE).getBoolean(NOTIFICATION_PERMISSION_REQUESTED, false)
        ) {
            getPreferences(MODE_PRIVATE).edit()
                .putBoolean(NOTIFICATION_PERMISSION_REQUESTED, true)
                .apply()
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private companion object {
        const val TAG = "TvTrackerPush"
        const val NOTIFICATION_PERMISSION_REQUESTED = "notification_permission_requested"
    }
}

@Preview(name = "[App] [1] [AndroidApp] [Default]")
@Composable
fun AppAndroidPreview() {
    App()
}