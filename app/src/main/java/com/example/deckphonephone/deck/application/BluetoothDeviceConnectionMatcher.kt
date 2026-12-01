package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation
import java.util.Locale

object BluetoothDeviceConnectionMatcher {
    internal class ConnectedBluetoothIndex(
        connectedBluetoothDevices: List<ConnectedBluetoothDevice>,
    ) {
        private val normalizedAddresses: Set<String> = connectedBluetoothDevices
            .mapNotNullTo(mutableSetOf()) { device ->
                device.address.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT)
            }

        private val normalizedNameKeys: List<String> = connectedBluetoothDevices
            .mapNotNull { device ->
                device.name.toBluetoothNameKey().takeIf { it.length >= MinimumBluetoothNameMatchLength }
            }

        fun matches(bluetoothDevice: ActionCardOperation.BluetoothDevice): Boolean {
            val savedAddress = bluetoothDevice.deviceAddress
            if (savedAddress.isNotBlank() && savedAddress.uppercase(Locale.ROOT) in normalizedAddresses) {
                return true
            }
            val savedNameKey = bluetoothDevice.deviceName.toBluetoothNameKey()
            if (savedNameKey.length < MinimumBluetoothNameMatchLength) {
                return false
            }
            return normalizedNameKeys.any { connectedName ->
                connectedName == savedNameKey ||
                    connectedName.contains(savedNameKey) ||
                    savedNameKey.contains(connectedName)
            }
        }
    }

    fun connectedActionCardIds(
        actionCards: List<ActionCard>,
        connectedBluetoothDevices: List<ConnectedBluetoothDevice>,
    ): Set<Long> {
        if (actionCards.isEmpty() || connectedBluetoothDevices.isEmpty()) return emptySet()
        val index = ConnectedBluetoothIndex(connectedBluetoothDevices)
        return buildSet {
            for (actionCard in actionCards) {
                val bluetoothDevice = actionCard.operation as? ActionCardOperation.BluetoothDevice ?: continue
                if (actionCard.isEnabled && index.matches(bluetoothDevice)) {
                    add(actionCard.id)
                }
            }
        }
    }

    fun ActionCard.hasConnectedBluetoothDevice(
        connectedBluetoothDevices: List<ConnectedBluetoothDevice>,
    ): Boolean {
        val bluetoothDevice = operation as? ActionCardOperation.BluetoothDevice ?: return false
        if (!isEnabled || connectedBluetoothDevices.isEmpty()) return false

        val savedNameKey by lazy(LazyThreadSafetyMode.NONE) { bluetoothDevice.deviceName.toBluetoothNameKey() }
        return connectedBluetoothDevices.any { connectedDevice ->
            (connectedDevice.address.isNotBlank() &&
                bluetoothDevice.deviceAddress.isNotBlank() &&
                connectedDevice.address.equals(bluetoothDevice.deviceAddress, ignoreCase = true)) ||
                hasMatchingNameKey(connectedDevice.name, savedNameKey)
        }
    }

    private fun hasMatchingNameKey(connectedRawName: String, savedName: String): Boolean {
        if (savedName.length < MinimumBluetoothNameMatchLength) return false
        val connectedName = connectedRawName.toBluetoothNameKey()
        if (connectedName.length < MinimumBluetoothNameMatchLength) return false

        return connectedName == savedName ||
            connectedName.contains(savedName) ||
            savedName.contains(connectedName)
    }

    internal fun String.toBluetoothNameKey(): String {
        return lowercase(Locale.ROOT)
            .replace(BluetoothNoiseTokenRegex, "")
            .filter { it.isLetterOrDigit() }
    }

    private const val MinimumBluetoothNameMatchLength = 6
    private val BluetoothNoiseTokenRegex =
        Regex("galaxy|samsung|le-|\\(l\\)|\\(r\\)|left|right|왼쪽|오른쪽")
}
