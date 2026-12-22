package com.ugurbuga.turkishtvtracker.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ugurbuga.turkishtvtracker.MainActivity
import com.ugurbuga.turkishtvtracker.PushNotifications
import com.ugurbuga.turkishtvtracker.R

class TvTrackerFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val body = message.notification?.body?.takeIf(String::isNotBlank) ?: return
        val title = message.notification?.title?.takeIf(String::isNotBlank)
            ?: getString(R.string.app_name)

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificationId = message.messageId?.hashCode()
            ?: System.currentTimeMillis().toInt()
        val openAppActivityIntent = Intent(this, MainActivity::class.java).apply {
            PushNotifications.DATA_KEYS.forEach { key ->
                message.data[key]?.let { value -> putExtra(key, value) }
            }
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            openAppActivityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, PushNotifications.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent)
            .build()

        getSystemService(android.app.NotificationManager::class.java)
            .notify(notificationId, notification)
    }
}
