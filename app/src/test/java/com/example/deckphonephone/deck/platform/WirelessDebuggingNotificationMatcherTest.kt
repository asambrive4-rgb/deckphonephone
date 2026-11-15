// 역할: WirelessDebuggingNotificationMatcher의 시스템 무선 디버깅 연결 알림 판별 단위 테스트
package com.example.deckphonephone.deck.platform

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WirelessDebuggingNotificationMatcherTest {

    @Test
    fun `matches Android system wireless debugging notification on DEVELOPER_IMPORTANT channel`() {
        val snapshot = WirelessDebuggingNotificationSnapshot(
            packageName = "android",
            notificationId = 62,
            channelId = "DEVELOPER_IMPORTANT",
            title = "무선 디버깅 연결됨",
            text = "무선 디버깅을 사용 중지하려면 탭하세요.",
        )

        assertTrue(WirelessDebuggingNotificationMatcher.isWirelessDebuggingConnectedNotification(snapshot))
    }

    @Test
    fun `matches Android system wireless debugging notification by id even in other locales`() {
        val snapshot = WirelessDebuggingNotificationSnapshot(
            packageName = "android",
            notificationId = 62,
            channelId = "DEVELOPER",
            title = "ワイヤレスデバッグが接続されました",
            text = "タップしてワイヤレスデバッグを無効にします",
        )

        assertTrue(WirelessDebuggingNotificationMatcher.isWirelessDebuggingConnectedNotification(snapshot))
    }

    @Test
    fun `matches English wireless debugging notification even if notification id differs`() {
        val snapshot = WirelessDebuggingNotificationSnapshot(
            packageName = "android",
            notificationId = 999,
            channelId = "DEVELOPER_IMPORTANT",
            title = "Wireless debugging connected",
            text = "Tap to turn off wireless debugging",
        )

        assertTrue(WirelessDebuggingNotificationMatcher.isWirelessDebuggingConnectedNotification(snapshot))
    }

    @Test
    fun `ignores USB debugging notification`() {
        val usbById = WirelessDebuggingNotificationSnapshot(
            packageName = "android",
            notificationId = 26,
            channelId = "DEVELOPER_IMPORTANT",
            title = "USB 디버깅 연결됨",
            text = "USB 디버깅을 사용 중지하려면 탭하세요.",
        )
        val usbWithOtherId = WirelessDebuggingNotificationSnapshot(
            packageName = "android",
            notificationId = 62,
            channelId = "DEVELOPER_IMPORTANT",
            title = "USB debugging connected",
            text = "Tap to turn off USB debugging",
        )

        assertFalse(WirelessDebuggingNotificationMatcher.isWirelessDebuggingConnectedNotification(usbById))
        assertFalse(WirelessDebuggingNotificationMatcher.isWirelessDebuggingConnectedNotification(usbWithOtherId))
    }

    @Test
    fun `ignores non-system package notifications`() {
        val spoofed = WirelessDebuggingNotificationSnapshot(
            packageName = "com.example.other",
            notificationId = 62,
            channelId = "DEVELOPER_IMPORTANT",
            title = "무선 디버깅 연결됨",
            text = "Wireless debugging connected",
        )

        assertFalse(WirelessDebuggingNotificationMatcher.isWirelessDebuggingConnectedNotification(spoofed))
    }

    @Test
    fun `ignores Android system notification from unrelated channel`() {
        val unrelated = WirelessDebuggingNotificationSnapshot(
            packageName = "android",
            notificationId = 62,
            channelId = "SYSTEM_ALERTS",
            title = "무선 디버깅 연결됨",
            text = null,
        )

        assertFalse(WirelessDebuggingNotificationMatcher.isWirelessDebuggingConnectedNotification(unrelated))
    }
}
