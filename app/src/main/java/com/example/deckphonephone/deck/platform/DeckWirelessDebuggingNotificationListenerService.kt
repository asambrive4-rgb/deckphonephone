// 역할: Android 시스템의 무선 디버깅 연결 알림 생성·제거를 실시간 수신하는 NotificationListenerService
package com.example.deckphonephone.deck.platform

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class DeckWirelessDebuggingNotificationListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        val currentNotifications = runCatching { activeNotifications.orEmpty() }
            .getOrDefault(emptyArray())
            .asSequence()
            .filter { it.packageName == SYSTEM_NOTIFICATION_PACKAGE }
            .mapNotNull { sbn ->
                val key = sbn.key ?: return@mapNotNull null
                key to sbn.toSnapshot()
            }
            .toList()
        WirelessDebuggingNotificationState.tracker.onListenerConnected(currentNotifications)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val statusBarNotification = sbn ?: return
        if (statusBarNotification.packageName != SYSTEM_NOTIFICATION_PACKAGE) return
        val key = statusBarNotification.key ?: return
        WirelessDebuggingNotificationState.tracker.onNotificationPosted(
            key = key,
            snapshot = statusBarNotification.toSnapshot(),
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        val statusBarNotification = sbn ?: return
        if (statusBarNotification.packageName != SYSTEM_NOTIFICATION_PACKAGE) return
        val key = statusBarNotification.key ?: return
        WirelessDebuggingNotificationState.tracker.onNotificationRemoved(key)
    }

    override fun onListenerDisconnected() {
        WirelessDebuggingNotificationState.tracker.onListenerDisconnected()
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        WirelessDebuggingNotificationState.tracker.onListenerDisconnected()
        super.onDestroy()
    }

    private fun StatusBarNotification.toSnapshot(): WirelessDebuggingNotificationSnapshot {
        val extras = notification?.extras
        return WirelessDebuggingNotificationSnapshot(
            packageName = packageName.orEmpty(),
            notificationId = id,
            channelId = notification?.channelId,
            title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
            text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
        )
    }

    private companion object {
        const val SYSTEM_NOTIFICATION_PACKAGE = "android"
    }
}
