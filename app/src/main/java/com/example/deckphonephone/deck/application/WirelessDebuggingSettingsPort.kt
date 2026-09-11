package com.example.deckphonephone.deck.application

interface WirelessDebuggingSettingsPort {
    suspend fun openWirelessDebuggingSettings(): WirelessDebuggingSettingsResult
}
