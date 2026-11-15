// 역할: WirelessDebuggingNotificationTracker의 알림 생성·갱신·제거 및 리스너 연결/해제 상태 추적 단위 테스트
package com.example.deckphonephone.deck.platform

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WirelessDebuggingNotificationTrackerTest {

    @Test
    fun `initial state is disconnected`() {
        val tracker = WirelessDebuggingNotificationTracker()

        assertFalse(tracker.isListenerConnected.value)
        assertFalse(tracker.isConnected.value)
    }

    @Test
    fun `onListenerConnected reflects existing active wireless debugging notification`() {
        val tracker = WirelessDebuggingNotificationTracker()

        tracker.onListenerConnected(
            activeNotifications = listOf(
                "-1|android|26|null|1000" to usbNotification(),
                "-1|android|62|null|1000" to wirelessNotification(),
            ),
        )

        assertTrue(tracker.isListenerConnected.value)
        assertTrue(tracker.isConnected.value)
    }

    @Test
    fun `onNotificationPosted and onNotificationRemoved toggle connection state`() {
        val tracker = WirelessDebuggingNotificationTracker()
        val key = "-1|android|62|null|1000"

        tracker.onNotificationPosted(key, wirelessNotification())
        assertTrue(tracker.isConnected.value)

        tracker.onNotificationRemoved(key)
        assertFalse(tracker.isConnected.value)
    }

    @Test
    fun `updating posted notification to non-matching removes active key`() {
        val tracker = WirelessDebuggingNotificationTracker()
        val key = "-1|android|62|null|1000"

        tracker.onNotificationPosted(key, wirelessNotification())
        assertTrue(tracker.isConnected.value)

        tracker.onNotificationPosted(key, usbNotification())
        assertFalse(tracker.isConnected.value)
    }

    @Test
    fun `onListenerDisconnected clears connection state`() {
        val tracker = WirelessDebuggingNotificationTracker()
        tracker.onListenerConnected(
            activeNotifications = listOf("-1|android|62|null|1000" to wirelessNotification()),
        )
        assertTrue(tracker.isConnected.value)

        tracker.onListenerDisconnected()

        assertFalse(tracker.isListenerConnected.value)
        assertFalse(tracker.isConnected.value)
    }

    private fun wirelessNotification(): WirelessDebuggingNotificationSnapshot {
        return WirelessDebuggingNotificationSnapshot(
            packageName = "android",
            notificationId = 62,
            channelId = "DEVELOPER_IMPORTANT",
            title = "무선 디버깅 연결됨",
            text = "무선 디버깅을 사용 중지하려면 탭하세요.",
        )
    }

    private fun usbNotification(): WirelessDebuggingNotificationSnapshot {
        return WirelessDebuggingNotificationSnapshot(
            packageName = "android",
            notificationId = 26,
            channelId = "DEVELOPER_IMPORTANT",
            title = "USB 디버깅 연결됨",
            text = "USB 디버깅을 사용 중지하려면 탭하세요.",
        )
    }
}
