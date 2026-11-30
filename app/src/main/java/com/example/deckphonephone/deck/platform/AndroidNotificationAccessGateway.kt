// 역할: 알림 접근 권한(NotificationListenerService) 허용 여부 확인 및 설정 화면 이동 인텐트를 제공하는 게이트웨이
package com.example.deckphonephone.deck.platform

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings

class AndroidNotificationAccessGateway(
    private val context: Context,
) {
    fun isNotificationAccessGranted(): Boolean {
        val notificationManager = context.getSystemService(NotificationManager::class.java)
            ?: return false
        return notificationManager.isNotificationListenerAccessGranted(listenerComponentName())
    }

    fun createPermissionSettingsIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).apply {
            putExtra(
                Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                listenerComponentName().flattenToString(),
            )
        }
    }

    fun createFallbackSettingsIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }

    internal fun listenerComponentName(): ComponentName {
        return ComponentName(context, DeckWirelessDebuggingNotificationListenerService::class.java)
    }
}
