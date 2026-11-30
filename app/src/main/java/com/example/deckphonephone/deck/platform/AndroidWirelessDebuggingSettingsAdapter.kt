package com.example.deckphonephone.deck.platform

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.quicksettings.TileService
import com.example.deckphonephone.deck.application.WirelessDebuggingSettingsPort
import com.example.deckphonephone.deck.application.WirelessDebuggingSettingsResult

class AndroidWirelessDebuggingSettingsAdapter(
    private val context: Context,
) : WirelessDebuggingSettingsPort {
    override suspend fun openWirelessDebuggingSettings(): WirelessDebuggingSettingsResult {
        val candidates = listOf(
            Intent(TileService.ACTION_QS_TILE_PREFERENCES).apply {
                setPackage(SETTINGS_PACKAGE_NAME)
                putExtra(
                    Intent.EXTRA_COMPONENT_NAME,
                    ComponentName(SETTINGS_PACKAGE_NAME, WIRELESS_DEBUGGING_TILE_CLASS),
                )
            },
            Intent(ACTION_WIRELESS_DEBUGGING_SETTINGS),
            Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )

        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (tryStartActivity(intent)) {
                return WirelessDebuggingSettingsResult.Success
            }
        }
        return WirelessDebuggingSettingsResult.SettingsOpenFailed
    }

    private fun tryStartActivity(intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    companion object {
        internal const val SETTINGS_PACKAGE_NAME = "com.android.settings"
        internal const val WIRELESS_DEBUGGING_TILE_CLASS =
            "com.android.settings.development.qstile.DevelopmentTiles\$WirelessDebugging"
        internal const val ACTION_WIRELESS_DEBUGGING_SETTINGS =
            "android.settings.WIRELESS_DEBUGGING_SETTINGS"
    }
}
