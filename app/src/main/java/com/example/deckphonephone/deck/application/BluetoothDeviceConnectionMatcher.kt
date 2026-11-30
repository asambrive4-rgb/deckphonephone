package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation
import java.util.Locale

object BluetoothDeviceConnectionMatcher {
    fun connectedActionCardIds(
        actionCards: List<ActionCard>,
        connectedBluetoothDevices: List<ConnectedBluetoothDevice>,
    ): Set<Long> {
        return actionCards
            .filter { actionCard -> actionCard.hasConnectedBluetoothDevice(connectedBluetoothDevices) }
            .mapTo(mutableSetOf()) { actionCard -> actionCard.id }
    }

    fun ActionCard.hasConnectedBluetoothDevice(
        connectedBluetoothDevices: List<ConnectedBluetoothDevice>,
    ): Boolean {
        val bluetoothDevice = operation as? ActionCardOperation.BluetoothDevice ?: return false
        if (!isEnabled) return false

        return connectedBluetoothDevices.any { connectedDevice ->
            (connectedDevice.address.isNotBlank() &&
                bluetoothDevice.deviceAddress.isNotBlank() &&
                connectedDevice.address.equals(bluetoothDevice.deviceAddress, ignoreCase = true)) ||
                connectedDevice.hasMatchingName(bluetoothDevice.deviceName)
        }
    }

    private fun ConnectedBluetoothDevice.hasMatchingName(savedDeviceName: String): Boolean {
        val connectedName = name.toBluetoothNameKey()
        val savedName = savedDeviceName.toBluetoothNameKey()
        if (connectedName.length < MinimumBluetoothNameMatchLength ||
            savedName.length < MinimumBluetoothNameMatchLength
        ) {
            return false
        }

        return connectedName == savedName ||
            connectedName.contains(savedName) ||
            savedName.contains(connectedName)
    }

    private fun String.toBluetoothNameKey(): String {
        return lowercase(Locale.ROOT)
            .replace("galaxy", "")
            .replace("samsung", "")
            .replace("le-", "")
            .replace("(l)", "")
            .replace("(r)", "")
            .replace("left", "")
            .replace("right", "")
            .replace("왼쪽", "")
            .replace("오른쪽", "")
            .filter { it.isLetterOrDigit() }
    }

    private const val MinimumBluetoothNameMatchLength = 6
}
