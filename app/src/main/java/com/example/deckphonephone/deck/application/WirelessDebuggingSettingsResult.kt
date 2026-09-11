package com.example.deckphonephone.deck.application

sealed interface WirelessDebuggingSettingsResult {
    data object Success : WirelessDebuggingSettingsResult
    data object SettingsOpenFailed : WirelessDebuggingSettingsResult
}
