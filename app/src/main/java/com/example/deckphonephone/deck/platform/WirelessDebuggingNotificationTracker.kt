// 역할: 알림 리스너로부터 전달되는 무선 디버깅 연결 알림 키 목록과 리스너 바인딩 상태를 스레드 안전하게 추적하는 상태 홀더
package com.example.deckphonephone.deck.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class WirelessDebuggingNotificationTracker {
    private val lock = Any()
    private val activeNotificationKeys = mutableSetOf<String>()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _isListenerConnected = MutableStateFlow(false)
    val isListenerConnected: StateFlow<Boolean> = _isListenerConnected.asStateFlow()

    fun onListenerConnected(
        activeNotifications: List<Pair<String, WirelessDebuggingNotificationSnapshot>>,
    ) {
        synchronized(lock) {
            activeNotificationKeys.clear()
            activeNotifications.forEach { (key, snapshot) ->
                if (WirelessDebuggingNotificationMatcher.isWirelessDebuggingConnectedNotification(snapshot)) {
                    activeNotificationKeys.add(key)
                }
            }
            _isListenerConnected.value = true
            _isConnected.value = activeNotificationKeys.isNotEmpty()
        }
    }

    fun onNotificationPosted(
        key: String,
        snapshot: WirelessDebuggingNotificationSnapshot,
    ) {
        synchronized(lock) {
            if (WirelessDebuggingNotificationMatcher.isWirelessDebuggingConnectedNotification(snapshot)) {
                activeNotificationKeys.add(key)
            } else {
                activeNotificationKeys.remove(key)
            }
            _isConnected.value = activeNotificationKeys.isNotEmpty()
        }
    }

    fun onNotificationRemoved(key: String) {
        synchronized(lock) {
            activeNotificationKeys.remove(key)
            _isConnected.value = activeNotificationKeys.isNotEmpty()
        }
    }

    fun onListenerDisconnected() {
        synchronized(lock) {
            activeNotificationKeys.clear()
            _isListenerConnected.value = false
            _isConnected.value = false
        }
    }
}

internal object WirelessDebuggingNotificationState {
    val tracker = WirelessDebuggingNotificationTracker()
}
