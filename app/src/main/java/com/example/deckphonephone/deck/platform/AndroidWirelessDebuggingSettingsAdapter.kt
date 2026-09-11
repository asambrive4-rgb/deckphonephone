package com.example.deckphonephone.deck.platform

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.example.deckphonephone.deck.application.WirelessDebuggingSettingsPort
import com.example.deckphonephone.deck.application.WirelessDebuggingSettingsResult

class AndroidWirelessDebuggingSettingsAdapter(
    private val context: Context,
) : WirelessDebuggingSettingsPort {
    override suspend fun openWirelessDebuggingSettings(): WirelessDebuggingSettingsResult {
        val qsTileIntent = Intent(ACTION_QS_TILE_PREFERENCES).apply {
            setPackage(SETTINGS_PACKAGE_NAME)
            putExtra(
                Intent.EXTRA_COMPONENT_NAME,
                ComponentName(SETTINGS_PACKAGE_NAME, WIRELESS_DEBUGGING_TILE_CLASS)
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(qsTileIntent)
            return WirelessDebuggingSettingsResult.Success
        } catch (_: ActivityNotFoundException) {
            // Fallback
        } catch (_: SecurityException) {
            // Fallback
        }

        val wirelessDebuggingIntent = Intent(ACTION_WIRELESS_DEBUGGING_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(wirelessDebuggingIntent)
            return WirelessDebuggingSettingsResult.Success
        } catch (_: ActivityNotFoundException) {
            // Fallback to development settings
        } catch (_: SecurityException) {
            // Fallback to development settings
        }

        val devSettingsIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(devSettingsIntent)
            return WirelessDebuggingSettingsResult.Success
        } catch (_: ActivityNotFoundException) {
            // Fallback to general settings
        } catch (_: SecurityException) {
            // Fallback to general settings
        }

        val generalSettingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(generalSettingsIntent)
            WirelessDebuggingSettingsResult.Success
        } catch (_: ActivityNotFoundException) {
            WirelessDebuggingSettingsResult.SettingsOpenFailed
        } catch (_: SecurityException) {
            WirelessDebuggingSettingsResult.SettingsOpenFailed
        }
    }

    companion object {
        internal const val ACTION_QS_TILE_PREFERENCES = "android.service.quicksettings.action.QS_TILE_PREFERENCES"
        internal const val SETTINGS_PACKAGE_NAME = "com.android.settings"
        internal const val WIRELESS_DEBUGGING_TILE_CLASS = "com.android.settings.development.qstile.DevelopmentTiles\$WirelessDebugging"
        internal const val ACTION_WIRELESS_DEBUGGING_SETTINGS = "android.settings.WIRELESS_DEBUGGING_SETTINGS"
    }
}
