package com.example.myfirstapplication.messaging

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.myfirstapplication.MainActivity
import com.example.myfirstapplication.R
import com.example.myfirstapplication.analytics.AppEventLogger
import com.example.myfirstapplication.appComponent
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.util.Locale
import javax.inject.Inject
import kotlin.math.absoluteValue

class MusicMessagingService : FirebaseMessagingService() {
    @Inject
    lateinit var eventLogger: AppEventLogger

    override fun onCreate() {
        super.onCreate()
        appComponent().inject(this)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val kind = data["kind"].orEmpty().lowercase(Locale.US).ifBlank { KIND_DEFAULT }
        val title = data["title"].orEmpty().ifBlank { defaultTitle(kind) }
        val body = data["message"].orEmpty().ifBlank { defaultMessage(kind) }

        eventLogger.logPushReceived(kind = kind, title = title)
        showDataNotification(kind = kind, title = title, body = body)
    }

    override fun onNewToken(token: String) {
        eventLogger.logMessagingTokenRefreshed()
    }

    private fun showDataNotification(kind: String, title: String, body: String) {
        if (!canPostNotifications()) return

        val channelId = channelIdFor(kind)
        ensureNotificationChannel(kind = kind, channelId = channelId)

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_PUSH_KIND, kind)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            kind.hashCode().absoluteValue,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(priorityFor(kind))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this).notify(
            System.currentTimeMillis().toInt(),
            notification
        )
    }

    private fun canPostNotifications(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    private fun ensureNotificationChannel(kind: String, channelId: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            channelId,
            "${getString(R.string.notification_channel_name)}: ${kind.uppercase(Locale.US)}",
            importanceFor(kind)
        ).apply {
            description = getString(R.string.notification_channel_description)
        }

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    private fun channelIdFor(kind: String): String {
        return "music_finder_${kind.filter(Char::isLetterOrDigit).ifBlank { KIND_DEFAULT }}"
    }

    private fun priorityFor(kind: String): Int {
        return when (kind) {
            KIND_AUTH -> NotificationCompat.PRIORITY_HIGH
            KIND_PROMO -> NotificationCompat.PRIORITY_DEFAULT
            else -> NotificationCompat.PRIORITY_LOW
        }
    }

    private fun importanceFor(kind: String): Int {
        return when (kind) {
            KIND_AUTH -> NotificationManager.IMPORTANCE_HIGH
            KIND_PROMO -> NotificationManager.IMPORTANCE_DEFAULT
            else -> NotificationManager.IMPORTANCE_LOW
        }
    }

    private fun defaultTitle(kind: String): String {
        return when (kind) {
            KIND_AUTH -> "Authorization"
            KIND_PROMO -> "Promo"
            else -> getString(R.string.app_name)
        }
    }

    private fun defaultMessage(kind: String): String {
        return when (kind) {
            KIND_AUTH -> "Authorization update received"
            KIND_PROMO -> "New promo update received"
            else -> "New update received"
        }
    }

    private companion object {
        const val KIND_AUTH = "auth"
        const val KIND_PROMO = "promo"
        const val KIND_DEFAULT = "default"
        const val EXTRA_PUSH_KIND = "push_kind"
    }
}
