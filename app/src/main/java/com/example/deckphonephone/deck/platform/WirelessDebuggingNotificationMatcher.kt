// 역할: Android 시스템 알림이 무선 디버깅(ADB over Wi-Fi) 활성 연결 알림인지 판별하는 순수 매칭 로직
package com.example.deckphonephone.deck.platform

internal data class WirelessDebuggingNotificationSnapshot(
    val packageName: String,
    val notificationId: Int,
    val channelId: String?,
    val title: String?,
    val text: String?,
)

internal object WirelessDebuggingNotificationMatcher {
    private const val SYSTEM_PACKAGE_NAME = "android"
    private const val USB_ADB_NOTIFICATION_ID = 26
    private const val WIRELESS_ADB_NOTIFICATION_ID = 62
    private const val CHANNEL_DEVELOPER_IMPORTANT = "DEVELOPER_IMPORTANT"
    private const val CHANNEL_DEVELOPER = "DEVELOPER"

    fun isWirelessDebuggingConnectedNotification(
        snapshot: WirelessDebuggingNotificationSnapshot,
    ): Boolean {
        if (snapshot.packageName != SYSTEM_PACKAGE_NAME) return false
        if (snapshot.notificationId == USB_ADB_NOTIFICATION_ID) return false

        val combinedText = "${snapshot.title.orEmpty()} ${snapshot.text.orEmpty()}"
        if (combinedText.contains("usb", ignoreCase = true)) return false

        val channelMatches = snapshot.channelId == null ||
            snapshot.channelId.equals(CHANNEL_DEVELOPER_IMPORTANT, ignoreCase = true) ||
            snapshot.channelId.equals(CHANNEL_DEVELOPER, ignoreCase = true)
        if (!channelMatches) return false

        if (snapshot.notificationId == WIRELESS_ADB_NOTIFICATION_ID) return true

        return combinedText.contains("무선 디버깅 연결", ignoreCase = true) ||
            combinedText.contains("wireless debugging connected", ignoreCase = true)
    }
}
