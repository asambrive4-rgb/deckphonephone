package com.example.deckphonephone.deck.platform

import android.content.Context
import android.content.Intent
import com.example.deckphonephone.deck.application.LaunchInstalledAppPort
import com.example.deckphonephone.deck.application.LaunchInstalledAppResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidLaunchInstalledAppAdapter(
    private val context: Context,
) : LaunchInstalledAppPort {
    override suspend fun launchInstalledApp(packageName: String): LaunchInstalledAppResult {
        val intent = withContext(Dispatchers.IO) {
            context.packageManager.getLaunchIntentForPackage(packageName)
        } ?: return LaunchInstalledAppResult.Failure
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return try {
            context.startActivity(intent)
            LaunchInstalledAppResult.Success
        } catch (_: RuntimeException) {
            LaunchInstalledAppResult.Failure
        }
    }
}
