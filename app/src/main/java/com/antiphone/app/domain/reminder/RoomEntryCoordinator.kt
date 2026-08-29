package com.antiphone.app.domain.reminder

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.antiphone.app.ArrivalActivity
import com.antiphone.app.data.reminder.EntryReminderRepository
import com.antiphone.app.platform.ArrivalNotifications
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hook for the Bluetooth trigger. When the paired device appears, call [onEnteredRoom].
 */
@Singleton
class RoomEntryCoordinator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val reminders: EntryReminderRepository,
) {
    suspend fun onEnteredRoom(forceShow: Boolean = false) {
        val pending = reminders.prepareForVisit()
        if (pending.isEmpty() && !forceShow) return
        if (pending.isNotEmpty()) {
            ArrivalNotifications.notifyPending(context, pending.size)
        }
        val intent = Intent(context, ArrivalActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        Handler(Looper.getMainLooper()).post {
            runCatching { context.startActivity(intent) }
        }
    }
}
