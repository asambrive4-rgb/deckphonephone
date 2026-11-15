// 역할: 알림 접근 권한(NotificationListenerService) 허용 여부 확인 및 설정 화면 이동 인텐트를 제공하는 게이트웨이
package com.example.deckphonephone.deck.platform

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

class AndroidNotificationAccessGateway(
    private val context: Context,
) {
    fun isNotificationAccessGranted(): Boolean {
        return NotificationManagerCompat
            .getEnabledListenerPackages(context)
            .contains(context.packageName)
    }

    fun createPermissionSettingsIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).apply {
                putExtra(
                    Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                    listenerComponentName().flattenToString(),
                )
            }
        }
        return createFallbackSettingsIntent()
    }

    fun createFallbackSettingsIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }

    internal fun listenerComponentName(): ComponentName {
        return ComponentName(context, DeckWirelessDebuggingNotificationListenerService::class.java)
    }
}
