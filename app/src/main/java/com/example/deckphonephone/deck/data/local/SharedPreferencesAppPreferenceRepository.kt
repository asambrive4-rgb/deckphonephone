// 역할: SharedPreferences 기반 사용자 앱 환경설정 영속화 어댑터
package com.example.deckphonephone.deck.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.deckphonephone.deck.application.AppPreferenceRepository
import com.example.deckphonephone.deck.application.OverlayHandPreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedPreferencesAppPreferenceRepository(
    context: Context,
) : AppPreferenceRepository {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )
    private val _overlayHandPreference = MutableStateFlow(
        preferences.getString(KEY_OVERLAY_HAND_PREFERENCE, null).toOverlayHandPreference(),
    )
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            KEY_OVERLAY_HAND_PREFERENCE -> {
                _overlayHandPreference.value = preferences
                    .getString(KEY_OVERLAY_HAND_PREFERENCE, null)
                    .toOverlayHandPreference()
            }
        }
    }

    override val overlayHandPreference: StateFlow<OverlayHandPreference> = _overlayHandPreference.asStateFlow()

    init {
        preferences.registerOnSharedPreferenceChangeListener(listener)
    }

    override suspend fun setOverlayHandPreference(overlayHandPreference: OverlayHandPreference) {
        _overlayHandPreference.value = overlayHandPreference
        preferences.edit()
            .putString(KEY_OVERLAY_HAND_PREFERENCE, overlayHandPreference.toPreferenceValue())
            .apply()
    }

    private fun String?.toOverlayHandPreference(): OverlayHandPreference {
        return when (this) {
            VALUE_LEFT_HAND -> OverlayHandPreference.Left
            VALUE_RIGHT_HAND -> OverlayHandPreference.Right
            else -> OverlayHandPreference.Right
        }
    }

    private fun OverlayHandPreference.toPreferenceValue(): String {
        return when (this) {
            OverlayHandPreference.Left -> VALUE_LEFT_HAND
            OverlayHandPreference.Right -> VALUE_RIGHT_HAND
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "deck_preferences"
        const val KEY_OVERLAY_HAND_PREFERENCE = "overlay_hand_preference"
        const val VALUE_LEFT_HAND = "left"
        const val VALUE_RIGHT_HAND = "right"
    }
}
