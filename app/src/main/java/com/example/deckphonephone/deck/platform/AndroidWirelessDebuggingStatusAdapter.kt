// 역할: 알림 접근 권한(NotificationListenerService)과 무선 디버깅 연결 알림 상태를 결합해 실제 무선 ADB 연결 여부를 관찰하는 플랫폼 어댑터
package com.example.deckphonephone.deck.platform

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import com.example.deckphonephone.deck.application.WirelessDebuggingStatusPort
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class AndroidWirelessDebuggingStatusAdapter(
    private val context: Context,
) : WirelessDebuggingStatusPort {
    private val notificationAccessGateway = AndroidNotificationAccessGateway(context)
    private val tracker = WirelessDebuggingNotificationState.tracker

    override fun observeWirelessDebuggingStatus(): Flow<Boolean> {
        return combine(
            observeNotificationAccessGranted(),
            tracker.isConnected,
        ) { isAccessGranted, isNotificationConnected ->
            isAccessGranted && isNotificationConnected
        }.distinctUntilChanged()
    }

    private fun observeNotificationAccessGranted(): Flow<Boolean> {
        return callbackFlow {
            val contentResolver = context.contentResolver
            val uri = Settings.Secure.getUriFor(ENABLED_NOTIFICATION_LISTENERS)

            fun emitPermissionState() {
                val isGranted = notificationAccessGateway.isNotificationAccessGranted()
                if (isGranted && !tracker.isListenerConnected.value) {
                    runCatching {
                        NotificationListenerService.requestRebind(
                            notificationAccessGateway.listenerComponentName(),
                        )
                    }
                }
                trySend(isGranted)
            }

            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    emitPermissionState()
                }
            }

            if (uri != null) {
                try {
                    contentResolver.registerContentObserver(uri, false, observer)
                } catch (_: SecurityException) {
                } catch (_: Exception) {
                }
            }

            emitPermissionState()

            awaitClose {
                try {
                    contentResolver.unregisterContentObserver(observer)
                } catch (_: Exception) {
                }
            }
        }.distinctUntilChanged()
    }

    companion object {
        private const val ENABLED_NOTIFICATION_LISTENERS = "enabled_notification_listeners"
    }
}
