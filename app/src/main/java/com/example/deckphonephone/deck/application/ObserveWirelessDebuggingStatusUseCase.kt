// 역할: 무선 디버깅 활성화/연결 상태 Flow를 제공하는 단일 목적 유스케이스
package com.example.deckphonephone.deck.application

import kotlinx.coroutines.flow.Flow

class ObserveWirelessDebuggingStatusUseCase(
    private val wirelessDebuggingStatusPort: WirelessDebuggingStatusPort,
) {
    operator fun invoke(): Flow<Boolean> {
        return wirelessDebuggingStatusPort.observeWirelessDebuggingStatus()
    }
}
