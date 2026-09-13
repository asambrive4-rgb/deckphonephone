// 역할: 사용자 앱 환경설정(오버레이 손 선호도) 저장소 포트 인터페이스
package com.example.deckphonephone.deck.application

import kotlinx.coroutines.flow.StateFlow

interface AppPreferenceRepository {
    val overlayHandPreference: StateFlow<OverlayHandPreference>

    suspend fun setOverlayHandPreference(overlayHandPreference: OverlayHandPreference)
}
