package com.example.deckphonephone.deck.application

interface InstalledAppsPort {
    suspend fun listInstalledApps(): InstalledAppsResult
}

sealed interface InstalledAppsResult {
    data class Success(val apps: List<InstalledApp>) : InstalledAppsResult
    data object Failure : InstalledAppsResult
}
