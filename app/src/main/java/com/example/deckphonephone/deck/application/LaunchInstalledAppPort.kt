package com.example.deckphonephone.deck.application

interface LaunchInstalledAppPort {
    suspend fun launchInstalledApp(packageName: String): LaunchInstalledAppResult
}

sealed interface LaunchInstalledAppResult {
    data object Success : LaunchInstalledAppResult
    data object Failure : LaunchInstalledAppResult
}
