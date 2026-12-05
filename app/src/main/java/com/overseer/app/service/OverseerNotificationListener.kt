package com.overseer.app.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.overseer.app.model.NotificationEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OverseerNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn ?: return
        val extras = notification.notification.extras
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val text = extras.getCharSequence("android.text")?.toString().orEmpty()

        if (title.isBlank() && text.isBlank()) return

        val appLabel = try {
            val appInfo = packageManager.getApplicationInfo(notification.packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            notification.packageName
        }

        val timeFormatted = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            .format(Date(notification.postTime))

        val entry = NotificationEntry(
            id = "${notification.key}_${notification.postTime}",
            appName = appLabel,
            packageName = notification.packageName,
            title = title.ifBlank { "Notifikasi Baru" },
            content = text,
            timestamp = timeFormatted
        )

        val currentList = _notifications.value
        _notifications.value = (listOf(entry) + currentList).take(100)
    }

    companion object {
        private val _notifications = MutableStateFlow<List<NotificationEntry>>(emptyList())
        val notifications: StateFlow<List<NotificationEntry>> = _notifications.asStateFlow()

        fun clearAll() {
            _notifications.value = emptyList()
        }
    }
}
