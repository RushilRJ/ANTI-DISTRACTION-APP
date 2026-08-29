package com.antiphone.app.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.antiphone.app.MainActivity
import com.antiphone.app.domain.model.SessionState
import com.antiphone.app.domain.session.SessionSnapshot

object LockNotifications {
    const val CHANNEL_ID = "focus_lock"
    const val NOTIFICATION_ID = 7

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Focus lock",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Shown while AntiPhone is watching a trigger device"
                setShowBadge(false)
            },
        )
    }

    fun build(context: Context, snapshot: SessionSnapshot, deviceName: String?): Notification {
        ensureChannel(context)
        val launch = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val title = when (snapshot.state) {
            SessionState.Locked, SessionState.EmergencyWait -> "Focus lock on"
            SessionState.UnlockGrace -> "Holding lock"
            SessionState.TemporaryUnlock -> "Temporary unlock"
            SessionState.ArmedIdle -> "Watching"
            else -> "AntiPhone"
        }
        val text = when (snapshot.state) {
            SessionState.Locked ->
                "Blocked apps stay closed while ${deviceName ?: "your device"} is present."
            SessionState.ArmedIdle ->
                "Waiting for ${deviceName ?: "your trigger device"}."
            SessionState.UnlockGrace -> "Device dropped — lock holds briefly in case it reconnects."
            SessionState.TemporaryUnlock -> "Blocked apps are usable for a few minutes."
            SessionState.EmergencyWait -> "Emergency unlock in progress."
            else -> "Tap to open AntiPhone."
        }
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(launch)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }
}
