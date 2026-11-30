package com.example.deckphonephone.deck.application

class ListInstalledAppsUseCase(
    private val installedAppsPort: InstalledAppsPort,
) {
    suspend operator fun invoke(): InstalledAppsResult {
        return installedAppsPort.listInstalledApps()
    }
}
