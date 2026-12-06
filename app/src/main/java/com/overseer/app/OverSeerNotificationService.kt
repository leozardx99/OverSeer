package com.overseer.app

import android.app.Notification
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.util.UUID

class OverSeerNotificationService : NotificationListenerService() {

    override fun onCreate() {
        super.onCreate()
        NotificationStorage.init(applicationContext)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val pkg = sbn.packageName ?: return

        // Abaikan notifikasi dari sistem sendiri atau grup summary kosong
        if (pkg == applicationContext.packageName) return
        if ((sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()

        if (title.isEmpty() && text.isEmpty()) return

        val appName = getAppNameFromPackage(pkg)
        val item = NotificationItem(
            id = UUID.randomUUID().toString(),
            packageName = pkg,
            appName = appName,
            title = title.ifEmpty { appName },
            text = text,
            timestamp = sbn.postTime
        )

        NotificationStorage.addNotification(applicationContext, item)
    }

    private fun getAppNameFromPackage(packageName: String): String {
        return try {
            val pm = applicationContext.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            packageName
        }
    }
}
