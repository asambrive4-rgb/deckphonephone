// 역할: 무선 디버깅 활성화/연결 상태 관찰을 위한 유스케이스 포트 인터페이스
package com.example.deckphonephone.deck.application

import kotlinx.coroutines.flow.Flow

interface WirelessDebuggingStatusPort {
    fun observeWirelessDebuggingStatus(): Flow<Boolean>
}
