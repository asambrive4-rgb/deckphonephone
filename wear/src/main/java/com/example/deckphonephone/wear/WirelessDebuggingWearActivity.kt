package com.example.deckphonephone.wear

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast

class WirelessDebuggingWearActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openWirelessDebuggingOrDevSettings()
        finish()
    }

    private fun openWirelessDebuggingOrDevSettings() {
        // 1. Samsung One UI Watch (Galaxy Watch 7) direct fragment injection into Developer Options
        val samsungWearWirelessIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            setComponent(ComponentName(WEAR_SETTINGS_PACKAGE, SAMSUNG_DEV_OPTIONS_ACTIVITY))
            putExtra(EXTRA_SHOW_FRAGMENT, WIRELESS_DEBUGGING_FRAGMENT)
            putExtra(EXTRA_FRAGMENT_ARG_KEY, PREF_KEY_WIRELESS_DEBUG)
            putExtra(EXTRA_FOCUS_PREF_KEY_LOWER, PREF_KEY_WIRELESS_DEBUG)
            putExtra(EXTRA_FOCUS_PREF_KEY_UPPER, PREF_KEY_WIRELESS_DEBUG)
            val args = Bundle().apply {
                putString(EXTRA_FRAGMENT_ARG_KEY, PREF_KEY_WIRELESS_DEBUG)
                putString(EXTRA_FOCUS_PREF_KEY_LOWER, PREF_KEY_WIRELESS_DEBUG)
            }
            putExtra(EXTRA_SHOW_FRAGMENT_ARG, args)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(samsungWearWirelessIntent)
            return
        } catch (_: ActivityNotFoundException) {
        } catch (_: SecurityException) {
        }

        // 2. Standard Developer Settings with fragment & focus extras
        val devSettingsWithExtra = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            setPackage(WEAR_SETTINGS_PACKAGE)
            putExtra(EXTRA_SHOW_FRAGMENT, WIRELESS_DEBUGGING_FRAGMENT)
            putExtra(EXTRA_FRAGMENT_ARG_KEY, PREF_KEY_WIRELESS_DEBUG)
            putExtra(EXTRA_FOCUS_PREF_KEY_LOWER, PREF_KEY_WIRELESS_DEBUG)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(devSettingsWithExtra)
            return
        } catch (_: ActivityNotFoundException) {
        } catch (_: SecurityException) {
        }

        // 3. Plain Developer Settings
        val plainDevSettingsIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(plainDevSettingsIntent)
            return
        } catch (_: ActivityNotFoundException) {
        } catch (_: SecurityException) {
        }

        // 4. Fallback: General Settings
        val generalSettingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(generalSettingsIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "설정 화면을 열 수 없습니다.", Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(this, "설정 화면을 열 수 없습니다.", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val WEAR_SETTINGS_PACKAGE = "com.google.android.apps.wearable.settings"
        private const val SAMSUNG_DEV_OPTIONS_ACTIVITY = "com.samsung.android.clockwork.settings.developer.StDevOptionsActivity"
        private const val WIRELESS_DEBUGGING_FRAGMENT = "com.samsung.android.clockwork.settings.developer.view.wirelessdebug.StWirelessDebuggingFragment"
        private const val PREF_KEY_WIRELESS_DEBUG = "pref_wirelessDebug"
        private const val EXTRA_SHOW_FRAGMENT = ":settings:show_fragment"
        private const val EXTRA_SHOW_FRAGMENT_ARG = ":settings:show_fragment_args"
        private const val EXTRA_FRAGMENT_ARG_KEY = ":settings:fragment_args_key"
        private const val EXTRA_FOCUS_PREF_KEY_LOWER = "focusPrefKey"
        private const val EXTRA_FOCUS_PREF_KEY_UPPER = "FocusPrefKey"
    }
}
