package com.example.deckphonephone.deck.platform

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.example.deckphonephone.deck.application.BluetoothDeviceActionPort
import com.example.deckphonephone.deck.application.BluetoothDeviceActionResult
import kotlinx.coroutines.CancellationException

class AndroidBluetoothDeviceActionAdapter(
    private val context: Context,
) : BluetoothDeviceActionPort {
    override suspend fun startBluetoothDeviceAction(
        deviceName: String,
        deviceAddress: String,
    ): BluetoothDeviceActionResult {
        val request = BluetoothSettingsAutomationRequest(
            deviceName = deviceName,
            deviceAddress = deviceAddress,
        )

        return try {
            if (!isAccessibilityServiceEnabled()) {
                return if (openSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS)) {
                    BluetoothDeviceActionResult.AccessibilityPermissionRequired
                } else {
                    BluetoothDeviceActionResult.SettingsOpenFailed
                }
            }

            if (!BluetoothSettingsAutomationCoordinator.tryStart(request, notifyListener = false)) {
                return BluetoothDeviceActionResult.AlreadyRunning
            }

            if (!openSettings(Settings.ACTION_BLUETOOTH_SETTINGS)) {
                BluetoothSettingsAutomationCoordinator.clearIfCurrent(request)
                return BluetoothDeviceActionResult.SettingsOpenFailed
            }

            BluetoothSettingsAutomationCoordinator.notifyPendingRequest()
            BluetoothDeviceActionResult.Started
        } catch (e: CancellationException) {
            BluetoothSettingsAutomationCoordinator.clearIfCurrent(request)
            throw e
        } catch (_: Exception) {
            BluetoothSettingsAutomationCoordinator.clearIfCurrent(request)
            BluetoothDeviceActionResult.Failure
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val accessibilityManager = context.getSystemService(AccessibilityManager::class.java)
            ?: return false
        if (!accessibilityManager.isEnabled) return false

        val expectedComponent = ComponentName(
            context,
            DeckBluetoothAccessibilityService::class.java,
        )
        return accessibilityManager
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { serviceInfo ->
                val info = serviceInfo.resolveInfo?.serviceInfo ?: return@any false
                info.packageName == expectedComponent.packageName &&
                    info.name == expectedComponent.className
            }
    }

    private fun openSettings(action: String): Boolean {
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
        }.isSuccess
    }
}
