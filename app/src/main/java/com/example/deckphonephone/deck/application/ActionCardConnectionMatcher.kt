// 역할: 액션 카드와 기기/시스템 연결 상태(블루투스, 무선 디버깅 등)를 매칭하여 활성 연결 카드 ID를 판별하는 도메인 로직
package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.application.BluetoothDeviceConnectionMatcher.hasConnectedBluetoothDevice
import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation

object ActionCardConnectionMatcher {
    fun connectedActionCardIds(
        actionCards: List<ActionCard>,
        connectedBluetoothDevices: List<ConnectedBluetoothDevice>,
        isWirelessDebuggingEnabled: Boolean = false,
    ): Set<Long> {
        if (actionCards.isEmpty()) return emptySet()
        if (connectedBluetoothDevices.isEmpty() && !isWirelessDebuggingEnabled) return emptySet()

        val bluetoothIndex by lazy(LazyThreadSafetyMode.NONE) {
            BluetoothDeviceConnectionMatcher.ConnectedBluetoothIndex(connectedBluetoothDevices)
        }
        return buildSet {
            for (actionCard in actionCards) {
                if (!actionCard.isEnabled) continue
                val isActive = when (val operation = actionCard.operation) {
                    is ActionCardOperation.BluetoothDevice -> {
                        connectedBluetoothDevices.isNotEmpty() && bluetoothIndex.matches(operation)
                    }
                    is ActionCardOperation.WirelessDebugging -> isWirelessDebuggingEnabled
                    else -> false
                }
                if (isActive) {
                    add(actionCard.id)
                }
            }
        }
    }

    fun ActionCard.isConnectionActive(
        connectedBluetoothDevices: List<ConnectedBluetoothDevice>,
        isWirelessDebuggingEnabled: Boolean,
    ): Boolean {
        if (!isEnabled) return false
        return when (operation) {
            is ActionCardOperation.BluetoothDevice -> {
                hasConnectedBluetoothDevice(connectedBluetoothDevices)
            }
            is ActionCardOperation.WirelessDebugging -> {
                isWirelessDebuggingEnabled
            }
            else -> false
        }
    }
}
