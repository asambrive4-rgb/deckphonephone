package com.example.deckphonephone.deck.platform

import android.content.Context
import android.content.Intent
import com.example.deckphonephone.deck.application.InstalledApp
import com.example.deckphonephone.deck.application.InstalledAppsPort
import com.example.deckphonephone.deck.application.InstalledAppsResult
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidInstalledAppsAdapter(
    private val context: Context,
) : InstalledAppsPort {
    override suspend fun listInstalledApps(): InstalledAppsResult {
        return withContext(Dispatchers.IO) {
            try {
                val packageManager = context.packageManager
                val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                val apps = packageManager.queryIntentActivities(launcherIntent, 0)
                    .map { info ->
                        InstalledApp(
                            packageName = info.activityInfo.packageName,
                            label = info.loadLabel(packageManager).toString(),
                        )
                    }
                    .filter { it.packageName != context.packageName }
                    .distinctBy { it.packageName }
                    .sortedWith(compareBy({ it.label.lowercase(Locale.ROOT) }, { it.packageName }))
                InstalledAppsResult.Success(apps)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                InstalledAppsResult.Failure
            }
        }
    }
}
