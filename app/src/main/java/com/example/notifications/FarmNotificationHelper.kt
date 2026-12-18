package com.example.notifications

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
import com.example.MainActivity
import com.example.R

object FarmNotificationHelper {

    const val CHANNEL_SCHEMES = "agro_buddy_schemes_channel"
    const val CHANNEL_MORNING_FARM = "agro_buddy_farm_tasks_channel"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val schemesChannel = NotificationChannel(
            CHANNEL_SCHEMES,
            "Kisan Scheme Release & Deadline Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts for PM-KISAN release windows, crop insurance cutoffs, and eKYC deadlines."
        }

        val morningChannel = NotificationChannel(
            CHANNEL_MORNING_FARM,
            "Morning Farm & Spray Advisories",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily morning digest for crop calendar tasks, livestock vaccines, and spray timing."
        }

        manager.createNotificationChannel(schemesChannel)
        manager.createNotificationChannel(morningChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun postDigestNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        summaryLine: String,
        expandedLines: List<String>
    ): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return false

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val inboxStyle = NotificationCompat.InboxStyle().setBigContentTitle(title)
        expandedLines.take(6).forEach { inboxStyle.addLine(it) }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_agro_leaf)
            .setContentTitle(title)
            .setContentText(summaryLine)
            .setStyle(inboxStyle)
            .setPriority(
                if (channelId == CHANNEL_SCHEMES) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
