package com.example.deckphonephone.deck.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

class AndroidOverlayPermissionGateway(
    private val context: Context,
) {
    fun canDrawOverlays(): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun createPermissionSettingsIntent(): Intent {
        return Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        )
    }
}
